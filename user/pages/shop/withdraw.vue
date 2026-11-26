<template>
	<view class="shell-page sub-page withdraw-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="提现"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="提现"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="提现"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<view class="balance-card">
			<text class="balance-label">可提现金额</text>
			<text class="balance-amount">¥ {{ balanceDisplay }}</text>
		</view>

		<view class="amount-section">
			<view class="amount-head">
				<text class="section-label">提现金额</text>
				<text class="withdraw-all" @click="onWithdrawAll">全部提现</text>
			</view>
			<view class="amount-input-row">
				<text class="amount-symbol">¥</text>
				<input
					class="amount-input"
					type="digit"
					v-model="amountText"
					placeholder="输入金额"
					placeholder-class="amount-placeholder"
					@input="onAmountInput"
				/>
			</view>
			<view class="amount-divider" />
			<view class="fee-summary">
				<view class="fee-row">
					<text class="fee-label">提现金额</text>
					<text class="fee-value">¥ {{ feePreview.amount }}</text>
				</view>
				<view class="fee-row">
					<text class="fee-label">手续费（{{ feePercentText }}%）</text>
					<text class="fee-value">¥ {{ feePreview.fee }}</text>
				</view>
				<view class="fee-row fee-row--em">
					<text class="fee-label">实际到账</text>
					<text class="fee-value fee-value--em">¥ {{ feePreview.actual }}</text>
				</view>
				<text class="fee-tip">预计三天内到账</text>
			</view>
		</view>

		<view class="account-section">
			<text class="section-label account-label">提现方式</text>
			<view
				v-for="item in withdrawAccounts"
				:key="item.id"
				:class="['account-card', selectedChannel === item.channel && 'account-card--on']"
				@click="selectedChannel = item.channel"
			>
				<view class="account-icon" :style="{ background: item.iconBg }">
					<u-icon :name="item.icon" :color="item.iconColor" :size="24" />
				</view>
				<view class="account-body">
					<text class="account-name">{{ item.name }}</text>
					<text class="account-desc">{{ channelDesc(item.channel) }}</text>
				</view>
				<view :class="['account-check', selectedChannel === item.channel && 'account-check--on']">
					<u-icon v-if="selectedChannel === item.channel" name="checkmark" color="#fff" :size="10" />
				</view>
			</view>
		</view>

		<view class="rules-box">
			<view class="rules-head">
				<u-icon name="info-circle" color="#999" :size="16" />
				<text class="rules-title">提现规则</text>
			</view>
			<view class="rules-list">
				<text v-for="(rule, idx) in withdrawRules" :key="idx" class="rules-item">{{ rule }}</text>
			</view>
		</view>

		<view class="submit-area">
			<view class="submit-btn" @click="onConfirm">
				<text class="submit-btn-text">确认提现</text>
			</view>
			<view class="entry-row">
				<text class="entry-link" @click="goPage('/pages/shop/withdraw-wechat')">微信收款码</text>
				<text class="entry-dot">·</text>
				<text class="entry-link" @click="goPage('/pages/shop/withdraw-alipay')">支付宝账号</text>
			</view>
			<text class="progress-link" @click="onCheckProgress">查询提现进度</text>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { showAppModal } from '@/common/dialog.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	shopWithdrawAccounts,
	shopWithdrawRules,
	getShopWithdrawableAmount,
	submitShopWithdraw,
	ensureShopEarningsLoaded,
	prefetchShopWithdrawMeta,
	getShopWithdrawMeta
} from '@/common/mock.js'

const availableBalance = ref(getShopWithdrawableAmount())
const amountText = ref('')
const selectedChannel = ref('wechat')
const withdrawAccounts = shopWithdrawAccounts
const meta = ref(getShopWithdrawMeta())
const submitting = ref(false)

const balanceDisplay = computed(() => {
	return availableBalance.value.toLocaleString('zh-CN', {
		minimumFractionDigits: 2,
		maximumFractionDigits: 2
	})
})

const feeRate = computed(() => {
	const n = Number(meta.value?.feeRate)
	return Number.isFinite(n) && n >= 0 ? n : 0.01
})

const feePercentText = computed(() => {
	const p = feeRate.value * 100
	return Number.isInteger(p) ? String(p) : p.toFixed(2).replace(/\.?0+$/, '')
})

const withdrawRules = computed(() => {
	return Array.isArray(meta.value?.rules) && meta.value.rules.length
		? meta.value.rules
		: shopWithdrawRules
})

const feePreview = computed(() => {
	const amount = parseAmount(amountText.value)
	if (amount <= 0) {
		return { amount: '0.00', fee: '0.00', actual: '0.00' }
	}
	let fee = Math.round(amount * feeRate.value * 100) / 100
	if (fee < 0.01) fee = 0.01
	const actual = Math.max(amount - fee, 0)
	return {
		amount: amount.toFixed(2),
		fee: fee.toFixed(2),
		actual: actual.toFixed(2)
	}
})

onLoad((query) => {
	refreshMeta()
	ensureShopEarningsLoaded().finally(() => {
		availableBalance.value = getShopWithdrawableAmount()
	})
	if (query?.amount) {
		const preset = parseAmount(String(query.amount).replace(/,/g, ''))
		if (preset > 0) amountText.value = preset.toFixed(2)
	}
	if (query?.channel === 'alipay' || query?.channel === 'wechat') {
		selectedChannel.value = query.channel
	}
})

onShow(() => {
	if (!ensurePageAccess('/pages/shop/withdraw')) return
	refreshMeta()
	ensureShopEarningsLoaded().finally(() => {
		availableBalance.value = getShopWithdrawableAmount()
	})
})

function refreshMeta() {
	prefetchShopWithdrawMeta().then((data) => {
		if (data) {
			meta.value = data
			const bal = parseAmount(data.withdrawable)
			if (bal > 0) availableBalance.value = bal
		} else {
			meta.value = getShopWithdrawMeta()
		}
	})
}

function channelDesc(channel) {
	if (channel === 'wechat') {
		return meta.value?.wxImg ? '已绑定收款码' : '未绑定收款码'
	}
	if (meta.value?.alipayName && meta.value?.alipayPhone) {
		const phone = String(meta.value.alipayPhone)
		const masked = phone.length >= 7 ? `${phone.slice(0, 3)}****${phone.slice(-4)}` : phone
		return `${meta.value.alipayName} · ${masked}`
	}
	return '未绑定姓名与手机号'
}

function parseAmount(val) {
	const n = parseFloat(String(val).replace(/,/g, ''))
	return Number.isFinite(n) ? n : 0
}

function onAmountInput() {
	const raw = amountText.value.replace(/[^\d.]/g, '')
	const parts = raw.split('.')
	if (parts.length > 2) {
		amountText.value = parts[0] + '.' + parts.slice(1).join('')
	} else if (parts[1] && parts[1].length > 2) {
		amountText.value = parts[0] + '.' + parts[1].slice(0, 2)
	} else {
		amountText.value = raw
	}
}

function onWithdrawAll() {
	amountText.value = availableBalance.value.toFixed(2)
}

function ensureChannelBound() {
	if (selectedChannel.value === 'wechat') {
		if (!meta.value?.wxImg) {
			uni.showToast({ title: '请先绑定微信收款码', icon: 'none' })
			setTimeout(() => goPage('/pages/shop/withdraw-wechat'), 400)
			return false
		}
		return true
	}
	if (!meta.value?.alipayName || !meta.value?.alipayPhone) {
		uni.showToast({ title: '请先绑定支付宝姓名和手机号', icon: 'none' })
		setTimeout(() => goPage('/pages/shop/withdraw-alipay'), 400)
		return false
	}
	return true
}

async function onConfirm() {
	if (submitting.value) return
	const amount = parseAmount(amountText.value)
	if (!amountText.value || amount <= 0) {
		uni.showToast({ title: '请输入提现金额', icon: 'none' })
		return
	}
	if (amount > availableBalance.value) {
		uni.showToast({ title: '提现金额不能超过可提现余额', icon: 'none' })
		return
	}
	if (!ensureChannelBound()) return

	const preview = feePreview.value
	const channelName = selectedChannel.value === 'wechat' ? '微信' : '支付宝'
	const confirmed = await showAppModal({
		title: '确认提现',
		content: `提现方式：${channelName}\n提现金额：¥${preview.amount}\n手续费：¥${preview.fee}\n实际到账：¥${preview.actual}\n预计三天内到账`,
		confirmText: '确认提现',
		cancelText: '取消'
	}).then((r) => !!(r && r.confirm))
	if (!confirmed) return

	submitting.value = true
	submitShopWithdraw({
		amount: amount.toFixed(2),
		channel: selectedChannel.value,
		account: channelName
	}).then(() => {
		uni.showToast({ title: '提现申请已提交', icon: 'success' })
		setTimeout(() => {
			goPage(`${'/pages/shop/earnings'}?focus=withdraw`, 'redirectTo')
		}, 1200)
	}).catch((e) => {
		uni.showToast({ title: e?.message || '提现失败', icon: 'none' })
	}).finally(() => {
		submitting.value = false
	})
}

function onCheckProgress() {
	goPage(`${'/pages/shop/earnings'}?focus=withdraw`)
}
</script>

<style lang="scss" scoped>
.withdraw-page {
	padding-bottom: calc(64rpx + env(safe-area-inset-bottom));
}

.balance-card {
	margin: 24rpx 24rpx 32rpx;
	padding: 40rpx 32rpx 36rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	box-sizing: border-box;
}

.balance-label {
	display: block;
	font-size: 26rpx;
	color: #999;
	margin-bottom: 12rpx;
	line-height: 1.4;
}

.balance-amount {
	display: block;
	font-size: 56rpx;
	font-weight: 700;
	color: #A66E44;
	line-height: 1.2;
	letter-spacing: 0.5rpx;
}

.amount-section {
	margin: 0 24rpx 32rpx;
	box-sizing: border-box;
}

.amount-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 16rpx;
	min-height: 44rpx;
}

.section-label {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.withdraw-all {
	font-size: 26rpx;
	color: #7A59FF;
	font-weight: 500;
	line-height: 1.4;
	padding: 8rpx 0 8rpx 16rpx;
}

.amount-input-row {
	display: flex;
	align-items: center;
	gap: 8rpx;
	min-height: 80rpx;
	padding-bottom: 12rpx;
}

.amount-symbol {
	font-size: 52rpx;
	font-weight: 600;
	color: #333;
	line-height: 1;
	flex-shrink: 0;
}

.amount-input {
	flex: 1;
	min-width: 0;
	height: 80rpx;
	font-size: 44rpx;
	font-weight: 600;
	color: #333;
	line-height: 80rpx;
}

.amount-placeholder {
	font-size: 40rpx;
	font-weight: 400;
	color: #C8C9CC;
}

.amount-divider {
	height: 1rpx;
	background: #E8E8E8;
}

.fee-summary {
	margin-top: 20rpx;
	padding: 20rpx 4rpx 0;
}

.fee-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 12rpx;
}

.fee-row--em {
	margin-top: 4rpx;
}

.fee-label {
	font-size: 24rpx;
	color: #999;
	line-height: 1.4;
}

.fee-value {
	font-size: 24rpx;
	color: #666;
	line-height: 1.4;
}

.fee-value--em {
	font-size: 28rpx;
	font-weight: 600;
	color: #A66E44;
}

.fee-tip {
	display: block;
	margin-top: 4rpx;
	font-size: 22rpx;
	color: #B8A8E8;
	line-height: 1.4;
}

.account-section {
	margin: 0 24rpx 32rpx;
}

.account-label {
	display: block;
	margin-bottom: 16rpx;
	line-height: 1.4;
}

.account-card {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 28rpx 24rpx;
	margin-bottom: 16rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	box-sizing: border-box;
	min-height: 136rpx;
	border: 2rpx solid transparent;
}

.account-card--on {
	border-color: rgba(122, 89, 255, 0.35);
}

.account-icon {
	width: 80rpx;
	height: 80rpx;
	border-radius: 16rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.account-body {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	justify-content: center;
	gap: 8rpx;
}

.account-name {
	display: block;
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.35;
}

.account-desc {
	display: block;
	font-size: 24rpx;
	color: #999;
	line-height: 1.4;
}

.account-check {
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	border: 2rpx solid #DCDFE6;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	box-sizing: border-box;
}

.account-check--on {
	background: #7A59FF;
	border-color: #7A59FF;
}

.rules-box {
	margin: 0 24rpx 40rpx;
	padding: 28rpx 28rpx 32rpx;
	background: #F5F3FF;
	border-radius: 24rpx;
	box-sizing: border-box;
}

.rules-head {
	display: flex;
	align-items: center;
	gap: 8rpx;
	margin-bottom: 16rpx;
	min-height: 40rpx;
}

.rules-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #666;
	line-height: 1.4;
}

.rules-list {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}

.rules-item {
	position: relative;
	padding-left: 20rpx;
	font-size: 24rpx;
	color: #666;
	line-height: 1.65;

	&::before {
		content: '';
		position: absolute;
		left: 0;
		top: 14rpx;
		width: 8rpx;
		height: 8rpx;
		border-radius: 50%;
		background: #B8A8E8;
	}
}

.submit-area {
	margin: 0 24rpx;
	padding-bottom: env(safe-area-inset-bottom);
}

.submit-btn {
	display: flex;
	align-items: center;
	justify-content: center;
	height: 96rpx;
	border-radius: 999rpx;
	background: linear-gradient(135deg, #D4B896 0%, #B8956F 45%, #A8866E 100%);
	box-shadow: 0 8rpx 24rpx rgba(168, 134, 110, 0.32);
	box-sizing: border-box;
}

.submit-btn-text {
	font-size: 32rpx;
	font-weight: 600;
	color: #fff;
	line-height: 1;
}

.entry-row {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 16rpx;
	margin-top: 28rpx;
}

.entry-link {
	font-size: 26rpx;
	color: #7A59FF;
	font-weight: 500;
	line-height: 1.4;
	padding: 8rpx 0;
}

.entry-dot {
	font-size: 26rpx;
	color: #C8C9CC;
}

.progress-link {
	display: block;
	margin-top: 20rpx;
	text-align: center;
	font-size: 28rpx;
	color: #A8866E;
	font-weight: 500;
	line-height: 1.4;
	padding: 8rpx 0;
}
</style>
