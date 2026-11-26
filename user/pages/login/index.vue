<template>
	<view class="shell-page sub-page login-page">
		<!-- #ifdef H5 -->
		<u-navbar :title="''" :autoBack="false" bgColor="transparent" :placeholder="false">
			<template #left>
				<view class="login-nav-btn" @click="goBackOrHome(defaultHomeUrl)">
					<u-icon name="arrow-left" color="#7A59FF" :size="18" />
				</view>
			</template>
			<template #right>
				<view class="login-nav-brand">Soulmate</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :title="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true" :placeholder="false">
			<template #left>
				<view class="login-nav-btn" @click="goBackOrHome(defaultHomeUrl)">
					<u-icon name="arrow-left" color="#7A59FF" :size="18" />
				</view>
			</template>
			<template #right>
				<view class="login-nav-brand">Soulmate</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :title="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true" :placeholder="false">
			<template #left>
				<view class="login-nav-btn" @click="goBackOrHome(defaultHomeUrl)">
					<u-icon name="arrow-left" color="#7A59FF" :size="18" />
				</view>
			</template>
			<template #right>
				<view class="login-nav-brand">Soulmate</view>
			</template>
		</u-navbar>
		<!-- #endif -->

		<view class="login-stack">
			<view class="login-hero">
				<view class="hero-backdrop">
					<view class="hero-glow hero-glow--left" />
					<view class="hero-glow hero-glow--right" />
					<view class="hero-star hero-star--one">✦</view>
					<view class="hero-star hero-star--two">✦</view>
					<view class="hero-star hero-star--three">♥</view>
					<view class="hero-topline">SOULMATE</view>
					<view class="hero-avatar-row">
						<view class="hero-avatar hero-avatar--side">
							<image class="hero-avatar__img" src="../../static/images/login/login1.png"
								mode="aspectFill" />
						</view>
						<view class="hero-avatar hero-avatar--main">
							<image class="hero-avatar__img" src="../../static/images/login/login2.png"
								mode="aspectFill" />
							<view class="hero-avatar__badge">
								<u-icon name="heart-fill" color="#FF6B9D" :size="12" />
							</view>
						</view>
						<view class="hero-avatar hero-avatar--side">
							<image class="hero-avatar__img" src="../../static/images/login/login3.png"
								mode="aspectFill" />
						</view>
					</view>
					<text class="hero-title">遇见心动的人</text>
					<text class="hero-desc">登录后继续你的表白、陪伴和只属于今晚的悄悄心动。</text>
					<view class="hero-metric-row">
						<view class="hero-metric">
							<text class="hero-metric__value">1314+</text>
							<text class="hero-metric__label">心动瞬间</text>
						</view>
						<view class="hero-metric-divider" />
						<view class="hero-metric">
							<text class="hero-metric__value">24h</text>
							<text class="hero-metric__label">在线陪伴</text>
						</view>
					</view>
					<view class="hero-pill-row">
						<view class="hero-pill">
							<u-icon name="heart" color="#7A59FF" :size="13" />
							<text class="hero-pill__text">表白墙</text>
						</view>
						<view class="hero-pill">
							<u-icon name="chat" color="#7A59FF" :size="13" />
							<text class="hero-pill__text">暖心陪伴</text>
						</view>
					</view>
				</view>
			</view>

			<view class="shell-card login-card">
				<view class="login-card__head">
					<text class="login-card__eyebrow">继续你的心动旅程</text>
					<text class="login-card__title">登录 Soulmate</text>
					<text class="login-card__sub">优先为你保留表白记录、聊天进度与心动身份。</text>
				</view>

				<!-- #ifdef MP-WEIXIN -->
				<view class="login-mode-row">
					<view :class="['login-mode-pill', loginMode === 'wechat' && 'login-mode-pill--active']"
						@click="loginMode = 'wechat'">
						<text
							:class="['login-mode-pill__text', loginMode === 'wechat' && 'login-mode-pill__text--active']">微信快捷登录</text>
					</view>
					<view :class="['login-mode-pill', loginMode === 'sms' && 'login-mode-pill--active']"
						@click="loginMode = 'sms'">
						<text
							:class="['login-mode-pill__text', loginMode === 'sms' && 'login-mode-pill__text--active']">验证码登录</text>
					</view>
				</view>

				<view v-if="loginMode === 'wechat'" class="wechat-login-panel">
					<view class="wechat-login-panel__icon">
						<u-icon name="weixin-fill" color="#07C160" :size="28" />
					</view>
					<text class="wechat-login-panel__title">一键授权手机号登录</text>
					<text class="wechat-login-panel__desc">授权微信手机号后直接登录；新用户将自动创建账号。</text>
					<button class="wechat-login-btn" open-type="getPhoneNumber" @getphonenumber="onWechatPhoneAuth">
						<text class="wechat-login-btn__text">微信授权登录</text>
					</button>
					<text class="wechat-login-panel__tip">若暂未授权，可切换到验证码登录继续。</text>
				</view>
				<!-- #endif -->

				<template v-if="loginMode === 'sms'">

					<view class="field-block">
						<text class="field-label">手机号</text>
						<view class="field-input-wrap">
							<u-input v-model="phone" type="number" maxlength="11" placeholder="请输入手机号" border="none"
								:customStyle="inputStyle" />
						</view>
					</view>

					<view class="field-block field-block--last">
						<text class="field-label">验证码</text>
						<view class="code-row">
							<view class="field-input-wrap field-input-wrap--code">
								<u-input v-model="code" type="number" maxlength="6" placeholder="请输入验证码" border="none"
									:customStyle="inputStyle" />
							</view>
							<view :class="['code-btn', codeCountdown > 0 && 'code-btn--disabled']" @click="onGetCode">
								<text class="code-btn__text">{{ codeButtonText }}</text>
							</view>
						</view>
					</view>
				</template>

				<view class="agreement-row">
					<view class="agreement-check" @click="agreed = !agreed">
						<u-icon :name="agreed ? 'checkmark-circle-fill' : 'checkmark-circle'"
							:color="agreed ? '#7A59FF' : '#C8C9CC'" :size="18" />
					</view>
					<view class="agreement-text-wrap">
						<text class="agreement-text">我已阅读并同意</text>
						<text class="agreement-link"
							@click.stop="goPage('/pages/agreement/index?type=user')">《用户协议》</text>
						<text class="agreement-text">与</text>
						<text class="agreement-link"
							@click.stop="goPage('/pages/agreement/index?type=privacy')">《隐私协议》</text>
					</view>
				</view>

				<view v-if="loginMode === 'sms'" class="login-btn" @click="onLogin">
					<text class="login-btn__text">登录账号</text>
				</view>

				<view class="login-note">
					<view class="login-note__dot" />
					<text class="login-tip">登录后可同步表白记录、订单进度与店员身份；未注册手机号将自动创建账号。</text>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		ref
	} from 'vue'
	import {
		onLoad,
		onUnload
	} from '@dcloudio/uni-app'
	import {
		loginWithPhone,
		loginWithWechatMini,
		navigateAfterLogin
	} from '@/common/auth.js'
	import {
		sendSmsCode,
		captureInviterFromOptions
	} from '@/common/mock.js'
	import {
		goBackOrHome,
		goPage
	} from '@/common/nav.js'

	const inputStyle = {
		padding: '0 24rpx',
		height: '44px',
		fontSize: '28rpx',
		background: 'transparent'
	}

	const loginMode = ref('sms')
	const phone = ref('')
	const code = ref('')
	const agreed = ref(true)
	const redirectUrl = ref('')
	const codeCountdown = ref(0)
	const sendingCode = ref(false)
	const submitting = ref(false)
	const defaultHomeUrl = computed(() => '/pages/confession/index')

	let countdownTimer = null

	const codeButtonText = computed(() => {
		if (sendingCode.value) return '发送中...'
		return codeCountdown.value > 0 ? `${codeCountdown.value}s后重发` : '获取验证码'
	})

	onLoad((query) => {
		// #ifdef MP-WEIXIN
		loginMode.value = 'wechat'
		// #endif
		redirectUrl.value = query?.redirect ? decodeURIComponent(query.redirect) : ''
		captureInviterFromOptions(query)
	})

	onUnload(() => {
		clearCountdown()
	})

	function clearCountdown() {
		if (countdownTimer) {
			clearInterval(countdownTimer)
			countdownTimer = null
		}
	}

	function startCountdown(seconds = 60) {
		codeCountdown.value = seconds
		clearCountdown()
		countdownTimer = setInterval(() => {
			codeCountdown.value -= 1
			if (codeCountdown.value <= 0) {
				clearCountdown()
				codeCountdown.value = 0
			}
		}, 1000)
	}

	function isValidPhone(val) {
		return /^1\d{10}$/.test((val || '').trim())
	}

	async function onGetCode() {
		if (codeCountdown.value > 0 || sendingCode.value) return
		if (!isValidPhone(phone.value)) {
			uni.showToast({
				title: '请输入正确手机号',
				icon: 'none'
			})
			return
		}
		sendingCode.value = true
		try {
			const data = await sendSmsCode(phone.value.trim())
			startCountdown(60)
			const tip = data?.devCode ? `验证码已发送（开发码 ${data.devCode}）` : '验证码已发送'
			uni.showToast({
				title: tip,
				icon: 'none',
				duration: 2500
			})
		} catch (e) {
			uni.showToast({
				title: e?.message || '验证码发送失败',
				icon: 'none'
			})
		} finally {
			sendingCode.value = false
		}
	}

	async function finishSmsLogin() {
		if (submitting.value) return
		submitting.value = true
		try {
			await loginWithPhone({
				phone: phone.value.trim(),
				code: code.value.trim()
			})
			uni.showToast({
				title: '登录成功',
				icon: 'success'
			})
			const redirect = redirectUrl.value
			code.value = ''
			redirectUrl.value = ''
			clearCountdown()
			codeCountdown.value = 0
			setTimeout(() => {
				navigateAfterLogin(redirect)
			}, 300)
		} catch (e) {
			// toast 已在 auth.js 处理
		} finally {
			submitting.value = false
		}
	}

	function onWechatPhoneAuth(e) {
		if (!agreed.value) {
			uni.showToast({
				title: '请先勾选协议',
				icon: 'none'
			})
			return
		}
		if (e?.detail?.errMsg && !String(e.detail.errMsg).includes('ok')) {
			uni.showToast({
				title: '你已取消微信授权',
				icon: 'none'
			})
			return
		}
		const phoneCode = e?.detail?.code || ''
		const encryptedData = e?.detail?.encryptedData || ''
		const iv = e?.detail?.iv || ''
		if (!phoneCode && !(encryptedData && iv)) {
			uni.showToast({
				title: '未获取到手机号授权信息',
				icon: 'none'
			})
			return
		}
		if (submitting.value) return
		submitting.value = true
		uni.login({
			provider: 'weixin',
			success: async (res) => {
				try {
					const loginCode = res?.code || ''
					if (!loginCode) {
						uni.showToast({
							title: '微信登录凭证获取失败',
							icon: 'none'
						})
						return
					}
					const authPayload = await loginWithWechatMini({
						loginCode,
						phoneCode,
						encryptedData,
						iv,
						platform: 'mp-weixin'
					})
					if (authPayload?.phone) {
						phone.value = authPayload.phone
					}
					uni.showToast({
						title: '登录成功',
						icon: 'success'
					})
					const redirect = redirectUrl.value
					redirectUrl.value = ''
					setTimeout(() => {
						navigateAfterLogin(redirect)
					}, 300)
				} catch (err) {
					// toast 已在 auth.js 处理
				} finally {
					submitting.value = false
				}
			},
			fail: () => {
				submitting.value = false
				uni.showToast({
					title: '微信登录发起失败',
					icon: 'none'
				})
			}
		})
	}

	async function onLogin() {
		if (!isValidPhone(phone.value)) {
			uni.showToast({
				title: '请输入正确手机号',
				icon: 'none'
			})
			return
		}
		if (!String(code.value || '').trim()) {
			uni.showToast({
				title: '请输入验证码',
				icon: 'none'
			})
			return
		}
		if (!agreed.value) {
			uni.showToast({
				title: '请先勾选协议',
				icon: 'none'
			})
			return
		}
		await finishSmsLogin()
	}
</script>

<style lang="scss" scoped>
	.login-page {
		width: 100%;
		min-height: 100vh;
		box-sizing: border-box;
		background: linear-gradient(180deg, #f9f3ff 0%, #fff5fb 28%, #f7f8ff 100%);
		padding: 0 !important;
		padding-bottom: env(safe-area-inset-bottom) !important;
		margin: 0 !important;
	}

	.login-stack {
		padding: 0;
		margin: 0;
		width: 100%;
		box-sizing: border-box;
	}

	.login-nav-btn,
	.login-nav-brand {
		margin-top: 12rpx;
	}

	.login-nav-btn {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.68);
		backdrop-filter: blur(12rpx);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.12);
		border: 1rpx solid rgba(255, 255, 255, 0.72);
	}

	.login-nav-brand {
		padding: 12rpx 24rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.62);
		backdrop-filter: blur(12rpx);
		font-size: 22rpx;
		font-weight: 600;
		color: #8f79d8;
		letter-spacing: 2rpx;
		line-height: 1;
		box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.1);
		border: 1rpx solid rgba(255, 255, 255, 0.72);
	}

	.login-hero {
		position: relative;
		margin: 0;
		z-index: 1;
	}

	.hero-backdrop {
		position: relative;
		padding: 24rpx 40rpx 92rpx;
		border-radius: 0;
		background: linear-gradient(145deg, #f7ebff 0%, #efe1ff 38%, #ffeef7 72%, #fff7fb 100%);
		overflow: hidden;
		text-align: center;
		box-shadow: none;
	}

	.hero-glow {
		position: absolute;
		width: 220rpx;
		height: 220rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.55);
		filter: blur(8rpx);
		pointer-events: none;
	}

	.hero-glow--left {
		top: -40rpx;
		left: -36rpx;
	}

	.hero-glow--right {
		right: -50rpx;
		bottom: 20rpx;
		background: rgba(255, 240, 247, 0.9);
	}

	.hero-star {
		position: absolute;
		color: rgba(255, 255, 255, 0.85);
		line-height: 1;
		pointer-events: none;
	}

	.hero-star--one {
		top: 84rpx;
		left: 68rpx;
		font-size: 28rpx;
	}

	.hero-star--two {
		top: 150rpx;
		right: 86rpx;
		font-size: 22rpx;
		color: rgba(255, 255, 255, 0.75);
	}

	.hero-star--three {
		left: 118rpx;
		bottom: 118rpx;
		font-size: 24rpx;
		color: rgba(255, 143, 190, 0.7);
	}

	.hero-topline {
		position: relative;
		font-size: 22rpx;
		font-weight: 600;
		color: #9275dc;
		letter-spacing: 4rpx;
		margin-bottom: 34rpx;
	}

	.hero-avatar-row {
		position: relative;
		display: flex;
		justify-content: center;
		align-items: flex-end;
		gap: 18rpx;
		margin-bottom: 30rpx;
	}

	.hero-avatar {
		position: relative;
		border-radius: 50%;
		padding: 8rpx;
		background: rgba(255, 255, 255, 0.86);
		box-shadow: 0 16rpx 34rpx rgba(122, 89, 255, 0.14);
	}

	.hero-avatar--main {
		width: 144rpx;
		height: 144rpx;
		transform: translateY(6rpx);
	}

	.hero-avatar--side {
		width: 102rpx;
		height: 102rpx;
		opacity: 0.9;
	}

	.hero-avatar__img {
		width: 100%;
		height: 100%;
		border-radius: 50%;
		display: block;
	}

	.hero-avatar__badge {
		position: absolute;
		right: 0;
		bottom: 8rpx;
		width: 34rpx;
		height: 34rpx;
		border-radius: 50%;
		background: #fff;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 6rpx 14rpx rgba(255, 107, 157, 0.2);
	}

	.hero-title {
		position: relative;
		display: block;
		font-size: 48rpx;
		font-weight: 700;
		color: #352851;
		line-height: 1.25;
		margin-bottom: 14rpx;
	}

	.hero-desc {
		position: relative;
		display: block;
		font-size: 25rpx;
		color: #7f7698;
		line-height: 1.7;
		padding: 0 20rpx;
	}

	.hero-metric-row {
		position: relative;
		display: inline-flex;
		align-items: center;
		justify-content: center;
		margin-top: 24rpx;
		padding: 16rpx 26rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.48);
		backdrop-filter: blur(10rpx);
		box-shadow: inset 0 0 0 1rpx rgba(255, 255, 255, 0.55);
	}

	.hero-metric {
		display: flex;
		flex-direction: column;
		align-items: center;
		min-width: 132rpx;
	}

	.hero-metric__value {
		font-size: 28rpx;
		font-weight: 700;
		color: #7A59FF;
		line-height: 1.2;
	}

	.hero-metric__label {
		font-size: 21rpx;
		color: #8d87a7;
		line-height: 1.45;
		margin-top: 4rpx;
	}

	.hero-metric-divider {
		width: 1rpx;
		height: 42rpx;
		background: rgba(122, 89, 255, 0.12);
	}

	.hero-pill-row {
		position: relative;
		display: flex;
		justify-content: center;
		gap: 16rpx;
		margin-top: 26rpx;
		flex-wrap: wrap;
	}

	.hero-pill {
		display: flex;
		align-items: center;
		gap: 8rpx;
		padding: 12rpx 24rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.78);
		box-shadow: inset 0 0 0 1rpx rgba(122, 89, 255, 0.06);
	}

	.hero-pill__text {
		font-size: 23rpx;
		font-weight: 600;
		color: #7A59FF;
		line-height: 1;
	}

	.login-card {
		position: relative;
		z-index: 2;
		margin: -48rpx 0 0 !important;
		padding: 38rpx 40rpx calc(32rpx + env(safe-area-inset-bottom));
		border-radius: 36rpx 36rpx 0 0;
		background: rgba(255, 255, 255, 0.96);
		backdrop-filter: blur(16rpx);
		box-shadow: 0 -12rpx 40rpx rgba(69, 48, 130, 0.06);
		border: none;
		width: 100%;
		box-sizing: border-box;
	}

	.login-card__head {
		margin-bottom: 28rpx;
	}

	.login-card__eyebrow {
		display: block;
		font-size: 21rpx;
		font-weight: 600;
		color: #b18ac6;
		letter-spacing: 2rpx;
		line-height: 1.2;
		margin-bottom: 10rpx;
	}

	.login-card__title {
		display: block;
		font-size: 38rpx;
		font-weight: 700;
		color: #2f2a45;
		line-height: 1.35;
		margin-bottom: 8rpx;
	}

	.login-card__sub {
		display: block;
		font-size: 24rpx;
		color: #9b96b2;
		line-height: 1.55;
	}

	.login-mode-row {
		display: flex;
		gap: 14rpx;
		margin-bottom: 26rpx;
	}

	.login-mode-pill {
		flex: 1;
		height: 76rpx;
		border-radius: 999rpx;
		background: #f6f2ff;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: inset 0 0 0 1rpx rgba(122, 89, 255, 0.08);
	}

	.login-mode-pill--active {
		background: linear-gradient(180deg, #f4ecff 0%, #ece2ff 100%);
		box-shadow: inset 0 0 0 1rpx rgba(122, 89, 255, 0.14);
	}

	.login-mode-pill__text {
		font-size: 25rpx;
		font-weight: 600;
		color: #8d87a5;
		line-height: 1;
	}

	.login-mode-pill__text--active {
		color: #7A59FF;
	}

	.wechat-login-panel {
		padding: 6rpx 0 10rpx;
	}

	.wechat-login-panel__hero {
		position: relative;
		overflow: hidden;
		text-align: center;
		padding: 34rpx 24rpx 30rpx;
		border-radius: 28rpx;
		background: linear-gradient(145deg, #f8fff9 0%, #f1fff7 34%, #fff4fb 100%);
		box-shadow: inset 0 0 0 1rpx rgba(7, 193, 96, 0.05);
		margin-bottom: 22rpx;
	}

	.wechat-login-panel__halo {
		position: absolute;
		width: 180rpx;
		height: 180rpx;
		border-radius: 50%;
		filter: blur(10rpx);
		pointer-events: none;
	}

	.wechat-login-panel__halo--left {
		left: -34rpx;
		top: -26rpx;
		background: rgba(7, 193, 96, 0.09);
	}

	.wechat-login-panel__halo--right {
		right: -30rpx;
		bottom: -18rpx;
		background: rgba(255, 143, 190, 0.12);
	}

	.wechat-login-panel__icon-wrap {
		position: relative;
		width: 108rpx;
		height: 108rpx;
		margin: 0 auto 20rpx;
	}

	.wechat-login-panel__icon {
		width: 92rpx;
		height: 92rpx;
		border-radius: 50%;
		background: linear-gradient(180deg, #ffffff 0%, #f1fff7 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		margin: 0 auto;
		box-shadow: 0 12rpx 28rpx rgba(7, 193, 96, 0.12), inset 0 0 0 1rpx rgba(7, 193, 96, 0.06);
	}

	.wechat-login-panel__icon-badge {
		position: absolute;
		right: 4rpx;
		bottom: 2rpx;
		width: 28rpx;
		height: 28rpx;
		border-radius: 50%;
		background: #fff;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 6rpx 14rpx rgba(255, 107, 157, 0.18);
	}

	.wechat-login-panel__title {
		display: block;
		position: relative;
		font-size: 33rpx;
		font-weight: 700;
		color: #2f2a45;
		line-height: 1.35;
		margin-bottom: 12rpx;
	}

	.wechat-login-panel__desc {
		display: block;
		position: relative;
		font-size: 24rpx;
		color: #8c86a2;
		line-height: 1.65;
		margin-bottom: 20rpx;
	}

	.wechat-login-panel__feature-row {
		position: relative;
		display: flex;
		justify-content: center;
		gap: 12rpx;
		flex-wrap: wrap;
	}

	.wechat-login-panel__feature-pill {
		padding: 10rpx 18rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.72);
		font-size: 21rpx;
		font-weight: 600;
		color: #5a9a72;
		line-height: 1;
		box-shadow: inset 0 0 0 1rpx rgba(7, 193, 96, 0.06);
	}

	.wechat-login-btn {
		width: 100%;
		height: 92rpx;
		border-radius: 999rpx;
		border: none;
		padding: 0;
		margin: 0;
		background: linear-gradient(90deg, #26c86b 0%, #07c160 58%, #1ecb7f 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 16rpx 32rpx rgba(7, 193, 96, 0.2);
	}

	.wechat-login-btn::after {
		border: none;
	}

	.wechat-login-btn__text {
		font-size: 30rpx;
		font-weight: 700;
		color: #fff;
		line-height: 1;
	}

	.wechat-login-panel__footnote {
		display: flex;
		align-items: flex-start;
		gap: 10rpx;
		margin-top: 18rpx;
		padding: 0 6rpx;
	}

	.wechat-login-panel__footnote-dot {
		width: 8rpx;
		height: 8rpx;
		border-radius: 50%;
		background: #7A59FF;
		margin-top: 12rpx;
		flex-shrink: 0;
	}

	.wechat-login-panel__tip {
		display: block;
		flex: 1;
		font-size: 22rpx;
		color: #a19bb6;
		line-height: 1.6;
	}

	.field-block {
		margin-bottom: 24rpx;
	}

	.field-block--last {
		margin-bottom: 20rpx;
	}

	.field-label {
		display: block;
		margin-bottom: 14rpx;
		font-size: 26rpx;
		font-weight: 600;
		color: #3a3454;
	}

	.field-input-wrap {
		background: linear-gradient(180deg, #fcfbff 0%, #f7f3ff 100%);
		border-radius: 24rpx;
		border: 1rpx solid #ebe4fb;
		overflow: hidden;
		box-shadow: inset 0 2rpx 8rpx rgba(122, 89, 255, 0.04);
	}

	.field-input-wrap--code {
		flex: 1;
	}

	.code-row {
		display: flex;
		gap: 16rpx;
		align-items: center;
	}

	.code-btn {
		width: 210rpx;
		height: 88rpx;
		border-radius: 22rpx;
		background: linear-gradient(180deg, #f6f0ff 0%, #efe7ff 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-shadow: inset 0 0 0 1rpx rgba(122, 89, 255, 0.08);
	}

	.code-btn--disabled {
		background: #f5f6fb;
	}

	.code-btn__text {
		font-size: 25rpx;
		font-weight: 600;
		color: #7A59FF;
	}

	.agreement-row {
		display: flex;
		align-items: flex-start;
		gap: 12rpx;
		margin: 6rpx 0 28rpx;
	}

	.agreement-check {
		padding-top: 2rpx;
		flex-shrink: 0;
	}

	.agreement-text-wrap {
		flex: 1;
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		gap: 4rpx;
		min-width: 0;
	}

	.agreement-text {
		font-size: 24rpx;
		color: #7A748F;
		line-height: 1.6;
	}

	.agreement-link {
		font-size: 24rpx;
		color: #7A59FF;
		font-weight: 600;
		line-height: 1.6;
	}

	.login-btn {
		height: 94rpx;
		border-radius: 999rpx;
		background: linear-gradient(90deg, #ff8fbe 0%, #9b7fff 52%, #7A59FF 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 16rpx 32rpx rgba(143, 96, 231, 0.24);
	}

	.login-btn__text {
		font-size: 30rpx;
		font-weight: 700;
		color: #fff;
		line-height: 1;
	}

	.login-note {
		display: flex;
		align-items: flex-start;
		gap: 10rpx;
		margin-top: 20rpx;
		padding: 16rpx 18rpx;
		border-radius: 18rpx;
		background: linear-gradient(180deg, #fcfbff 0%, #faf6ff 100%);
	}

	.login-note__dot {
		width: 10rpx;
		height: 10rpx;
		border-radius: 50%;
		background: #ff8fbe;
		margin-top: 12rpx;
		flex-shrink: 0;
	}

	.login-tip {
		flex: 1;
		font-size: 22rpx;
		color: #9B96B2;
		line-height: 1.65;
	}
</style>