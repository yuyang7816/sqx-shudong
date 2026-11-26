<template>
	<view class="shell-page sub-page earnings-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="我的收益"
			leftIcon="arrow-left"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="我的收益"
			leftIcon="arrow-left"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="我的收益"
			leftIcon="arrow-left"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 可提现摘要卡 -->
		<view class="summary-card">
			<text class="summary-label">可提现金额 (元)</text>
			<text class="summary-amount">{{ summary.withdrawable }}</text>
			<view class="summary-divider" />
			<view class="summary-stats">
				<view class="stat-col">
					<text class="stat-label">总资产</text>
					<text class="stat-value">{{ summary.totalAssets }}</text>
				</view>
				<view class="stat-col">
					<text class="stat-label">待结算</text>
					<text class="stat-value">{{ summary.pending }}</text>
				</view>
			</view>
			<view class="withdraw-btn" @click="onWithdraw">
				<text class="withdraw-text">立即提现</text>
				<u-icon name="email-fill" color="#7A59FF" :size="16" />
			</view>
		</view>

		<!-- 收支 Tab -->
		<view class="tabs-wrap">
			<u-tabs
				class="earnings-tabs"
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

		<!-- 收支明细列表 -->
		<template v-if="tabIdx === 0">
			<view
				v-for="item in transactionList"
				:key="item.id"
				class="tx-card"
				@click="onTxClick(item)"
			>
				<view class="tx-icon" :style="{ background: item.iconBg }">
					<u-icon :name="item.icon" :color="item.iconColor" :size="20" />
				</view>
				<view class="tx-body">
					<text class="tx-title">{{ item.title }}</text>
					<text v-if="item.sub" class="tx-sub">{{ item.sub }}</text>
					<text class="tx-date">{{ item.date }}</text>
				</view>
				<view class="tx-right">
					<text :class="['tx-amount', item.type === 'income' ? 'tx-amount--income' : 'tx-amount--expense']">
						{{ item.type === 'income' ? '+' : '-' }} ¥ {{ item.amount }}
					</text>
					<text
						v-if="item.status"
						:class="['tx-status', item.statusType === 'review' && 'tx-status--review']"
					>{{ item.status }}</text>
				</view>
			</view>
		</template>

		<!-- 日统计 -->
		<template v-else-if="tabIdx === 1">
			<view v-for="item in dailyStats" :key="item.date" class="tx-card stat-card">
				<view class="tx-body">
					<text class="tx-title">{{ item.date }}</text>
					<text class="tx-date">订单 {{ item.orders }} 笔 · 打赏 {{ item.tips }} 笔</text>
				</view>
				<view class="tx-right">
					<text class="tx-amount tx-amount--income">+ ¥ {{ item.income }}</text>
				</view>
			</view>
		</template>

		<!-- 月统计 -->
		<template v-else>
			<view v-for="item in monthlyStats" :key="item.month" class="tx-card stat-card">
				<view class="tx-body">
					<text class="tx-title">{{ item.month }}</text>
					<text class="tx-date">累计订单 {{ item.orders }} 笔</text>
				</view>
				<view class="tx-right">
					<text class="tx-amount tx-amount--income">+ ¥ {{ item.income }}</text>
				</view>
			</view>
		</template>

		<!-- 平台分成规则 -->
		<view class="rules-card">
			<view class="rules-head">
				<u-icon name="info-circle" color="#7A59FF" :size="16" />
				<text class="rules-title">平台分成规则</text>
			</view>
			<view class="rules-list">
				<text v-for="(rule, idx) in platformRules" :key="idx" class="rules-item">{{ rule }}</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	getShopEarningsSummary,
	getShopEarningsTransactions,
	getShopEarningsDailyStats,
	getShopEarningsMonthlyStats,
	getShopEarningsPlatformRules,
	ensureShopEarningsLoaded,
	ensureShopEarningsTransactionsLoaded
} from '@/common/mock.js'

const summary = ref(getShopEarningsSummary())

const tabList = [{ name: '收支明细' }, { name: '日统计' }, { name: '月统计' }]
const tabIdx = ref(0)

const transactionList = ref(getShopEarningsTransactions())
const dailyStats = ref(getShopEarningsDailyStats())
const monthlyStats = ref(getShopEarningsMonthlyStats())
const platformRules = ref(getShopEarningsPlatformRules())

function reloadEarnings() {
	summary.value = getShopEarningsSummary()
	transactionList.value = getShopEarningsTransactions()
	dailyStats.value = getShopEarningsDailyStats()
	monthlyStats.value = getShopEarningsMonthlyStats()
	platformRules.value = getShopEarningsPlatformRules()
}

function onTabChange(e) {
	tabIdx.value = typeof e === 'number' ? e : e.index
}

function onWithdraw() {
	const amount = summary.value.withdrawable.replace(/,/g, '')
	goPage(`${"/pages/shop/withdraw"}?amount=${encodeURIComponent(amount)}&channel=wechat`)
}

function resolveOrderIdFromTx(item) {
	if (item?.orderId) return String(item.orderId)
	const title = String(item?.title || '')
	const m = title.match(/^订单完成[：:]\s*(.+)$/)
	return m ? m[1].trim() : ''
}

function onTxClick(item) {
	if (item.link === 'order') {
		const orderId = resolveOrderIdFromTx(item)
		if (!orderId) return
		goPage(`/pages/shop/order-detail?id=${encodeURIComponent(orderId)}`)
		return
	}
	if (item.link === 'withdraw') {
		uni.showToast({ title: `提现${item.status || '处理中'}`, icon: 'none' })
	}
	// 打赏流水不跳转、不提示
}

onLoad((query) => {
	if (query?.focus === 'withdraw') {
		tabIdx.value = 0
		console.log('earningsFocusWithdraw', { tab: '收支明细' })
	}
})

onShow(() => {
	if (!ensurePageAccess('/pages/shop/earnings')) return
	Promise.all([
		ensureShopEarningsLoaded(),
		ensureShopEarningsTransactionsLoaded()
	]).finally(() => reloadEarnings())
})
</script>

<style lang="scss" scoped>
.earnings-page {
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}

.summary-card {
	margin: 16rpx 24rpx 24rpx;
	padding: 36rpx 32rpx 32rpx;
	border-radius: 32rpx;
	background: linear-gradient(145deg, #A88BFF 0%, #7A59FF 45%, #6344E8 100%);
	box-shadow: 0 8rpx 32rpx rgba(122, 89, 255, 0.22);
	box-sizing: border-box;
}

.summary-label {
	display: block;
	font-size: 26rpx;
	color: rgba(255, 255, 255, 0.85);
	margin-bottom: 12rpx;
}

.summary-amount {
	display: block;
	font-size: 72rpx;
	font-weight: 700;
	color: #fff;
	line-height: 1.1;
	margin-bottom: 8rpx;
}

.summary-divider {
	height: 0;
	border-top: 1rpx dashed rgba(255, 255, 255, 0.35);
	margin: 28rpx 0 24rpx;
}

.summary-stats {
	display: flex;
	align-items: flex-start;
	margin-bottom: 32rpx;
}

.stat-col {
	flex: 1;
}

.stat-label {
	display: block;
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.75);
	margin-bottom: 8rpx;
}

.stat-value {
	display: block;
	font-size: 32rpx;
	font-weight: 600;
	color: #fff;
}

.withdraw-btn {
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 10rpx;
	height: 84rpx;
	background: #fff;
	border-radius: 999rpx;
	box-sizing: border-box;
}

.withdraw-text {
	font-size: 30rpx;
	font-weight: 600;
	color: #7A59FF;
}

.tabs-wrap {
	margin: 8rpx 0 16rpx;
	padding: 0 24rpx;
}

.earnings-tabs {
	width: 100%;
}

.tx-card {
	display: flex;
	align-items: flex-start;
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
	margin-top: 4rpx;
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
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.tx-sub {
	display: block;
	font-size: 22rpx;
	color: #999;
	line-height: 1.4;
	margin-bottom: 6rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.tx-date {
	display: block;
	font-size: 24rpx;
	color: #999;
}

.tx-right {
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	justify-content: flex-start;
	flex-shrink: 0;
	max-width: 220rpx;
	padding-top: 4rpx;
}

.tx-amount {
	display: block;
	font-size: 30rpx;
	font-weight: 600;
	margin-bottom: 4rpx;
	white-space: nowrap;
}

.tx-amount--income {
	color: #A66E44;
}

.tx-amount--expense {
	color: #333;
}

.tx-status {
	display: block;
	font-size: 22rpx;
	color: #999;
}

.tx-status--review {
	color: #FA3534;
}

.stat-card .tx-body {
	flex: 1;
}

.rules-card {
	margin: 8rpx 24rpx 24rpx;
	padding: 28rpx;
	background: #F0EBFF;
	border-radius: 24rpx;
}

.rules-head {
	display: flex;
	align-items: center;
	gap: 10rpx;
	margin-bottom: 16rpx;
}

.rules-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #7A59FF;
}

.rules-list {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}

.rules-item {
	position: relative;
	padding-left: 20rpx;
	font-size: 24rpx;
	color: #666;
	line-height: 1.65;

	&::before {
		content: '';
		position: absolute;
		left: 0;
		top: 14rpx;
		width: 8rpx;
		height: 8rpx;
		border-radius: 50%;
		background: #7A59FF;
	}
}
</style>
