<template>
	<view class="shell-page sub-page workbench-page">
		<!-- #ifdef MP-WEIXIN || APP-PLUS -->
		<u-status-bar bgColor="#F5F7FF" />
		<!-- #endif -->

		<!-- 店员信息 + 接单开关 -->
		<view class="profile-header" :style="headerStyle">
			<view class="avatar-wrap">
				<!-- TODO: replace placeholder image -->
				<image class="wb-avatar" :src="profile.avatar" mode="aspectFill" />
				<view v-if="profile.acceptOrder" class="online-dot" />
			</view>
			<view class="wb-info">
				<text class="wb-name">{{ profile.name }}</text>
				<text :class="['wb-status', !profile.acceptOrder && 'wb-status--off']">
					● {{ profile.acceptOrder ? profile.statusText : '暂停接单' }}
				</text>
			</view>
			<view class="switch-wrap">
				<text class="switch-label">接单开关</text>
				<u-switch
					v-model="profile.acceptOrder"
					activeColor="#19BE6B"
					inactiveColor="#E5E5E5"
					:size="22"
					@change="onAcceptSwitch"
				/>
			</view>
		</view>

		<!-- 今日统计双卡 -->
		<view class="today-row">
			<view class="today-card">
				<text class="today-label">今日接单</text>
				<view class="today-value-row">
					<text class="today-num">{{ profile.todayOrders }}</text>
					<text class="today-unit">单</text>
				</view>
			</view>
			<view class="today-card">
				<text class="today-label">今日收益</text>
				<view class="today-value-row today-value-row--earnings">
					<text class="today-currency">¥</text>
					<text class="today-earnings">{{ profile.todayEarnings }}</text>
				</view>
			</view>
		</view>

		<!-- 核心看板 -->
		<view class="shell-card dashboard-card" @click="onDashboardClick">
			<view class="dash-head">
				<text class="dash-title">核心看板</text>
				<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
			</view>
			<view class="dash-grid">
				<view v-for="d in dashItems" :key="d.label" class="dash-cell">
					<text class="dash-label">{{ d.label }}</text>
					<text class="dash-val">{{ d.val }}</text>
				</view>
			</view>
		</view>

		<!-- 待接订单通知 -->
		<view v-if="pendingCount > 0" class="notify-banner" @click="onNotifyClick">
			<view class="notify-icon-wrap">
				<u-icon name="bell-fill" color="#A66E44" :size="18" />
			</view>
			<view class="notify-content">
				<text class="notify-title">您有 {{ pendingCount }} 个新订单待接</text>
				<text class="notify-sub">请尽快处理以免客户流失</text>
			</view>
			<view class="notify-btn" @click.stop="onNotifyClick">
				<text class="notify-btn-text">去处理</text>
			</view>
		</view>

		<!-- 功能入口 3×2 -->
		<view class="menu-grid">
			<view
				v-for="m in menuGrid"
				:key="m.label"
				class="menu-cell"
				@click="onMenuClick(m)"
			>
				<view class="menu-icon" :style="{ background: m.bg }">
					<u-icon :name="m.icon" :color="m.color" :size="22" />
					<view v-if="m.badge > 0" class="menu-badge">
						<text class="menu-badge-text">{{ m.badge > 99 ? '99+' : m.badge }}</text>
					</view>
				</view>
				<text class="menu-label">{{ m.label }}</text>
			</view>
		</view>

		<!-- 返回用户端 -->
		<view class="return-bar" @click="onReturnUser">
			<view class="return-icon">
				<u-icon name="arrow-leftward" color="#666" :size="14" />
				<u-icon name="arrow-rightward" color="#666" :size="14" />
			</view>
			<text class="return-text">返回用户端</text>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import { goPage } from '@/common/nav.js'
import {
	shopWorkbenchProfile,
	shopDashboardStats,
	refreshShopWorkbenchSnapshot,
	saveShopAcceptOrder,
	refreshShopDashboard,
	refreshMessageUnreadBadge
} from '@/common/mock.js'

const profile = ref({ ...shopWorkbenchProfile })
const dashItems = ref(shopDashboardStats.map((d) => ({ ...d })))
const pendingCount = ref(0)
const headerStyle = ref({})
const messageUnread = ref(0)

const menuGrid = computed(() => [
	{ label: '订单管理', icon: 'order', color: '#7A59FF', bg: '#F0EBFF', route: "/pages/shop/order-list", badge: 0 },
	{ label: '我的收益', icon: 'rmb-circle', color: '#A66E44', bg: '#FFF4E8', route: "/pages/shop/earnings", badge: 0 },
	{ label: '收益排行榜', icon: 'integral-fill', color: '#E6A23C', bg: '#FFF8E6', route: "/pages/shop/earnings-rank", badge: 0 },
	{ label: '收到的表白', icon: 'heart-fill', color: '#FF6B9D', bg: '#FFEEEE', route: "/pages/shop/confessions", badge: 0 },
	{ label: '资料设置', icon: 'edit-pen', color: '#5B8C9A', bg: '#EEF5F7', route: "/pages/shop/profile-settings", badge: 0 },
	{ label: '消息中心', icon: 'chat', color: '#FF6B9D', bg: '#FFEEEE', route: "/pages/message/center?from=shop", badge: messageUnread.value },
	{ label: '评价中心', icon: 'star-fill', color: '#FFB800', bg: '#FFF8E6', route: "/pages/evaluation/center?role=shop", badge: 0 },
	{ label: '接单设置', icon: 'setting', color: '#909399', bg: '#F5F5F5', route: "/pages/shop/order-settings", badge: 0 }
])

// #ifdef MP-WEIXIN
try {
	const menu = uni.getMenuButtonBoundingClientRect()
	const sys = uni.getSystemInfoSync()
	headerStyle.value = {
		paddingRight: `${sys.windowWidth - menu.left + 6}px`
	}
} catch (e) {
	/* ignore */
}
// #endif

function applyWorkbenchSnapshot() {
	const snap = refreshShopWorkbenchSnapshot()
	profile.value = { ...snap.profile }
	dashItems.value = shopDashboardStats.map((d) => ({ ...d }))
	pendingCount.value = snap.pendingCount
}

onShow(() => {
	if (!ensurePageAccess('/pages/shop/workbench')) return
	// 每次进入工作台都重新拉看板，保证统计为最新
	refreshShopDashboard().finally(() => {
		applyWorkbenchSnapshot()
	})
	refreshMessageUnreadBadge('user').then((data) => {
		messageUnread.value = data.unreadTotal || 0
	}).catch(() => {})
})

function onAcceptSwitch(val) {
	const on = typeof val === 'boolean' ? val : profile.value.acceptOrder
	const prev = !on
	profile.value.acceptOrder = on
	profile.value.statusText = on ? '在线中' : '暂停接单'
	saveShopAcceptOrder(on).then(() => {
		uni.showToast({
			title: on ? '已开启接单' : '已暂停接单',
			icon: 'none'
		})
	}).catch(() => {
		profile.value.acceptOrder = prev
		profile.value.statusText = prev ? '在线中' : '暂停接单'
	})
	console.log('shopAcceptSwitch', { acceptOrder: on, staffName: profile.value.name })
}

function onDashboardClick() {
	console.log('shopDashboardOpen', { stats: dashItems })
	goPage('/pages/shop/dashboard')
}

function onNotifyClick() {
	console.log('shopPendingOrders', { count: pendingCount.value, tab: 'pending' })
	goPage(`${"/pages/shop/order-list"}?tab=pending`)
}

function onMenuClick(item) {
	console.log('shopMenuNav', { label: item.label, route: item.route })
	goPage(item.route)
}

function onReturnUser() {
	console.log('shopReturnUser', { from: 'workbench', to: "/pages/profile/index" })
	goPage('/pages/profile/index', 'switchTab')
}
</script>

<style lang="scss" scoped>
.workbench-page {
	padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
}

.profile-header {
	display: flex;
	align-items: center;
	padding: 24rpx 24rpx 20rpx;
	gap: 20rpx;
	/* #ifdef H5 */
	padding-top: calc(24rpx + env(safe-area-inset-top));
	/* #endif */
}

.avatar-wrap {
	position: relative;
	flex-shrink: 0;
}

.wb-avatar {
	width: 100rpx;
	height: 100rpx;
	border-radius: 50%;
}

.online-dot {
	position: absolute;
	right: 2rpx;
	bottom: 2rpx;
	width: 22rpx;
	height: 22rpx;
	background: #19BE6B;
	border-radius: 50%;
	border: 4rpx solid #F5F7FF;
}

.wb-info {
	flex: 1;
	min-width: 0;
}

.wb-name {
	font-size: 36rpx;
	font-weight: 600;
	color: #333;
	display: block;
	line-height: 1.3;
}

.wb-status {
	font-size: 24rpx;
	color: #19BE6B;
	display: block;
	margin-top: 8rpx;
	line-height: 1.2;
}

.wb-status--off {
	color: #999;
}

.switch-wrap {
	display: flex;
	flex-direction: row;
	align-items: center;
	gap: 12rpx;
	flex-shrink: 0;
}

.switch-label {
	font-size: 24rpx;
	color: #999;
	white-space: nowrap;
}

.today-row {
	display: flex;
	gap: 16rpx;
	padding: 0 24rpx;
	margin-bottom: 20rpx;
}

.today-card {
	flex: 1;
	background: #fff;
	border-radius: 24rpx;
	padding: 24rpx 20rpx 28rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	min-height: 140rpx;
	box-sizing: border-box;
}

.today-label {
	font-size: 24rpx;
	color: #999;
	display: block;
	margin-bottom: 16rpx;
}

.today-value-row {
	display: flex;
	align-items: baseline;
	gap: 4rpx;
}

.today-value-row--earnings {
	gap: 6rpx;
}

.today-num {
	font-size: 52rpx;
	font-weight: 700;
	color: #333;
	line-height: 1;
}

.today-unit {
	font-size: 26rpx;
	color: #666;
	font-weight: 500;
}

.today-currency {
	font-size: 32rpx;
	font-weight: 700;
	color: #7A59FF;
	line-height: 1;
}

.today-earnings {
	font-size: 44rpx;
	font-weight: 700;
	color: #7A59FF;
	line-height: 1;
}

.dashboard-card {
	margin-top: 0;
	margin-bottom: 20rpx;
}

.dash-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 24rpx;
}

.dash-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.dash-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 28rpx 16rpx;
}

.dash-cell {
	text-align: center;
}

.dash-label {
	font-size: 22rpx;
	color: #999;
	display: block;
	margin-bottom: 10rpx;
}

.dash-val {
	font-size: 34rpx;
	font-weight: 700;
	color: #333;
	display: block;
	line-height: 1.2;
}

.notify-banner {
	display: flex;
	align-items: center;
	margin: 0 24rpx 20rpx;
	padding: 22rpx 20rpx;
	background: #FFF4E8;
	border-radius: 20rpx;
	gap: 16rpx;
}

.notify-icon-wrap {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	background: rgba(166, 110, 68, 0.12);
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.notify-content {
	flex: 1;
	min-width: 0;
}

.notify-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	display: block;
	line-height: 1.35;
}

.notify-sub {
	font-size: 22rpx;
	color: #A66E44;
	display: block;
	margin-top: 8rpx;
	line-height: 1.3;
}

.notify-btn {
	flex-shrink: 0;
	background: #A66E44;
	border-radius: 999rpx;
	padding: 14rpx 32rpx;
}

.notify-btn-text {
	font-size: 24rpx;
	color: #fff;
	font-weight: 500;
}

.menu-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 16rpx;
	padding: 0 24rpx;
	margin-bottom: 20rpx;
}

.menu-cell {
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx 12rpx 24rpx;
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 14rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.menu-icon {
	position: relative;
	width: 72rpx;
	height: 72rpx;
	border-radius: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.menu-badge {
	position: absolute;
	top: -8rpx;
	right: -10rpx;
	min-width: 32rpx;
	height: 32rpx;
	padding: 0 8rpx;
	border-radius: 999rpx;
	background: #FF3B30;
	border: 2rpx solid #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.menu-badge-text {
	font-size: 18rpx;
	line-height: 1;
	color: #fff;
	font-weight: 600;
}

.menu-label {
	font-size: 24rpx;
	color: #333;
	text-align: center;
	line-height: 1.3;
}

.return-bar {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	margin: 0 24rpx 32rpx;
	padding: 28rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.return-icon {
	display: flex;
	align-items: center;
	gap: 2rpx;
}

.return-text {
	font-size: 28rpx;
	color: #666;
}
</style>
