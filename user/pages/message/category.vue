<template>
	<view class="shell-page sub-page message-category-page">
		<!-- #ifdef H5 -->
		<u-navbar
			:title="pageTitle"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome(homeUrl)"
			bgColor="#FFFFFF"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			:title="pageTitle"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome(homeUrl)"
			bgColor="#FFFFFF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			:title="pageTitle"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome(homeUrl)"
			bgColor="#FFFFFF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->

		<view class="list-section">
			<view
				v-for="item in messageList"
				:key="item.id"
				class="msg-card"
				@click="onItemClick(item)"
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

			<view v-if="messageList.length === 0 && !listLoading" class="empty-state">
				<u-icon name="chat" color="#C8C9CC" :size="48" />
				<text class="empty-text">暂无消息</text>
			</view>

			<view v-else-if="messageList.length" class="load-status">
				<text class="load-status-text">{{ hasMore ? (listLoading ? '加载中...' : '上拉加载更多') : '没有更多了' }}</text>
			</view>

			<view v-if="messageList.length" class="footer-deco">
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
import { ref, computed, reactive } from 'vue'
import { onLoad, onShow, onHide, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	messageCategories,
	loadMessageListByType,
	markMessageCategoryRead,
	refreshMessageUnreadBadge,
	resolveMessageItemRoute
} from '@/common/mock.js'

const PAGE_SIZE = 15
const typeLabels = Object.fromEntries(messageCategories.map(c => [c.type, c.label]))
const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }

const currentType = ref('chat')
const homeUrl = ref('/pages/confession/index')
const messageList = ref([])
const viewedUnread = ref(false)
const listLoading = ref(false)
const hasMore = ref(true)
const pager = reactive({ page: 1 })

const pageTitle = computed(() => typeLabels[currentType.value] || '消息分类')

async function loadList({ reset = false } = {}) {
	if (listLoading.value) return
	if (!reset && !hasMore.value) return
	listLoading.value = true
	try {
		const page = reset ? 1 : pager.page
		const result = await loadMessageListByType(currentType.value, 'user', {
			force: reset,
			page,
			limit: PAGE_SIZE
		})
		const list = Array.isArray(result) ? result : (result.list || [])
		messageList.value = reset ? list : messageList.value.concat(list)
		pager.page = page + 1
		hasMore.value = Array.isArray(result) ? false : !!result.hasMore
		if (reset) {
			viewedUnread.value = messageList.value.some((m) => m.unread)
		}
	} finally {
		listLoading.value = false
		uni.stopPullDownRefresh()
	}
}

async function flushCategoryRead() {
	if (!viewedUnread.value || currentType.value === 'chat') return
	viewedUnread.value = false
	await markMessageCategoryRead(currentType.value, 'user')
	messageList.value = messageList.value.map((m) => ({ ...m, unread: false }))
	await refreshMessageUnreadBadge('user')
}

onLoad(async (query) => {
	homeUrl.value = query?.from === 'shop' ? '/pages/shop/workbench' : '/pages/confession/index'
	if (query?.type && typeLabels[query.type]) {
		currentType.value = query.type
	}
	await loadList({ reset: true })
})

onShow(async () => {
	if (!ensurePageAccess('/pages/message/category')) return
	await loadList({ reset: true })
})

onHide(() => {
	flushCategoryRead()
})

onPullDownRefresh(async () => {
	await loadList({ reset: true })
})

onReachBottom(async () => {
	await loadList({ reset: false })
})

function onItemClick(item) {
	const route = resolveMessageItemRoute(item, 'user')
	if (item.unread) item.unread = false
	if (route) {
		goPage(route)
		return
	}
	uni.showToast({ title: item.preview, icon: 'none' })
}
</script>

<style lang="scss" scoped>
.message-category-page {
	min-height: 100vh;
	background: #F8F8F8;
	box-sizing: border-box;
}

.list-section {
	padding: 24rpx 0 calc(48rpx + env(safe-area-inset-bottom));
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
	display: flex;
	flex-direction: column;
	justify-content: center;
	min-height: 88rpx;
}

.msg-top {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 16rpx;
	margin-bottom: 10rpx;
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

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 120rpx 24rpx;
	gap: 16rpx;
}

.empty-text {
	font-size: 26rpx;
	color: #C8C9CC;
}

.load-status {
	padding: 16rpx 0 8rpx;
	display: flex;
	justify-content: center;
}

.load-status-text {
	font-size: 24rpx;
	color: #C8C9CC;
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
