<template>
	<view class="shell-page sub-page order-detail-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="订单详情"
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
			title="订单详情"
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
			title="订单详情"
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

		<!-- 订单状态卡 -->
		<view class="shell-card status-card">
			<view class="status-top">
				<view class="order-no-row">
					<view class="barcode-icon">
						<view v-for="n in 4" :key="n" class="barcode-bar" />
					</view>
					<text class="order-no">{{ order.orderNo }}</text>
				</view>
				<view :class="['status-tag', `status-tag--${order.status}`]">
					<text class="status-tag-text">{{ order.statusText }}</text>
				</view>
			</view>
			<text class="status-title">{{ order.title }}</text>
		</view>

		<!-- 匹配店员 -->
		<view class="section-label">匹配店员</view>
		<view class="shell-card staff-card" @click="onStaffProfile">
			<view class="staff-avatar-wrap">
				<image :src="order.staffAvatar || LOGO" class="staff-avatar" mode="aspectFill" />
				<view v-if="order.staffOnline" class="online-dot" />
			</view>
			<view class="staff-body">
				<view class="staff-name-row">
					<text class="staff-name">{{ order.staffName }}</text>
					<view v-if="order.staffBadge" class="staff-badge">
						<text class="staff-badge-text">{{ order.staffBadge }}</text>
					</view>
				</view>
				<text class="staff-skills">擅长：{{ order.staffSkills || '暂无' }}</text>
			</view>
			<view v-if="canContact" class="chat-btn" @click.stop="onContact">
				<u-icon name="chat" color="#7A59FF" :size="22" />
			</view>
		</view>

		<!-- 服务明细 -->
		<view class="section-label">服务明细</view>
		<view class="shell-card detail-card">
			<view class="detail-row">
				<text class="detail-label">服务类型</text>
				<text class="detail-value">{{ order.serviceType }}</text>
			</view>
			<view class="detail-row">
				<text class="detail-label">服务时长</text>
				<text class="detail-value">{{ order.duration }}</text>
			</view>
			<view class="detail-row">
				<text class="detail-label">下单时间</text>
				<text class="detail-value detail-value--bold">{{ order.orderTime }}</text>
			</view>
			<view class="detail-row">
				<text class="detail-label">备注</text>
				<text class="detail-value detail-value--remark">{{ order.remark || '无' }}</text>
			</view>
			<view class="detail-divider" />
			<view class="amount-row">
				<text class="amount-label">实付金额</text>
				<view class="amount-value-wrap">
					<text class="amount-currency">¥</text>
					<text class="amount-num">{{ order.amount }}</text>
				</view>
			</view>
		</view>

		<!-- 退款/状态提示 -->
		<text v-if="order.notice" class="notice-text">{{ order.notice }}</text>

		<!-- 底部操作栏 -->
		<view v-if="showActionBar" class="shell-fixed-bar action-bar">
			<template v-if="order.status === 'pending'">
				<u-button
					text="取消订单"
					plain
					hairline
					color="#999999"
					:customStyle="pendingCancelBtnStyle"
					@click="onCancel"
				/>
				<u-button
					v-if="canContact"
					text="联系对方"
					color="#7A59FF"
					:customStyle="contactBtnStyle"
					@click="onContact"
				/>
			</template>
			<template v-else-if="order.status === 'in_progress'">
				<u-button
					v-if="canContact"
					text="联系对方"
					plain
					hairline
					color="#7A59FF"
					:customStyle="cancelBtnStyle"
					@click="onContact"
				/>
				<u-button
					text="确认完成"
					color="#7A59FF"
					:customStyle="contactBtnStyle"
					@click="onComplete"
				/>
			</template>
			<u-button
				v-else-if="order.status === 'completed'"
				:text="completeActionText"
				color="#7A59FF"
				:customStyle="singleBtnStyle"
				@click="onEvaluate"
			/>
			<u-button
				v-else-if="order.status === 'cancelled'"
				text="再次下单"
				color="#7A59FF"
				:customStyle="singleBtnStyle"
				@click="onReorder"
			/>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { reactive, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import { showAppModal } from '@/common/dialog.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	loadUserOrderDetail,
	updateUserOrderStatus,
	completeUserOrder
} from '@/common/mock.js'

const order = reactive({
	id: '',
	orderNo: '',
	status: 'pending',
	statusText: '',
	evaluated: false,
	title: '',
	staffId: '',
	staffName: '',
	staffAvatar: '',
	staffBadge: '',
	staffSkills: '',
	staffOnline: false,
	serviceType: '',
	duration: '',
	orderTime: '',
	amount: '',
	remark: '',
	notice: '',
	payType: ''
})

const showActionBar = computed(() =>
	['pending', 'in_progress', 'completed', 'cancelled'].includes(order.status)
)

/** 盲盒待匹配等尚未归属店员时不可联系对方 */
const canContact = computed(() => !!order.staffId)

const completeActionText = computed(() => (order.evaluated ? '查看评价' : '立即评价'))

const cancelBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '22px',
	fontSize: '14px',
	fontWeight: '500',
	borderColor: '#E0E0E0',
	color: '#333333',
	backgroundColor: '#FFFFFF',
	margin: '0'
}

/** 仅「取消订单」时显式 width:100%，避免部分端上 flex:1 未撑满 */
const pendingCancelBtnStyle = computed(() =>
	canContact.value ? cancelBtnStyle : { ...cancelBtnStyle, width: '100%' }
)

const contactBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '22px',
	fontSize: '14px',
	fontWeight: '500',
	background: 'linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%)',
	border: 'none',
	boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)',
	margin: '0'
}

const singleBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '22px',
	fontSize: '14px',
	fontWeight: '500',
	background: 'linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%)',
	border: 'none',
	boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)',
	margin: '0'
}

function applyOrder(raw) {
	if (!raw) return
	Object.assign(order, raw)
}

async function refreshOrder(id) {
	const key = id || order.orderNo || order.id
	if (!key) return
	try {
		const fresh = await loadUserOrderDetail(key)
		if (fresh) applyOrder(fresh)
	} catch (e) {
		uni.showToast({ title: e?.message || '订单加载失败', icon: 'none' })
	}
}

onLoad((query) => {
	if (query?.id) {
		order.id = query.id
		order.orderNo = query.id
	}
	refreshOrder(query?.id)
})

onShow(() => {
	if (!ensurePageAccess('/pages/order/detail')) return
	refreshOrder(order.orderNo || order.id)
})

function onStaffProfile() {
	if (!order.staffId) return
	goPage(`/pages/staff/detail?id=${encodeURIComponent(order.staffId)}`)
}

function onContact() {
	if (!canContact.value) {
		uni.showToast({ title: '暂无匹配店员', icon: 'none' })
		return
	}
	goPage(`/pages/chat/detail?orderId=${encodeURIComponent(order.orderNo)}&role=user&staffId=${encodeURIComponent(order.staffId || '')}&name=${encodeURIComponent(order.staffName)}`)
}

function onEvaluate() {
	const q = [
		`orderId=${encodeURIComponent(order.orderNo)}`,
		`staffName=${encodeURIComponent(order.staffName)}`,
		`service=${encodeURIComponent(order.serviceType)}`
	].join('&')
	if (order.evaluated) {
		goPage('/pages/evaluation/center')
		return
	}
	goPage(`/pages/evaluation/submit?${q}`)
}

function onReorder() {
	goPage(`/pages/order/create?staffId=${encodeURIComponent(order.staffId || 's2')}&staffName=${encodeURIComponent(order.staffName)}`)
}

function onCancel() {
	showAppModal({
		title: '取消订单',
		content: '确定要取消该订单吗？',
		success(res) {
			if (res.confirm) {
				applyOrder(updateUserOrderStatus(order.orderNo, 'cancelled', '已取消'))
				uni.showToast({ title: '订单已取消', icon: 'none' })
			}
		}
	})
}

function onComplete() {
	showAppModal({
		title: '确认完成',
		content: '确认本次服务已完成？完成后可进行评价。',
		success(res) {
			if (!res.confirm) return
			completeUserOrder(order.orderNo || order.id).then((fresh) => {
				if (fresh) applyOrder(fresh)
				uni.showToast({ title: '订单已完成', icon: 'success' })
			}).catch((e) => {
				uni.showToast({ title: e?.message || '完成失败', icon: 'none' })
			})
		}
	})
}
</script>

<style lang="scss" scoped>
.order-detail-page {
	--shell-section-gap: 32rpx;
	--shell-card-gap: 24rpx;
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.status-card {
	margin-top: 8rpx;
	padding: 32rpx 28rpx;
}

.status-top {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 20rpx;
}

.order-no-row {
	display: flex;
	align-items: center;
	gap: 12rpx;
	min-width: 0;
}

.barcode-icon {
	display: flex;
	align-items: flex-end;
	gap: 4rpx;
	height: 28rpx;
	flex-shrink: 0;
}

.barcode-bar {
	width: 4rpx;
	background: #999;
	border-radius: 2rpx;

	&:nth-child(1) { height: 20rpx; }
	&:nth-child(2) { height: 28rpx; }
	&:nth-child(3) { height: 16rpx; }
	&:nth-child(4) { height: 24rpx; }
}

.order-no {
	font-size: 24rpx;
	color: #999;
	line-height: 1.4;
}

.status-tag {
	flex-shrink: 0;
	padding: 0 22rpx;
	height: 48rpx;
	border-radius: 12rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.status-tag--pending {
	background: #FFF0E0;
}

.status-tag--pending .status-tag-text {
	color: #FF9500;
}

.status-tag--in_progress {
	background: #F0EBFF;
}

.status-tag--in_progress .status-tag-text {
	color: #7A59FF;
}

.status-tag--completed {
	background: #E8F8F0;
}

.status-tag--completed .status-tag-text {
	color: #19BE6B;
}

.status-tag--cancelled {
	background: #F5F5F5;
}

.status-tag--cancelled .status-tag-text {
	color: #909399;
}

.status-tag-text {
	font-size: 24rpx;
	font-weight: 500;
	line-height: 1;
	display: block;
}

.status-title {
	display: block;
	font-size: 34rpx;
	font-weight: 700;
	color: #333;
	line-height: 1.4;
}

.section-label {
	margin: var(--shell-section-gap) 24rpx 12rpx;
	font-size: 26rpx;
	color: #999;
	line-height: 1.4;
}

.status-card + .section-label {
	margin-top: 16rpx;
}

.staff-card {
	display: flex;
	align-items: center;
	gap: 24rpx;
	margin-top: 0;
	padding: 28rpx 24rpx;
}

.staff-avatar-wrap {
	position: relative;
	flex-shrink: 0;
}

.staff-avatar {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	background: #f5f5f5;
}

.online-dot {
	position: absolute;
	right: 4rpx;
	bottom: 4rpx;
	width: 20rpx;
	height: 20rpx;
	background: #19BE6B;
	border-radius: 50%;
	border: 3rpx solid #fff;
}

.staff-body {
	flex: 1;
	min-width: 0;
}

.staff-name-row {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 10rpx;
	flex-wrap: wrap;
}

.staff-name {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
}

.staff-badge {
	padding: 4rpx 14rpx;
	background: #F0EBFF;
	border-radius: 8rpx;
}

.staff-badge-text {
	font-size: 22rpx;
	color: #7A59FF;
	font-weight: 500;
}

.staff-skills {
	display: block;
	font-size: 24rpx;
	color: #999;
	line-height: 1.5;
}

.chat-btn {
	width: 80rpx;
	height: 80rpx;
	border-radius: 20rpx;
	background: #fff;
	border: 2rpx solid rgba(122, 89, 255, 0.35);
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.detail-card {
	margin-top: 0;
	padding: 8rpx 28rpx 28rpx;
}

.detail-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 22rpx 0;
	border-bottom: 1rpx solid #F0F0F5;

	&:last-of-type {
		border-bottom: none;
	}
}

.detail-label {
	font-size: 28rpx;
	color: #666;
}

.detail-value {
	font-size: 28rpx;
	color: #333;
}

.detail-value--bold {
	font-weight: 600;
}

.detail-value--remark {
	max-width: 65%;
	text-align: right;
	line-height: 1.4;
	word-break: break-all;
}

.detail-divider {
	height: 0;
	border-top: 2rpx dashed #E0E0E8;
	margin: 8rpx 0 24rpx;
}

.amount-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding-top: 4rpx;
}

.amount-label {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
}

.amount-value-wrap {
	display: flex;
	align-items: baseline;
	gap: 4rpx;
	white-space: nowrap;
}

.amount-currency {
	font-size: 28rpx;
	font-weight: 600;
	color: #A66E44;
	line-height: 1;
}

.amount-num {
	font-size: 40rpx;
	font-weight: 700;
	color: #A66E44;
	line-height: 1;
}

.notice-text {
	display: block;
	margin: var(--shell-section-gap) 40rpx 24rpx;
	font-size: 24rpx;
	color: #999;
	text-align: center;
	line-height: 1.65;
}

.action-bar {
	display: flex;
	align-items: center;
	gap: 24rpx;
}
</style>
