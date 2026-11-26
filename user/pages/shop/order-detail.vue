<template>
	<view class="shell-page sub-page order-detail-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="订单详情"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<view class="nav-history-btn" @click="onHistory">
					<u-icon name="clock" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="订单详情"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<view class="nav-history-btn nav-history-btn--mp" @click="onHistory">
					<u-icon name="clock" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="订单详情"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<view class="nav-history-btn" @click="onHistory">
					<u-icon name="clock" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 订单状态横幅 -->
		<view class="status-banner">
			<view class="status-main">
				<view class="status-icon-wrap">
					<u-icon name="order" color="#fff" :size="24" />
				</view>
				<text class="status-text">{{ order.statusText }}</text>
			</view>
			<text class="status-no">订单编号：{{ order.orderNo }}</text>
		</view>

		<!-- 用户信息 -->
		<view class="shell-card customer-card">
			<image :src="order.customerAvatar || LOGO" class="customer-avatar" mode="aspectFill" />
			<view class="customer-body">
				<text class="customer-name">{{ order.customerName }}</text>
				<view class="customer-time">
					<u-icon name="clock" color="#999" :size="12" />
					<text class="customer-time-text">{{ order.orderTimeShort }}</text>
				</view>
			</view>
			<view class="chat-btn" @click="onChat">
				<u-icon name="chat-fill" color="#FF9500" :size="22" />
			</view>
		</view>

		<!-- 服务详情 -->
		<view class="shell-card service-card">
			<view class="section-head">
				<u-icon name="info-circle-fill" color="#7A59FF" :size="18" />
				<text class="section-title">服务详情</text>
			</view>
			<view class="service-grid">
				<view class="service-cell">
					<text class="cell-label">服务类型</text>
					<text class="cell-value">{{ order.serviceType }}</text>
				</view>
				<view class="service-cell">
					<text class="cell-label">服务时长</text>
					<text class="cell-value">{{ order.duration }}</text>
				</view>
			</view>
			<view class="amount-row">
				<text class="amount-label">订单金额</text>
				<text class="amount-value">¥ {{ order.amount }}</text>
			</view>
			<view class="note-block">
				<text class="note-label">订单备注</text>
				<text class="note-content">"{{ order.remark }}"</text>
			</view>
		</view>

		<!-- 订单进程 -->
		<view class="shell-card timeline-card">
			<view class="section-head">
				<u-icon name="map-fill" color="#7A59FF" :size="18" />
				<text class="section-title">订单进程</text>
			</view>
			<view class="timeline">
				<view
					v-for="(step, idx) in timelineSteps"
					:key="step.id"
					:class="['timeline-item', step.active && 'timeline-item--active', idx === timelineSteps.length - 1 && 'timeline-item--last']"
				>
					<view class="timeline-rail">
						<view :class="['timeline-dot', step.active && 'timeline-dot--active']" />
						<view v-if="idx < timelineSteps.length - 1" class="timeline-line" />
					</view>
					<view class="timeline-body">
						<text class="timeline-label">{{ step.label }}</text>
						<text :class="['timeline-value', step.active && 'timeline-value--active']">{{ step.value }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 底部操作栏：待接单双按钮 / 进行中联系用户 -->
		<view v-if="showActionBar" class="shell-fixed-bar action-bar">
			<template v-if="order.status === 'pending'">
				<u-button
					text="退款"
					plain
					color="#F56C6C"
					:customStyle="rejectBtnStyle"
					@click="onRefund"
				/>
				<u-button
					text="立即接单"
					color="#7A59FF"
					:customStyle="acceptBtnStyle"
					@click="onAccept"
				/>
			</template>
			<template v-else-if="order.status === 'in_progress'">
				<u-button
					text="退款"
					plain
					color="#F56C6C"
					:customStyle="rejectBtnStyle"
					@click="onRefund"
				/>
				<u-button
					text="完成订单"
					color="#7A59FF"
					:customStyle="acceptBtnStyle"
					@click="onComplete"
				/>
			</template>
			<template v-else-if="order.status === 'completed' || order.status === 'after_sales'">
				<u-button
					text="退款"
					plain
					color="#F56C6C"
					:customStyle="rejectBtnStyle"
					@click="onRefund"
				/>
				<u-button
					text="联系用户"
					color="#7A59FF"
					:customStyle="acceptBtnStyle"
					@click="onChat"
				/>
			</template>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { reactive, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { LOGO } from '@/common/shell-theme.js'
import { showAppModal } from '@/common/dialog.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import { loadShopOrderDetail, acceptShopOrder, rejectShopOrder, completeShopOrder, refundShopOrder } from '@/common/mock.js'

const order = reactive({
	id: '',
	orderNo: '',
	status: 'pending',
	statusText: '',
	customerName: '',
	customerAvatar: '',
	orderTimeShort: '',
	orderTimeFull: '',
	serviceType: '',
	duration: '',
	amount: '',
	remark: '',
	timelineHint: '',
	acceptedTime: '',
	completedTime: ''
})

const showActionBar = computed(() =>
	['pending', 'in_progress', 'completed', 'after_sales'].includes(order.status)
)

const timelineSteps = computed(() => {
	const steps = [
		{
			id: 'created',
			label: '下单时间',
			value: order.orderTimeFull,
			active: false
		}
	]
	if (order.acceptedTime) {
		steps.push({
			id: 'accepted',
			label: '接单时间',
			value: order.acceptedTime,
			active: false
		})
	}
	if (order.completedTime) {
		steps.push({
			id: 'completed',
			label: '完成时间',
			value: order.completedTime,
			active: false
		})
	}
	steps.push({
		id: 'current',
		label: '当前状态',
		value: `${order.statusText} (${order.timelineHint})`,
		active: true
	})
	return steps
})

const rejectBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '22px',
	fontSize: '14px',
	fontWeight: '500',
	borderWidth: '1px'
}

const acceptBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '22px',
	fontSize: '14px',
	fontWeight: '500',
	boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)'
}

const singleBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '22px',
	fontSize: '14px',
	fontWeight: '500',
	boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)'
}

function applyOrder(raw) {
	if (!raw) return
	Object.assign(order, {
		id: raw.id,
		orderNo: raw.orderNo,
		status: raw.status,
		statusText: raw.statusText,
		customerName: raw.customerName,
		customerAvatar: raw.customerAvatar || '',
		orderTimeShort: raw.orderTimeShort,
		orderTimeFull: raw.orderTimeFull,
		serviceType: raw.serviceType,
		duration: raw.duration,
		amount: raw.amount,
		remark: raw.remark,
		timelineHint: raw.timelineHint || '请尽快处理',
		acceptedTime: raw.acceptedTime || '',
		completedTime: raw.completedTime || ''
	})
}

async function refreshOrder(id) {
	const key = id || order.id || order.orderNo
	if (!key) return
	try {
		const fresh = await loadShopOrderDetail(key)
		if (fresh) applyOrder(fresh)
	} catch (e) {
		uni.showToast({ title: e?.message || '订单加载失败', icon: 'none' })
	}
}

onLoad((query) => {
	if (query?.id) order.id = query.id
	refreshOrder(query?.id)
})

onShow(() => {
	if (!ensurePageAccess('/pages/shop/order-detail')) return
	refreshOrder(order.id || order.orderNo)
})

function onHistory() {
	goPage('/pages/shop/order-list')
}

function onChat() {
	goPage(`/pages/chat/detail?orderId=${encodeURIComponent(order.id)}&role=shop&name=${encodeURIComponent(order.customerName)}`)
}

function onReject() {
	showAppModal({
		title: '拒绝订单',
		content: '确定要拒绝该订单吗？',
		success(res) {
			if (res.confirm) {
				rejectShopOrder(order.id || order.orderNo).then(() => {
					uni.showToast({ title: '已拒绝订单', icon: 'none' })
					setTimeout(() => goBackOrHome('/pages/shop/workbench'), 800)
				}).catch((e) => {
					uni.showToast({ title: e?.message || '拒单失败', icon: 'none' })
				})
			}
		}
	})
}

function onAccept() {
	acceptShopOrder(order.id || order.orderNo).then((mapped) => {
		if (mapped) applyOrder(mapped)
		uni.showToast({ title: '接单成功', icon: 'success' })
		setTimeout(() => {
			goPage(`/pages/chat/detail?orderId=${encodeURIComponent(order.id || order.orderNo)}&role=shop&name=${encodeURIComponent(order.customerName)}`)
		}, 800)
	}).catch((e) => {
		uni.showToast({ title: e?.message || '接单失败', icon: 'none' })
	})
}

function onComplete() {
	showAppModal({
		title: '完成订单',
		content: '确认本次服务已完成？',
		success(res) {
			if (!res.confirm) return
			completeShopOrder(order.id || order.orderNo).then((mapped) => {
				if (mapped) applyOrder(mapped)
				uni.showToast({ title: '订单已完成', icon: 'success' })
			}).catch((e) => {
				uni.showToast({ title: e?.message || '完成失败', icon: 'none' })
			})
		}
	})
}

function onRefund() {
	showAppModal({
		title: '退款',
		content: '确定退款该订单？金币将退回用户钱包。',
		success(res) {
			if (!res.confirm) return
			refundShopOrder(order.id || order.orderNo).then((mapped) => {
				if (mapped) applyOrder(mapped)
				uni.showToast({ title: '已退款', icon: 'success' })
			}).catch((e) => {
				uni.showToast({ title: e?.message || '退款失败', icon: 'none' })
			})
		}
	})
}
</script>

<style lang="scss" scoped>
.order-detail-page {
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.nav-history-btn {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	border: 2rpx solid rgba(122, 89, 255, 0.35);
	display: flex;
	align-items: center;
	justify-content: center;
	background: #fff;
}

.nav-history-btn--mp {
	margin-right: 12rpx;
}

.status-banner {
	margin: 16rpx 24rpx 0;
	padding: 36rpx 28rpx 32rpx;
	border-radius: 24rpx;
	background: linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%);
	box-shadow: 0 8rpx 28rpx rgba(112, 73, 246, 0.28);
	box-sizing: border-box;
}

.status-main {
	display: flex;
	align-items: center;
	gap: 16rpx;
	margin-bottom: 14rpx;
}

.status-icon-wrap {
	width: 56rpx;
	height: 56rpx;
	border-radius: 14rpx;
	background: rgba(255, 255, 255, 0.22);
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.status-text {
	font-size: 40rpx;
	font-weight: 700;
	color: #fff;
	line-height: 1.2;
}

.status-no {
	display: block;
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.88);
	padding-left: 72rpx;
	line-height: 1.4;
}

.customer-card {
	display: flex;
	align-items: center;
	gap: 20rpx;
	margin-top: 20rpx;
}

.customer-avatar {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	flex-shrink: 0;
	background: #f5f5f5;
}

.customer-body {
	flex: 1;
	min-width: 0;
}

.customer-name {
	display: block;
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 10rpx;
}

.customer-time {
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.customer-time-text {
	font-size: 24rpx;
	color: #999;
}

.chat-btn {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	background: #FFF0E0;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.section-head {
	display: flex;
	align-items: center;
	gap: 10rpx;
	margin-bottom: 24rpx;
}

.section-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #7A59FF;
}

.service-grid {
	display: flex;
	gap: 20rpx;
	margin-bottom: 0;
}

.service-cell {
	flex: 1;
	padding: 24rpx 20rpx;
	background: #F5F3FF;
	border-radius: 16rpx;
	box-sizing: border-box;
	min-height: 120rpx;
}

.cell-label {
	display: block;
	font-size: 24rpx;
	color: #999;
	margin-bottom: 12rpx;
}

.cell-value {
	display: block;
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.amount-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-top: 28rpx;
	margin-bottom: 24rpx;
	padding-top: 28rpx;
	border-top: 1rpx solid #F0F0F0;
}

.amount-label {
	font-size: 28rpx;
	color: #666;
}

.amount-value {
	font-size: 36rpx;
	font-weight: 700;
	color: #A66E44;
	white-space: nowrap;
}

.note-block {
	padding: 24rpx;
	background: #F5F3FF;
	border-radius: 16rpx;
}

.note-label {
	display: block;
	font-size: 24rpx;
	color: #999;
	margin-bottom: 12rpx;
}

.note-content {
	display: block;
	font-size: 28rpx;
	color: #666;
	line-height: 1.6;
}

.timeline {
	padding-top: 4rpx;
}

.timeline-item {
	display: flex;
	gap: 20rpx;
	min-height: 100rpx;
}

.timeline-item--last {
	min-height: auto;
}

.timeline-rail {
	display: flex;
	flex-direction: column;
	align-items: center;
	width: 28rpx;
	flex-shrink: 0;
}

.timeline-dot {
	width: 16rpx;
	height: 16rpx;
	border-radius: 50%;
	background: #D8CCFF;
	flex-shrink: 0;
	margin-top: 8rpx;
}

.timeline-dot--active {
	width: 24rpx;
	height: 24rpx;
	background: #7A59FF;
	margin-top: 4rpx;
	box-shadow: 0 0 0 6rpx rgba(122, 89, 255, 0.15);
}

.timeline-line {
	flex: 1;
	width: 2rpx;
	min-height: 52rpx;
	background: #C8D4FF;
	margin: 6rpx 0;
}

.timeline-body {
	flex: 1;
	padding-bottom: 32rpx;
}

.timeline-item--last .timeline-body {
	padding-bottom: 0;
}

.timeline-label {
	display: block;
	font-size: 24rpx;
	color: #999;
	margin-bottom: 8rpx;
}

.timeline-value {
	display: block;
	font-size: 28rpx;
	color: #333;
	line-height: 1.5;
}

.timeline-value--active {
	font-size: 30rpx;
	font-weight: 600;
	color: #7A59FF;
}

.action-bar {
	display: flex;
	align-items: center;
	gap: 20rpx;
}
</style>
