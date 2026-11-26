<template>
	<view class="shell-page sub-page message-center-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="消息中心"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome(homeUrl)"
			bgColor="#FFFFFF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="onBellClick" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="消息中心"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome(homeUrl)"
			bgColor="#FFFFFF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="onBellClick" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="消息中心"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome(homeUrl)"
			bgColor="#FFFFFF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="onBellClick" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 分类入口 · 白底区块 -->
		<view class="header-block">
			<view class="category-row">
				<view
					v-for="cat in categories"
					:key="cat.type"
					class="category-item"
					@click="onCategoryClick(cat)"
				>
					<view class="category-icon-wrap" :style="{ background: cat.bgColor }">
						<u-icon :name="cat.icon" :color="cat.iconColor" :size="22" />
						<view v-if="cat.unreadCount > 0" class="cat-badge">
							<text class="cat-badge-text">{{ cat.unreadCount > 99 ? '99+' : cat.unreadCount }}</text>
						</view>
					</view>
					<text class="category-label">{{ cat.label }}</text>
				</view>
			</view>
			<view v-if="unreadTotal > 0" class="read-all-row">
				<view class="read-all-btn" :class="markingAll && 'read-all-btn--disabled'" @click="onMarkAllRead">
					<text class="read-all-text">{{ markingAll ? '处理中...' : '全部已读' }}</text>
				</view>
			</view>
		</view>

		<!-- 消息列表 · 灰底区块 -->
		<view class="list-section">
			<view
				v-for="item in messageList"
				:key="item.id"
				class="msg-card"
				@click="onMessageClick(item)"
			>
				<view class="msg-left">
					<view v-if="item.type === 'chat'" class="avatar-wrap">
						<image class="msg-avatar" :src="item.avatar || LOGO" mode="aspectFill" />
						<view v-if="item.unread" class="unread-dot" />
					</view>
					<view v-else class="type-icon-wrap" :style="{ background: item.iconBg }">
						<u-icon :name="item.icon" :color="item.iconColor" :size="22" />
						<view v-if="item.unread" class="unread-dot" />
					</view>
				</view>
				<view class="msg-body">
					<view class="msg-top">
						<text class="msg-title">{{ item.title }}</text>
						<text class="msg-time">{{ item.time }}</text>
					</view>
					<text class="msg-preview">{{ item.preview }}</text>
				</view>
			</view>

			<view v-if="messageList.length === 0 && !listLoading" class="empty-tip">
				<text class="empty-tip-text">暂无消息</text>
			</view>
			<view v-else-if="messageList.length" class="load-status">
				<text class="load-status-text">{{ hasMore ? (listLoading ? '加载中...' : '上拉加载更多') : '没有更多了' }}</text>
			</view>

			<!-- 底部装饰 -->
			<view class="footer-deco">
				<view class="deco-stars">
					<u-icon class="deco-star deco-star--sm" name="star-fill" color="#D8D8E0" :size="12" />
					<u-icon class="deco-star deco-star--lg" name="star-fill" color="#C8C9CC" :size="18" />
					<u-icon class="deco-star deco-star--md" name="star-fill" color="#D8D8E0" :size="14" />
				</view>
				<text class="footer-text">在这里开启你的治愈社交之旅</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { computed, onUnmounted, reactive, ref } from 'vue'
import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	getCachedMessageCategories,
	getCachedMessageUnreadTotal,
	getMessageFeed,
	loadMessageCenter,
	markAllMessagesRead,
	onMessageUnreadUpdated,
	resolveMessageItemRoute
} from '@/common/mock.js'

const PAGE_SIZE = 15
const categories = ref(getCachedMessageCategories('user'))
const messageList = ref([])
const homeUrl = ref('/pages/confession/index')
const markingAll = ref(false)
const unreadTotal = ref(getCachedMessageUnreadTotal('user'))
const listLoading = ref(false)
const hasMore = ref(true)
const pager = reactive({ page: 1 })

const hasUnread = computed(() => unreadTotal.value > 0)

function applyCategoryUnread(list, total) {
	if (Array.isArray(list) && list.length) {
		categories.value = list
	}
	if (total != null) {
		unreadTotal.value = Number(total) || 0
	} else if (Array.isArray(list)) {
		unreadTotal.value = list.reduce((sum, c) => sum + (Number(c.unreadCount) || 0), 0)
	}
}

const offMessageUnread = onMessageUnreadUpdated((data) => {
	applyCategoryUnread(data?.categories, data?.unreadTotal)
})
onUnmounted(() => {
	offMessageUnread && offMessageUnread()
})

async function reloadHeader() {
	const data = await loadMessageCenter('user', { force: true })
	categories.value = (data.categories && data.categories.length)
		? data.categories
		: getCachedMessageCategories('user')
	unreadTotal.value = data.unreadTotal != null
		? Number(data.unreadTotal) || 0
		: categories.value.reduce((sum, c) => sum + (Number(c.unreadCount) || 0), 0)
}

async function loadFeed({ reset = false } = {}) {
	if (listLoading.value) return
	if (!reset && !hasMore.value) return
	listLoading.value = true
	try {
		const page = reset ? 1 : pager.page
		const result = await getMessageFeed(page, PAGE_SIZE)
		const list = result.list || []
		messageList.value = reset ? list : messageList.value.concat(list)
		pager.page = page + 1
		hasMore.value = !!result.hasMore
	} finally {
		listLoading.value = false
		uni.stopPullDownRefresh()
	}
}

async function reloadCenter() {
	await reloadHeader()
	await loadFeed({ reset: true })
}

onLoad(async (query) => {
	homeUrl.value = query?.from === 'shop' ? '/pages/shop/workbench' : '/pages/confession/index'
	applyCategoryUnread(getCachedMessageCategories('user'), getCachedMessageUnreadTotal('user'))
	await reloadCenter()
})

onShow(async () => {
	if (!ensurePageAccess('/pages/message/center')) return
	await reloadCenter()
})

onPullDownRefresh(async () => {
	await reloadCenter()
})

onReachBottom(async () => {
	await loadFeed({ reset: false })
})

function onBellClick() {
	uni.pageScrollTo({ scrollTop: 0, duration: 300 })
}

function onCategoryClick(cat) {
	const from = homeUrl.value.includes('/shop/') ? '&from=shop' : ''
	goPage(`/pages/message/category?type=${cat.type}${from}`)
}

async function onMarkAllRead() {
	if (markingAll.value || !hasUnread.value) return
	markingAll.value = true
	try {
		await markAllMessagesRead('user')
		messageList.value = messageList.value.map((m) => ({ ...m, unread: false }))
		categories.value = categories.value.map((c) => ({ ...c, unreadCount: 0 }))
		unreadTotal.value = 0
		uni.showToast({ title: '已全部标为已读', icon: 'none' })
	} catch (e) {
		uni.showToast({ title: e?.message || '操作失败', icon: 'none' })
	} finally {
		markingAll.value = false
	}
}

function onMessageClick(item) {
	const route = resolveMessageItemRoute(item, 'user')
	if (item.unread) item.unread = false
	if (route) {
		goPage(route)
		return
	}
	if (item.type === 'eval') {
		goPage(item.linkRoute || '/pages/evaluation/center')
		return
	}
	const from = homeUrl.value.includes('/shop/') ? '&from=shop' : ''
	goPage(`/pages/message/category?type=${item.type}${from}`)
}
</script>

<style lang="scss" scoped>
.message-center-page {
	min-height: 100vh;
	background: #F8F8F8;
	box-sizing: border-box;
}

.header-block {
	background: #fff;
}

.category-row {
	display: flex;
	align-items: flex-start;
	justify-content: space-around;
	padding: 32rpx 24rpx 20rpx;
}

.category-item {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 16rpx;
	flex: 1;
}

.category-icon-wrap {
	position: relative;
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.cat-badge {
	position: absolute;
	top: -4rpx;
	right: -8rpx;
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

.cat-badge-text {
	font-size: 18rpx;
	line-height: 1;
	color: #fff;
	font-weight: 600;
}

.category-label {
	font-size: 24rpx;
	color: #333;
	line-height: 1.2;
	text-align: center;
}

.read-all-row {
	display: flex;
	justify-content: flex-end;
	padding: 0 28rpx 20rpx;
}

.read-all-btn {
	padding: 8rpx 4rpx;
}

.read-all-btn--disabled {
	opacity: 0.5;
}

.read-all-text {
	font-size: 26rpx;
	color: #7A59FF;
	line-height: 1.2;
}

.list-section {
	padding: 24rpx 0 calc(48rpx + env(safe-area-inset-bottom));
}

.empty-tip,
.load-status {
	padding: 24rpx 0 8rpx;
	display: flex;
	justify-content: center;
}

.empty-tip-text,
.load-status-text {
	font-size: 24rpx;
	color: #C8C9CC;
}

.msg-card {
	display: flex;
	align-items: center;
	gap: 24rpx;
	background: #fff;
	border-radius: 24rpx;
	margin: 0 24rpx 20rpx;
	padding: 28rpx 24rpx;
	box-shadow: 0 2rpx 16rpx rgba(0, 0, 0, 0.04);
	box-sizing: border-box;
}

.msg-left {
	flex-shrink: 0;
}

.avatar-wrap,
.type-icon-wrap {
	position: relative;
	width: 88rpx;
	height: 88rpx;
}

.msg-avatar {
	width: 88rpx;
	height: 88rpx;
	border-radius: 50%;
}

.unread-dot {
	position: absolute;
	top: 2rpx;
	right: 2rpx;
	width: 16rpx;
	height: 16rpx;
	background: #FF3B30;
	border-radius: 50%;
	border: 2rpx solid #fff;
	box-sizing: border-box;
}

.type-icon-wrap {
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
}

.msg-body {
	flex: 1;
	min-width: 0;
}

.msg-top {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 16rpx;
	margin-bottom: 8rpx;
}

.msg-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
	flex: 1;
	min-width: 0;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.msg-time {
	font-size: 24rpx;
	color: #999;
	line-height: 1.4;
	flex-shrink: 0;
	white-space: nowrap;
}

.msg-preview {
	font-size: 26rpx;
	color: #999;
	line-height: 1.5;
	display: block;
	white-space: normal;
	word-break: break-word;
}

.footer-deco {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 72rpx 24rpx 32rpx;
	gap: 20rpx;
}

.deco-stars {
	display: flex;
	align-items: flex-end;
	justify-content: center;
	gap: 8rpx;
	height: 36rpx;
}

.deco-star--sm {
	transform: translateY(4rpx);
}

.deco-star--lg {
	transform: translateY(-2rpx);
}

.deco-star--md {
	transform: translateY(2rpx);
}

.footer-text {
	font-size: 26rpx;
	color: #C8C9CC;
	line-height: 1.4;
	text-align: center;
}
</style>
