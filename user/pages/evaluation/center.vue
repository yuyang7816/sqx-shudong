<template>
	<view class="shell-page sub-page eval-center-page">
		<!-- #ifdef H5 -->
		<u-navbar title="评价中心" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome(homeUrl)" bgColor="#F5F7FF" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22"
					@click="goPage(`/pages/message/center?role=${pageRole}`)" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="评价中心" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome(homeUrl)" bgColor="#F5F7FF" :safeAreaInsetTop="true" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22"
					@click="goPage(`/pages/message/center?role=${pageRole}`)" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="评价中心" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome(homeUrl)" bgColor="#F5F7FF" :safeAreaInsetTop="true" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22"
					@click="goPage(`/pages/message/center?role=${pageRole}`)" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 综合评分摘要 -->
		<view class="summary-card">
			<text class="summary-score">{{ summary.score }}</text>
			<view class="summary-stars">
				<u-rate :modelValue="summary.scoreRounded" readonly activeColor="#FFB800" inactiveColor="#E8E8E8"
					:size="22" :gutter="4" />
			</view>
			<text class="summary-count">共{{ summary.total }}条</text>
		</view>

		<!-- 筛选标签 -->
		<view class="filter-scroll">
			<view class="filter-row">
				<view v-for="f in filterOptions" :key="f.key"
					:class="['filter-pill', activeFilter === f.key && 'filter-pill--active']"
					@click="activeFilter = f.key">
					<text class="filter-pill-text">{{ f.label }}</text>
				</view>
			</view>
		</view>

		<!-- 空列表态 -->
		<view v-if="filteredReviews.length === 0 && !listLoading" class="empty-state">
			<u-icon name="empty-data" color="#C8C9CC" :size="48" />
			<text class="empty-text">暂无{{ emptyFilterLabel }}评价</text>
		</view>

		<!-- 评价列表 -->
		<view v-for="item in filteredReviews" :key="item.id" class="review-card">
			<view class="review-head">
				<image class="review-avatar" :src="item.avatar || LOGO" mode="aspectFill" @click="onUserClick(item)" />
				<view class="review-user" @click="onUserClick(item)">
					<text class="review-name">{{ item.userName }}</text>
					<text class="review-time">{{ item.time }}</text>
				</view>
				<view class="review-rate">
					<u-rate :modelValue="item.rating" readonly activeColor="#E8A317" inactiveColor="#E8E8E8" :size="14"
						:gutter="2" />
				</view>
			</view>

			<text class="review-content">{{ item.content }}</text>

			<view v-if="!item.merchantReply" class="order-bar" @click="onOrderClick(item)">
				<text class="order-bar-text">对应订单：{{ item.orderInfo }}</text>
				<text v-if="pageRole === 'shop'" class="order-reply-link" @click.stop="onReply(item)">回复</text>
			</view>

			<view v-if="item.merchantReply" class="merchant-reply">
				<view class="merchant-reply-head">
					<view class="merchant-reply-badge">回复</view>
					<text class="merchant-reply-label">我的回复</text>
				</view>
				<text class="merchant-reply-text">{{ item.merchantReply }}</text>
			</view>
		</view>

		<!-- 加载中骨架：仅在首次拉取且暂无数据时显示 -->
		<view v-if="listLoading && filteredReviews.length === 0" class="skeleton-card">
			<u-skeleton :loading="true" :animate="true" :avatar="true" avatarShape="circle" :avatarSize="40"
				:title="true" titleWidth="40%" :rows="3" :rowsWidth="['100%', '85%', '60%']" />
		</view>

		<u-popup :show="showReplyPopup" mode="bottom" round="24" @close="closeReplyPopup">
			<view class="reply-popup" @click.stop>
				<view class="reply-popup__header">
					<view>
						<text class="reply-popup__title">回复评价</text>
						<text class="reply-popup__subtitle">及时回复能提升服务信任感</text>
					</view>
					<view class="reply-popup__close" @click="closeReplyPopup">
						<u-icon name="close" color="#8F8AA8" :size="16" />
					</view>
				</view>

				<view v-if="replyTarget" class="reply-popup__quote">
					<view class="reply-popup__quote-head">
						<text class="reply-popup__quote-name">{{ replyTarget.userName }}</text>
						<text class="reply-popup__quote-time">{{ replyTarget.time }}</text>
					</view>
					<text class="reply-popup__quote-text">{{ replyTarget.content }}</text>
				</view>

				<view class="reply-popup__field">
					<view class="reply-popup__field-head">
						<text class="reply-popup__field-label">回复内容</text>
						<text class="reply-popup__counter">{{ replyDraft.length }}/80</text>
					</view>
					<view class="reply-popup__textarea-wrap">
						<u-textarea v-model="replyDraft" placeholder="写一句真诚得体的回复..." border="none" :count="false"
							maxlength="80" height="132" :customStyle="replyTextareaStyle" />
					</view>
				</view>

				<view class="reply-popup__actions">
					<u-button text="取消" plain color="#7A59FF" :customStyle="replyCancelBtnStyle"
						@click="closeReplyPopup" />
					<u-button text="确认回复" color="#7A59FF" :customStyle="replyConfirmBtnStyle" @click="submitReply" />
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script setup>
	import {
		ref,
		computed
	} from 'vue'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import { ensurePageAccess } from '@/common/auth.js'
	import {
		LOGO
	} from '@/common/shell-theme.js'
	import {
		goPage,
		goBackOrHome
	} from '@/common/nav.js'
	import {
		getReviews,
		getReviewSummary,
		saveEvaluationReply
	} from '@/common/mock.js'

	const reviewList = ref([])
	const summaryData = ref({
		score: '5.0',
		scoreRounded: 5,
		total: 0,
		goodCount: 0,
		mediumCount: 0
	})
	const listLoading = ref(false)
	const activeFilter = ref('all')
	const pageRole = ref('user')
	const homeUrl = ref('/pages/confession/index')
	const showReplyPopup = ref(false)
	const replyDraft = ref('')
	const replyTarget = ref(null)

	const summary = computed(() => summaryData.value)

	const filterOptions = computed(() => [{
			key: 'all',
			label: '全部'
		},
		{
			key: 'good',
			label: `好评${summary.value.goodCount || 0}`
		},
		{
			key: 'medium',
			label: `中评${summary.value.mediumCount || 0}`
		}
	])

	const filteredReviews = computed(() => {
		if (activeFilter.value === 'good') {
			return reviewList.value.filter(r => r.rating >= 4)
		}
		if (activeFilter.value === 'medium') {
			return reviewList.value.filter(r => r.rating === 3)
		}
		return reviewList.value
	})

	const emptyFilterLabel = computed(() => {
		if (activeFilter.value === 'good') return '好评'
		if (activeFilter.value === 'medium') return '中评'
		return ''
	})

	const replyTextareaStyle = {
		padding: '24rpx 24rpx 0',
		fontSize: '28rpx',
		lineHeight: '1.7',
		background: 'transparent',
		color: '#2F2A45'
	}

	const replyCancelBtnStyle = {
		flex: '1',
		height: '44px',
		borderRadius: '16px',
		fontSize: '15px',
		fontWeight: '600',
		borderWidth: '1px',
		background: '#FFFFFF'
	}

	const replyConfirmBtnStyle = {
		flex: '1',
		height: '44px',
		borderRadius: '16px',
		fontSize: '15px',
		fontWeight: '600',
		border: 'none',
		boxShadow: '0 8px 20px rgba(122, 89, 255, 0.24)'
	}

	async function reloadReviews() {
		listLoading.value = true
		try {
			const [list, sum] = await Promise.all([
				getReviews(pageRole.value, 'all', 1, 50, { force: true }),
				getReviewSummary(pageRole.value, { force: true })
			])
			reviewList.value = Array.isArray(list) ? list : []
			if (sum) {
				summaryData.value = {
					score: sum.score || '5.0',
					scoreRounded: sum.scoreRounded != null ? sum.scoreRounded : Math.round(Number(sum.score) || 5),
					total: sum.total != null ? sum.total : 0,
					goodCount: sum.goodCount != null ? sum.goodCount : 0,
					mediumCount: sum.mediumCount != null ? sum.mediumCount : 0
				}
			}
		} catch (e) {
			uni.showToast({
				title: e?.message || '评价加载失败',
				icon: 'none'
			})
		} finally {
			listLoading.value = false
		}
	}

	onLoad((query) => {
		pageRole.value = query?.role === 'shop' ? 'shop' : 'user'
		homeUrl.value = pageRole.value === 'shop' ? '/pages/shop/workbench' : '/pages/confession/index'
		if (query?.filter === 'good' || query?.filter === 'medium') {
			activeFilter.value = query.filter
		}
	})

	onShow(() => {
		if (!ensurePageAccess(`/pages/evaluation/center?role=${pageRole.value}`)) return
		reloadReviews()
	})

	function onUserClick(item) {
		goPage(
			`/pages/chat/detail?role=${pageRole.value}&name=${encodeURIComponent(item.userName)}&orderId=${encodeURIComponent(item.orderId || '')}`)
	}

	function onOrderClick(item) {
		if (!item.orderId) return
		goPage(pageRole.value === 'shop' ?
			`/pages/shop/order-detail?id=${encodeURIComponent(item.orderId)}` :
			`/pages/order/detail?id=${encodeURIComponent(item.orderId)}`)
	}

	function onReply(item) {
		if (pageRole.value !== 'shop') {
			uni.showToast({
				title: '当前为用户端评价中心',
				icon: 'none'
			})
			return
		}
		replyTarget.value = item
		replyDraft.value = item.merchantReply || ''
		showReplyPopup.value = true
	}

	function closeReplyPopup() {
		showReplyPopup.value = false
		replyTarget.value = null
		replyDraft.value = ''
	}

	function submitReply() {
		const text = replyDraft.value.trim()
		if (!text) {
			uni.showToast({
				title: '请输入回复内容',
				icon: 'none'
			})
			return
		}
		if (!replyTarget.value?.id) return
		saveEvaluationReply(replyTarget.value.id, text).then(() => {
			reloadReviews()
			closeReplyPopup()
			uni.showToast({
				title: '回复成功',
				icon: 'success'
			})
		}).catch((e) => {
			uni.showToast({
				title: e?.message || '回复失败',
				icon: 'none'
			})
		})
	}
</script>

<style lang="scss" scoped>
	.eval-center-page {
		min-height: 100vh;
		background: #F5F7FF;
		padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.summary-card {
		background: #fff;
		border-radius: 24rpx;
		margin: 24rpx 24rpx 0;
		padding: 52rpx 28rpx 44rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.08);
		display: flex;
		flex-direction: column;
		align-items: center;
		box-sizing: border-box;
	}

	.summary-score {
		font-size: 96rpx;
		font-weight: 700;
		color: #7A59FF;
		line-height: 1;
		margin-bottom: 20rpx;
	}

	.summary-stars {
		display: flex;
		align-items: center;
		justify-content: center;
		margin-bottom: 16rpx;
	}

	.summary-count {
		font-size: 26rpx;
		color: #999;
		line-height: 1.2;
	}

	.filter-scroll {
		padding: 24rpx 24rpx 8rpx;
		overflow-x: auto;
		-webkit-overflow-scrolling: touch;
	}

	.filter-scroll::-webkit-scrollbar {
		display: none;
	}

	.filter-row {
		display: inline-flex;
		align-items: center;
		flex-wrap: nowrap;
		gap: 16rpx;
		min-width: min-content;
	}

	.filter-pill {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		height: 72rpx;
		padding: 0 36rpx;
		border-radius: 999rpx;
		background: #F0EBFF;
		flex-shrink: 0;
	}

	.filter-pill--active {
		background: #7A59FF;
	}

	.filter-pill-text {
		font-size: 26rpx;
		color: #7A59FF;
		line-height: 1;
		white-space: nowrap;
	}

	.filter-pill--active .filter-pill-text {
		color: #fff;
		font-weight: 500;
	}

	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 80rpx 24rpx 40rpx;
		gap: 16rpx;
	}

	.empty-text {
		font-size: 26rpx;
		color: #999;
		line-height: 1.4;
	}

	.review-card {
		background: #fff;
		border-radius: 24rpx;
		margin: 24rpx 24rpx 0;
		padding: 28rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.08);
		box-sizing: border-box;
	}

	.review-head {
		display: flex;
		align-items: flex-start;
		gap: 20rpx;
		margin-bottom: 20rpx;
	}

	.review-avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		flex-shrink: 0;
	}

	.review-user {
		flex: 1;
		min-width: 0;
		padding-top: 2rpx;
	}

	.review-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
		display: block;
		line-height: 1.4;
	}

	.review-time {
		font-size: 24rpx;
		color: #999;
		display: block;
		margin-top: 6rpx;
		line-height: 1.2;
	}

	.review-rate {
		flex-shrink: 0;
		padding-top: 4rpx;
	}

	.review-content {
		font-size: 28rpx;
		color: #333;
		line-height: 1.6;
		display: block;
		margin-bottom: 20rpx;
	}

	.order-bar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		background: #F5F3FF;
		border-radius: 16rpx;
		padding: 0 24rpx;
		min-height: 72rpx;
	}

	.order-bar-text {
		font-size: 24rpx;
		color: #666;
		flex: 1;
		min-width: 0;
		line-height: 1.4;
	}

	.order-reply-link {
		font-size: 28rpx;
		color: #7A59FF;
		font-weight: 500;
		flex-shrink: 0;
		line-height: 1;
		padding: 16rpx 0 16rpx 16rpx;
	}

	.merchant-reply {
		margin-top: 16rpx;
		padding: 20rpx 22rpx;
		background: linear-gradient(180deg, #faf8ff 0%, #f4f1ff 100%);
		border: 2rpx solid rgba(122, 89, 255, 0.12);
		border-radius: 18rpx;
		box-sizing: border-box;
	}

	.merchant-reply-head {
		display: flex;
		align-items: center;
		gap: 12rpx;
		margin-bottom: 12rpx;
	}

	.merchant-reply-badge {
		height: 36rpx;
		padding: 0 14rpx;
		border-radius: 999rpx;
		background: rgba(122, 89, 255, 0.12);
		color: #7A59FF;
		font-size: 22rpx;
		font-weight: 600;
		line-height: 36rpx;
		flex-shrink: 0;
	}

	.merchant-reply-label {
		font-size: 26rpx;
		color: #5B43C8;
		font-weight: 600;
		line-height: 1.3;
	}

	.merchant-reply-text {
		font-size: 26rpx;
		color: #4b4b63;
		line-height: 1.7;
		display: block;
	}

	.skeleton-card {
		background: #fff;
		border-radius: 24rpx;
		margin: 24rpx 24rpx 0;
		padding: 28rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.08);
		box-sizing: border-box;
	}

	.reply-popup {
		border-radius: 24rpx 24rpx 0 0;
		padding: 28rpx 24rpx calc(32rpx + env(safe-area-inset-bottom));
		background: linear-gradient(180deg, #fcfbff 0%, #f6f3ff 100%);
	}

	.reply-popup__header {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		gap: 24rpx;
		margin-bottom: 24rpx;
	}

	.reply-popup__title {
		display: block;
		font-size: 34rpx;
		font-weight: 700;
		color: #2f2a45;
		line-height: 1.3;
	}

	.reply-popup__subtitle {
		display: block;
		margin-top: 8rpx;
		font-size: 24rpx;
		color: #8f8aa8;
		line-height: 1.5;
	}

	.reply-popup__close {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: rgba(255, 255, 255, 0.92);
		border: 2rpx solid rgba(122, 89, 255, 0.08);
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		box-sizing: border-box;
	}

	.reply-popup__quote {
		padding: 22rpx 24rpx;
		background: rgba(255, 255, 255, 0.78);
		border-radius: 20rpx;
		border: 2rpx solid rgba(122, 89, 255, 0.08);
		box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.06);
		box-sizing: border-box;
		margin-bottom: 24rpx;
	}

	.reply-popup__quote-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		margin-bottom: 10rpx;
	}

	.reply-popup__quote-name {
		font-size: 28rpx;
		font-weight: 600;
		color: #4a3fc2;
		line-height: 1.3;
	}

	.reply-popup__quote-time {
		font-size: 22rpx;
		color: #9d97b6;
		line-height: 1.3;
		flex-shrink: 0;
	}

	.reply-popup__quote-text {
		font-size: 25rpx;
		color: #5c5773;
		line-height: 1.7;
	}

	.reply-popup__field {
		padding: 24rpx;
		background: #ffffff;
		border-radius: 24rpx;
		box-shadow: 0 10rpx 28rpx rgba(122, 89, 255, 0.08);
		box-sizing: border-box;
	}

	.reply-popup__field-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}

	.reply-popup__field-label {
		font-size: 28rpx;
		font-weight: 600;
		color: #352f4e;
		line-height: 1.3;
	}

	.reply-popup__counter {
		font-size: 22rpx;
		color: #9d97b6;
		line-height: 1.3;
	}

	.reply-popup__textarea-wrap {
		background: #f7f5ff;
		border-radius: 18rpx;
		border: 2rpx solid rgba(122, 89, 255, 0.08);
		overflow: hidden;
		box-sizing: border-box;
	}

	.reply-popup__actions {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-top: 28rpx;
	}
</style>
