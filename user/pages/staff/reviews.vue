<template>
	<view class="shell-page sub-page staff-reviews-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="全部评价"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/staff/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="全部评价"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/staff/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="全部评价"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/staff/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->

		<view v-if="summary.total > 0" class="review-summary">
			<text class="review-summary-score">{{ summary.score }}</text>
			<view class="review-summary-meta">
				<u-rate
					:modelValue="summary.scoreRounded"
					readonly
					activeColor="#FFB800"
					inactiveColor="#E8E8E8"
					:size="16"
					:gutter="2"
				/>
				<text class="review-summary-hint">{{ staffName ? `${staffName} · 共${summary.total}条` : `共${summary.total}条` }}</text>
			</view>
		</view>

		<view v-if="!pager.loading && reviewList.length === 0" class="review-empty">
			<text class="review-empty-text">暂无评价</text>
		</view>

		<view v-for="item in reviewList" :key="item.id" class="public-review-card">
			<view class="public-review-head">
				<image class="public-review-avatar" :src="item.avatar || LOGO" mode="aspectFill" />
				<view class="public-review-user">
					<text class="public-review-name">{{ item.userName || '神秘用户' }}</text>
					<text class="public-review-time">{{ item.time }}</text>
				</view>
				<u-rate
					:modelValue="item.rating"
					readonly
					activeColor="#E8A317"
					inactiveColor="#E8E8E8"
					:size="12"
					:gutter="2"
				/>
			</view>
			<text class="public-review-content">{{ item.content }}</text>
			<view v-if="item.images && item.images.length" class="public-review-images">
				<image
					v-for="(img, imgIdx) in item.images"
					:key="`${item.id}_${imgIdx}`"
					class="public-review-img"
					:src="img"
					mode="aspectFill"
					@click="onPreviewReviewImages(item.images, imgIdx)"
				/>
			</view>
			<text v-if="item.orderInfo" class="public-review-order">服务：{{ item.orderInfo }}</text>
			<view v-if="item.merchantReply" class="public-merchant-reply">
				<text class="public-merchant-label">店员回复</text>
				<text class="public-merchant-text">{{ item.merchantReply }}</text>
			</view>
		</view>

		<view v-if="reviewList.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue'
	import { onLoad, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
	import { LOGO } from '@/common/shell-theme.js'
	import { fetchStaffPublicReviewsPage, getStaffPublicReviewSummary } from '@/common/mock.js'
	import { createListPager } from '@/common/list-page.js'
	import { goBackOrHome } from '@/common/nav.js'

	const staffId = ref('')
	const staffName = ref('')
	const reviewList = ref([])
	const pager = reactive(createListPager())
	const summary = ref({
		score: '0.0',
		scoreRounded: 0,
		total: 0,
		goodCount: 0,
		mediumCount: 0
	})

	async function loadSummary() {
		if (!staffId.value) return
		try {
			const data = await getStaffPublicReviewSummary(staffId.value)
			if (data) summary.value = data
		} catch (e) {
			console.warn('[staff-reviews] summary', e?.message || e)
		}
	}

	async function loadList({ reset = false } = {}) {
		if (!staffId.value || pager.loading) return
		if (!reset && !pager.hasMore) return
		pager.loading = true
		try {
			const page = reset ? 1 : pager.page
			const result = await fetchStaffPublicReviewsPage({
				staffId: staffId.value,
				page,
				limit: pager.limit,
				filter: 'all',
				reset
			})
			reviewList.value = reset ? result.list : reviewList.value.concat(result.list)
			pager.page = result.page + 1
			pager.total = result.total
			pager.hasMore = result.hasMore
			if (result.total) {
				summary.value = { ...summary.value, total: result.total }
			}
		} catch (e) {
			console.warn('[staff-reviews] list', e?.message || e)
			if (reset) reviewList.value = []
		} finally {
			pager.loading = false
			pager.refreshing = false
			uni.stopPullDownRefresh()
		}
	}

	onLoad((query) => {
		staffId.value = query?.id || ''
		staffName.value = query?.name ? decodeURIComponent(query.name) : ''
		loadSummary()
		loadList({ reset: true })
	})

	onPullDownRefresh(async () => {
		pager.refreshing = true
		await Promise.all([loadSummary(), loadList({ reset: true })])
	})

	onReachBottom(async () => {
		await loadList({ reset: false })
	})

	function onPreviewReviewImages(urls, idx) {
		const list = (urls || []).filter(Boolean)
		if (!list.length) return
		uni.previewImage({
			urls: list,
			current: list[idx] || list[0]
		})
	}
</script>

<style lang="scss" scoped>
	.staff-reviews-page {
		min-height: 100vh;
		background: #F5F7FF;
		padding: 8rpx 32rpx calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.review-summary {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-bottom: 16rpx;
		padding: 24rpx 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
		box-sizing: border-box;
	}

	.review-summary-score {
		font-size: 56rpx;
		font-weight: 700;
		color: #333;
		line-height: 1;
	}

	.review-summary-meta {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.review-summary-hint {
		font-size: 22rpx;
		color: #999;
	}

	.review-empty {
		padding: 80rpx 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-sizing: border-box;
	}

	.review-empty-text {
		font-size: 26rpx;
		color: #999;
		line-height: 1.5;
		text-align: center;
		display: block;
	}

	.public-review-card {
		margin-bottom: 16rpx;
		padding: 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
		box-sizing: border-box;
	}

	.public-review-head {
		display: flex;
		align-items: flex-start;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}

	.public-review-avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		flex-shrink: 0;
		background: #F5F5F5;
	}

	.public-review-user {
		flex: 1;
		min-width: 0;
	}

	.public-review-name {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #333;
		line-height: 1.3;
	}

	.public-review-time {
		display: block;
		margin-top: 6rpx;
		font-size: 22rpx;
		color: #999;
	}

	.public-review-content {
		display: block;
		font-size: 28rpx;
		color: #333;
		line-height: 1.6;
	}

	.public-review-images {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
		margin-top: 16rpx;
	}

	.public-review-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
		background: #F5F5F5;
	}

	.public-review-order {
		display: block;
		margin-top: 12rpx;
		font-size: 22rpx;
		color: #999;
	}

	.public-merchant-reply {
		margin-top: 16rpx;
		padding: 16rpx 20rpx;
		background: #F7F5FF;
		border-radius: 16rpx;
	}

	.public-merchant-label {
		display: block;
		font-size: 22rpx;
		color: #7A59FF;
		margin-bottom: 6rpx;
	}

	.public-merchant-text {
		display: block;
		font-size: 26rpx;
		color: #555;
		line-height: 1.5;
	}

	.load-more-tip {
		text-align: center;
		color: #B0B0B0;
		font-size: 24rpx;
		padding: 8rpx 0 24rpx;
	}
</style>
