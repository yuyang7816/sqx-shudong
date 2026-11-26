<template>
	<view class="shell-page sub-page favorite-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="我的收藏"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="我的收藏"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="我的收藏"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<view v-if="!pager.loading && favoriteList.length === 0" class="empty-wrap">
			<!-- TODO: replace placeholder image -->
			<image class="empty-logo" :src="LOGO" mode="aspectFit" />
			<text class="empty-text">还没有收藏的店员</text>
			<view class="empty-btn" @click="onDiscover">去发现有趣的灵魂</view>
		</view>

		<view
			v-for="item in favoriteList"
			:key="item.id"
			:class="[
				'fav-card',
				{ 'fav-card--featured': item.variant === 'featured' },
				{ 'fav-card--offline': !item.online }
			]"
			@click="onCardClick(item)"
		>
			<view class="fav-body">
				<view :class="['avatar-wrap', { 'avatar-wrap--square': item.variant === 'featured' }]">
					<image class="fav-avatar" :src="item.avatar || LOGO" mode="aspectFill" />
					<view :class="['status-dot', item.online ? 'status-dot--online' : 'status-dot--offline']" />
					<view v-if="item.variant === 'featured'" class="avatar-badge">
						<u-icon name="star-fill" color="#A66E44" :size="10" />
					</view>
				</view>

				<view class="fav-info">
					<view class="name-row">
						<text :class="['fav-name', { 'fav-name--brand': item.variant === 'featured' }]">{{ item.name }}</text>
					</view>
					<text :class="['fav-status', item.online ? 'fav-status--online' : 'fav-status--offline']">
						{{ item.statusText || (item.online ? '在线' : '离线') }}
					</text>
					<text v-if="item.quote" class="fav-quote">{{ item.quote }}</text>
					<view class="tag-wrap">
						<view
							v-for="tag in item.tags"
							:key="tag.label"
							:class="['fav-tag', `fav-tag--${tag.type}`]"
						>{{ tag.label }}</view>
					</view>
				</view>

				<view :class="['level-badge', `level-badge--${item.levelType}`]">{{ item.level }}</view>
			</view>

			<view class="fav-actions" @click.stop>
				<view class="action-primary">
					<u-button
						:text="item.online ? '立即下单' : '离线中'"
						:color="item.online ? (item.actionStyle === 'brown' ? '#A66E44' : '#7A59FF') : '#E8E8E8'"
						:customStyle="getPrimaryBtnStyle(item)"
						@click="onOrder(item)"
					/>
				</view>
				<view class="action-secondary">
					<u-button
						text="取消收藏"
						plain
						hairline
						color="#999999"
						:customStyle="secondaryBtnStyle"
						@click="onUnfavorite(item)"
					/>
				</view>
			</view>
		</view>

		<view v-if="favoriteList.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>

		<view v-if="favoriteList.length > 0" class="footer-tip" @click="onDiscover">
			<text class="footer-tip-text">想要寻找更多有趣的灵魂？</text>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import { fetchFavoriteListPage, toggleFavoriteStaff } from '@/common/mock.js'
import { createListPager } from '@/common/list-page.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }

const BTN_H = '36px'

const secondaryBtnStyle = {
	width: '100%',
	height: BTN_H,
	borderRadius: '18px',
	fontSize: '14px',
	fontWeight: '500',
	borderColor: '#E0E0E0',
	color: '#666666',
	backgroundColor: '#FFFFFF',
	margin: '0',
	padding: '0'
}

const favoriteList = ref([])
const pager = reactive(createListPager())

async function loadFavorites({ reset = false } = {}) {
	if (pager.loading) return
	if (!reset && !pager.hasMore) return
	pager.loading = true
	try {
		const page = reset ? 1 : pager.page
		const result = await fetchFavoriteListPage({
			page,
			limit: pager.limit,
			reset
		})
		favoriteList.value = reset ? result.list : favoriteList.value.concat(result.list)
		pager.page = result.page + 1
		pager.total = result.total
		pager.hasMore = result.hasMore
	} finally {
		pager.loading = false
		pager.refreshing = false
		uni.stopPullDownRefresh()
	}
}

onShow(async () => {
	if (!ensurePageAccess('/pages/favorite/index')) return
	await loadFavorites({ reset: true })
})

onPullDownRefresh(async () => {
	pager.refreshing = true
	await loadFavorites({ reset: true })
})

onReachBottom(async () => {
	await loadFavorites({ reset: false })
})

function getPrimaryBtnStyle(item) {
	const base = {
		width: '100%',
		height: BTN_H,
		borderRadius: '18px',
		fontSize: '15px',
		fontWeight: '600',
		margin: '0',
		padding: '0'
	}
	if (!item.online) {
		return {
			...base,
			color: '#666666',
			backgroundColor: '#E8E8E8',
			border: 'none'
		}
	}
	if (item.actionStyle === 'brown') {
		return {
			...base,
			background: 'linear-gradient(135deg, #8B6914 0%, #A66E44 100%)',
			border: 'none',
			boxShadow: '0 4px 12px rgba(166, 110, 68, 0.35)'
		}
	}
	return {
		...base,
		background: 'linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%)',
		border: 'none',
		boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)'
	}
}

function buildStaffQuery(item) {
	const q = [`id=${item.staffId}`, `name=${encodeURIComponent(item.name)}`]
	if (item.staffName) {
		q.push(`staffName=${encodeURIComponent(item.staffName)}`)
	}
	return q.join('&')
}

function onCardClick(item) {
	goPage(`/pages/staff/detail?${buildStaffQuery(item)}`)
}

function onOrder(item) {
	if (!item.online) return
	goPage(
		`/pages/order/create?staffId=${item.staffId}&staffName=${encodeURIComponent(item.staffName || item.name)}&name=${encodeURIComponent(item.name)}`
	)
}

function onUnfavorite(item) {
	toggleFavoriteStaff({ staffId: item.staffId, id: item.staffId, name: item.name })
	loadFavorites({ reset: true })
	uni.showToast({ title: '已取消收藏', icon: 'none' })
}

function onDiscover() {
	goPage('/pages/staff/index', 'switchTab')
}
</script>

<style lang="scss" scoped>
.favorite-page {
	background: linear-gradient(180deg, #EDE8FF 0%, #F5F7FF 160rpx, #F5F7FF 100%);
	padding-top: 24rpx;
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}

.empty-wrap {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 120rpx 48rpx 80rpx;
}

.empty-logo {
	width: 120rpx;
	height: 120rpx;
	opacity: 0.45;
	margin-bottom: 32rpx;
}

.empty-text {
	font-size: 28rpx;
	color: #999;
	margin-bottom: 40rpx;
}

.empty-btn {
	height: 72rpx;
	padding: 0 48rpx;
	border-radius: 36rpx;
	background: linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%);
	color: #fff;
	font-size: 28rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.35);
}

.fav-card {
	background: #fff;
	border-radius: 24rpx;
	margin: 0 24rpx 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	overflow: hidden;
}

.fav-card--featured {
	border: 2rpx solid #7A59FF;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.12);
}

.fav-card--offline {
	background: #FAFAFA;
	box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.04);

	.fav-avatar {
		opacity: 0.72;
	}

	.fav-actions {
		background: #F5F5F7;
		border-top-color: #EBEBEB;
	}
}

.fav-body {
	display: flex;
	align-items: flex-start;
	gap: 20rpx;
	padding: 28rpx 28rpx 24rpx;
	position: relative;
}

.avatar-wrap {
	position: relative;
	flex-shrink: 0;
}

.fav-avatar {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	background: #f5f5f5;
	display: block;
}

.avatar-wrap--square .fav-avatar {
	width: 112rpx;
	height: 112rpx;
	border-radius: 20rpx;
}

.status-dot {
	position: absolute;
	right: 2rpx;
	bottom: 2rpx;
	width: 20rpx;
	height: 20rpx;
	border-radius: 50%;
	border: 3rpx solid #fff;
	box-sizing: border-box;
}

.status-dot--online {
	background: #19BE6B;
}

.status-dot--offline {
	background: #C8C9CC;
}

.avatar-badge {
	position: absolute;
	top: -6rpx;
	right: -6rpx;
	width: 32rpx;
	height: 32rpx;
	border-radius: 50%;
	background: #FFF4E8;
	border: 2rpx solid #A66E44;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.fav-info {
	flex: 1;
	min-width: 0;
	padding-right: 120rpx;
}

.name-row {
	display: flex;
	align-items: center;
	margin-bottom: 4rpx;
}

.fav-name {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
}

.fav-name--brand {
	color: #7A59FF;
}

.fav-status {
	font-size: 24rpx;
	display: block;
	margin-bottom: 8rpx;
}

.fav-status--online {
	color: #19BE6B;
}

.fav-status--offline {
	color: #999;
}

.fav-quote {
	display: block;
	font-size: 24rpx;
	color: #999;
	font-style: italic;
	margin-bottom: 12rpx;
	line-height: 1.5;
}

.tag-wrap {
	display: flex;
	flex-wrap: wrap;
	gap: 12rpx;
	margin-top: 4rpx;
}

.fav-tag {
	display: inline-flex;
	align-items: center;
	height: 40rpx;
	padding: 0 16rpx;
	border-radius: 8rpx;
	font-size: 22rpx;
	box-sizing: border-box;
}

.fav-tag--purple {
	background: #F0EBFF;
	color: #7A59FF;
}

.fav-tag--blue {
	background: #E8F4FF;
	color: #4A90E2;
}

.fav-tag--tan {
	background: #FFF8F0;
	color: #A66E44;
	border: 1rpx solid #E8D5C4;
}

.level-badge {
	position: absolute;
	top: 28rpx;
	right: 28rpx;
	height: 40rpx;
	padding: 0 16rpx;
	border-radius: 999rpx;
	font-size: 22rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
	white-space: nowrap;
}

.level-badge--gold {
	background: #FFF4E8;
	color: #A66E44;
}

.level-badge--silver {
	background: #F0F0F0;
	color: #999;
}

.level-badge--diamond {
	background: #5A3AE0;
	color: #fff;
}

.level-badge--vibrant {
	background: #F0EBFF;
	color: #7A59FF;
}

.fav-actions {
	display: flex;
	align-items: center;
	gap: 16rpx;
	padding: 20rpx 28rpx 24rpx;
	background: #FAFAFC;
	border-top: 1rpx solid #F0F0F0;
}

.action-primary {
	flex: 1;
	min-width: 0;
	display: flex;
	align-items: center;
}

.action-secondary {
	flex: 0 0 168rpx;
	width: 168rpx;
	display: flex;
	align-items: center;
}

.action-secondary--icon {
	flex: 0 0 72rpx;
	width: 72rpx;
}

.heart-btn {
	width: 100%;
	height: 72rpx;
	border-radius: 18rpx;
	border: 1rpx solid #E0E0E0;
	background: #fff;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.footer-tip {
	padding: 32rpx 24rpx 48rpx;
	text-align: center;
}

.footer-tip-text {
	font-size: 26rpx;
	color: #999;
}

.load-more-tip {
	text-align: center;
	color: #B0B0B0;
	font-size: 24rpx;
	padding: 8rpx 0 16rpx;
}
</style>
