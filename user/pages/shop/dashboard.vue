<template>
	<view class="shell-page sub-page dashboard-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="核心看板"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="核心看板"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="核心看板"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 核心指标 4 KPI -->
		<view class="shell-card metrics-card">
			<view class="section-head">
				<text class="section-title">核心指标</text>
				<text class="section-sub">累计数据概览</text>
			</view>
			<view class="dash-grid">
				<view
					v-for="d in dashItems"
					:key="d.label"
					class="dash-cell"
					@click="onKpiClick(d)"
				>
					<text class="dash-label">{{ d.label }}</text>
					<text :class="['dash-val', d.link === 'earnings' && 'dash-val--income']">{{ d.val }}</text>
				</view>
			</view>

			<!-- 近7日订单趋势柱状图 -->
			<view class="chart-section">
				<view class="chart-head">
					<text class="chart-title">近7日订单趋势</text>
					<text class="chart-tag">单位：单</text>
				</view>
				<view class="chart-bars">
					<view
						v-for="(bar, idx) in chartBars"
						:key="bar.id"
						:class="['chart-col', idx === chartBars.length - 1 && 'chart-col--today']"
						@click="onChartBarClick(bar)"
					>
						<text v-if="idx === chartBars.length - 1" class="bar-orders">{{ bar.orders }}</text>
						<view class="bar-track">
							<view class="bar-fill" :style="{ height: bar.pct + '%' }" />
						</view>
						<text class="bar-label">{{ bar.label }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 数据趋势列表 -->
		<view class="shell-card trend-card">
			<view class="section-head section-head--solo">
				<text class="section-title">数据趋势</text>
			</view>
			<view class="tabs-wrap">
				<u-tabs
					class="trend-tabs"
					:list="tabList"
					:current="tabIdx"
					:scrollable="false"
					lineColor="#7A59FF"
					:lineWidth="40"
					:lineHeight="4"
					:activeStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '15px' }"
					:inactiveStyle="{ color: '#999', fontSize: '15px' }"
					:itemStyle="{ flex: 1, height: '44px', padding: '0' }"
					@change="onTabChange"
				/>
			</view>
			<view
				v-for="item in currentTrendList"
				:key="item.id"
				class="trend-row"
				@click="onTrendClick(item)"
			>
				<view :class="['trend-left', tabIdx === 1 && 'trend-left--wide']">
					<view class="trend-date-row">
						<text class="trend-date">{{ item.date }}</text>
						<text v-if="item.note" class="trend-badge">{{ item.note }}</text>
					</view>
					<text class="trend-week">{{ item.weekday }}</text>
				</view>
				<view class="trend-body">
					<view class="trend-metrics">
						<text class="trend-metric">订单 {{ item.orders }}</text>
						<text class="trend-dot">·</text>
						<text class="trend-metric">打赏 {{ item.tips || 0 }}</text>
						<text class="trend-dot">·</text>
						<text class="trend-metric trend-metric--income">收入 ¥{{ item.income }}</text>
						<text class="trend-dot">·</text>
						<text class="trend-metric">访客 {{ item.visitors }}</text>
					</view>
				</view>
				<view class="trend-right">
					<text
						:class="[
							'trend-change',
							item.changeUp && 'trend-change--up',
							!item.changeUp && 'trend-change--down'
						]"
					>{{ item.change }}</text>
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	shopDashboardStats,
	shopDashboardTrend7Days,
	shopDashboardTrend30Days,
	shopDashboardChartBars,
	ensureShopDashboardLoaded
} from '@/common/mock.js'

const dashItems = ref(shopDashboardStats.map((d) => ({ ...d })))
const chartBars = ref(shopDashboardChartBars())
const trend7Days = ref(shopDashboardTrend7Days.map((d) => ({ ...d })))
const trend30Days = ref(shopDashboardTrend30Days.map((d) => ({ ...d })))

const tabList = [{ name: '近7日' }, { name: '近30日' }]
const tabIdx = ref(0)

const currentTrendList = computed(() => (tabIdx.value === 0 ? trend7Days.value : trend30Days.value))

const KPI_ROUTE_MAP = {
	orders: "/pages/shop/order-list",
	earnings: "/pages/shop/earnings",
	evaluation: "/pages/evaluation/center?role=shop",
	profile: "/pages/shop/profile-settings"
}

onShow(() => {
	if (!ensurePageAccess('/pages/shop/dashboard')) return
	ensureShopDashboardLoaded().finally(() => {
		dashItems.value = shopDashboardStats.map((d) => ({ ...d }))
		chartBars.value = shopDashboardChartBars()
		trend7Days.value = shopDashboardTrend7Days.map((d) => ({ ...d }))
		trend30Days.value = shopDashboardTrend30Days.map((d) => ({ ...d }))
	})
})

function onTabChange(e) {
	tabIdx.value = e.index
	console.log('shopDashboardTab', { tab: e.index === 0 ? '7d' : '30d', count: currentTrendList.value.length })
}

function onKpiClick(item) {
	const route = KPI_ROUTE_MAP[item.link]
	console.log('shopDashboardKpi', { label: item.label, val: item.val, link: item.link, route })
	if (route) goPage(route)
}

function onChartBarClick(bar) {
	console.log('shopDashboardChart', { id: bar.id, label: bar.label, orders: bar.orders })
	goPage('/pages/shop/order-list')
}

function onTrendClick(item) {
	const route = item.link === 'orders' ? "/pages/shop/order-list" : "/pages/shop/earnings"
	console.log('shopDashboardTrend', {
		id: item.id,
		date: item.date,
		orders: item.orders,
		income: item.income,
		tab: tabIdx.value === 0 ? '7d' : '30d',
		link: item.link,
		route
	})
	goPage(route)
}
</script>

<style lang="scss" scoped>
.dashboard-page {
	padding-bottom: calc(40rpx + env(safe-area-inset-bottom));
	--shell-section-gap: 32rpx;
	--shell-card-gap: 20rpx;
}

.metrics-card {
	margin-top: 0;
	margin-bottom: var(--shell-card-gap);
}

.section-head {
	display: flex;
	align-items: baseline;
	justify-content: space-between;
	margin-bottom: 24rpx;
}

.section-head--solo {
	margin-bottom: 16rpx;
}

.section-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.section-sub {
	font-size: 22rpx;
	color: #999;
}

.dash-grid {
	display: grid;
	grid-template-columns: repeat(3, 1fr);
	gap: 28rpx 16rpx;
	margin-bottom: var(--shell-section-gap);
}

.dash-cell {
	text-align: center;
	padding: 8rpx 0;
}

.dash-label {
	font-size: 22rpx;
	color: #999;
	display: block;
	margin-bottom: 10rpx;
	line-height: 1.2;
}

.dash-val {
	font-size: 34rpx;
	font-weight: 700;
	color: #333;
	display: block;
	line-height: 1.2;
}

.dash-val--income {
	color: #7A59FF;
}

.chart-section {
	padding-top: var(--shell-section-gap);
	border-top: 1rpx solid #f0f0f0;
}

.chart-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 20rpx;
}

.chart-title {
	font-size: 26rpx;
	font-weight: 600;
	color: #333;
}

.chart-tag {
	font-size: 22rpx;
	color: #999;
}

.chart-bars {
	display: flex;
	align-items: flex-end;
	justify-content: space-between;
	height: 220rpx;
	gap: 10rpx;
	padding: 0 4rpx;
}

.chart-col {
	flex: 1;
	display: flex;
	flex-direction: column;
	align-items: center;
	height: 100%;
	min-width: 0;
}

.bar-orders {
	font-size: 20rpx;
	font-weight: 600;
	color: #7A59FF;
	line-height: 1.2;
	margin-bottom: 6rpx;
}

.bar-track {
	flex: 1;
	width: 100%;
	display: flex;
	align-items: flex-end;
	justify-content: center;
	padding-bottom: 8rpx;
}

.bar-fill {
	width: 32rpx;
	border-radius: 8rpx 8rpx 4rpx 4rpx;
	background: linear-gradient(180deg, #B8A4FF 0%, #9B7FFF 100%);
	min-height: 16rpx;
	transition: height 0.3s ease;
}

.chart-col--today .bar-fill {
	background: linear-gradient(180deg, #9B7FFF 0%, #7A59FF 100%);
	box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.35);
}

.bar-label {
	font-size: 20rpx;
	color: #999;
	line-height: 1.2;
	white-space: nowrap;
	margin-top: 8rpx;
}

.chart-col--today .bar-label {
	color: #7A59FF;
	font-weight: 500;
}

.trend-card {
	margin-bottom: 32rpx;
}

.tabs-wrap {
	margin-bottom: 4rpx;
	border-bottom: 1rpx solid #f0f0f0;
}

.trend-row {
	display: flex;
	align-items: center;
	gap: 16rpx;
	padding: 24rpx 0;
	border-bottom: 1rpx solid #f0f0f0;
}

.trend-row:last-child {
	border-bottom: none;
	padding-bottom: 0;
}

.trend-left {
	flex-shrink: 0;
	width: 168rpx;
}

.trend-left--wide {
	width: 240rpx;
}

.trend-date-row {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 8rpx;
}

.trend-date {
	font-size: 26rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.3;
}

.trend-badge {
	font-size: 20rpx;
	color: #A66E44;
	background: #FFF4E8;
	border-radius: 8rpx;
	padding: 2rpx 10rpx;
	line-height: 1.4;
	flex-shrink: 0;
}

.trend-week {
	font-size: 22rpx;
	color: #999;
	display: block;
	margin-top: 6rpx;
	line-height: 1.2;
}

.trend-body {
	flex: 1;
	min-width: 0;
}

.trend-metrics {
	display: flex;
	flex-wrap: wrap;
	align-items: center;
	gap: 6rpx;
}

.trend-metric {
	font-size: 22rpx;
	color: #666;
	line-height: 1.4;
}

.trend-metric--income {
	color: #7A59FF;
	font-weight: 500;
}

.trend-dot {
	font-size: 24rpx;
	color: #ccc;
	line-height: 1;
}

.trend-right {
	flex-shrink: 0;
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.trend-change {
	font-size: 24rpx;
	color: #999;
	font-weight: 500;
	line-height: 1.2;
}

.trend-change--up {
	color: #19BE6B;
}

.trend-change--down {
	color: #FF6B6B;
}
</style>
