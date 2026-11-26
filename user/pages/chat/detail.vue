<template>
	<view class="shell-page chat-page">
		<!-- #ifdef H5 -->
		<u-navbar leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome(homeUrl)" bgColor="#fff" :placeholder="true"
			:border="false">
			<template #center>
				<view class="nav-peer">
					<image class="nav-peer-avatar" :src="peerAvatar || LOGO" mode="aspectFill" />
					<view class="nav-peer-info">
						<text class="nav-peer-name">{{ peerName }}</text>
						<view class="nav-peer-status">
							<view :class="onlineDotClass" />
							<text class="online-text">{{ onlineText }}</text>
						</view>
					</view>
				</view>
			</template>
			<template #right>
				<u-icon name="more-dot-fill" color="#7A59FF" :size="20" @click="onMore" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome(homeUrl)" bgColor="#fff" :safeAreaInsetTop="true"
			:placeholder="true" :border="false">
			<template #center>
				<view class="nav-peer">
					<image class="nav-peer-avatar" :src="peerAvatar || LOGO" mode="aspectFill" />
					<view class="nav-peer-info">
						<text class="nav-peer-name">{{ peerName }}</text>
						<view class="nav-peer-status">
							<view :class="onlineDotClass" />
							<text class="online-text">{{ onlineText }}</text>
						</view>
					</view>
				</view>
			</template>
			<template #right>
				<u-icon name="more-dot-fill" color="#7A59FF" :size="20" @click="onMore" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome(homeUrl)" bgColor="#fff" :safeAreaInsetTop="true"
			:placeholder="true" :border="false">
			<template #center>
				<view class="nav-peer">
					<image class="nav-peer-avatar" :src="peerAvatar || LOGO" mode="aspectFill" />
					<view class="nav-peer-info">
						<text class="nav-peer-name">{{ peerName }}</text>
						<view class="nav-peer-status">
							<view :class="onlineDotClass" />
							<text class="online-text">{{ onlineText }}</text>
						</view>
					</view>
				</view>
			</template>
			<template #right>
				<u-icon name="more-dot-fill" color="#7A59FF" :size="20" @click="onMore" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<scroll-view class="chat-body" :style="chatBodyStyle" scroll-y :scroll-into-view="scrollIntoView"
			scroll-with-animation @click="closePanels">
			<view class="time-capsule">
				<u-icon name="clock" color="#7A59FF" :size="12" />
				<text class="time-capsule-text">{{ timeDivider }}</text>
			</view>

			<view v-for="msg in messages" :key="String(msg.id)" :class="['msg-block', msg.self && 'msg-block--self']">
				<view :class="['msg-row', msg.self && 'msg-row--self']">
					<image v-if="!msg.self" class="msg-avatar" :src="msg.avatar || peerAvatar || LOGO" mode="aspectFill" />
					<view v-if="msg.type === 'text'" :class="['msg-bubble', msg.self && 'msg-bubble--self']">
						<text class="msg-text">{{ msg.text }}</text>
					</view>
					<view
						v-else-if="msg.type === 'image'"
						:class="['image-bubble', msg.self && 'image-bubble--self']"
						@click.stop="previewChatImage(msg)"
					>
						<image
							class="chat-image"
							:src="msg.url || msg.text"
							mode="aspectFill"
							:style="imageBubbleStyle(msg)"
						/>
					</view>
					<view
						v-else-if="msg.type === 'voice'"
						:class="['voice-bubble', msg.self && 'voice-bubble--self', playingVoiceId === String(msg.id) && 'voice-bubble--playing']"
						@click.stop="togglePlayVoice(msg)"
					>
						<view :class="['voice-wave', msg.self && 'voice-wave--self']">
							<view class="voice-wave__bar voice-wave__bar--1" />
							<view class="voice-wave__bar voice-wave__bar--2" />
							<view class="voice-wave__bar voice-wave__bar--3" />
						</view>
						<text
							:class="['voice-duration', msg.self && 'voice-duration--self']">{{ msg.duration || 1 }}''</text>
					</view>
					<view v-else :class="['msg-bubble', msg.self && 'msg-bubble--self']">
						<text class="msg-text">{{ msg.text || '[消息]' }}</text>
					</view>
					<image v-if="msg.self" class="msg-avatar" :src="msg.avatar || selfAvatar || LOGO" mode="aspectFill" />
				</view>
				<view :class="['msg-meta', msg.self && 'msg-meta--self']">
					<text class="msg-time">{{ msg.time }}</text>
				</view>
			</view>
			<view id="chat-bottom-anchor" class="chat-bottom-anchor" />
		</scroll-view>

		<view v-if="isRecording" class="record-overlay">
			<view class="record-overlay__panel">
				<view class="record-orb">
					<view class="record-orb__ring record-orb__ring--outer" />
					<view class="record-orb__ring record-orb__ring--inner" />
					<u-icon name="mic" color="#fff" :size="28" />
				</view>
				<view class="record-wave">
					<view class="record-wave__bar record-wave__bar--1" />
					<view class="record-wave__bar record-wave__bar--2" />
					<view class="record-wave__bar record-wave__bar--3" />
					<view class="record-wave__bar record-wave__bar--4" />
				</view>
				<text class="record-overlay__time">{{ recordSeconds }}''</text>
				<text
					:class="['record-overlay__hint', isRecordWillCancel && 'record-overlay__hint--cancel']">{{ isRecordWillCancel ? '松开手指，取消发送' : '手指上滑，取消发送' }}</text>
			</view>
		</view>

		<view class="chat-bottom-dock">
			<view class="chat-input-bar">
				<view :class="['mode-btn', isVoiceMode && 'mode-btn--active']" @click="onMic">
					<u-icon :name="isVoiceMode ? 'edit-pen' : 'mic'" color="#666" :size="22" />
				</view>
				<view v-if="!isVoiceMode" class="input-wrap">
					<input v-model="inputText" class="chat-input" placeholder="输入消息..."
						placeholder-class="chat-input-ph" confirm-type="send" @focus="closePanels" @confirm="sendMsg" />
					<text class="emoji-btn" @click="onEmoji">☺</text>
				</view>
				<view v-else :class="['voice-trigger', isRecording && 'voice-trigger--recording']"
					@touchstart.stop.prevent="onVoiceTouchStart" @touchmove.stop.prevent="onVoiceTouchMove"
					@touchend.stop.prevent="onVoiceTouchEnd" @touchcancel.stop.prevent="onVoiceTouchCancel"
					@mousedown.stop.prevent="onVoiceTouchStart" @mousemove.stop.prevent="onVoiceTouchMove"
					@mouseup.stop.prevent="onVoiceTouchEnd" @mouseleave.stop.prevent="onVoiceTouchCancel">
					<text class="voice-trigger__text">{{ isRecording ? '松开发送语音' : '按住发送语音' }}</text>
				</view>
				<view v-if="!inputText.trim()" class="plus-btn" @click="onPlus">
					<u-icon name="plus" color="#fff" :size="18" />
				</view>
				<view v-else class="send-btn" @click="sendMsg">
					<text class="send-btn__text">发送</text>
				</view>
			</view>

			<u-popup v-if="showEmojiPanel" :show="true" :pageInline="true" mode="bottom" round="24" :overlay="false"
				:safeAreaInsetBottom="false" :bgColor="'#fff'">
				<view class="emoji-panel">
					<view class="emoji-panel__head">
						<text class="emoji-panel__title">常用表情</text>
					</view>
					<view class="emoji-grid">
						<view v-for="emoji in emojiList" :key="emoji" class="emoji-item" @click="sendEmoji(emoji)">
							<text class="emoji-item__text">{{ emoji }}</text>
						</view>
					</view>
				</view>
			</u-popup>
		</view>

		<u-action-sheet v-model:show="showMoreActions" title="更多操作" :actions="moreActions" cancelText="取消" round="20"
			@select="onMoreActionSelect" />

		<app-dialog-host />
	</view>
</template>

<script setup>
	import {
		computed,
		nextTick,
		ref,
		watch
	} from 'vue'
	import {
		onLoad,
		onShow,
		onReady,
		onUnload
	} from '@dcloudio/uni-app'
	import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
	import { ensurePageAccess } from '@/common/auth.js'
	import {
		LOGO
	} from '@/common/shell-theme.js'
	import { showAppModal } from '@/common/dialog.js'
	import { goPage, goBackOrHome } from '@/common/nav.js'
	import {
		loadChatContext,
		reloadChatMessages,
		sendChatMessage,
		clearChatMessages,
		connectChatSocket,
		closeChatSocket,
		isChatSocketOpen,
		getChatSocketStatus,
		uploadFileToAlioss
	} from '@/common/mock.js'
	import {
		isH5VoiceRecordSupported,
		getH5VoiceUnsupportedReason,
		startH5VoiceRecord,
		stopH5VoiceRecord,
		destroyH5VoiceRecord
	} from '@/common/h5-voice-recorder.js'

	const peerName = ref('对方')
	const peerAvatar = ref('')
	const selfAvatar = ref('')
	const orderId = ref('')
	const staffId = ref('')
	const sessionId = ref('')
	const peerUserId = ref('')
	const chatConversationId = ref('')
	const chatRole = ref('shop')
	const socketStatus = ref('idle')
	const homeUrl = computed(() => chatRole.value === 'shop' ? '/pages/shop/workbench' : '/pages/confession/index')
	const onlineText = computed(() => {
		if (socketStatus.value === 'open') return '在线'
		if (socketStatus.value === 'connecting') return '连接中…'
		return '重连中…'
	})
	const onlineDotClass = computed(() => ({
		'online-dot': true,
		'online-dot--off': socketStatus.value !== 'open'
	}))
	const timeDivider = ref('')
	const inputText = ref('')
	const messages = ref([])
	const sending = ref(false)
	const scrollIntoView = ref('')
	const chatBodyHeight = ref('60vh')
	const showEmojiPanel = ref(false)
	const isVoiceMode = ref(false)
	const isRecording = ref(false)
	const isRecordWillCancel = ref(false)
	const recordStartAt = ref(0)
	const recordStartY = ref(0)
	const recordSeconds = ref(1)
	const showMoreActions = ref(false)
	const playingVoiceId = ref('')
	const mediaBusy = ref(false)
	const emojiList = ['😀', '😂', '🥰', '😎', '😭', '😴', '🙌', '👍', '❤️', '🌙', '✨', '🎧']
	const moreActions = computed(() => [{
			name: chatRole.value === 'shop' ? '查看订单' : '查看资料'
		},
		{
			name: '清空聊天记录',
			color: '#FA3534'
		},
		{
			name: '投诉举报'
		}
	])
	const MAX_VOICE_SEC = 60
	const MIN_VOICE_SEC = 1
	const IMAGE_BUBBLE_MAX = 360
	let recordTicker = null
	let pageQuery = {}
	let refreshSeq = 0
	let bootstrapped = false
	let reloadSeq = 0
	let recorderManager = null
	let recorderBound = false
	let voiceCancelFlag = false
	let innerAudio = null
	let useH5Recorder = false
	let h5VoiceObjectUrl = ''

	function preferH5Recorder() {
		// #ifdef H5
		return true
		// #endif
		// #ifndef H5
		return typeof uni.getRecorderManager !== 'function'
		// #endif
	}

	function revokeH5VoiceObjectUrl() {
		if (h5VoiceObjectUrl && typeof URL !== 'undefined' && URL.revokeObjectURL) {
			try {
				URL.revokeObjectURL(h5VoiceObjectUrl)
			} catch (e) {}
		}
		h5VoiceObjectUrl = ''
	}

	const chatBodyStyle = computed(() => ({
		height: chatBodyHeight.value
	}))

	watch(
		() => messages.value.length,
		() => {
			scrollToBottom()
		}, {
			immediate: true
		}
	)

	watch(showEmojiPanel, () => {
		nextTick(() => {
			updateChatBodyHeight()
			scrollToBottom()
		})
	})

	function withAvatar(list = []) {
		return (list || []).map((m) => ({
			...m,
			avatar: m.self
				? (m.avatar || selfAvatar.value || LOGO)
				: (m.avatar || peerAvatar.value || LOGO)
		}))
	}

	/** 以服务端消息列表为准整表替换 */
	async function reloadMessagesFromServer() {
		if (!sessionId.value) return
		const seq = ++reloadSeq
		try {
			const list = await reloadChatMessages(sessionId.value)
			if (seq !== reloadSeq) return
			if (!Array.isArray(list)) return
			messages.value = withAvatar(list)
			if (!timeDivider.value && list[0]?.time) timeDivider.value = list[0].time
			await nextTick()
			scrollToBottom()
		} catch (e) {
			console.warn('[chat] reload messages failed:', e?.message || e)
		}
	}

	function isSocketForCurrentSession(payload = {}) {
		if (!payload || typeof payload !== 'object') return true
		const sid = payload.sessionNo || payload.sessionId
		if (sid && sessionId.value && String(sid) !== String(sessionId.value)) {
			return false
		}
		const cid = payload.chatConversationId
		if (cid && chatConversationId.value && String(cid) !== String(chatConversationId.value)) {
			return false
		}
		return true
	}

	function onSocketIncoming(payload) {
		if (!isSocketForCurrentSession(payload)) return
		console.log('[chat] socket message -> reload list', payload?.chatContentId || payload?.content || '')
		reloadMessagesFromServer()
		// 兜底：若偶发读库略慢，再拉一次
		setTimeout(() => {
			reloadMessagesFromServer()
		}, 400)
	}

	function applyChatContext(ctx) {
		if (!ctx) return
		peerName.value = ctx.name || peerName.value || '对方'
		peerAvatar.value = ctx.peerAvatar || peerAvatar.value || ''
		selfAvatar.value = ctx.selfAvatar || selfAvatar.value || ''
		orderId.value = ctx.orderId || orderId.value || ''
		staffId.value = ctx.staffId || staffId.value || ''
		sessionId.value = ctx.sessionId || ''
		peerUserId.value = ctx.peerUserId || ''
		chatConversationId.value = ctx.chatConversationId || ''
		chatRole.value = ctx.role === 'user' ? 'user' : 'shop'
		timeDivider.value = ctx.timeDivider || formatNow()
		if (Array.isArray(ctx.messages)) {
			messages.value = withAvatar(ctx.messages)
		}
	}

	function bindIncomingSocket() {
		if (!sessionId.value) return
		connectChatSocket({
			sessionId: sessionId.value,
			peerUserId: peerUserId.value,
			onStatusChange: (status) => {
				const prev = socketStatus.value
				socketStatus.value = status || 'idle'
				if (status === 'open' && prev && prev !== 'open' && prev !== 'idle' && prev !== 'connecting') {
					reloadMessagesFromServer()
				}
			},
			onMessage: (_mapped, json) => {
				onSocketIncoming(json || {})
			}
		}).then(() => {
			socketStatus.value = getChatSocketStatus()
		}).catch(() => null)
	}

	async function refreshChat(query = pageQuery) {
		pageQuery = query || pageQuery
		const seq = ++refreshSeq
		const ctx = await loadChatContext(pageQuery, { force: true })
		if (seq !== refreshSeq) return
		applyChatContext(ctx)
		bindIncomingSocket()
		bootstrapped = true
	}

	onLoad((query) => {
		pageQuery = query || {}
		chatRole.value = query?.role === 'user' ? 'user' : 'shop'
		orderId.value = query?.orderId || ''
		if (query?.name) {
			try {
				peerName.value = decodeURIComponent(query.name)
			} catch {
				peerName.value = query.name
			}
		}
		refreshChat(pageQuery)
	})

	onShow(() => {
		ensurePageAccess(`/pages/chat/detail?role=${chatRole.value}`)
		if (!bootstrapped) return
		if (!sessionId.value) {
			refreshChat(pageQuery)
			return
		}
		bindIncomingSocket()
		reloadMessagesFromServer()
	})

	onReady(() => {
		nextTick(() => {
			updateChatBodyHeight()
		})
	})

	onUnload(() => {
		clearRecordTicker()
		stopInnerAudio(true)
		try {
			if (useH5Recorder) {
				destroyH5VoiceRecord()
			} else if (isRecording.value && recorderManager) {
				recorderManager.stop()
			}
		} catch (e) {}
		revokeH5VoiceObjectUrl()
		closeChatSocket(true)
	})

	async function sendMsg() {
		const text = inputText.value.trim()
		if (!text || sending.value) return
		closePanels()
		if (!sessionId.value) {
			uni.showToast({ title: '会话未就绪，请稍后重试', icon: 'none' })
			await refreshChat(pageQuery)
			if (!sessionId.value) return
		}
		sending.value = true
		inputText.value = ''
		try {
			await sendChatMessage(sessionId.value, {
				content: text,
				type: 'text'
			})
			// 发送成功：直接拉服务端聊天记录渲染
			await reloadMessagesFromServer()
		} catch (e) {
			inputText.value = text
			uni.showToast({ title: e?.message || '发送失败', icon: 'none' })
		} finally {
			sending.value = false
		}
	}

	function isHttpUrl(url) {
		return /^https?:\/\//i.test(String(url || '').trim())
	}

	function imageBubbleStyle(msg) {
		const w = Number(msg && msg.width) || 0
		const h = Number(msg && msg.height) || 0
		if (w > 0 && h > 0) {
			let displayW = IMAGE_BUBBLE_MAX
			let displayH = Math.round((IMAGE_BUBBLE_MAX * h) / w)
			if (displayH > IMAGE_BUBBLE_MAX) {
				displayH = IMAGE_BUBBLE_MAX
				displayW = Math.round((IMAGE_BUBBLE_MAX * w) / h)
			}
			return {
				width: `${displayW}rpx`,
				height: `${displayH}rpx`
			}
		}
		return {
			width: '280rpx',
			height: '280rpx'
		}
	}

	function previewChatImage(msg) {
		const url = String((msg && (msg.url || msg.text)) || '').trim()
		if (!isHttpUrl(url)) {
			uni.showToast({ title: '图片地址无效', icon: 'none' })
			return
		}
		const urls = messages.value
			.filter((m) => m && m.type === 'image')
			.map((m) => String(m.url || m.text || '').trim())
			.filter((u) => isHttpUrl(u))
		uni.previewImage({
			current: url,
			urls: urls.length ? urls : [url]
		})
	}

	function getImageInfo(src) {
		return new Promise((resolve) => {
			uni.getImageInfo({
				src,
				success: (info) => {
					resolve({
						width: Number(info.width) || 0,
						height: Number(info.height) || 0
					})
				},
				fail: () => resolve({
					width: 0,
					height: 0
				})
			})
		})
	}

	async function chooseAndSendImage() {
		if (sending.value || mediaBusy.value) return
		if (!sessionId.value) {
			uni.showToast({ title: '会话未就绪，请稍后重试', icon: 'none' })
			await refreshChat(pageQuery)
			if (!sessionId.value) return
		}
		uni.chooseImage({
			count: 1,
			sizeType: ['compressed'],
			sourceType: ['album', 'camera'],
			success: async (res) => {
				const path = res && res.tempFilePaths && res.tempFilePaths[0]
				if (!path) return
				const tempFile = res.tempFiles && res.tempFiles[0]
				const fileName = (tempFile && (tempFile.name || tempFile.path)) || ''
				mediaBusy.value = true
				sending.value = true
				uni.showLoading({ title: '发送中...', mask: true })
				try {
					const [url, size] = await Promise.all([
						uploadFileToAlioss(path, { fileName }),
						getImageInfo(path)
					])
					await sendChatMessage(sessionId.value, {
						type: 'image',
						content: url,
						width: size.width ? String(size.width) : undefined,
						height: size.height ? String(size.height) : undefined
					})
					await reloadMessagesFromServer()
				} catch (e) {
					uni.showToast({ title: (e && e.message) || '图片发送失败', icon: 'none' })
				} finally {
					uni.hideLoading()
					sending.value = false
					mediaBusy.value = false
				}
			}
		})
	}

	function finishVoiceRecord({ cancelled, tempFilePath, durationMs, fileName }) {
		const wasCancelled = cancelled || voiceCancelFlag
		voiceCancelFlag = false
		isRecording.value = false
		clearRecordTicker()
		if (wasCancelled) {
			if (tempFilePath && String(tempFilePath).startsWith('blob:')) {
				try {
					URL.revokeObjectURL(tempFilePath)
				} catch (e) {}
			}
			return
		}
		const elapsedMs = Number(durationMs) > 0 ? Number(durationMs) : (Date.now() - recordStartAt.value)
		const duration = Math.min(MAX_VOICE_SEC, Math.max(0, Math.round(elapsedMs / 1000)))
		if (!tempFilePath) {
			uni.showToast({ title: '录音失败', icon: 'none' })
			return
		}
		if (duration < MIN_VOICE_SEC || elapsedMs < 800) {
			if (String(tempFilePath).startsWith('blob:')) {
				try {
					URL.revokeObjectURL(tempFilePath)
				} catch (e) {}
			}
			uni.showToast({ title: '说话时间太短', icon: 'none' })
			return
		}
		sendVoiceFile(tempFilePath, duration || 1, fileName)
	}

	function ensureRecorder() {
		if (recorderManager && recorderBound) return recorderManager
		recorderManager = uni.getRecorderManager()
		recorderManager.onStop(async (res) => {
			const elapsedMs = Date.now() - recordStartAt.value
			const fromApi = Number(res && res.duration) > 0
				? Number(res.duration)
				: elapsedMs
			finishVoiceRecord({
				cancelled: voiceCancelFlag,
				tempFilePath: res && res.tempFilePath,
				durationMs: fromApi,
				fileName: `voice_${Date.now()}.mp3`
			})
		})
		recorderManager.onError(() => {
			voiceCancelFlag = false
			isRecording.value = false
			clearRecordTicker()
			uni.showToast({ title: '录音失败，请检查麦克风权限', icon: 'none' })
		})
		recorderBound = true
		return recorderManager
	}

	async function sendVoiceFile(filePath, duration, fileName = '') {
		if (!sessionId.value || sending.value || mediaBusy.value) return
		mediaBusy.value = true
		sending.value = true
		uni.showLoading({ title: '发送中...', mask: true })
		const isBlob = String(filePath || '').startsWith('blob:')
		if (isBlob) h5VoiceObjectUrl = filePath
		// H5 / App / 小程序统一按 mp3 后缀上传（服务端已放行）
		const uploadName = String(fileName || '').toLowerCase().endsWith('.mp3')
			? fileName
			: `voice_${Date.now()}.mp3`
		try {
			const url = await uploadFileToAlioss(filePath, { fileName: uploadName })
			await sendChatMessage(sessionId.value, {
				type: 'voice',
				content: url,
				duration
			})
			await reloadMessagesFromServer()
		} catch (e) {
			uni.showToast({ title: (e && e.message) || '语音发送失败', icon: 'none' })
		} finally {
			if (isBlob) revokeH5VoiceObjectUrl()
			uni.hideLoading()
			sending.value = false
			mediaBusy.value = false
		}
	}

	function stopInnerAudio(destroy = false) {
		if (!innerAudio) return
		try {
			innerAudio.stop()
		} catch (e) {}
		playingVoiceId.value = ''
		if (destroy) {
			try {
				innerAudio.destroy()
			} catch (e) {}
			innerAudio = null
		}
	}

	function ensureInnerAudio() {
		if (innerAudio) return innerAudio
		innerAudio = uni.createInnerAudioContext()
		innerAudio.onEnded(() => {
			playingVoiceId.value = ''
		})
		innerAudio.onStop(() => {
			playingVoiceId.value = ''
		})
		innerAudio.onError(() => {
			playingVoiceId.value = ''
			uni.showToast({ title: '语音播放失败', icon: 'none' })
		})
		return innerAudio
	}

	function togglePlayVoice(msg) {
		const id = String((msg && msg.id) || '')
		const url = String((msg && (msg.url || msg.text)) || '').trim()
		if (!isHttpUrl(url)) {
			uni.showToast({ title: '语音地址无效', icon: 'none' })
			return
		}
		const audio = ensureInnerAudio()
		if (playingVoiceId.value === id) {
			stopInnerAudio()
			return
		}
		try {
			audio.stop()
		} catch (e) {}
		playingVoiceId.value = id
		audio.src = url
		audio.play()
	}

	function requestRecordAuth() {
		return new Promise((resolve) => {
			// #ifdef MP-WEIXIN
			uni.authorize({
				scope: 'scope.record',
				success: () => resolve(true),
				fail: () => {
					uni.showModal({
						title: '需要麦克风权限',
						content: '请在设置中开启麦克风，以便发送语音消息',
						confirmText: '去设置',
						success: (r) => {
							if (r.confirm) uni.openSetting({})
						}
					})
					resolve(false)
				}
			})
			// #endif
			// #ifndef MP-WEIXIN
			resolve(true)
			// #endif
		})
	}

	function formatNow() {
		const d = new Date()
		const h = String(d.getHours()).padStart(2, '0')
		const m = String(d.getMinutes()).padStart(2, '0')
		return `${h}:${m}`
	}

	function scrollToBottom() {
		nextTick(() => {
			scrollIntoView.value = ''
			nextTick(() => {
				scrollIntoView.value = 'chat-bottom-anchor'
			})
		})
	}

	function onMic() {
		clearRecordTicker()
		isVoiceMode.value = !isVoiceMode.value
		showEmojiPanel.value = false
		recordSeconds.value = 1
		isRecordWillCancel.value = false
		if (!isVoiceMode.value) {
			isRecording.value = false
		}
	}

	function onEmoji() {
		const nextShow = !showEmojiPanel.value
		showEmojiPanel.value = nextShow
		isVoiceMode.value = false
		isRecording.value = false
		isRecordWillCancel.value = false
		clearRecordTicker()
	}

	function sendEmoji(emoji) {
		showEmojiPanel.value = false
		inputText.value = `${inputText.value || ''}${emoji}`
		sendMsg()
	}

	function closePanels() {
		showEmojiPanel.value = false
		if (!isVoiceMode.value) {
			isRecording.value = false
		}
		isRecordWillCancel.value = false
		clearRecordTicker()
	}

	async function onVoiceTouchStart(event) {
		if (sending.value || mediaBusy.value) {
			uni.showToast({ title: '请稍候再试', icon: 'none' })
			return
		}
		if (!sessionId.value) {
			uni.showToast({ title: '会话未就绪', icon: 'none' })
			return
		}
		useH5Recorder = preferH5Recorder()
		if (useH5Recorder) {
			if (!isH5VoiceRecordSupported()) {
				uni.showToast({
					title: getH5VoiceUnsupportedReason() || '当前浏览器不支持录音',
					icon: 'none'
				})
				return
			}
		} else if (typeof uni.getRecorderManager !== 'function') {
			uni.showToast({ title: '当前环境不支持录音', icon: 'none' })
			return
		}
		const ok = await requestRecordAuth()
		if (!ok) return
		voiceCancelFlag = false
		clearRecordTicker()
		isRecording.value = true
		isRecordWillCancel.value = false
		recordStartAt.value = Date.now()
		recordStartY.value = getPointerY(event)
		recordSeconds.value = 1
		recordTicker = setInterval(() => {
			const seconds = Math.max(1, Math.min(MAX_VOICE_SEC, Math.ceil((Date.now() - recordStartAt.value) / 1000)))
			recordSeconds.value = seconds
			if (seconds >= MAX_VOICE_SEC) {
				onVoiceTouchEnd()
			}
		}, 200)
		try {
			if (useH5Recorder) {
				await startH5VoiceRecord({
					onStop: (res) => {
						const elapsedMs = Date.now() - recordStartAt.value
						finishVoiceRecord({
							cancelled: !!(res && res.cancelled) || voiceCancelFlag,
							tempFilePath: res && res.tempFilePath,
							durationMs: elapsedMs,
							fileName: res && res.fileName
						})
					},
					onError: (err) => {
						voiceCancelFlag = false
						isRecording.value = false
						clearRecordTicker()
						uni.showToast({ title: (err && err.message) || '录音失败，请检查麦克风权限', icon: 'none' })
					}
				}, {
					maxDurationMs: MAX_VOICE_SEC * 1000
				})
			} else {
				ensureRecorder().start({
					duration: MAX_VOICE_SEC * 1000,
					sampleRate: 16000,
					numberOfChannels: 1,
					encodeBitRate: 48000,
					format: 'mp3'
				})
			}
		} catch (e) {
			isRecording.value = false
			clearRecordTicker()
			uni.showToast({ title: (e && e.message) || '无法开始录音', icon: 'none' })
		}
	}

	function onVoiceTouchMove(event) {
		if (!isRecording.value) return
		const currentY = getPointerY(event)
		if (currentY === 0) return
		isRecordWillCancel.value = recordStartY.value - currentY > 80
	}

	function onVoiceTouchEnd() {
		if (!isRecording.value) return
		clearRecordTicker()
		const shouldCancel = isRecordWillCancel.value
		isRecordWillCancel.value = false
		voiceCancelFlag = shouldCancel
		try {
			if (useH5Recorder) {
				stopH5VoiceRecord(shouldCancel)
			} else {
				ensureRecorder().stop()
			}
		} catch (e) {
			isRecording.value = false
			voiceCancelFlag = false
		}
	}

	function onVoiceTouchCancel() {
		if (!isRecording.value) return
		clearRecordTicker()
		isRecordWillCancel.value = false
		voiceCancelFlag = true
		try {
			if (useH5Recorder) {
				stopH5VoiceRecord(true)
			} else {
				ensureRecorder().stop()
			}
		} catch (e) {
			isRecording.value = false
			voiceCancelFlag = false
		}
	}

	function clearRecordTicker() {
		if (recordTicker) {
			clearInterval(recordTicker)
			recordTicker = null
		}
	}

	function getPointerY(event) {
		const touch = event?.touches?.[0] || event?.changedTouches?.[0]
		if (touch?.clientY) return touch.clientY
		if (typeof event?.clientY === 'number') return event.clientY
		return 0
	}

	function updateChatBodyHeight() {
		const windowInfo = uni.getWindowInfo ? uni.getWindowInfo() : uni.getSystemInfoSync()
		const query = uni.createSelectorQuery()
		query.select('.chat-body').boundingClientRect()
		query.select('.chat-bottom-dock').boundingClientRect()
		query.exec((res) => {
			const bodyRect = res?.[0]
			const dockRect = res?.[1]
			if (!bodyRect || !dockRect) return
			const height = Math.max(240, windowInfo.windowHeight - bodyRect.top - dockRect.height)
			chatBodyHeight.value = `${height}px`
		})
	}

	function goOrderDetail() {
		const id = encodeURIComponent(orderId.value)
		goPage(chatRole.value === 'shop' ? `/pages/shop/order-detail?id=${id}` : `/pages/order/detail?id=${id}`)
	}

	function onPlus() {
		showEmojiPanel.value = false
		clearRecordTicker()
		isRecording.value = false
		isRecordWillCancel.value = false
		chooseAndSendImage()
	}

	function onMore() {
		closePanels()
		showMoreActions.value = true
	}

	function onMoreActionSelect(item) {
		if (item.name === '查看资料' || item.name === '查看订单') {
			if (chatRole.value === 'shop') {
				goOrderDetail()
				return
			}
			goPage(`/pages/staff/detail?id=${encodeURIComponent(staffId.value)}`)
			return
		}
		if (item.name === '清空聊天记录') {
			showAppModal({
				title: '清空记录',
				content: '确定清空当前聊天记录吗？仅清空你这边，对方仍可查看。',
				success(r) {
					if (!r.confirm) return
					if (!sessionId.value) {
						uni.showToast({ title: '会话未就绪', icon: 'none' })
						return
					}
					uni.showLoading({ title: '清空中...', mask: true })
					clearChatMessages(sessionId.value)
						.then(() => {
							messages.value = []
							uni.showToast({ title: '已清空', icon: 'none' })
						})
						.catch((e) => {
							uni.showToast({ title: (e && e.message) || '清空失败', icon: 'none' })
						})
						.finally(() => {
							uni.hideLoading()
						})
				}
			})
			return
		}
		if (item.name === '投诉举报') goPage('/pages/feedback/index?from=chat')
	}
</script>

<style lang="scss" scoped>
	.chat-page {
		display: flex;
		flex-direction: column;
		height: 100vh;
		background: #F8F9FE;
		box-sizing: border-box;
	}

	.nav-peer {
		display: flex;
		align-items: center;
		gap: 12rpx;
		max-width: 420rpx;
	}

	.nav-peer-avatar {
		width: 56rpx;
		height: 56rpx;
		border-radius: 50%;
		flex-shrink: 0;
	}

	.nav-peer-info {
		display: flex;
		flex-direction: column;
		align-items: flex-start;
		gap: 2rpx;
		min-width: 0;
	}

	.nav-peer-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #7A59FF;
		max-width: 280rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.nav-peer-status {
		display: flex;
		align-items: center;
		gap: 8rpx;
	}

	.online-dot {
		width: 12rpx;
		height: 12rpx;
		border-radius: 50%;
		background: #19BE6B;
		flex-shrink: 0;
	}

	.online-dot--off {
		background: #C8C9CC;
	}

	.online-text {
		font-size: 22rpx;
		color: #999;
		line-height: 1.2;
	}

	.chat-body {
		min-height: 0;
		padding: 8rpx 24rpx 24rpx;
		height: 60vh;
		box-sizing: border-box;
	}

	.chat-bottom-anchor {
		height: 2rpx;
	}

	.record-overlay {
		position: fixed;
		left: 0;
		right: 0;
		top: 0;
		bottom: calc(112rpx + env(safe-area-inset-bottom));
		display: flex;
		align-items: flex-end;
		justify-content: center;
		padding: 32rpx 32rpx 120rpx;
		background: rgba(18, 12, 35, 0.16);
		backdrop-filter: blur(8rpx);
		box-sizing: border-box;
		z-index: 96;
	}

	.record-overlay__panel {
		width: 320rpx;
		padding: 36rpx 28rpx;
		border-radius: 28rpx;
		background: rgba(44, 31, 88, 0.92);
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 18rpx;
		box-shadow: 0 18rpx 48rpx rgba(31, 20, 65, 0.28);
	}

	.record-orb {
		position: relative;
		width: 104rpx;
		height: 104rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		border-radius: 50%;
		background: linear-gradient(180deg, #9D86FF 0%, #7A59FF 100%);
	}

	.record-orb__ring {
		position: absolute;
		border-radius: 50%;
		border: 2rpx solid rgba(255, 255, 255, 0.24);
		animation: record-pulse 1.4s ease-out infinite;
	}

	.record-orb__ring--outer {
		width: 124rpx;
		height: 124rpx;
	}

	.record-orb__ring--inner {
		width: 144rpx;
		height: 144rpx;
		animation-delay: 0.35s;
	}

	.record-wave {
		display: flex;
		align-items: flex-end;
		gap: 8rpx;
		height: 40rpx;
	}

	.record-wave__bar {
		width: 8rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.92);
		transform-origin: center bottom;
		animation: record-wave 0.9s ease-in-out infinite;
	}

	.record-wave__bar--1 {
		height: 16rpx;
	}

	.record-wave__bar--2 {
		height: 32rpx;
		animation-delay: 0.12s;
	}

	.record-wave__bar--3 {
		height: 24rpx;
		animation-delay: 0.24s;
	}

	.record-wave__bar--4 {
		height: 36rpx;
		animation-delay: 0.36s;
	}

	.record-overlay__time {
		font-size: 40rpx;
		font-weight: 700;
		color: #fff;
		line-height: 1;
	}

	.record-overlay__hint {
		font-size: 24rpx;
		color: rgba(255, 255, 255, 0.78);
		line-height: 1.4;
	}

	.record-overlay__hint--cancel {
		color: #FFB6B5;
	}

	.time-capsule {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		gap: 10rpx;
		margin: 20rpx auto 36rpx;
		padding: 10rpx 28rpx;
		background: rgba(122, 89, 255, 0.12);
		border-radius: 999rpx;
		width: fit-content;
		left: 50%;
		position: relative;
		transform: translateX(-50%);
	}

	.time-capsule-text {
		font-size: 22rpx;
		color: #7A59FF;
		font-weight: 500;
	}

	.msg-block {
		width: 100%;
		margin-bottom: 36rpx;
	}

	.msg-block--self {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
	}

	.msg-row {
		display: flex;
		align-items: flex-start;
		width: 100%;
		gap: 16rpx;
		box-sizing: border-box;
	}

	.msg-row--self {
		justify-content: flex-end;
	}

	.msg-avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		flex-shrink: 0;
		background: #fff;
	}

	.msg-bubble {
		max-width: calc(100% - 112rpx);
		padding: 20rpx 24rpx;
		background: #fff;
		border-radius: 16rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
		box-sizing: border-box;
	}

	.msg-bubble--self {
		background: #7A59FF;
		box-shadow: 0 4rpx 16rpx rgba(122, 89, 255, 0.22);
	}

	.msg-text {
		font-size: 28rpx;
		color: #333;
		line-height: 1.55;
		word-break: break-word;
	}

	.msg-bubble--self .msg-text {
		color: #fff;
	}

	.image-bubble {
		max-width: calc(100% - 112rpx);
		padding: 4rpx;
		background: #fff;
		border-radius: 16rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
		box-sizing: border-box;
		overflow: hidden;
	}

	.image-bubble--self {
		background: rgba(122, 89, 255, 0.12);
		box-shadow: 0 4rpx 16rpx rgba(122, 89, 255, 0.16);
	}

	.chat-image {
		display: block;
		border-radius: 12rpx;
		background: #EDEEF5;
	}

	.voice-bubble {
		display: flex;
		align-items: center;
		gap: 14rpx;
		min-width: 168rpx;
		max-width: calc(100% - 112rpx);
		padding: 20rpx 24rpx;
		background: #fff;
		border-radius: 16rpx;
		box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.05);
		box-sizing: border-box;
	}

	.voice-bubble--self {
		justify-content: flex-end;
		background: #7A59FF;
		box-shadow: 0 4rpx 16rpx rgba(122, 89, 255, 0.22);
	}

	.voice-bubble--playing .voice-wave__bar {
		animation: voice-wave-pulse 0.9s ease-in-out infinite;
	}

	.voice-bubble--playing .voice-wave__bar--2 {
		animation-delay: 0.15s;
	}

	.voice-bubble--playing .voice-wave__bar--3 {
		animation-delay: 0.3s;
	}

	@keyframes voice-wave-pulse {
		0%,
		100% {
			transform: scaleY(0.55);
			opacity: 0.7;
		}

		50% {
			transform: scaleY(1);
			opacity: 1;
		}
	}

	.voice-wave {
		display: flex;
		align-items: flex-end;
		gap: 6rpx;
		height: 28rpx;
	}

	.voice-wave__bar {
		width: 6rpx;
		border-radius: 999rpx;
		background: #7A59FF;
	}

	.voice-wave--self .voice-wave__bar {
		background: #fff;
	}

	.voice-wave__bar--1 {
		height: 12rpx;
	}

	.voice-wave__bar--2 {
		height: 20rpx;
	}

	.voice-wave__bar--3 {
		height: 28rpx;
	}

	.voice-duration {
		font-size: 26rpx;
		font-weight: 600;
		color: #7A59FF;
		line-height: 1;
	}

	.voice-duration--self {
		color: #fff;
	}

	.msg-meta {
		display: flex;
		align-items: center;
		margin-top: 10rpx;
		padding-left: 96rpx;
	}

	.msg-meta--self {
		padding-left: 0;
		padding-right: 96rpx;
		justify-content: flex-end;
	}

	.msg-time {
		font-size: 20rpx;
		color: #B0B0B0;
		line-height: 1;
	}

	.chat-bottom-dock {
		position: fixed;
		left: 0;
		right: 0;
		bottom: 0;
		z-index: 98;
		background: #fff;
		box-shadow: 0 -2rpx 16rpx rgba(0, 0, 0, 0.05);
	}

	.chat-input-bar {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
		background: #fff;
	}

	.mode-btn {
		width: 72rpx;
		height: 72rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #F0F2FB;
		border-radius: 50%;
		flex-shrink: 0;
	}

.mode-btn--active {
	background: #F0F2FB;
	box-shadow: inset 0 0 0 2rpx #D8DCE6;
}

.mode-btn--active :deep(.u-icon) {
	color: #666 !important;
}

	.input-wrap {
		flex: 1;
		display: flex;
		align-items: center;
		height: 72rpx;
		padding: 0 16rpx 0 28rpx;
		background: #F0F2FB;
		border-radius: 36rpx;
		box-sizing: border-box;
		min-width: 0;
	}

	.voice-trigger {
		flex: 1;
		height: 72rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #F0F2FB;
		border-radius: 36rpx;
		min-width: 0;
		box-sizing: border-box;
	}

	.voice-trigger--recording {
		background: #E9DEFF;
		box-shadow: inset 0 0 0 2rpx #CDB7FF;
	}

	.voice-trigger__text {
		font-size: 28rpx;
		font-weight: 500;
		color: #666;
		line-height: 1;
	}

	.chat-input {
		flex: 1;
		height: 72rpx;
		font-size: 28rpx;
		color: #333;
		min-width: 0;
	}

	.chat-input-ph {
		color: #B0B0B0;
		font-size: 28rpx;
	}

	.emoji-btn {
		font-size: 36rpx;
		color: #999;
		line-height: 1;
		padding-left: 12rpx;
		flex-shrink: 0;
	}

	.plus-btn {
		width: 72rpx;
		height: 72rpx;
		border-radius: 18rpx;
		background: #7A59FF;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.3);
	}

	.send-btn {
		height: 72rpx;
		padding: 0 26rpx;
		border-radius: 18rpx;
		background: #7A59FF;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.3);
	}

	.send-btn__text {
		font-size: 26rpx;
		font-weight: 600;
		color: #fff;
		line-height: 1;
	}

	.emoji-panel {
		height: 420rpx;
		padding: 20rpx 24rpx calc(28rpx + env(safe-area-inset-bottom));
		background: #fff;
		box-sizing: border-box;
	}

	.emoji-panel__head {
		display: flex;
		align-items: center;
		margin-bottom: 16rpx;
	}

	.emoji-panel__title {
		font-size: 26rpx;
		font-weight: 600;
		color: #666;
		line-height: 1.4;
	}

	.emoji-grid {
		display: grid;
		grid-template-columns: repeat(6, minmax(0, 1fr));
		gap: 16rpx;
	}

	.emoji-item {
		height: 72rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #F7F4FF;
		border-radius: 16rpx;
	}

	.emoji-item__text {
		font-size: 40rpx;
		line-height: 1;
	}

	@keyframes record-pulse {
		0% {
			transform: scale(0.92);
			opacity: 0.68;
		}

		70% {
			transform: scale(1.08);
			opacity: 0.12;
		}

		100% {
			transform: scale(1.08);
			opacity: 0;
		}
	}

	@keyframes record-wave {

		0%,
		100% {
			transform: scaleY(0.55);
			opacity: 0.55;
		}

		50% {
			transform: scaleY(1);
			opacity: 1;
		}
	}
</style>
