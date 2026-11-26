<template>
	<view class="shell-page sub-page share-page">
		<!-- #ifdef H5 -->
		<u-navbar title="分享好友" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')" bgColor="#F5F7FF" :placeholder="true"
			:titleStyle="navTitleStyle" />
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="分享好友" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle" />
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="分享好友" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle" />
		<!-- #endif -->

		<view class="share-body">
			<view class="poster-preview">
				<image v-if="meta.posterBgUrl" class="poster-bg" :src="meta.posterBgUrl" mode="aspectFill" />
				<view v-else class="poster-bg poster-bg--fallback" />
				<view class="poster-mask" />
				<view class="poster-user">
					<image class="poster-avatar" :src="meta.avatar || defaultAvatar" mode="aspectFill" />
					<view class="poster-user-info">
						<text class="poster-name">{{ meta.nickname || '星尘用户' }}</text>
						<text class="poster-code">邀请码 {{ meta.invitationCode || '-' }}</text>
					</view>
				</view>
				<text class="poster-tip">{{ meta.shareText || '邀请好友一起来玩' }}</text>
			</view>
		</view>

		<view class="share-actions">
			<!-- #ifdef MP-WEIXIN -->
			<button class="share-btn share-btn--primary" open-type="share">一键分享</button>
			<!-- #endif -->
			<!-- #ifndef MP-WEIXIN -->
			<view class="share-btn share-btn--primary" @click="onOneTapShare">一键分享</view>
			<!-- #endif -->
			<view class="share-btn share-btn--ghost" @click="onGeneratePoster">生成海报</view>
		</view>

		<!-- 海报弹窗 -->
		<u-popup :show="posterVisible" mode="center" bgColor="transparent" @close="posterVisible = false">
			<view class="poster-modal">
				<canvas
					canvas-id="sharePosterCanvas"
					id="sharePosterCanvas"
					class="poster-canvas"
					:style="{ width: canvasW + 'px', height: canvasH + 'px' }"
				/>
				<image v-if="posterTempPath" class="poster-result" :src="posterTempPath" mode="widthFix" />
				<view class="poster-modal-actions">
					<view class="share-btn share-btn--ghost" @click="posterVisible = false">关闭</view>
					<view class="share-btn share-btn--primary" @click="onSavePoster">保存图片</view>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShareAppMessage, onShareTimeline } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { fetchShareMeta } from '@/common/mock.js'
import { LOGO } from '@/common/shell-theme.js'
import { goBackOrHome } from '@/common/nav.js'
import config from '@/common/config.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }
const defaultAvatar = LOGO
const meta = ref({})
const posterVisible = ref(false)
const posterTempPath = ref('')
const canvasW = 300
const canvasH = 480

onLoad(async () => {
	if (!ensurePageAccess('/pages/share/index')) return
	try {
		meta.value = await fetchShareMeta() || {}
		meta.value.mpQrUrl = absolutizeApiUrl(meta.value.mpQrUrl)
		meta.value.h5QrUrl = absolutizeApiUrl(meta.value.h5QrUrl)
	} catch (e) {
		uni.showToast({ title: e?.message || '加载失败', icon: 'none' })
	}
})

function absolutizeApiUrl(url) {
	if (!url) return ''
	if (/^https?:\/\//i.test(url)) return url
	const host = (config.APIHOST || '').replace(/\/$/, '')
	return url.startsWith('/') ? host + url : `${host}/${url}`
}

/** 当前端海报应使用的二维码图片地址 */
function resolvePosterQrUrl() {
	// #ifdef MP-WEIXIN
	return meta.value.mpQrUrl || ''
	// #endif
	// #ifndef MP-WEIXIN
	return meta.value.h5QrUrl || ''
	// #endif
}

onShareAppMessage(() => ({
	title: meta.value.shareTitle || '星尘树洞',
	path: `/pages/login/index?inviterCode=${meta.value.invitationCode || ''}`,
	imageUrl: meta.value.posterBgUrl || ''
}))

onShareTimeline(() => ({
	title: meta.value.shareText || meta.value.shareTitle || '星尘树洞',
	query: `inviterCode=${meta.value.invitationCode || ''}`,
	imageUrl: meta.value.posterBgUrl || ''
}))

function onOneTapShare() {
	const url = meta.value.h5ShareUrl || ''
	const text = `${meta.value.shareText || ''}\n${url}`
	// #ifdef H5
	if (navigator.share) {
		navigator.share({
			title: meta.value.shareTitle || '星尘树洞',
			text: meta.value.shareText || '',
			url
		}).catch(() => copyShare(text))
		return
	}
	copyShare(text)
	// #endif
	// #ifdef APP-PLUS
	uni.share({
		provider: 'weixin',
		scene: 'WXSceneSession',
		type: 0,
		href: url,
		title: meta.value.shareTitle || '星尘树洞',
		summary: meta.value.shareText || '',
		imageUrl: meta.value.posterBgUrl || '',
		success: () => uni.showToast({ title: '已调起分享', icon: 'none' }),
		fail: () => copyShare(text)
	})
	// #endif
}

function copyShare(text) {
	uni.setClipboardData({
		data: text,
		success: () => uni.showToast({ title: '分享链接已复制', icon: 'none' })
	})
}

function loadImage(src) {
	return new Promise((resolve, reject) => {
		if (!src) {
			reject(new Error('empty'))
			return
		}
		uni.getImageInfo({
			src,
			success: resolve,
			fail: reject
		})
	})
}

async function onGeneratePoster() {
	posterVisible.value = true
	posterTempPath.value = ''
	uni.showLoading({ title: '生成中...', mask: true })
	try {
		const ctx = uni.createCanvasContext('sharePosterCanvas')
		ctx.setFillStyle('#F5F7FF')
		ctx.fillRect(0, 0, canvasW, canvasH)

		let bgPath = meta.value.posterBgUrl
		try {
			if (bgPath) {
				const bg = await loadImage(bgPath)
				ctx.drawImage(bg.path, 0, 0, canvasW, 360)
			} else {
				ctx.setFillStyle('#7A59FF')
				ctx.fillRect(0, 0, canvasW, 360)
			}
		} catch (e) {
			ctx.setFillStyle('#7A59FF')
			ctx.fillRect(0, 0, canvasW, 360)
		}

		// 底部白区
		ctx.setFillStyle('#FFFFFF')
		ctx.fillRect(0, 340, canvasW, 140)

		// 头像
		const avatarSrc = meta.value.avatar || defaultAvatar
		try {
			const av = await loadImage(avatarSrc)
			const ax = 24
			const ay = 356
			const ar = 28
			ctx.save()
			ctx.beginPath()
			ctx.arc(ax + ar, ay + ar, ar, 0, Math.PI * 2)
			ctx.clip()
			ctx.drawImage(av.path, ax, ay, ar * 2, ar * 2)
			ctx.restore()
		} catch (e) {
			/* ignore */
		}

		ctx.setFillStyle('#333333')
		ctx.setFontSize(16)
		ctx.fillText(meta.value.nickname || '星尘用户', 92, 380)
		ctx.setFillStyle('#888888')
		ctx.setFontSize(12)
		ctx.fillText(`邀请码 ${meta.value.invitationCode || ''}`, 92, 402)

		// 二维码：小程序用小程序码，H5/App 用普通二维码（扫码进首页）
		const qr = resolvePosterQrUrl()
		const qrX = canvasW - 100
		const qrY = 356
		const qrSize = 76
		if (qr) {
			try {
				const q = await loadImage(qr)
				ctx.drawImage(q.path, qrX, qrY, qrSize, qrSize)
			} catch (e) {
				ctx.setFillStyle('#EEEEEE')
				ctx.fillRect(qrX, qrY, qrSize, qrSize)
				ctx.setFillStyle('#999')
				ctx.setFontSize(10)
				ctx.fillText('扫码加入', qrX + 12, qrY + 42)
			}
		} else {
			ctx.setFillStyle('#EEEEEE')
			ctx.fillRect(qrX, qrY, qrSize, qrSize)
			ctx.setFillStyle('#999')
			ctx.setFontSize(10)
			ctx.fillText('扫码加入', qrX + 12, qrY + 42)
		}

		ctx.setFillStyle('#666666')
		ctx.setFontSize(11)
		const tip = (meta.value.shareText || '邀请好友一起来玩').slice(0, 22)
		ctx.fillText(tip, 24, 460)

		await new Promise((resolve) => {
			ctx.draw(false, () => setTimeout(resolve, 300))
		})

		const temp = await new Promise((resolve, reject) => {
			uni.canvasToTempFilePath({
				canvasId: 'sharePosterCanvas',
				width: canvasW,
				height: canvasH,
				destWidth: canvasW * 2,
				destHeight: canvasH * 2,
				success: (res) => resolve(res.tempFilePath),
				fail: reject
			})
		})
		posterTempPath.value = temp
	} catch (e) {
		uni.showToast({ title: e?.message || '生成失败', icon: 'none' })
	} finally {
		uni.hideLoading()
	}
}

function onSavePoster() {
	if (!posterTempPath.value) {
		uni.showToast({ title: '请先生成海报', icon: 'none' })
		return
	}
	// #ifdef H5
	const a = document.createElement('a')
	a.href = posterTempPath.value
	a.download = `share-${meta.value.invitationCode || 'poster'}.png`
	a.click()
	uni.showToast({ title: '已开始下载', icon: 'none' })
	return
	// #endif
	uni.saveImageToPhotosAlbum({
		filePath: posterTempPath.value,
		success: () => uni.showToast({ title: '已保存到相册', icon: 'success' }),
		fail: () => {
			uni.showToast({ title: '保存失败，请检查相册权限', icon: 'none' })
		}
	})
}
</script>

<style lang="scss" scoped>
.share-page {
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}
.share-body {
	padding: 24rpx;
}
.poster-preview {
	position: relative;
	height: calc(100vh - 320rpx);
	min-height: 860rpx;
	border-radius: 28rpx;
	overflow: hidden;
	box-shadow: 0 16rpx 40rpx rgba(122, 89, 255, 0.18);
}
.poster-bg {
	width: 100%;
	height: 100%;
}
.poster-bg--fallback {
	background: linear-gradient(160deg, #9B7FFF 0%, #7A59FF 55%, #5A3AE0 100%);
}
.poster-mask {
	position: absolute;
	left: 0;
	right: 0;
	bottom: 0;
	height: 46%;
	background: linear-gradient(180deg, rgba(0, 0, 0, 0) 0%, rgba(40, 24, 80, 0.55) 100%);
}
.poster-user {
	position: absolute;
	left: 28rpx;
	right: 28rpx;
	bottom: 120rpx;
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 20rpx;
	border-radius: 20rpx;
	background: rgba(255, 255, 255, 0.94);
}
.poster-avatar {
	width: 88rpx;
	height: 88rpx;
	border-radius: 50%;
	background: #eee;
	flex-shrink: 0;
}
.poster-user-info {
	display: flex;
	flex-direction: column;
	gap: 8rpx;
	min-width: 0;
}
.poster-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}
.poster-code {
	font-size: 24rpx;
	color: #888;
}
.poster-tip {
	position: absolute;
	left: 28rpx;
	right: 28rpx;
	bottom: 36rpx;
	font-size: 24rpx;
	color: #fff;
	line-height: 1.5;
	text-shadow: 0 2rpx 8rpx rgba(0, 0, 0, 0.35);
}
.share-actions {
	position: fixed;
	left: 0;
	right: 0;
	bottom: 0;
	display: flex;
	gap: 20rpx;
	padding: 20rpx 24rpx calc(20rpx + env(safe-area-inset-bottom));
	background: rgba(255, 255, 255, 0.96);
	box-shadow: 0 -8rpx 24rpx rgba(0, 0, 0, 0.04);
}
.share-btn {
	flex: 1;
	height: 88rpx;
	border-radius: 999rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	font-size: 30rpx;
	font-weight: 600;
	border: none;
	margin: 0;
	padding: 0;
	line-height: 88rpx;
}
.share-btn--primary {
	background: linear-gradient(90deg, #7A59FF 0%, #9B7FFF 100%);
	color: #fff;
}
.share-btn--ghost {
	background: #F0EBFF;
	color: #7A59FF;
}
.poster-modal {
	width: 640rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 20rpx;
}
.poster-canvas {
	position: fixed;
	left: -9999px;
	top: -9999px;
}
.poster-result {
	width: 560rpx;
	border-radius: 16rpx;
	background: #fff;
}
.poster-modal-actions {
	width: 100%;
	display: flex;
	gap: 16rpx;
}
</style>
