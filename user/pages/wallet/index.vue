<template>
	<view class="shell-page sub-page wallet-page">
		<!-- #ifdef H5 -->
		<u-navbar title="我的钱包" leftIcon="arrow-left" leftIconColor="#333" :autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')" bgColor="#FFFFFF" :placeholder="true"
			:titleStyle="navTitleStyle">
			<template #right>
				<text class="nav-detail-link" @click="goPage('/pages/wallet/transactions')">明细</text>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="我的钱包" leftIcon="arrow-left" leftIconColor="#333" :autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')" bgColor="#FFFFFF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle">
			<template #right>
				<text class="nav-detail-link nav-detail-link--mp"
					@click="goPage('/pages/wallet/transactions')">明细</text>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="我的钱包" leftIcon="arrow-left" leftIconColor="#333" :autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')" bgColor="#FFFFFF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle">
			<template #right>
				<text class="nav-detail-link" @click="goPage('/pages/wallet/transactions')">明细</text>
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 账户余额卡 -->
		<view class="balance-card">
			<view class="balance-left">
				<text class="balance-label">账户余额</text>
				<view class="balance-amount-row">
					<image class="coin-icon" src="/static/images/public/jinbi.png" mode="aspectFill" />
					<text class="balance-num">{{ coinBalanceText }}</text>
					<text class="balance-unit">金币</text>
				</view>
				<text class="balance-tip">不能提现请谨慎充值</text>
			</view>
			<view class="balance-yen">
				<image class="balance-yen-icon" src="/static/images/public/jinbi.png" mode="aspectFill" />
			</view>
		</view>

		<!-- 充值白卡 -->
		<view class="shell-card recharge-card">
			<view class="form-section">
				<view class="section-title">请选择充值数量</view>
				<view class="recharge-grid">
					<view v-for="item in rechargeOptions" :key="item.payClassifyId || item.coins"
						:class="['recharge-item', selectedCoins === item.coins && !customAmount && 'recharge-item--active']"
						@click="selectPreset(item)">
						<text class="recharge-coins">{{ item.coins }} 金币</text>
						<text class="recharge-price">{{ item.price }}元</text>
						<text v-if="item.giveCoins" class="recharge-give">送{{ item.giveCoins }}</text>
					</view>
				</view>
			</view>

			<view class="form-section">
				<view class="section-title">充值金额</view>
				<u-input v-model="customAmount" type="number" placeholder="请输入充值金额" border="none"
					:customStyle="inputStyle" @input="onCustomInput" />
			</view>

			<view class="form-section agree-row" @click="toggleAgreed">
				<u-icon
					:name="agreed ? 'checkmark-circle-fill' : 'checkmark-circle'"
					:color="agreed ? '#7A59FF' : '#C8C9CC'"
					:size="18"
				/>
				<view class="agree-text-wrap">
					<text class="agree-text">充值即代表已阅读并同意</text>
					<text class="agree-link" @click.stop="goPage('/pages/agreement/index?type=recharge&from=wallet')">《充值协议》</text>
				</view>
			</view>

			<view class="form-section">
				<view class="section-title">支付方式</view>
				<payment-methods v-model="payType" :show-coin="false" wechat-sub="推荐使用" alipay-sub="推荐使用" />
			</view>

			<view class="pay-btn" @click="onRechargePay">立即充值</view>
		</view>

		<view class="footer-tip" @click="goPage('/pages/feedback/index?from=wallet')">
			<text>如有疑问请联系在线客服</text>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
	import {
		ref,
		computed
	} from 'vue'
	import {
		onShow
	} from '@dcloudio/uni-app'
	import { ensurePageAccess } from '@/common/auth.js'
	import {
		walletRechargeOptions,
		getWalletBalance,
		ensureWalletLoaded,
		refreshWalletOverview,
		submitWalletRecharge,
		isAgreementAccepted
	} from '@/common/mock.js'
	import {
		goPage,
		goBackOrHome
	} from '@/common/nav.js'
	import { confirmPayAction } from '@/common/dialog.js'
	import { detectPayClient, ensureWechatJsapiReady, invokeWalletPay } from '@/common/pay.js'
	import { formatPayTypeLabel } from '@/common/pay-label.js'
	import PaymentMethods from '@/components/payment/payment-methods.vue'
	import AppDialogHost from '@/components/dialog/app-dialog-host.vue'

	const navTitleStyle = {
		color: '#333',
		fontWeight: '600',
		fontSize: '17px'
	}

	const coinBalance = ref(0)
	const coinBalanceText = computed(() => coinBalance.value.toFixed(2))
	const paying = ref(false)

	const rechargeOptions = walletRechargeOptions

	const selectedCoins = ref(10)
	const selectedPayClassifyId = ref(null)
	const customAmount = ref('')
	const agreed = ref(false)
	const payType = ref('wechat')

	const inputStyle = {
		background: '#F5F6F7',
		borderRadius: '12px',
		padding: '14px 16px',
		fontSize: '14px',
		minHeight: '44px'
	}

	function toggleAgreed() {
		agreed.value = !agreed.value
	}

	async function syncWalletView() {
		await ensureWalletLoaded()
		coinBalance.value = getWalletBalance()
		if (!customAmount.value) {
			const first = rechargeOptions[0]
			if (first && (!selectedCoins.value || !rechargeOptions.some(o => o.coins === selectedCoins.value))) {
				selectPreset(first)
			} else if (selectedCoins.value) {
				const cur = rechargeOptions.find(o => o.coins === selectedCoins.value)
				selectedPayClassifyId.value = cur?.payClassifyId ?? null
			}
		}
	}

	onShow(async () => {
		if (!ensurePageAccess('/pages/wallet/index')) return
		// 协议页同意过则自动勾选；未同意保持当前勾选状态（默认未勾选）
		if (isAgreementAccepted()) {
			agreed.value = true
		}
		await syncWalletView()
		// H5 支付宝回跳 / 支付回调延迟：再刷一次余额
		try {
			await refreshWalletOverview()
			coinBalance.value = getWalletBalance()
		} catch (e) {
			/* ignore */
		}
	})

	function selectPreset(itemOrCoins) {
		const item = typeof itemOrCoins === 'object'
			? itemOrCoins
			: rechargeOptions.find(o => o.coins === itemOrCoins)
		selectedCoins.value = item?.coins || Number(itemOrCoins) || 0
		selectedPayClassifyId.value = item?.payClassifyId ?? null
		customAmount.value = ''
	}

	function onCustomInput() {
		if (customAmount.value) {
			selectedCoins.value = 0
			selectedPayClassifyId.value = null
		}
	}

	function getSelectedOption() {
		if (customAmount.value) return null
		return rechargeOptions.find(o => o.coins === selectedCoins.value) || null
	}

	function getPayCoins() {
		if (customAmount.value) {
			const val = Number(customAmount.value)
			return Number.isFinite(val) && val > 0 ? Math.floor(val) : 0
		}
		const opt = getSelectedOption()
		const base = opt?.coins || selectedCoins.value || 0
		const give = opt?.giveCoins || 0
		return base + give
	}

	function getPayPrice() {
		if (customAmount.value) {
			const val = Number(customAmount.value)
			return Number.isFinite(val) && val > 0 ? Math.floor(val) : 0
		}
		const opt = getSelectedOption()
		return opt ? opt.price : selectedCoins.value
	}

	function getDisplayCoins() {
		if (customAmount.value) {
			const val = Number(customAmount.value)
			return Number.isFinite(val) && val > 0 ? Math.floor(val) : 0
		}
		return selectedCoins.value || 0
	}

	async function onRechargePay() {
		if (paying.value) return
		if (!agreed.value) {
			uni.showToast({
				title: '请先勾选并同意用户充值协议',
				icon: 'none'
			})
			return
		}
		if (!payType.value) {
			uni.showToast({
				title: '请选择支付方式',
				icon: 'none'
			})
			return
		}
		const displayCoins = getDisplayCoins()
		if (!displayCoins) {
			uni.showToast({
				title: '请选择或输入充值金额',
				icon: 'none'
			})
			return
		}
		const price = getPayPrice()
		const opt = getSelectedOption()
		const payLabel = formatPayTypeLabel(payType.value)
		const giveHint = opt?.giveCoins ? `（含赠送 ${opt.giveCoins}）` : ''
		const ok = await confirmPayAction({
			title: '确认充值',
			content: `充值 ${displayCoins} 金币${giveHint}，使用${payLabel}，金额 ¥${price}，是否确认？`
		})
		if (!ok) return

		const client = detectPayClient()
		paying.value = true
		uni.showLoading({ title: '下单中...', mask: true })
		try {
			if (payType.value === 'wechat') {
				await ensureWechatJsapiReady()
			}
			const payload = {
				payType: payType.value,
				client
			}
			if (opt?.payClassifyId) {
				payload.payClassifyId = opt.payClassifyId
			} else {
				payload.coins = displayCoins
				payload.price = price
			}
			const vo = await submitWalletRecharge(payload)
			uni.hideLoading()
			if (vo?.payParams?.mock) {
				uni.showToast({ title: '模拟充值已下单', icon: 'none' })
				await pollBalanceAfterPay(coinBalance.value, getPayCoins())
				return
			}
			uni.showLoading({ title: '拉起支付...', mask: true })
			await invokeWalletPay({
				payType: vo.payType || payType.value,
				client: vo.client || client,
				payParams: vo.payParams || {}
			})
			uni.hideLoading()
			uni.showToast({
				title: '支付处理中',
				icon: 'none'
			})
			// 回调入账可能略有延迟，短轮询刷新
			await pollBalanceAfterPay(coinBalance.value, getPayCoins())
		} catch (e) {
			uni.hideLoading()
			uni.showToast({
				title: e?.message || '支付失败',
				icon: 'none'
			})
		} finally {
			paying.value = false
		}
	}

	async function pollBalanceAfterPay(before, expectCoins) {
		const target = before + (expectCoins || 0)
		for (let i = 0; i < 5; i++) {
			await new Promise(r => setTimeout(r, i === 0 ? 800 : 1200))
			try {
				await refreshWalletOverview()
				coinBalance.value = getWalletBalance()
				if (coinBalance.value >= target || coinBalance.value > before) {
					uni.showToast({ title: '充值成功', icon: 'success' })
					return
				}
			} catch (e) {
				/* ignore */
			}
		}
		coinBalance.value = getWalletBalance()
	}
</script>

<style lang="scss" scoped>
	.wallet-page {
		--shell-section-gap: 32rpx;
		--shell-ctrl-h: 112rpx;
		padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
	}

	.nav-detail-link {
		font-size: 28rpx;
		color: #7A59FF;
		font-weight: 500;
		line-height: 1;
	}

	.nav-detail-link--mp {
		margin-right: 12rpx;
	}

	.balance-card {
		margin: 24rpx 24rpx 20rpx;
		padding: 40rpx 32rpx;
		border-radius: 24rpx;
		background: linear-gradient(105deg, #FFE8D6 0%, #FFD4B8 42%, #FFF5EE 100%);
		box-shadow: 0 10rpx 36rpx rgba(255, 157, 102, 0.22);
		display: flex;
		align-items: center;
		justify-content: space-between;
		box-sizing: border-box;
	}

	.balance-left {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 10rpx;
	}

	.balance-label {
		font-size: 26rpx;
		color: rgba(51, 51, 51, 0.55);
		line-height: 1.4;
	}

	.balance-amount-row {
		display: flex;
		align-items: baseline;
		gap: 10rpx;
		margin-top: 2rpx;
	}

	.coin-icon {
		width: 36rpx;
		height: 36rpx;
		flex-shrink: 0;
	}

	.balance-num {
		font-size: 72rpx;
		font-weight: 700;
		color: #333;
		line-height: 1;
		letter-spacing: -1rpx;
	}

	.balance-unit {
		font-size: 30rpx;
		color: #666;
		font-weight: 500;
	}

	.balance-tip {
		font-size: 22rpx;
		color: #B8B8B8;
		margin-top: 6rpx;
		line-height: 1.4;
	}

	.balance-yen {
		width: 136rpx;
		height: 136rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.82);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.balance-yen-icon {
		width: 72rpx;
		height: 72rpx;
		opacity: 0.88;
	}

	.recharge-card {
		display: flex;
		flex-direction: column;
		gap: var(--shell-section-gap);
		padding: 32rpx 28rpx;
	}

	.form-section {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}

	.section-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #333;
		line-height: 1.4;
	}

	.recharge-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 20rpx;
	}

	.recharge-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 6rpx;
		min-height: var(--shell-ctrl-h);
		padding: 12rpx 8rpx;
		border-radius: 16rpx;
		background: #fff;
		border: 2rpx solid #E8E8E8;
		box-sizing: border-box;
	}

	.recharge-item--active {
		border-color: #7A59FF;
		background: #F8F5FF;
	}

	.recharge-coins {
		font-size: 28rpx;
		color: #333;
		font-weight: 600;
		line-height: 1.3;
	}

	.recharge-price {
		font-size: 24rpx;
		color: #999;
		line-height: 1.2;
	}

	.recharge-give {
		font-size: 20rpx;
		color: #7A59FF;
		line-height: 1.2;
	}

	.agree-row {
		flex-direction: row;
		align-items: center;
		gap: 12rpx;
	}

	.agree-text-wrap {
		flex: 1;
		display: flex;
		flex-wrap: wrap;
		align-items: center;
		gap: 4rpx;
		min-width: 0;
	}

	.agree-text {
		font-size: 24rpx;
		color: #666;
		line-height: 1.5;
	}

	.agree-link {
		font-size: 24rpx;
		color: #FF9D66;
		line-height: 1.5;
	}

	.pay-btn {
		width: 100%;
		height: 96rpx;
		border-radius: 999rpx;
		background: linear-gradient(90deg, #7A59FF 0%, #FF9D66 100%);
		color: #fff;
		font-size: 32rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 10rpx 28rpx rgba(122, 89, 255, 0.38);
		margin-top: 4rpx;
	}

	.footer-tip {
		margin: 40rpx 24rpx 0;
		text-align: center;
		font-size: 24rpx;
		color: #B0B0B0;
		line-height: 1.5;
	}
</style>
