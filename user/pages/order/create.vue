<template>
	<view class="shell-page sub-page create-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="确认下单"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="确认下单"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="确认下单"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 服务类型 -->
		<view class="section">
			<view class="section-title">服务类型</view>
			<view v-if="serviceTypes.length" class="service-grid">
				<view
					v-for="item in serviceTypes"
					:key="item.key"
					:class="['service-item', service === item.key && 'service-item--active']"
					@click="onSelectService(item)"
				>
					<view :class="['service-icon-wrap', service === item.key && 'service-icon-wrap--active']">
						<image
							v-if="item.iconUrl"
							class="service-icon-img"
							:src="item.iconUrl"
							mode="aspectFill"
						/>
						<view v-else class="service-icon-placeholder" />
					</view>
					<text :class="['service-label', service === item.key && 'service-label--active']">{{ item.label }}</text>
				</view>
			</view>
			<view v-else class="empty-tip">
				<text class="empty-tip-text">{{ catalogLoading ? '服务加载中...' : '该店员暂无可下单服务' }}</text>
			</view>
		</view>

		<!-- 时长选择 -->
		<view class="section">
			<view class="section-title">时长选择</view>
			<view v-if="durations.length" class="duration-wrap">
				<view
					v-for="d in durations"
					:key="d"
					:class="['duration-pill', duration === d && 'duration-pill--active']"
					@click="duration = d"
				>{{ d }}</view>
			</view>
			<view v-else class="empty-tip">
				<text class="empty-tip-text">请先选择服务</text>
			</view>
		</view>

		<!-- 联系方式 -->
		<view class="section">
			<view class="section-title">联系方式</view>
			<view class="input-wrap">
				<u-input
					v-model="contact"
					placeholder="微信号 / 手机号"
					border="none"
					:customStyle="inputStyle"
				>
					<template #prefix>
						<u-icon name="account-fill" color="#A0A5B1" :size="18" />
					</template>
				</u-input>
			</view>
		</view>

		<!-- 备注留言 -->
		<view class="section section--last">
			<view class="section-title">备注留言 (可选)</view>
			<view class="textarea-wrap">
				<u-textarea
					v-model="remark"
					:placeholder="remarkPlaceholder"
					border="none"
					:height="140"
					:count="false"
					:customStyle="textareaStyle"
				/>
			</view>
		</view>

		<!-- 支付方式 -->
		<view class="section section--last">
			<view class="section-title">支付方式</view>
			<payment-methods v-model="payType" :coin-balance="coinBalance" wechat-sub="推荐使用" alipay-sub="推荐使用" />
		</view>

		<!-- 固定底栏 -->
		<view class="shell-fixed-bar pay-bar">
			<view class="pay-left">
				<text class="pay-label">预计费用</text>
				<view class="pay-amount">
					<text class="pay-yen">¥</text>
					<text class="pay-num">{{ formattedPrice }}</text>
				</view>
			</view>
			<view class="submit-btn" @click="submitOrder">确认下单</view>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import { showAppModal, confirmPayAction } from '@/common/dialog.js'
import { detectPayClient, ensureWechatJsapiReady, invokeWalletPay } from '@/common/pay.js'
import { formatPayTypeLabel } from '@/common/pay-label.js'
import {
	orderCreateDefaultStaff,
	orderCreateServiceTypes,
	orderCreateDurations,
	calcOrderCreateTotal,
	calcOrderCreateTotalFromCatalog,
	fetchOrderServiceCatalog,
	buildDesignatedOrderDraft,
	getWalletBalance,
	saveCommittedOrderDraft,
	abandonCashOrder,
	waitForOrderReady,
	walletCanAfford
} from '@/common/mock.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import PaymentMethods from '@/components/payment/payment-methods.vue'

const service = ref('chat')
const duration = ref('1小时')
const payType = ref('coin')
const contact = ref('')
const remark = ref('')
const coinBalance = ref(0)
const staffId = ref(orderCreateDefaultStaff.staffId)
const staffName = ref(orderCreateDefaultStaff.staffName)
const staffDisplayName = ref(orderCreateDefaultStaff.staffDisplayName)
const catalogLoading = ref(false)
const submitting = ref(false)
const serviceTypes = ref([])
const preferredService = ref('')
const preferredDuration = ref('')

const inputStyle = {
	background: 'transparent',
	borderRadius: '0',
	padding: '12px 16px',
	fontSize: '14px',
	color: '#333'
}
const textareaStyle = {
	background: 'transparent',
	borderRadius: '0',
	padding: '12px 16px',
	fontSize: '14px',
	color: '#333'
}

const currentService = computed(() =>
	serviceTypes.value.find(item => item.key === service.value) || null
)

const durations = computed(() => {
	const prices = currentService.value?.prices || []
	if (prices.length) return prices.map(p => p.duration)
	return orderCreateDurations
})

const remarkPlaceholder = computed(() =>
	`告诉 ${staffName.value} 你的想法，或者她可以如何帮助你...`
)

const totalAmount = computed(() => {
	if (currentService.value) {
		return calcOrderCreateTotalFromCatalog(currentService.value, duration.value)
	}
	return calcOrderCreateTotal(service.value, duration.value)
})

const formattedPrice = computed(() => Number(totalAmount.value || 0).toFixed(2))

function syncSelection() {
	const list = serviceTypes.value
	if (!list.length) {
		service.value = ''
		duration.value = ''
		return
	}
	const prefer = preferredService.value
	const hit = (prefer && list.find(item => item.key === prefer)) || list[0]
	service.value = hit.key
	const durs = (hit.prices || []).map(p => p.duration)
	const preferDur = preferredDuration.value
	if (preferDur && durs.includes(preferDur)) {
		duration.value = preferDur
	} else if (durs.includes('1小时')) {
		duration.value = '1小时'
	} else {
		duration.value = durs[0] || ''
	}
}

function onSelectService(item) {
	service.value = item.key
	const durs = (item.prices || []).map(p => p.duration)
	if (!durs.includes(duration.value)) {
		duration.value = durs.includes('1小时') ? '1小时' : (durs[0] || '')
	}
}

async function loadCatalog() {
	catalogLoading.value = true
	try {
		const list = await fetchOrderServiceCatalog(staffId.value)
		serviceTypes.value = Array.isArray(list) ? list : []
		syncSelection()
	} catch (e) {
		console.warn('[order/create] catalog:', e?.message || e)
		serviceTypes.value = orderCreateServiceTypes.map(item => ({
			...item,
			serviceKey: item.key,
			name: item.label,
			iconUrl: '',
			prices: orderCreateDurations.map(d => ({
				duration: d,
				price: calcOrderCreateTotal(item.key, d)
			})),
			startPrice: calcOrderCreateTotal(item.key, '1小时')
		}))
		syncSelection()
		uni.showToast({ title: e?.message || '服务加载失败，已用默认价目', icon: 'none' })
	} finally {
		catalogLoading.value = false
	}
}

onLoad((query) => {
	if (query.staffId) staffId.value = query.staffId
	if (query.staffName) staffName.value = decodeURIComponent(query.staffName)
	if (query.name) staffDisplayName.value = decodeURIComponent(query.name)
	if (query.service) preferredService.value = query.service
	if (query.duration) preferredDuration.value = query.duration
	loadCatalog()
})

onShow(() => {
	if (!ensurePageAccess('/pages/order/create')) return
	coinBalance.value = getWalletBalance()
})

async function submitOrder() {
	if (submitting.value) return
	if (!currentService.value) {
		uni.showToast({ title: '暂无可下单服务', icon: 'none' })
		return
	}
	if (!contact.value.trim()) {
		uni.showToast({ title: '请填写联系方式', icon: 'none' })
		return
	}
	const serviceItem = currentService.value
	const payLabel = payType.value === 'coin'
		? `金币支付（${totalAmount.value}）`
		: formatPayTypeLabel(payType.value)
	const ok = await confirmPayAction({
		title: '确认下单',
		content: `服务「${serviceItem?.label || service.value}」· ${duration.value}分钟，使用${payLabel}，是否确认？`
	})
	if (!ok) return

	if (payType.value === 'coin' && !walletCanAfford(totalAmount.value)) {
		showAppModal({
			title: '金币不足',
			content: '是否前往充值？',
			success: (r) => {
				if (r.confirm) goPage('/pages/wallet/index')
			}
		})
		return
	}
	const client = detectPayClient()
	const orderDraft = buildDesignatedOrderDraft({
		staffId: staffId.value,
		staffName: staffName.value,
		staffDisplayName: staffDisplayName.value,
		serviceKey: service.value,
		serviceLabel: serviceItem?.label || '',
		duration: duration.value,
		payType: payType.value,
		client,
		contact: contact.value.trim(),
		remark: remark.value.trim(),
		total: totalAmount.value
	})
	submitting.value = true
	uni.showLoading({ title: '下单中...', mask: true })
	let orderKey = ''
	try {
		if (payType.value === 'wechat') {
			await ensureWechatJsapiReady()
		}
		const saved = await saveCommittedOrderDraft(orderDraft)
		orderKey = saved?.orderNo || saved?.id || orderDraft.orderNo
		const payParams = saved?.payParams || saved?.payInfo
		if (payType.value !== 'coin' && payParams && !payParams.mock) {
			uni.showLoading({ title: '拉起支付...', mask: true })
			try {
				await invokeWalletPay({
					payType: saved?.payType || payType.value,
					client: payParams.client || client,
					payParams
				})
			} catch (payErr) {
				await abandonCashOrder(orderKey)
				throw payErr
			}
			uni.showLoading({ title: '确认支付结果...', mask: true })
			await waitForOrderReady(orderKey)
		}
		if (payType.value === 'coin') {
			coinBalance.value = getWalletBalance()
		}
		uni.hideLoading()
		uni.showToast({
			title: payType.value === 'coin' ? '下单成功' : '支付成功',
			icon: 'success'
		})
		setTimeout(() => {
			goPage(`/pages/order/detail?id=${encodeURIComponent(orderKey)}`)
		}, 600)
	} catch (e) {
		uni.hideLoading()
		uni.showToast({ title: e?.message || '下单失败', icon: 'none' })
	} finally {
		submitting.value = false
	}
}
</script>

<style lang="scss" scoped>
.create-page {
	--shell-section-gap: 32rpx;
	--shell-tag-h: 64rpx;
	padding-bottom: calc(180rpx + env(safe-area-inset-bottom));
}

.section {
	margin: 0 30rpx var(--shell-section-gap);
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}
.section:first-of-type {
	margin-top: 8rpx;
}
.section--last {
	margin-bottom: 24rpx;
}

.section-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.service-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 20rpx;
}

.service-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	min-height: 168rpx;
	padding: 24rpx 16rpx;
	border-radius: 20rpx;
	border: 2rpx solid #E8E8EC;
	background: #fff;
	box-sizing: border-box;
	transition: border-color 0.15s, background 0.15s;
}
.service-item--active {
	border-color: #7A59FF;
	background: #F0EBFF;
}

.service-icon-wrap {
	width: 76rpx;
	height: 76rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 22rpx;
	overflow: hidden;
	background: #F4F5F7;
	flex-shrink: 0;
}

.service-icon-img {
	width: 100%;
	height: 100%;
	display: block;
}

.service-icon-placeholder {
	width: 100%;
	height: 100%;
	background: #EDEEF2;
}

.service-icon-wrap--active {
	transform: translateY(-2rpx);
}

.service-label {
	font-size: 26rpx;
	color: #666;
	text-align: center;
	line-height: 1.35;
}
.service-label--active {
	color: #7A59FF;
	font-weight: 600;
}

.duration-wrap {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}

.duration-pill {
	height: var(--shell-tag-h);
	min-width: 140rpx;
	padding: 0 32rpx;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	border-radius: 999rpx;
	background: #fff;
	border: 2rpx solid #E8E8EC;
	box-sizing: border-box;
	font-size: 26rpx;
	color: #666;
}
.duration-pill--active {
	background: #F0EBFF;
	border-color: #7A59FF;
	color: #7A59FF;
	font-weight: 600;
}

.empty-tip {
	padding: 24rpx 8rpx;
}

.empty-tip-text {
	font-size: 26rpx;
	color: #999;
}

.input-wrap,
.textarea-wrap {
	width: 100%;
	background: #F0EBFF;
	border-radius: 20rpx;
	overflow: hidden;
	box-sizing: border-box;
}

.textarea-wrap {
	min-height: 200rpx;
}

.pay-bar {
	min-height: 120rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding-left: 32rpx;
	padding-right: 32rpx;
}

.pay-left {
	display: flex;
	flex-direction: column;
	justify-content: center;
	gap: 4rpx;
	min-width: 0;
	flex: 1;
}

.pay-label {
	font-size: 24rpx;
	color: #999;
	line-height: 1.2;
}

.pay-amount {
	display: flex;
	align-items: baseline;
	gap: 4rpx;
	line-height: 1.2;
	white-space: nowrap;
}

.pay-yen {
	font-size: 28rpx;
	font-weight: 600;
	color: #7A59FF;
}

.pay-num {
	font-size: 40rpx;
	font-weight: 700;
	color: #7A59FF;
}

.submit-btn {
	width: 280rpx;
	height: 80rpx;
	border-radius: 999rpx;
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 50%, #5A3AE0 100%);
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
	color: #fff;
	font-size: 30rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}
</style>
