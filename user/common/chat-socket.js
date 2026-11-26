/**
 * 聊天 WebSocket：心跳 / 超时检测 / 自动重连 / 主动关闭
 * 供聊天页与 mock 适配层复用，保证单连接稳定。
 */
import config from './config.js'

const HEARTBEAT_INTERVAL_MS = 20000
const HEARTBEAT_TIMEOUT_MS = 15000
const WATCHDOG_INTERVAL_MS = 5000
const RECONNECT_BASE_MS = 1500
const RECONNECT_MAX_MS = 30000
const RECONNECT_MAX_ATTEMPTS = 30

const STATUS = {
	IDLE: 'idle',
	CONNECTING: 'connecting',
	OPEN: 'open',
	CLOSING: 'closing',
	CLOSED: 'closed'
}

let _task = null
let _userId = ''
let _sessionId = ''
let _peerUserId = ''
let _status = STATUS.IDLE
let _manualClose = false
let _reconnectAttempt = 0
let _heartbeatTimer = null
let _watchdogTimer = null
let _reconnectTimer = null
let _lastPongAt = 0
let _connectPromise = null
let _incomingHandler = null
let _statusHandler = null
let _socketGeneration = 0

function readStoredUserId() {
	try {
		const fromKey = String(uni.getStorageSync('userId') || '')
		if (fromKey && /^\d+$/.test(fromKey)) return fromKey
		const auth = uni.getStorageSync('appAuthState')
		const uid = auth?.userProfile?.userId
		return uid != null ? String(uid) : ''
	} catch {
		return ''
	}
}

function buildChatSocketUrl(userId) {
	const wsHost = String(config.WSHOST1 || '').replace(/\/?$/, '/')
	if (wsHost && wsHost !== '/') {
		return `${wsHost}${encodeURIComponent(userId)}`
	}
	const base = (config.APIHOST || '').replace(/^http/i, 'ws').replace(/\/$/, '')
	return `${base}/chatSocket/${encodeURIComponent(userId)}`
}

function setStatus(next) {
	if (_status === next) return
	_status = next
	if (typeof _statusHandler === 'function') {
		try {
			_statusHandler(next)
		} catch {
			/* ignore */
		}
	}
}

function clearHeartbeat() {
	if (_heartbeatTimer) {
		clearInterval(_heartbeatTimer)
		_heartbeatTimer = null
	}
	if (_watchdogTimer) {
		clearInterval(_watchdogTimer)
		_watchdogTimer = null
	}
}

function clearReconnectTimer() {
	if (_reconnectTimer) {
		clearTimeout(_reconnectTimer)
		_reconnectTimer = null
	}
}

function sendRaw(data) {
	if (!_task || _status !== STATUS.OPEN) return false
	try {
		_task.send({ data })
		return true
	} catch (e) {
		console.warn('[chat-socket] send failed:', e?.errMsg || e)
		return false
	}
}

function startHeartbeat(task, generation) {
	clearHeartbeat()
	_lastPongAt = Date.now()
	_heartbeatTimer = setInterval(() => {
		if (generation !== _socketGeneration) return
		if (!sendRaw('HeartBeat')) {
			forceReconnect('heartbeat_send_failed')
		}
	}, HEARTBEAT_INTERVAL_MS)

	_watchdogTimer = setInterval(() => {
		if (generation !== _socketGeneration) return
		if (_manualClose || _status !== STATUS.OPEN) return
		const silentFor = Date.now() - _lastPongAt
		if (silentFor > HEARTBEAT_INTERVAL_MS + HEARTBEAT_TIMEOUT_MS) {
			console.warn('[chat-socket] heartbeat timeout, reconnecting')
			forceReconnect('heartbeat_timeout')
		}
	}, WATCHDOG_INTERVAL_MS)
}

function forceReconnect(reason) {
	if (_manualClose) return
	console.warn('[chat-socket] force reconnect:', reason)
	const keepUserId = _userId
	const keepSessionId = _sessionId
	const keepPeerUserId = _peerUserId
	const keepHandler = _incomingHandler
	destroySocket(false)
	_userId = keepUserId
	_sessionId = keepSessionId
	_peerUserId = keepPeerUserId
	_incomingHandler = keepHandler
	scheduleReconnect()
}

function scheduleReconnect() {
	if (_manualClose || !_userId) return
	if (_reconnectAttempt >= RECONNECT_MAX_ATTEMPTS) {
		console.warn('[chat-socket] reconnect attempts exhausted')
		setStatus(STATUS.CLOSED)
		return
	}
	clearReconnectTimer()
	const attempt = _reconnectAttempt
	const delay = Math.min(RECONNECT_BASE_MS * Math.pow(1.6, attempt), RECONNECT_MAX_MS)
	_reconnectAttempt += 1
	setStatus(STATUS.CONNECTING)
	_reconnectTimer = setTimeout(() => {
		_reconnectTimer = null
		connectChatSocket({
			userId: _userId,
			sessionId: _sessionId,
			peerUserId: _peerUserId,
			onMessage: _incomingHandler,
			onStatusChange: _statusHandler,
			force: true
		}).catch(() => null)
	}, delay)
}

function destroySocket(clearIdentity) {
	_socketGeneration += 1
	clearHeartbeat()
	clearReconnectTimer()
	_connectPromise = null
	const task = _task
	_task = null
	if (task) {
		try {
			setStatus(STATUS.CLOSING)
			task.close({})
		} catch {
			/* ignore */
		}
	}
	if (clearIdentity) {
		_userId = ''
		_sessionId = ''
		_peerUserId = ''
		_incomingHandler = null
	}
	setStatus(STATUS.CLOSED)
}

function handleIncomingMessage(raw) {
	if (!raw) return
	if (raw === 'HeartBeat' || raw === 'pong' || raw === 'Pong') {
		_lastPongAt = Date.now()
		return
	}
	_lastPongAt = Date.now()
	try {
		const json = typeof raw === 'string' ? JSON.parse(raw) : raw
		if (json?.type === 'HeartBeat' || json?.messageType === 'HeartBeat') {
			return
		}
		if (typeof _incomingHandler === 'function') {
			_incomingHandler(json, raw)
		}
	} catch (e) {
		console.warn('[chat-socket] message parse:', e?.message || e)
	}
}

/**
 * 建立或复用聊天 WebSocket
 * @param {object} options
 * @param {string} [options.userId]
 * @param {string} [options.sessionId]
 * @param {string} [options.peerUserId]
 * @param {function} [options.onMessage] 原始 JSON 回调（适配层再 map）
 * @param {function} [options.onStatusChange]
 * @param {boolean} [options.force] 强制重建连接
 */
export function connectChatSocket(options = {}) {
	const userId = String(options.userId || readStoredUserId() || '')
	if (!userId) return Promise.resolve(null)

	_manualClose = false
	if (options.sessionId != null) _sessionId = String(options.sessionId || '')
	if (options.peerUserId != null) _peerUserId = String(options.peerUserId || '')
	if (typeof options.onMessage === 'function') _incomingHandler = options.onMessage
	if (typeof options.onStatusChange === 'function') _statusHandler = options.onStatusChange

	const sameUserOpen = _task && _userId === userId && (_status === STATUS.OPEN || _status === STATUS.CONNECTING)
	if (sameUserOpen && !options.force) {
		return _connectPromise || Promise.resolve(_task)
	}

	if (_connectPromise && _userId === userId && !options.force) {
		return _connectPromise
	}

	clearReconnectTimer()
	if (_task) {
		destroySocket(false)
	}

	_userId = userId
	setStatus(STATUS.CONNECTING)
	const generation = ++_socketGeneration
	const url = buildChatSocketUrl(userId)

	_connectPromise = new Promise((resolve) => {
		let settled = false
		const finish = (value) => {
			if (settled) return
			settled = true
			if (generation === _socketGeneration) {
				_connectPromise = null
			}
			resolve(value)
		}

		let task
		try {
			task = uni.connectSocket({
				url,
				complete: () => {}
			})
		} catch (e) {
			console.warn('[chat-socket] connect error:', e)
			setStatus(STATUS.CLOSED)
			finish(null)
			scheduleReconnect()
			return
		}

		_task = task

		task.onOpen(() => {
			if (generation !== _socketGeneration) return
			_reconnectAttempt = 0
			_lastPongAt = Date.now()
			setStatus(STATUS.OPEN)
			startHeartbeat(task, generation)
			// 立即发一次心跳确认链路
			sendRaw('HeartBeat')
			finish(task)
		})

		task.onMessage((evt) => {
			if (generation !== _socketGeneration) return
			handleIncomingMessage(evt?.data)
		})

		task.onError((e) => {
			if (generation !== _socketGeneration) return
			console.warn('[chat-socket] error:', e?.errMsg || e)
			finish(null)
			if (!_manualClose) {
				destroySocket(false)
				scheduleReconnect()
			}
		})

		task.onClose(() => {
			if (generation !== _socketGeneration) return
			clearHeartbeat()
			if (_task === task) _task = null
			setStatus(STATUS.CLOSED)
			finish(null)
			if (!_manualClose && _userId) {
				scheduleReconnect()
			}
		})
	})

	return _connectPromise
}

/**
 * 关闭连接
 * @param {boolean|object} arg true/默认=主动关闭且不再重连；false=仅清理定时器保留身份
 */
export function closeChatSocket(arg = true) {
	const manual = typeof arg === 'object' ? arg.manual !== false : arg !== false
	if (manual) {
		_manualClose = true
		_reconnectAttempt = 0
		clearReconnectTimer()
		destroySocket(true)
		_statusHandler = null
		return
	}
	clearHeartbeat()
}

export function isChatSocketOpen() {
	return _status === STATUS.OPEN && !!_task
}

export function getChatSocketStatus() {
	return _status
}

export function getChatSocketMeta() {
	return {
		userId: _userId,
		sessionId: _sessionId,
		peerUserId: _peerUserId,
		status: _status,
		reconnectAttempt: _reconnectAttempt,
		lastPongAt: _lastPongAt
	}
}

export function updateChatSocketContext({ sessionId, peerUserId, onMessage, onStatusChange } = {}) {
	if (sessionId != null) _sessionId = String(sessionId || '')
	if (peerUserId != null) _peerUserId = String(peerUserId || '')
	if (typeof onMessage === 'function') _incomingHandler = onMessage
	if (typeof onStatusChange === 'function') _statusHandler = onStatusChange
}

/** WS 直发（可选；业务默认走 REST） */
export function sendChatSocketMessage(payload = {}) {
	if (!isChatSocketOpen()) return Promise.resolve(false)
	const messageType = payload.messageType || (payload.type === 'voice' ? '3' : payload.type === 'image' ? '2' : '1')
	const body = {
		userId: payload.userId || _peerUserId,
		chatConversationId: payload.chatConversationId || '',
		content: payload.content || '',
		messageType: String(messageType),
		width: payload.width || '',
		height: payload.height || '',
		voiceLength: payload.voiceLength || (payload.duration != null ? String(payload.duration) : '')
	}
	return Promise.resolve(sendRaw(JSON.stringify(body)))
}
