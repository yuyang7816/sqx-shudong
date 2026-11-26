<template>
	<view class="shell-page shell-page--tab confession-page">
		<!-- #ifdef H5 -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="表白墙" :leftIcon="''" :autoBack="false" bgColor="transparent" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="表白墙" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="表白墙" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
		</u-navbar>
		<!-- #endif -->

		<!-- 统计 Banner -->
		<view class="banner shell-card">
			<text class="banner-label shell-brand-text">SOCIAL DISCOVERY</text>
			<view class="banner-text">
				已有 <text class="highlight">{{ meetCount }}</text> 人在此相遇
			</view>
			<view class="banner-avatars">
				<image
					v-for="(item, i) in bannerAvatars"
					:key="item.id || i"
					class="banner-avatar"
					:class="{ 'banner-avatar--first': i === 0 }"
					:src="item.avatar || LOGO"
					mode="aspectFill"
				/>
				<view class="banner-more">+{{ meetCount }}</view>
			</view>
		</view>

		<!-- 表白卡片列表 -->
		<view v-for="item in list" :key="item.id" class="confession-card shell-card" @click="onCardClick(item)">
			<view class="card-header">
				<view class="header-left">
					<view class="avatar-wrap">
						<image class="avatar" :src="item.fromAvatar || LOGO" mode="aspectFill" />
						<view class="avatar-heart-badge">
							<u-icon name="heart-fill" color="#FF6B9D" :size="10" />
						</view>
					</view>
					<view class="sender-info">
						<text class="name">{{ item.from }}</text>
						<text class="time">{{ item.time }}</text>
					</view>
				</view>
				<view class="header-center">
					<u-icon name="heart" color="#7A59FF" :size="20" />
				</view>
				<view class="header-right" @click.stop="onReceiverClick(item)">
					<view class="receiver-info">
						<text class="name">{{ item.to }}</text>
						<text class="status shell-brand-text">{{ item.status }}</text>
					</view>
					<image class="avatar" :src="item.toAvatar || LOGO" mode="aspectFill" />
				</view>
			</view>

			<view class="content-box">
				<text class="content-quote">"</text>
				<text class="content">{{ item.content }}</text>
			</view>

			<view class="gift-row">
				<view class="gift-icon-box">
					<image class="gift-icon" :src="item.giftImage || LOGO" mode="aspectFill" />
				</view>
				<view class="gift-info">
					<text class="gift-name">赠送礼物: <text class="gift-name-highlight">{{ item.gift }}</text></text>
					<text class="gift-cat">{{ item.giftCat }}</text>
				</view>
				<text class="gift-price shell-price">¥ {{ item.price }}</text>
			</view>
		</view>

		<view v-if="!pager.loading && list.length === 0" class="empty-tip">暂无表白记录</view>
		<view v-if="list.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>

		<!-- 30天说明 -->
		<view class="history-tip">
			<u-icon name="reload" color="#909399" :size="16" />
			<text>只显示最近30天的精彩瞬间</text>
		</view>

		<!-- FAB 发布 -->
		<view class="shell-fab" @click="goPage('/pages/confession/publish')">
			<u-icon name="plus" color="#fff" :size="22" />
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		reactive
	} from 'vue'
	import {
		onLoad,
		onShow,
		onPullDownRefresh,
		onReachBottom,
		onPageScroll
	} from '@dcloudio/uni-app'
	import {
		LOGO
	} from '@/common/shell-theme.js'
	import {
		fetchConfessionListPage,
		CONFESSION_DRAFT_KEY,
		confessionFromDraft,
		captureInviterFromOptions
	} from '@/common/mock.js'
	import {
		createListPager
	} from '@/common/list-page.js'
	import {
		gapToast
	} from '@/common/gap.js'
	import { goPage } from '@/common/nav.js'

	const list = ref([])
	const isNavScrolled = ref(false)
	const pager = reactive(createListPager())
	const meetCount = computed(() => pager.total || list.value.length)
	const bannerAvatars = computed(() => {
		const seen = new Set()
		const result = []
		for (const item of list.value) {
			const avatar = item.toAvatar || item.fromAvatar
			if (!avatar || seen.has(avatar)) continue
			seen.add(avatar)
			result.push({
				id: item.id,
				avatar
			})
			if (result.length >= 4) break
		}
		if (!result.length) {
			result.push({
				id: 'fallback',
				avatar: LOGO
			})
		}
		return result
	})

	async function loadPage({ reset = false } = {}) {
		if (pager.loading) return
		if (!reset && !pager.hasMore) return
		pager.loading = true
		try {
			const page = reset ? 1 : pager.page
			const result = await fetchConfessionListPage({
				page,
				limit: pager.limit,
				reset
			})
			list.value = reset ? result.list : list.value.concat(result.list)
			pager.page = result.page + 1
			pager.total = result.total
			pager.hasMore = result.hasMore
		} finally {
			pager.loading = false
			pager.refreshing = false
			uni.stopPullDownRefresh()
		}
	}

	onLoad((query) => {
		captureInviterFromOptions(query)
	})

	onShow(async () => {
		isNavScrolled.value = false
		await loadPage({ reset: true })
		const draft = uni.getStorageSync(CONFESSION_DRAFT_KEY)
		if (draft?.content) {
			uni.removeStorageSync(CONFESSION_DRAFT_KEY)
			const card = confessionFromDraft(draft)
			list.value = [card, ...list.value]
			pager.total = (pager.total || 0) + 1
		}
	})

	onPageScroll(({ scrollTop }) => {
		isNavScrolled.value = scrollTop > 8
	})

	onPullDownRefresh(async () => {
		pager.refreshing = true
		await loadPage({ reset: true })
	})

	onReachBottom(async () => {
		await loadPage({ reset: false })
	})

	function onCardClick(item) {
		goPage(`/pages/staff/detail?name=${encodeURIComponent(item.to)}`)
	}

	function onReceiverClick(item) {
		goPage(`/pages/staff/detail?name=${encodeURIComponent(item.to)}`)
	}
</script>

<style lang="scss" scoped>
	.confession-page {
		--shell-card-gap: 24rpx;
		padding-bottom: calc(200rpx + env(safe-area-inset-bottom));
	}

	.banner {
		background: linear-gradient(135deg, #F0EBFF 0%, #E8DEFF 100%);
		text-align: center;
		padding-top: 40rpx;
		padding-bottom: 40rpx;
		margin-top: 0;
	}

	.banner-label {
		font-size: 22rpx;
		letter-spacing: 3rpx;
		font-weight: 500;
	}

	.banner-text {
		font-size: 30rpx;
		margin-top: 16rpx;
		color: #333;
		line-height: 1.5;
	}

	.highlight {
		color: #7A59FF;
		font-weight: 700;
		font-size: 40rpx;
	}

	.banner-avatars {
		display: flex;
		justify-content: center;
		align-items: center;
		margin-top: 28rpx;
	}

	.banner-avatar {
		width: 60rpx;
		height: 60rpx;
		border-radius: 50%;
		border: 3rpx solid #fff;
		margin-left: -18rpx;
	}

	.banner-avatar--first {
		margin-left: 0;
	}

	.banner-more {
		width: 60rpx;
		height: 60rpx;
		border-radius: 50%;
		background: rgba(122, 89, 255, 0.18);
		color: #7A59FF;
		font-size: 22rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-left: -18rpx;
		border: 3rpx solid #fff;
	}

	.confession-card {
		padding: 28rpx 24rpx;
		margin-top: 0;
		margin-bottom: var(--shell-card-gap);
	}

	.card-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.header-left,
	.header-right {
		display: flex;
		align-items: center;
		gap: 12rpx;
		flex: 1;
		min-width: 0;
	}

	.header-right {
		justify-content: flex-end;
	}

	.header-center {
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
		width: 48rpx;
	}

	.avatar-wrap {
		position: relative;
		flex-shrink: 0;
	}

	.avatar-heart-badge {
		position: absolute;
		right: -4rpx;
		bottom: -2rpx;
		width: 28rpx;
		height: 28rpx;
		border-radius: 50%;
		background: #fff;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 2rpx 8rpx rgba(255, 107, 157, 0.25);
	}

	.sender-info {
		display: flex;
		flex-direction: column;
		gap: 6rpx;
		min-width: 0;
	}

	.avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		flex-shrink: 0;
	}

	.name {
		font-size: 28rpx;
		color: #333;
		font-weight: 600;
		line-height: 1.3;
	}

	.receiver-info {
		display: flex;
		flex-direction: column;
		align-items: flex-end;
		gap: 6rpx;
		min-width: 0;
	}

	.time {
		font-size: 20rpx;
		color: #909399;
		line-height: 1.3;
	}

	.status {
		font-size: 22rpx;
		line-height: 1.3;
	}

	.content-box {
		position: relative;
		background: #F8F8F8;
		border-radius: 16rpx;
		padding: 28rpx 24rpx 28rpx 52rpx;
		margin-top: 28rpx;
		margin-bottom: 24rpx;
	}

	.content-quote {
		position: absolute;
		left: 18rpx;
		top: 16rpx;
		font-size: 52rpx;
		color: #D8D0F0;
		line-height: 1;
		font-family: Georgia, serif;
	}

	.content {
		font-size: 28rpx;
		color: #333;
		line-height: 1.75;
	}

	.gift-row {
		display: flex;
		align-items: center;
		background: #F8F5FF;
		border-radius: 16rpx;
		padding: 20rpx;
		gap: 16rpx;
	}

	.gift-icon-box {
		width: 80rpx;
		height: 80rpx;
		border-radius: 12rpx;
		background: #fff;
		flex-shrink: 0;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 2rpx 8rpx rgba(122, 89, 255, 0.06);
	}

	.gift-icon {
		width: 56rpx;
		height: 56rpx;
		border-radius: 8rpx;
	}

	.gift-info {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
		gap: 6rpx;
	}

	.gift-name {
		font-size: 26rpx;
		color: #333;
		display: block;
		line-height: 1.4;
	}

	.gift-name-highlight {
		color: #7A59FF;
		font-weight: 600;
	}

	.gift-cat {
		font-size: 22rpx;
		color: #909399;
		display: block;
		line-height: 1.3;
	}

	.gift-price {
		font-size: 32rpx;
		flex-shrink: 0;
		align-self: center;
		white-space: nowrap;
	}

	.history-tip {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 10rpx;
		padding: 24rpx 40rpx 8rpx;
		color: #909399;
		font-size: 24rpx;
		line-height: 1.4;
	}

	.empty-tip {
		text-align: center;
		padding: 80rpx 24rpx;
		font-size: 28rpx;
		color: #999;
	}

	.load-more-tip {
		text-align: center;
		color: #B0B0B0;
		font-size: 24rpx;
		padding: 8rpx 0 24rpx;
	}
</style>
