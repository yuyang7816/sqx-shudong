<template>
	<view class="shell-page sub-page shop-confessions-page">
		<!-- #ifdef H5 -->
		<u-navbar title="收到的表白" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')" bgColor="#F5F7FF" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="收到的表白" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="收到的表白" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
		</u-navbar>
		<!-- #endif -->

		<view v-for="item in list" :key="item.id" class="confession-card shell-card">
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
				<view class="header-right">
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
					<text class="gift-name">收到礼物: <text class="gift-name-highlight">{{ item.gift }}</text></text>
					<text class="gift-cat">{{ item.giftCat }}</text>
				</view>
				<text class="gift-price shell-price">¥ {{ item.price }}</text>
			</view>
		</view>

		<view v-if="!pager.loading && list.length === 0" class="empty-tip">还没有收到表白</view>
		<view v-if="list.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>
	</view>
</template>

<script setup>
	import { ref, reactive } from 'vue'
	import { onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
	import { ensurePageAccess } from '@/common/auth.js'
	import { LOGO } from '@/common/shell-theme.js'
	import { fetchShopReceivedConfessions } from '@/common/mock.js'
	import { createListPager } from '@/common/list-page.js'
	import { goBackOrHome } from '@/common/nav.js'

	const list = ref([])
	const pager = reactive(createListPager())

	async function loadPage({ reset = false } = {}) {
		if (pager.loading) return
		if (!reset && !pager.hasMore) return
		pager.loading = true
		try {
			const page = reset ? 1 : pager.page
			const result = await fetchShopReceivedConfessions({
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

	onShow(async () => {
		if (!ensurePageAccess('/pages/shop/confessions')) return
		await loadPage({ reset: true })
	})

	onPullDownRefresh(async () => {
		pager.refreshing = true
		await loadPage({ reset: true })
	})

	onReachBottom(async () => {
		await loadPage({ reset: false })
	})
</script>

<style lang="scss" scoped>
	.shop-confessions-page {
		--shell-card-gap: 24rpx;
		padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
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
