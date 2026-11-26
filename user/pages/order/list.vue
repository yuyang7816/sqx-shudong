<template>
	<view class="shell-page sub-page order-list-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="我的订单"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#FFFFFF"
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
			title="我的订单"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#FFFFFF"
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
			title="我的订单"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#FFFFFF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<view class="tabs-wrap">
			<u-tabs
				class="order-tabs"
				:list="tabList"
				:current="tabIdx"
				:scrollable="true"
				lineColor="#7A59FF"
				:lineWidth="40"
				:lineHeight="5"
				:activeStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '15px' }"
				:inactiveStyle="{ color: '#999', fontSize: '15px' }"
				:itemStyle="{ height: '44px', padding: '0 14px' }"
				@change="onTabChange"
			/>
		</view>

		<view v-if="orderList.length === 0 && !pager.loading" class="empty-state empty-state--list">
			<u-icon name="empty-order" color="#C8C9CC" :size="48" />
			<text class="empty-text">{{ listEmptyText }}</text>
		</view>

		<template v-for="item in orderList" :key="item.id">
			<view
				:class="['order-card', { 'order-card--cancelled': item.status === 'cancelled' }]"
				@click="onCardClick(item)"
			>
				<view class="order-head">
					<image
						:class="['order-avatar', { 'order-avatar--muted': item.status === 'cancelled' }]"
						:src="item.staffAvatar || LOGO"
						mode="aspectFill"
					/>
					<view class="order-user">
						<text :class="['order-name', { 'order-name--muted': item.status === 'cancelled' }]">{{ item.staff }}</text>
						<text :class="['order-service', { 'order-service--muted': item.status === 'cancelled' }]">{{ item.serviceLabel }}</text>
					</view>
					<view :class="['status-badge', `status-badge--${item.status}`]">
						<text class="status-badge-text">{{ item.statusText }}</text>
					</view>
				</view>

				<view v-if="item.status !== 'cancelled' && item.status !== 'refunded'" class="order-meta">
					<template v-if="item.status === 'completed'">
						<text class="meta-time">{{ item.completeTime }}</text>
						<text class="meta-price-muted">¥{{ item.price }}</text>
					</template>
					<template v-else-if="item.status === 'in_progress'">
						<text class="meta-price">¥{{ item.price }}</text>
						<view class="meta-countdown">
							<u-icon name="clock" color="#FF9500" :size="14" />
							<text class="meta-countdown-text">{{ item.countdown }}</text>
						</view>
					</template>
					<template v-else>
						<text class="meta-price">¥{{ item.price }}</text>
						<text class="meta-order-no">{{ item.orderNo }}</text>
					</template>
				</view>
				<view v-else class="order-meta">
					<text class="meta-price-muted">¥{{ item.price }}</text>
					<text class="meta-order-no">{{ item.orderNo }}</text>
				</view>

				<view class="order-actions" @click.stop>
					<template v-if="item.status === 'pending'">
						<view class="action-btn-wrap">
							<u-button
								text="取消订单"
								plain
								hairline
								color="#7A59FF"
								:customStyle="outlinePurpleBtnStyle"
								@click="onCancel(item)"
							/>
						</view>
						<view class="action-btn-wrap">
							<u-button
								text="查看详情"
								color="#7A59FF"
								:customStyle="primaryBtnStyle"
								@click="onDetail(item)"
							/>
						</view>
					</template>
					<template v-else-if="item.status === 'in_progress'">
						<view class="action-btn-wrap">
							<view class="contact-btn" @click="onContact(item)">
								<u-icon name="chat" color="#7A59FF" :size="16" />
								<text class="contact-btn-text">联系对方</text>
							</view>
						</view>
						<view class="action-btn-wrap">
							<u-button
								text="确认完成"
								color="#7A59FF"
								:customStyle="primaryBtnStyle"
								@click="onComplete(item)"
							/>
						</view>
					</template>
					<template v-else-if="item.status === 'completed'">
						<view class="action-btn-wrap">
							<u-button
								text="查看详情"
								plain
								hairline
								color="#999999"
								:customStyle="outlineGrayBtnStyle"
								@click="onDetail(item)"
							/>
						</view>
						<view class="action-btn-wrap">
						<u-button
							:text="item.evaluated ? '查看评价' : '立即评价'"
							color="#FF9500"
							:customStyle="orangeBtnStyle"
							@click="onEvaluate(item)"
						/>
						</view>
					</template>
					<template v-else-if="item.status === 'cancelled' || item.status === 'refunded'">
						<view class="action-btn-wrap">
							<u-button
								text="查看详情"
								plain
								hairline
								color="#999999"
								:customStyle="outlineGrayBtnStyle"
								@click="onDetail(item)"
							/>
						</view>
						<view v-if="item.status === 'cancelled'" class="action-btn-wrap">
							<u-button
								text="重新下单"
								plain
								hairline
								color="#7A59FF"
								:customStyle="outlinePurpleBtnStyle"
								@click="onReorder(item)"
							/>
						</view>
					</template>
				</view>
			</view>

			<view v-if="item.showDividerAfter && showDividerInList" class="list-divider" />
		</template>

		<view v-if="orderList.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { ref, computed, reactive, onMounted, onUnmounted } from 'vue'
import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import { showAppModal } from '@/common/dialog.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import { fetchUserOrderListPage, updateUserOrderStatus, completeUserOrder } from '@/common/mock.js'
import { createListPager } from '@/common/list-page.js'

const tabList = [
	{ name: '全部' },
	{ name: '待接单' },
	{ name: '进行中' },
	{ name: '已完成' },
	{ name: '已退款' },
	{ name: '已取消' }
]

const tabIdx = ref(0)
const orderList = ref([])
const pager = reactive(createListPager())
let countdownTimer = null

const statusMap = ['all', 'pending', 'in_progress', 'completed', 'refunded', 'cancelled']

function formatCountdown(secs) {
	const h = Math.floor(secs / 3600)
	const m = Math.floor((secs % 3600) / 60)
	const s = secs % 60
	return [h, m, s].map(n => String(n).padStart(2, '0')).join(':')
}

function startCountdownTimer() {
	if (countdownTimer) return
	countdownTimer = setInterval(() => {
		orderList.value = orderList.value.map(o => {
			if (o.status !== 'in_progress' || o.countdownSecs == null) return o
			const next = Math.max(0, o.countdownSecs - 1)
			return { ...o, countdownSecs: next, countdown: formatCountdown(next) }
		})
	}, 1000)
}

const showDividerInList = computed(() => tabIdx.value === 0)

const listEmptyText = computed(() => {
	const key = statusMap[tabIdx.value]
	const map = {
		all: '暂无订单',
		pending: '暂无待接单订单',
		in_progress: '暂无进行中订单',
		completed: '暂无已完成订单',
		refunded: '暂无已退款订单',
		cancelled: '暂无已取消订单'
	}
	return map[key] || '暂无订单'
})

async function loadOrders({ reset = false } = {}) {
	if (pager.loading) return
	if (!reset && !pager.hasMore) return
	pager.loading = true
	try {
		const page = reset ? 1 : pager.page
		const result = await fetchUserOrderListPage({
			page,
			limit: pager.limit,
			status: statusMap[tabIdx.value],
			reset
		})
		orderList.value = reset ? result.list : orderList.value.concat(result.list)
		pager.page = result.page + 1
		pager.total = result.total
		pager.hasMore = result.hasMore
	} finally {
		pager.loading = false
		pager.refreshing = false
		uni.stopPullDownRefresh()
	}
}

const outlinePurpleBtnStyle = {
	width: '100%',
	height: '32px',
	borderRadius: '16px',
	fontSize: '12px',
	fontWeight: '500',
	borderColor: '#7A59FF',
	color: '#7A59FF',
	backgroundColor: '#FFFFFF',
	margin: '0'
}

const outlineGrayBtnStyle = {
	width: '100%',
	height: '32px',
	borderRadius: '16px',
	fontSize: '12px',
	fontWeight: '500',
	borderColor: '#E0E0E0',
	color: '#666666',
	backgroundColor: '#FFFFFF',
	margin: '0'
}

const primaryBtnStyle = {
	width: '100%',
	height: '32px',
	borderRadius: '16px',
	fontSize: '12px',
	fontWeight: '500',
	background: 'linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%)',
	border: 'none',
	boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)',
	margin: '0'
}

const orangeBtnStyle = {
	width: '100%',
	height: '32px',
	borderRadius: '16px',
	fontSize: '12px',
	fontWeight: '500',
	background: 'linear-gradient(135deg, #FF9500 0%, #FFB340 100%)',
	border: 'none',
	margin: '0'
}

onLoad((query) => {
	if (query?.tab) {
		const idx = statusMap.indexOf(query.tab)
		if (idx >= 0) tabIdx.value = idx
	}
})

onShow(async () => {
	if (!ensurePageAccess('/pages/order/list')) return
	await loadOrders({ reset: true })
})

onPullDownRefresh(async () => {
	pager.refreshing = true
	await loadOrders({ reset: true })
})

onReachBottom(async () => {
	await loadOrders({ reset: false })
})

onMounted(() => {
	startCountdownTimer()
})

onUnmounted(() => {
	if (countdownTimer) {
		clearInterval(countdownTimer)
		countdownTimer = null
	}
})

function onTabChange(e) {
	tabIdx.value = typeof e === 'number' ? e : e.index
	loadOrders({ reset: true })
}

function onCardClick(item) {
	onDetail(item)
}

function onDetail(item) {
	const q = [
		`id=${encodeURIComponent(item.id)}`,
		`orderNo=${encodeURIComponent(item.orderNo)}`,
		`status=${encodeURIComponent(item.status)}`
	].join('&')
	goPage(`/pages/order/detail?${q}`)
}

function onCancel(item) {
	showAppModal({
		title: '取消订单',
		content: `确定要取消订单 ${item.orderNo} 吗？`,
		success(res) {
			if (res.confirm) {
				updateUserOrderStatus(item.orderNo, 'cancelled', '已取消')
				loadOrders({ reset: true })
				uni.showToast({ title: '订单已取消', icon: 'none' })
			}
		}
	})
}

function onContact(item) {
	const q = [
		`orderId=${encodeURIComponent(item.orderNo)}`,
		'role=user',
		`staffId=${encodeURIComponent(item.staffId || '')}`,
		`name=${encodeURIComponent(item.staff)}`,
		`service=${encodeURIComponent(item.serviceLabel)}`
	].join('&')
	goPage(`/pages/chat/detail?${q}`)
}

function onComplete(item) {
	showAppModal({
		title: '确认完成',
		content: `确认订单 ${item.orderNo} 已完成？`,
		success(res) {
			if (!res.confirm) return
			completeUserOrder(item.orderNo || item.id).then(() => {
				loadOrders({ reset: true })
				uni.showToast({ title: '订单已完成', icon: 'success' })
			}).catch((e) => {
				uni.showToast({ title: e?.message || '完成失败', icon: 'none' })
			})
		}
	})
}

function onEvaluate(item) {
	if (item.evaluated) {
		goPage('/pages/evaluation/center')
		return
	}
	const q = [
		`orderId=${encodeURIComponent(item.orderNo)}`,
		`staffName=${encodeURIComponent(item.staff)}`,
		`service=${encodeURIComponent(item.serviceLabel)}`
	].join('&')
	goPage(`/pages/evaluation/submit?${q}`)
}

function onReorder(item) {
	const q = [
		`staffName=${encodeURIComponent(item.staff)}`,
		`staffId=${encodeURIComponent(item.staffId || '')}`,
		`service=${encodeURIComponent(item.service)}`,
		`duration=${encodeURIComponent(item.duration)}`,
		`price=${encodeURIComponent(item.price)}`
	].join('&')
	goPage(`/pages/order/create?${q}`)
}
</script>

<style lang="scss" scoped>
.order-list-page {
	min-height: 100vh;
	background: #F5F7FF;
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
	box-sizing: border-box;
}

.tabs-wrap {
	background: #fff;
	margin: 0;
	padding: 0 4rpx;
	border-bottom: 1rpx solid #EEEEF2;
}

.order-card {
	background: #fff;
	border-radius: 24rpx;
	margin: 20rpx 24rpx 0;
	padding: 28rpx 28rpx 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.08);
	box-sizing: border-box;
}

.order-head {
	position: relative;
	display: flex;
	align-items: center;
	gap: 20rpx;
	margin-bottom: 28rpx;
	padding-right: 128rpx;
}

.order-avatar {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	flex-shrink: 0;
}

.order-user {
	flex: 1;
	min-width: 0;
}

.order-name {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	display: block;
	line-height: 1.4;
}

.order-service {
	font-size: 24rpx;
	color: #999;
	display: block;
	margin-top: 6rpx;
	line-height: 1.3;
}

.status-badge {
	position: absolute;
	top: 0;
	right: 0;
	padding: 0 20rpx;
	height: 44rpx;
	border-radius: 999rpx;
	flex-shrink: 0;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.status-badge--pending {
	background: #FFF4E8;
}

.status-badge--pending .status-badge-text {
	color: #FF9500;
}

.status-badge--in_progress {
	background: #EDE9FF;
}

.status-badge--in_progress .status-badge-text {
	color: #7A59FF;
}

.status-badge--completed {
	background: #F5F5F5;
}

.status-badge--completed .status-badge-text {
	color: #999;
}

.status-badge--refunded {
	background: #FFEEEE;
}

.status-badge--refunded .status-badge-text {
	color: #F56C6C;
}

.status-badge--cancelled {
	background: #FFEEEE;
}

.status-badge--cancelled .status-badge-text {
	color: #FF6B6B;
}

.status-badge-text {
	font-size: 22rpx;
	font-weight: 500;
	line-height: 1;
	display: block;
}

.order-card--cancelled {
	opacity: 0.92;
}

.order-avatar--muted {
	opacity: 0.55;
}

.order-name--muted {
	color: #999;
}

.order-service--muted {
	color: #CCC;
}

.order-meta {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 28rpx;
	gap: 24rpx;
}

.meta-price {
	font-size: 40rpx;
	font-weight: 700;
	color: #7A59FF;
	line-height: 1;
	flex-shrink: 0;
}

.meta-order-no {
	font-size: 24rpx;
	font-weight: 500;
	color: #999;
	line-height: 1.2;
	text-align: right;
}

.meta-time,
.meta-price-muted {
	font-size: 24rpx;
	font-weight: 500;
	color: #999;
	line-height: 1.2;
}

.meta-price-muted {
	text-align: right;
}

.meta-countdown {
	display: flex;
	align-items: center;
	gap: 6rpx;
	flex-shrink: 0;
}

.meta-countdown-text {
	font-size: 28rpx;
	font-weight: 600;
	color: #FF9500;
	line-height: 1;
}

.order-actions {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.action-btn-wrap {
	flex: 1;
	min-width: 0;
}

.contact-btn {
	width: 100%;
	height: 72rpx;
	border-radius: 36rpx;
	border: 1rpx solid #7A59FF;
	background: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
	box-sizing: border-box;
	padding: 0 16rpx;
}

.contact-btn-text {
	font-size: 28rpx;
	color: #7A59FF;
	font-weight: 600;
	line-height: 1;
}

.list-divider {
	height: 12rpx;
	margin: 28rpx 24rpx 0;
	border-radius: 999rpx;
	background: linear-gradient(90deg, #7A59FF 0%, #9B7FFF 50%, #7A59FF 100%);
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 48rpx 24rpx 64rpx;
	gap: 16rpx;
}

.empty-state--list {
	padding: 120rpx 24rpx;
}

.empty-text {
	font-size: 26rpx;
	color: #C8C9CC;
}

.load-more-tip {
	text-align: center;
	color: #B0B0B0;
	font-size: 24rpx;
	padding: 16rpx 0 32rpx;
}
</style>
