<template>
	<view class="shell-page sub-page rank-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="收益排行榜"
			leftIcon="arrow-left"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN || APP-PLUS -->
		<u-navbar
			title="收益排行榜"
			leftIcon="arrow-left"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->

		<!-- 筛选条 -->
		<view class="filter-card">
			<view class="period-tabs">
				<view
					v-for="tab in periodTabs"
					:key="tab.value"
					:class="['period-tab', periodType === tab.value && 'period-tab--active']"
					@click="onPeriodChange(tab.value)"
				>
					<text class="period-tab-text">{{ tab.label }}</text>
				</view>
			</view>
			<view class="date-bar" @click="openDatePicker">
				<u-icon name="calendar" color="#7A59FF" :size="15" />
				<text class="date-bar-text">{{ dateDisplay }}</text>
				<u-icon name="arrow-down" color="#C0C4CC" :size="12" />
			</view>
		</view>

		<!-- 领奖台 -->
		<view class="podium-card">
			<view class="podium-head">
				<view class="podium-head-left">
					<u-icon name="integral-fill" color="#7A59FF" :size="18" />
					<text class="podium-title">收益榜</text>
				</view>
				<text class="podium-count">{{ total }} 人上榜</text>
			</view>

			<view v-if="loading && list.length === 0" class="podium-empty">
				<text class="empty-text">加载中...</text>
			</view>
			<view v-else-if="list.length === 0" class="podium-empty">
				<text class="empty-text">本周期暂无收益数据</text>
			</view>
			<view v-else class="podium">
				<view
					v-for="slot in podiumSlots"
					:key="'slot' + slot.rank"
					:class="['podium-col', 'podium-col--' + slot.rank, slot.item && slot.item.isMe && 'podium-col--me', !slot.item && 'podium-col--empty']"
				>
					<template v-if="slot.item">
						<view class="podium-avatar-wrap">
							<view v-if="slot.rank === 1" class="crown">★</view>
							<image class="podium-avatar" :src="slot.item.avatar || LOGO" mode="aspectFill" />
							<view :class="['podium-medal', 'podium-medal--' + slot.rank]">{{ slot.rank }}</view>
						</view>
						<text class="podium-name">{{ slot.item.name }}</text>
						<text v-if="slot.item.badge" class="podium-badge">{{ slot.item.badge }}</text>
						<text class="podium-earn">¥{{ slot.item.earnings }}</text>
					</template>
					<template v-else>
						<view class="podium-avatar-wrap">
							<view class="podium-avatar podium-avatar--placeholder" />
							<view :class="['podium-medal', 'podium-medal--' + slot.rank]">{{ slot.rank }}</view>
						</view>
						<text class="podium-name podium-name--muted">虚位以待</text>
						<text class="podium-earn podium-earn--muted">—</text>
					</template>
					<view :class="['podium-stand', 'podium-stand--' + slot.rank]">
						<text class="stand-rank">{{ slot.rank }}</text>
					</view>
				</view>
			</view>
		</view>

		<!-- 完整榜单（含前三，避免空态尴尬） -->
		<view v-if="list.length > 0" class="list-card">
			<view class="list-head">
				<text class="list-title">全部排名</text>
			</view>
			<view
				v-for="item in list"
				:key="item.staffNo || item.rank"
				:class="['rank-row', item.isMe && 'rank-row--me']"
			>
				<view :class="['rank-num-wrap', item.rank <= 3 && 'rank-num-wrap--' + item.rank]">
					<text class="rank-num">{{ item.rank }}</text>
				</view>
				<image class="rank-avatar" :src="item.avatar || LOGO" mode="aspectFill" />
				<view class="rank-info">
					<view class="rank-name-row">
						<text class="rank-name">{{ item.name }}</text>
						<text v-if="item.isMe" class="me-tag">我</text>
					</view>
					<text v-if="item.badge" class="rank-badge">{{ item.badge }}</text>
				</view>
				<text class="rank-earn">¥{{ item.earnings }}</text>
			</view>
		</view>

		<!-- 我的排名 -->
		<view v-if="mine" class="mine-bar">
			<view class="mine-left">
				<view class="mine-rank-wrap">
					<text class="mine-rank">{{ mine.rank ? mine.rank : '-' }}</text>
				</view>
				<image class="mine-avatar" :src="mine.avatar || LOGO" mode="aspectFill" />
				<view class="mine-meta">
					<text class="mine-name">{{ mine.name || '我' }}</text>
					<text class="mine-hint">我的本周期收益</text>
				</view>
			</view>
			<text class="mine-earn">¥{{ mine.earnings || '0.0' }}</text>
		</view>

		<u-datetime-picker
			v-if="periodType !== 'year'"
			:show="pickerShow"
			v-model="pickerValue"
			:mode="pickerMode"
			:maxDate="maxDate"
			@confirm="onDateConfirm"
			@cancel="pickerShow = false"
			@close="pickerShow = false"
		/>
		<u-picker
			:show="yearPickerShow"
			:columns="yearColumns"
			keyName="label"
			@confirm="onYearConfirm"
			@cancel="yearPickerShow = false"
			@close="yearPickerShow = false"
		/>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import { goBackOrHome } from '@/common/nav.js'
import { LOGO } from '@/common/shell-theme.js'
import { fetchShopEarningsRank } from '@/common/mock.js'

const periodTabs = [
	{ label: '日榜', value: 'day' },
	{ label: '月榜', value: 'month' },
	{ label: '年榜', value: 'year' }
]

const periodType = ref('day')
const dateValue = ref('')
const periodLabel = ref('')
const list = ref([])
const mine = ref(null)
const total = ref(0)
const loading = ref(false)
const pickerShow = ref(false)
const yearPickerShow = ref(false)
const pickerValue = ref(Date.now())
const maxDate = Date.now()

const yearColumns = computed(() => {
	const y = new Date().getFullYear()
	const years = []
	for (let i = 0; i < 8; i++) {
		years.push({ label: `${y - i}年`, value: `${y - i}` })
	}
	return [years]
})

const pickerMode = computed(() => (periodType.value === 'month' ? 'year-month' : 'date'))

const dateDisplay = computed(() => {
	if (periodLabel.value) return periodLabel.value
	if (dateValue.value) return dateValue.value
	return '选择日期'
})

/** 固定三槽 2-1-3，缺人时占位，避免偏一边 */
const podiumSlots = computed(() => {
	const map = {}
	list.value.forEach((i) => {
		if (i.rank >= 1 && i.rank <= 3) map[i.rank] = i
	})
	return [
		{ rank: 2, item: map[2] || null },
		{ rank: 1, item: map[1] || null },
		{ rank: 3, item: map[3] || null }
	]
})

function pad2(n) {
	return n < 10 ? `0${n}` : `${n}`
}

function formatByPeriod(ts, type) {
	const d = new Date(ts)
	const y = d.getFullYear()
	const m = pad2(d.getMonth() + 1)
	const day = pad2(d.getDate())
	if (type === 'year') return `${y}`
	if (type === 'month') return `${y}-${m}`
	return `${y}-${m}-${day}`
}

function initDefaultDate() {
	dateValue.value = formatByPeriod(Date.now(), periodType.value)
	pickerValue.value = Date.now()
}

async function loadRank() {
	loading.value = true
	try {
		const data = await fetchShopEarningsRank({
			periodType: periodType.value,
			date: dateValue.value,
			limit: 50
		})
		list.value = Array.isArray(data?.list) ? data.list : []
		mine.value = data?.mine || null
		total.value = data?.total != null ? data.total : list.value.length
		periodLabel.value = data?.periodLabel || dateValue.value
		if (data?.date) dateValue.value = data.date
	} catch (e) {
		list.value = []
		mine.value = null
		total.value = 0
		uni.showToast({ title: e?.message || '加载失败', icon: 'none' })
	} finally {
		loading.value = false
	}
}

function onPeriodChange(type) {
	if (periodType.value === type) return
	periodType.value = type
	dateValue.value = formatByPeriod(Date.now(), type)
	pickerValue.value = Date.now()
	loadRank()
}

function openDatePicker() {
	if (periodType.value === 'year') {
		yearPickerShow.value = true
		return
	}
	pickerShow.value = true
}

function onDateConfirm(e) {
	const ts = e?.value != null ? e.value : pickerValue.value
	pickerValue.value = ts
	dateValue.value = formatByPeriod(ts, periodType.value)
	pickerShow.value = false
	loadRank()
}

function onYearConfirm(e) {
	const selected = e?.value?.[0]
	const year = selected?.value || selected?.label?.replace('年', '') || `${new Date().getFullYear()}`
	dateValue.value = String(year)
	yearPickerShow.value = false
	loadRank()
}

onShow(() => {
	if (!ensurePageAccess('/pages/shop/earnings-rank')) return
	if (!dateValue.value) initDefaultDate()
	loadRank()
})
</script>

<style lang="scss" scoped>
.rank-page {
	min-height: 100vh;
	background: #f5f7ff;
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.filter-card {
	margin: 8rpx 24rpx 20rpx;
	padding: 20rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.period-tabs {
	display: flex;
	gap: 8rpx;
	padding: 6rpx;
	background: #f3f0ff;
	border-radius: 999rpx;
}

.period-tab {
	flex: 1;
	height: 64rpx;
	border-radius: 999rpx;
	display: flex;
	align-items: center;
	justify-content: center;
}

.period-tab--active {
	background: #7a59ff;
	box-shadow: 0 6rpx 16rpx rgba(122, 89, 255, 0.28);
}

.period-tab-text {
	font-size: 26rpx;
	color: #8b7bb8;
	font-weight: 500;
}

.period-tab--active .period-tab-text {
	color: #fff;
	font-weight: 600;
}

.date-bar {
	margin-top: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 10rpx;
	padding: 14rpx 20rpx;
	border-radius: 16rpx;
	background: #f8f6ff;
}

.date-bar-text {
	font-size: 26rpx;
	color: #333;
	font-weight: 500;
}

.podium-card {
	margin: 0 24rpx 20rpx;
	padding: 28rpx 20rpx 0;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	overflow: hidden;
}

.podium-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 28rpx;
	padding: 0 8rpx;
}

.podium-head-left {
	display: flex;
	align-items: center;
	gap: 10rpx;
}

.podium-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.podium-count {
	font-size: 22rpx;
	color: #999;
}

.podium-empty {
	padding: 72rpx 0 88rpx;
	text-align: center;
}

.empty-text {
	font-size: 26rpx;
	color: #999;
}

.podium {
	display: flex;
	align-items: flex-end;
	justify-content: space-between;
	min-height: 360rpx;
	padding: 0 4rpx;
}

.podium-col {
	width: 32%;
	display: flex;
	flex-direction: column;
	align-items: center;
}

.podium-avatar-wrap {
	position: relative;
	margin-bottom: 12rpx;
}

.crown {
	position: absolute;
	top: -26rpx;
	left: 50%;
	transform: translateX(-50%);
	font-size: 26rpx;
	color: #f5c542;
	z-index: 2;
	line-height: 1;
}

.podium-avatar {
	width: 88rpx;
	height: 88rpx;
	border-radius: 50%;
	border: 4rpx solid #e8e8e8;
	background: #f5f5f5;
	box-sizing: border-box;
}

.podium-avatar--placeholder {
	border-style: dashed;
	border-color: #ddd;
	background: #fafafa;
}

.podium-col--1 .podium-avatar {
	width: 112rpx;
	height: 112rpx;
	border-color: #f5c542;
	box-shadow: 0 8rpx 20rpx rgba(245, 197, 66, 0.28);
}

.podium-col--2 .podium-avatar {
	border-color: #b8c0d0;
}

.podium-col--3 .podium-avatar {
	border-color: #d4a574;
}

.podium-medal {
	position: absolute;
	right: -2rpx;
	bottom: -2rpx;
	width: 34rpx;
	height: 34rpx;
	border-radius: 50%;
	background: #909399;
	color: #fff;
	font-size: 18rpx;
	font-weight: 700;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 3rpx solid #fff;
	line-height: 1;
}

.podium-medal--1 {
	background: #f5a623;
}

.podium-medal--2 {
	background: #8e9aab;
}

.podium-medal--3 {
	background: #c8884a;
}

.podium-name {
	font-size: 24rpx;
	font-weight: 600;
	color: #333;
	max-width: 160rpx;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	line-height: 1.3;
}

.podium-name--muted {
	color: #bbb;
	font-weight: 500;
}

.podium-badge {
	margin-top: 6rpx;
	font-size: 18rpx;
	color: #a66e44;
	background: #fff4e8;
	padding: 2rpx 12rpx;
	border-radius: 999rpx;
	line-height: 1.4;
}

.podium-earn {
	margin-top: 8rpx;
	font-size: 24rpx;
	font-weight: 700;
	color: #7a59ff;
	line-height: 1.2;
}

.podium-earn--muted {
	color: #ccc;
	font-weight: 500;
}

.podium-stand {
	margin-top: 16rpx;
	width: 100%;
	border-radius: 18rpx 18rpx 0 0;
	display: flex;
	align-items: flex-start;
	justify-content: center;
	padding-top: 14rpx;
}

.podium-stand--1 {
	height: 120rpx;
	background: linear-gradient(180deg, #fff6d6 0%, #ffe9a8 100%);
}

.podium-stand--2 {
	height: 92rpx;
	background: linear-gradient(180deg, #f0f3f8 0%, #dde3ec 100%);
}

.podium-stand--3 {
	height: 72rpx;
	background: linear-gradient(180deg, #f8eadc 0%, #edd0b0 100%);
}

.stand-rank {
	font-size: 28rpx;
	font-weight: 700;
	color: rgba(51, 51, 51, 0.35);
	line-height: 1;
}

.podium-col--me .podium-name {
	color: #7a59ff;
}

.podium-col--empty {
	opacity: 0.72;
}

.list-card {
	margin: 0 24rpx 24rpx;
	padding: 24rpx 20rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.list-head {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 8rpx;
	padding: 0 4rpx 12rpx;
	border-bottom: 1rpx solid #f3f4f8;
}

.list-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
}

.rank-row {
	display: flex;
	align-items: center;
	padding: 22rpx 8rpx;
	border-bottom: 1rpx solid #f6f7fb;
	gap: 16rpx;
}

.rank-row:last-child {
	border-bottom: none;
}

.rank-row--me {
	background: #f8f6ff;
	border-radius: 16rpx;
	border-bottom-color: transparent;
	margin: 4rpx 0;
	padding-left: 12rpx;
	padding-right: 12rpx;
}

.rank-num-wrap {
	width: 44rpx;
	height: 44rpx;
	border-radius: 12rpx;
	background: #f2f3f5;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.rank-num-wrap--1 {
	background: #fff4d6;
}

.rank-num-wrap--2 {
	background: #eef1f6;
}

.rank-num-wrap--3 {
	background: #f7e8d8;
}

.rank-num {
	font-size: 24rpx;
	font-weight: 700;
	color: #666;
	line-height: 1;
}

.rank-num-wrap--1 .rank-num {
	color: #d48806;
}

.rank-num-wrap--2 .rank-num {
	color: #6b778a;
}

.rank-num-wrap--3 .rank-num {
	color: #c8884a;
}

.rank-avatar {
	width: 72rpx;
	height: 72rpx;
	border-radius: 50%;
	background: #f5f5f5;
	flex-shrink: 0;
}

.rank-info {
	flex: 1;
	min-width: 0;
}

.rank-name-row {
	display: flex;
	align-items: center;
	gap: 8rpx;
}

.rank-name {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.me-tag {
	font-size: 18rpx;
	color: #fff;
	background: #7a59ff;
	padding: 2rpx 10rpx;
	border-radius: 999rpx;
	line-height: 1.3;
	flex-shrink: 0;
}

.rank-badge {
	display: block;
	margin-top: 6rpx;
	font-size: 20rpx;
	color: #a66e44;
}

.rank-earn {
	font-size: 28rpx;
	font-weight: 700;
	color: #7a59ff;
	flex-shrink: 0;
}

.mine-bar {
	position: fixed;
	left: 24rpx;
	right: 24rpx;
	bottom: calc(20rpx + env(safe-area-inset-bottom));
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 18rpx 22rpx;
	border-radius: 24rpx;
	background: #fff;
	box-shadow: 0 8rpx 32rpx rgba(122, 89, 255, 0.18);
	border: 1rpx solid rgba(122, 89, 255, 0.12);
	z-index: 20;
}

.mine-left {
	display: flex;
	align-items: center;
	gap: 14rpx;
	min-width: 0;
}

.mine-rank-wrap {
	width: 48rpx;
	height: 48rpx;
	border-radius: 14rpx;
	background: #f3f0ff;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.mine-rank {
	font-size: 24rpx;
	font-weight: 700;
	color: #7a59ff;
	line-height: 1;
}

.mine-avatar {
	width: 64rpx;
	height: 64rpx;
	border-radius: 50%;
	background: #f5f5f5;
	flex-shrink: 0;
}

.mine-meta {
	min-width: 0;
}

.mine-name {
	display: block;
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	max-width: 220rpx;
}

.mine-hint {
	display: block;
	margin-top: 4rpx;
	font-size: 20rpx;
	color: #999;
}

.mine-earn {
	font-size: 32rpx;
	font-weight: 700;
	color: #7a59ff;
	flex-shrink: 0;
}
</style>
