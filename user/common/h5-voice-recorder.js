/**
 * H5 语音录制（MediaRecorder）
 * uni.getRecorderManager 在 H5 不可用，用浏览器 API 兜底。
 *
 * 微信内置浏览器常见坑：
 * 1) 仅有 legacy getUserMedia，没有 navigator.mediaDevices
 * 2) 非 HTTPS 下 mediaDevices/getUserMedia 不可用
 * 3) MediaRecorder.isTypeSupported 全 false，但无无参构造
 * 4) start(timeslice) 在部分内核会抛错，需回退 start()
 */

let mediaStream = null
let mediaRecorder = null
let chunks = []
let mimeType = ''
let stopReason = 'send' // send | cancel
let onStopHandler = null
let onErrorHandler = null
let recordGeneration = 0
let starting = false

function isWechatBrowser() {
	if (typeof navigator === 'undefined') return false
	return /micromessenger/i.test(navigator.userAgent || '')
}

function isSecurePage() {
	if (typeof window === 'undefined' || !window.location) return false
	const protocol = window.location.protocol || ''
	if (protocol === 'https:') return true
	// 本地调试放行
	const host = window.location.hostname || ''
	return host === 'localhost' || host === '127.0.0.1'
}

/** 兼容微信等内核：把旧版 getUserMedia 挂到 mediaDevices */
function ensureMediaDevices() {
	if (typeof navigator === 'undefined') return null
	if (!navigator.mediaDevices) {
		navigator.mediaDevices = {}
	}
	if (typeof navigator.mediaDevices.getUserMedia === 'function') {
		return navigator.mediaDevices
	}
	const legacy = navigator.getUserMedia
		|| navigator.webkitGetUserMedia
		|| navigator.mozGetUserMedia
		|| navigator.msGetUserMedia
	if (typeof legacy === 'function') {
		navigator.mediaDevices.getUserMedia = (constraints) => new Promise((resolve, reject) => {
			legacy.call(navigator, constraints, resolve, reject)
		})
		return navigator.mediaDevices
	}
	return null
}

function hasGetUserMedia() {
	const devices = ensureMediaDevices()
	return !!(devices && typeof devices.getUserMedia === 'function')
}

function hasMediaRecorder() {
	return typeof window !== 'undefined' && typeof window.MediaRecorder === 'function'
}

export function isH5VoiceRecordSupported() {
	if (typeof navigator === 'undefined' || typeof window === 'undefined') return false
	return hasGetUserMedia() && hasMediaRecorder()
}

/**
 * 不支持时的可读原因（用于 toast）
 */
export function getH5VoiceUnsupportedReason() {
	if (typeof navigator === 'undefined' || typeof window === 'undefined') {
		return '当前环境不支持录音'
	}
	if (!isSecurePage()) {
		return isWechatBrowser()
			? '微信内打开需使用 HTTPS 才能录音'
			: '请使用 HTTPS 访问后再录音'
	}
	if (!hasGetUserMedia()) {
		return isWechatBrowser()
			? '当前微信版本不支持麦克风，请升级微信后重试'
			: '当前浏览器不支持麦克风'
	}
	if (!hasMediaRecorder()) {
		return isWechatBrowser()
			? '当前微信内核暂不支持语音录制，请升级微信或改用 App'
			: '当前浏览器不支持录音'
	}
	return ''
}

function pickMimeType() {
	const MediaRecorderCtor = typeof window !== 'undefined' ? window.MediaRecorder : null
	if (!MediaRecorderCtor) return ''
	// iOS / 微信 iOS 更吃 audio/mp4；Android 微信多为 webm
	const ua = (typeof navigator !== 'undefined' && navigator.userAgent) || ''
	const preferMp4 = /iPhone|iPad|iPod/i.test(ua) || (/micromessenger/i.test(ua) && /iPhone|iPad|Mac/i.test(ua))
	const candidates = preferMp4
		? ['audio/mp4', 'audio/aac', 'audio/webm;codecs=opus', 'audio/webm', 'audio/ogg;codecs=opus']
		: ['audio/webm;codecs=opus', 'audio/webm', 'audio/mp4', 'audio/aac', 'audio/ogg;codecs=opus']
	if (typeof MediaRecorderCtor.isTypeSupported !== 'function') {
		return preferMp4 ? 'audio/mp4' : 'audio/webm'
	}
	for (const type of candidates) {
		try {
			if (MediaRecorderCtor.isTypeSupported(type)) return type
		} catch (e) {}
	}
	// 微信里 isTypeSupported 常全 false，仍允许无 mime 构造
	return ''
}

function requestUserMedia(constraints) {
	const devices = ensureMediaDevices()
	if (!devices || typeof devices.getUserMedia !== 'function') {
		return Promise.reject(Object.assign(new Error('无麦克风能力'), { name: 'NotSupportedError' }))
	}
	return devices.getUserMedia(constraints)
}

function releaseStream() {
	if (mediaStream) {
		try {
			mediaStream.getTracks().forEach((track) => track.stop())
		} catch (e) {}
	}
	mediaStream = null
}

function resetRecorder() {
	mediaRecorder = null
	chunks = []
	mimeType = ''
}

function emitError(message) {
	const err = new Error(message || '录音失败')
	if (typeof onErrorHandler === 'function') {
		onErrorHandler(err)
	}
}

function startRecorderSafe(recorder) {
	// 部分微信内核不支持 timeslice 参数
	try {
		recorder.start(200)
		return
	} catch (e) {}
	try {
		recorder.start()
	} catch (e) {
		throw e
	}
}

/**
 * @param {{ onStop?: Function, onError?: Function }} handlers
 * @param {{ maxDurationMs?: number }} options
 */
export async function startH5VoiceRecord(handlers = {}, options = {}) {
	const unsupported = getH5VoiceUnsupportedReason()
	if (unsupported) {
		throw new Error(unsupported)
	}
	if ((mediaRecorder && mediaRecorder.state === 'recording') || starting) {
		throw new Error('正在录音中')
	}

	const generation = ++recordGeneration
	starting = true
	onStopHandler = handlers.onStop || null
	onErrorHandler = handlers.onError || null
	stopReason = 'send'
	chunks = []
	mimeType = pickMimeType()

	try {
		// 先尽量要带约束的音频；失败再降级为 audio: true（微信旧内核更稳）
		try {
			mediaStream = await requestUserMedia({
				audio: {
					echoCancellation: true,
					noiseSuppression: true,
					channelCount: 1
				}
			})
		} catch (firstErr) {
			const name = firstErr && firstErr.name
			if (name === 'NotAllowedError' || name === 'PermissionDeniedError'
				|| name === 'NotFoundError' || name === 'DevicesNotFoundError') {
				throw firstErr
			}
			mediaStream = await requestUserMedia({ audio: true })
		}
	} catch (e) {
		starting = false
		releaseStream()
		if (generation !== recordGeneration) return
		const name = e && e.name
		if (name === 'NotAllowedError' || name === 'PermissionDeniedError') {
			throw new Error('请允许麦克风权限后重试')
		}
		if (name === 'NotFoundError' || name === 'DevicesNotFoundError') {
			throw new Error('未检测到麦克风')
		}
		if (name === 'NotSupportedError' || name === 'TypeError') {
			throw new Error(getH5VoiceUnsupportedReason() || '当前浏览器不支持录音')
		}
		throw new Error(isWechatBrowser()
			? '无法打开麦克风，请确认微信已授权且页面为 HTTPS'
			: '无法打开麦克风')
	}

	if (generation !== recordGeneration) {
		starting = false
		releaseStream()
		return
	}

	try {
		const MediaRecorderCtor = window.MediaRecorder
		try {
			mediaRecorder = mimeType
				? new MediaRecorderCtor(mediaStream, { mimeType })
				: new MediaRecorderCtor(mediaStream)
		} catch (e) {
			// mimeType 不被接受时回退无参构造
			mediaRecorder = new MediaRecorderCtor(mediaStream)
		}
		mimeType = mediaRecorder.mimeType || mimeType || 'audio/webm'
	} catch (e) {
		starting = false
		releaseStream()
		resetRecorder()
		throw new Error(isWechatBrowser()
			? '当前微信内核无法开始录音，请升级微信'
			: '无法开始录音')
	}

	mediaRecorder.ondataavailable = (event) => {
		if (event.data && event.data.size > 0) {
			chunks.push(event.data)
		}
	}

	mediaRecorder.onerror = () => {
		starting = false
		releaseStream()
		resetRecorder()
		emitError('录音失败，请检查麦克风权限')
	}

	mediaRecorder.onstop = () => {
		starting = false
		const reason = stopReason
		const localChunks = chunks.slice()
		const localMime = mimeType || 'audio/webm'
		releaseStream()
		resetRecorder()

		if (reason === 'cancel') {
			if (typeof onStopHandler === 'function') {
				onStopHandler({ cancelled: true })
			}
			return
		}

		if (!localChunks.length) {
			emitError('录音失败')
			return
		}

		const blob = new Blob(localChunks, { type: localMime })
		if (!blob.size) {
			emitError('录音失败')
			return
		}

		// 浏览器实际多为 webm/mp4，但线上白名单已放行 mp3：按 .mp3 文件名上传 blob
		const fileName = `voice_${Date.now()}.mp3`
		const tempFilePath = URL.createObjectURL(blob)
		if (typeof onStopHandler === 'function') {
			onStopHandler({
				cancelled: false,
				tempFilePath,
				blob,
				fileName,
				mimeType: localMime
			})
		}
	}

	try {
		startRecorderSafe(mediaRecorder)
		starting = false
	} catch (e) {
		starting = false
		releaseStream()
		resetRecorder()
		throw new Error('无法开始录音')
	}

	if (generation !== recordGeneration) {
		stopH5VoiceRecord(true)
		return
	}

	const maxDurationMs = Number(options.maxDurationMs) || 0
	if (maxDurationMs > 0) {
		const gen = generation
		setTimeout(() => {
			if (gen !== recordGeneration) return
			if (mediaRecorder && mediaRecorder.state === 'recording') {
				stopH5VoiceRecord(false)
			}
		}, maxDurationMs)
	}
}

/**
 * @param {boolean} cancel
 */
export function stopH5VoiceRecord(cancel = false) {
	stopReason = cancel ? 'cancel' : 'send'
	recordGeneration += 1
	if (!mediaRecorder) {
		const wasStarting = starting
		starting = false
		releaseStream()
		// 权限弹窗/初始化阶段松手：尚无有效音频，按取消处理并回写 UI
		if (wasStarting && typeof onStopHandler === 'function') {
			onStopHandler({ cancelled: true })
		}
		return
	}
	if (mediaRecorder.state === 'recording' || mediaRecorder.state === 'paused') {
		try {
			mediaRecorder.stop()
		} catch (e) {
			starting = false
			releaseStream()
			resetRecorder()
		}
		return
	}
	starting = false
	releaseStream()
	resetRecorder()
}

export function destroyH5VoiceRecord() {
	stopReason = 'cancel'
	recordGeneration += 1
	starting = false
	try {
		if (mediaRecorder && (mediaRecorder.state === 'recording' || mediaRecorder.state === 'paused')) {
			mediaRecorder.stop()
		}
	} catch (e) {}
	releaseStream()
	resetRecorder()
	onStopHandler = null
	onErrorHandler = null
}
