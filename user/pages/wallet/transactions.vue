<template>
	<view class="shell-page sub-page tx-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="收支明细"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="收支明细"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="收支明细"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->

		<view class="tabs-wrap">
			<u-tabs
				class="tx-tabs"
				:list="tabList"
				:current="tabIdx"
				:scrollable="false"
				lineColor="#7A59FF"
				:lineWidth="40"
				:lineHeight="3"
				:activeStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '15px' }"
				:inactiveStyle="{ color: '#999', fontSize: '15px' }"
				:itemStyle="{ flex: 1, height: '44px', padding: '0' }"
				@change="onTabChange"
			/>
		</view>

		<view v-if="!pager.loading && listData.length === 0" class="empty-state">
			<!-- TODO: replace placeholder image -->
			<image class="empty-logo" :src="LOGO" mode="aspectFit" />
			<text class="empty-text">{{ emptyText }}</text>
			<view class="empty-btn" @click="goPage('/pages/wallet/index')">去充值</view>
		</view>

		<view
			v-for="item in listData"
			:key="item.id"
			class="tx-card"
			@click="onItemClick(item)"
		>
		<view class="tx-icon" :style="{ background: getIconMeta(item).iconBg }">
			<image v-if="getIconMeta(item).image" class="tx-coin-icon" :src="getIconMeta(item).image" mode="aspectFill" />
			<u-icon
				v-else
				:name="getIconMeta(item).icon"
				:color="getIconMeta(item).iconColor"
				:size="20"
			/>
		</view>
			<view class="tx-body">
				<text class="tx-title">{{ item.title }}</text>
				<text class="tx-date">{{ item.desc }}</text>
			</view>
			<view class="tx-right">
				<text :class="['tx-amount', item.coins > 0 ? 'tx-amount--plus' : 'tx-amount--minus']">
					{{ formatCoins(item) }}
				</text>
				<text v-if="item.sub" class="tx-sub">{{ item.sub }}</text>
			</view>
		</view>

		<view v-if="listData.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>
	</view>
</template>

<script setup>
import { ref, computed, reactive } from 'vue'
import { onLoad, onShow, onPullDownRefresh, onReachBottom } from '@dcloudio/uni-app'
import { LOGO } from '@/common/shell-theme.js'
import { fetchWalletTransactionsPage } from '@/common/mock.js'
import { createListPager } from '@/common/list-page.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#333', fontWeight: '600', fontSize: '17px' }

const tabList = [{ name: '全部' }, { name: '收入' }, { name: '支出' }]
const tabIdx = ref(0)
const listData = ref([])
const pager = reactive(createListPager())
const directionMap = ['', 'income', 'expense']

const emptyText = computed(() => {
	if (tabIdx.value === 1) return '暂无收入记录'
	if (tabIdx.value === 2) return '暂无支出记录'
	return '暂无收支记录'
})

async function loadTx({ reset = false } = {}) {
	if (pager.loading) return
	if (!reset && !pager.hasMore) return
	pager.loading = true
	try {
		const page = reset ? 1 : pager.page
		const result = await fetchWalletTransactionsPage({
			page,
			limit: pager.limit,
			direction: directionMap[tabIdx.value] || '',
			reset
		})
		listData.value = reset ? result.list : listData.value.concat(result.list)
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
	if (query?.tab !== undefined) {
		const t = Number(query.tab)
		if (t >= 0 && t <= 2) tabIdx.value = t
	}
})

onShow(async () => {
	await loadTx({ reset: true })
})

onPullDownRefresh(async () => {
	pager.refreshing = true
	await loadTx({ reset: true })
})

onReachBottom(async () => {
	await loadTx({ reset: false })
})

function onTabChange(e) {
	tabIdx.value = typeof e === 'number' ? e : e.index
	loadTx({ reset: true })
}

function getIconMeta(item) {
	if (item.type === 'recharge') {
		return { image: '/static/images/public/jinbi.png', iconBg: '#FFF4E8', iconColor: '#7A59FF' }
	}
	if (item.type === 'tip') {
		return { icon: 'star-fill', iconBg: '#FFF0F5', iconColor: '#FF6B9D' }
	}
	if (item.link === 'confession') {
		return { icon: 'heart-fill', iconBg: '#FFF0F5', iconColor: '#FF6B9D' }
	}
	if (item.type === 'consume') {
		return { icon: 'gift', iconBg: '#F0EBFF', iconColor: '#7A59FF' }
	}
	return { icon: 'checkmark-circle', iconBg: '#F5F6F7', iconColor: '#999' }
}

function formatCoins(item) {
	const abs = Math.abs(item.coins)
	const prefix = item.coins > 0 ? '+' : '-'
	return `${prefix} ${abs} 金币`
}

function onItemClick(item) {
	const txPayload = {
		id: item.id,
		title: item.title,
		type: item.type,
		link: item.link || '',
		orderId: item.orderId || '',
		staffId: item.staffId || '',
		amount: item.amount,
		coins: item.coins
	}
	console.log('[walletTx] click', txPayload)

	if (item.link === 'order') {
		const q = item.orderId ? `?id=${encodeURIComponent(item.orderId)}` : ''
		goPage(`/pages/order/detail${q}`)
		return
	}
	if (item.link === 'tip') {
		const staffQ = item.staffId
			? `?id=${encodeURIComponent(item.staffId)}&name=${encodeURIComponent(item.staffName || '')}&openTip=1`
			: ''
		goPage(`/pages/staff/detail${staffQ}`)
		return
	}
	if (item.link === 'confession') {
		goPage('/pages/confession/index', 'switchTab')
		return
	}
	if (item.link === 'recharge' || item.type === 'recharge') {
		uni.showToast({ title: '充值成功记录', icon: 'none' })
	}
}
</script>

<style lang="scss" scoped>
.tx-page {
	min-height: 100vh;
	background: #F5F7FF;
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
	box-sizing: border-box;
}

.tabs-wrap {
	margin: 8rpx 0 16rpx;
	padding: 0 24rpx;
}

.tx-tabs {
	width: 100%;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 16rpx;
	padding: 80rpx 48rpx 48rpx;
}

.empty-logo {
	width: 120rpx;
	height: 120rpx;
	opacity: 0.45;
}

.empty-text {
	font-size: 26rpx;
	color: #999;
	line-height: 1.5;
}

.empty-btn {
	margin-top: 8rpx;
	padding: 0 40rpx;
	height: 72rpx;
	border-radius: 999rpx;
	background: linear-gradient(90deg, #7A59FF 0%, #A88BFF 100%);
	color: #fff;
	font-size: 28rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.tx-card {
	display: flex;
	align-items: center;
	gap: 20rpx;
	margin: 0 24rpx 16rpx;
	padding: 24rpx 28rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	box-sizing: border-box;
}

.tx-icon {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
	box-sizing: border-box;
}

.tx-coin-icon {
	width: 40rpx;
	height: 40rpx;
}

.tx-body {
	flex: 1;
	min-width: 0;
}

.tx-title {
	display: block;
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	margin-bottom: 8rpx;
	line-height: 1.4;
}

.tx-date {
	display: block;
	font-size: 24rpx;
	color: #999;
	line-height: 1.3;
}

.tx-right {
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	justify-content: center;
	flex-shrink: 0;
	min-width: 160rpx;
}

.tx-amount {
	display: block;
	font-size: 30rpx;
	font-weight: 600;
	margin-bottom: 4rpx;
	line-height: 1.3;
	white-space: nowrap;
}

.tx-amount--plus {
	color: #7A59FF;
}

.tx-amount--minus {
	color: #333;
}

.tx-sub {
	display: block;
	font-size: 22rpx;
	color: #999;
	margin-top: 0;
	line-height: 1.3;
}

.load-more-tip {
	text-align: center;
	color: #B0B0B0;
	font-size: 24rpx;
	padding: 16rpx 0 32rpx;
}
</style>
