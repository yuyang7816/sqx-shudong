<template>
	<view class="shell-page sub-page filter-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="筛选店员"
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
			title="筛选店员"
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
			title="筛选店员"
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

		<!-- 基础筛选 -->
		<view class="filter-section">
			<view class="section-head">
				<view class="section-bar" />
				<text class="section-name">基础筛选</text>
			</view>

			<view class="form-group">
				<text class="field-label">性别</text>
				<view class="pill-row">
					<view
						v-for="g in genderOptions"
						:key="g.key"
						:class="['filter-pill', 'filter-pill--row', filter.gender === g.key && 'filter-pill--active']"
						@click="filter.gender = g.key"
					>{{ g.label }}</view>
				</view>
			</view>

			<view class="form-group">
				<text class="field-label">星座</text>
				<view class="pill-grid">
					<view
						v-for="z in zodiacOptions"
						:key="z.key"
						:class="['filter-pill', 'filter-pill--grid', filter.zodiac === z.key && 'filter-pill--active']"
						@click="filter.zodiac = z.key"
					>{{ z.label }}</view>
				</view>
			</view>

			<view class="form-group form-group--last">
				<text class="field-label">地区</text>
				<view class="pill-grid">
					<view
						v-for="r in regionOptions"
						:key="r.key"
						:class="['filter-pill', 'filter-pill--grid', filter.region === r.key && 'filter-pill--active']"
						@click="filter.region = r.key"
					>{{ r.label }}</view>
				</view>
			</view>
		</view>

		<!-- 进阶筛选 -->
		<view class="filter-section">
			<view class="section-head">
				<view class="section-bar" />
				<text class="section-name">进阶筛选</text>
			</view>

			<view class="form-group form-group--last">
				<text class="field-label">服务项目</text>
				<view class="pill-wrap pill-wrap--service">
					<view
						v-for="s in serviceOptions"
						:key="s.key"
						:class="['filter-pill', 'filter-pill--service', filter.service === s.key && 'filter-pill--active']"
						@click="filter.service = s.key"
					>
						<text class="filter-pill-text">{{ s.label }}</text>
					</view>
				</view>
			</view>

			<view class="online-card">
				<view class="online-left">
					<text class="online-title">在线状态</text>
					<text class="online-desc">仅查看当前在线的店员</text>
				</view>
				<u-switch
					v-model="filter.onlineOnly"
					activeColor="#7A59FF"
					inactiveColor="#E8E0FF"
					:size="22"
				/>
			</view>
		</view>

		<!-- 固定底栏 -->
		<view class="shell-fixed-bar action-bar">
			<view class="reset-btn" @click="onReset">重置</view>
			<view class="confirm-btn" @click="onConfirm">确认筛选</view>
		</view>
	</view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import {
	defaultStaffFilter,
	getStaffFilter,
	saveStaffFilter,
	clearStaffFilter,
	buildStaffFilterSummary,
	staffFilterGenderOptions,
	ensureStaffFilterOptionsLoaded
} from '@/common/mock.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }

const genderOptions = staffFilterGenderOptions
const zodiacOptions = ref([{ key: 'all', label: '不限' }])
const regionOptions = ref([{ key: 'all', label: '不限' }])
const serviceOptions = ref([{ key: 'all', label: '全部' }])

const filter = reactive(defaultStaffFilter())

function sanitizeFilter() {
	const has = (list, key) => list.some((item) => item.key === key)
	if (!has(zodiacOptions.value, filter.zodiac)) filter.zodiac = 'all'
	if (!has(regionOptions.value, filter.region)) filter.region = 'all'
	if (!has(serviceOptions.value, filter.service)) filter.service = 'all'
}

function restoreFilter() {
	Object.assign(filter, getStaffFilter())
	sanitizeFilter()
}

async function loadFilterOptions() {
	try {
		const opts = await ensureStaffFilterOptionsLoaded()
		zodiacOptions.value = opts.zodiac || zodiacOptions.value
		regionOptions.value = opts.region || regionOptions.value
		serviceOptions.value = opts.service || serviceOptions.value
	} catch (e) {
		console.warn('staff filter options', e)
	}
	restoreFilter()
}

onShow(() => {
	loadFilterOptions()
})

function onReset() {
	Object.assign(filter, defaultStaffFilter())
	clearStaffFilter()
	uni.showToast({ title: '已重置', icon: 'none' })
}

function onConfirm() {
	sanitizeFilter()
	saveStaffFilter({ ...filter })
	const tip = buildStaffFilterSummary(filter)
	uni.showToast({ title: `已筛选：${tip}`, icon: 'none' })
	setTimeout(() => {
		// 有上一页（店员列表 / 表白发布）则返回，否则回店员首页
		goBackOrHome('/pages/staff/index')
	}, 600)
}
</script>

<style lang="scss" scoped>
.filter-page {
	--shell-section-gap: 32rpx;
	--shell-tag-h: 56rpx;
	--shell-ctrl-h: 72rpx;
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.filter-section {
	margin: 0 24rpx var(--shell-section-gap);
}

.filter-section:first-of-type {
	margin-top: 8rpx;
}

.section-head {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 24rpx;
}

.section-bar {
	width: 6rpx;
	height: 32rpx;
	border-radius: 3rpx;
	background: #7A59FF;
	flex-shrink: 0;
}

.section-name {
	font-size: 32rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.form-group {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
	margin-bottom: var(--shell-section-gap);
}

.form-group--last {
	margin-bottom: 0;
}

.field-label {
	font-size: 26rpx;
	color: #999;
	line-height: 1.4;
}

.pill-row {
	display: flex;
	gap: 16rpx;
}

.pill-grid {
	display: grid;
	grid-template-columns: repeat(4, 1fr);
	gap: 16rpx;
}

.pill-wrap--service {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}

.filter-pill {
	height: var(--shell-tag-h);
	padding: 0 28rpx;
	display: inline-flex;
	align-items: center;
	justify-content: center;
	border-radius: 999rpx;
	background: #F2F2FF;
	box-sizing: border-box;
	font-size: 26rpx;
	color: #666;
	line-height: 1;
}

.filter-pill--row {
	flex: 1;
	min-width: 0;
	height: var(--shell-ctrl-h);
	font-size: 28rpx;
}

.filter-pill--grid {
	width: 100%;
	min-width: 0;
	padding: 0 8rpx;
}

.filter-pill--service {
	height: auto;
	min-height: var(--shell-tag-h);
	padding: 12rpx 24rpx;
	max-width: 100%;
}

.filter-pill-text {
	font-size: 26rpx;
	line-height: 1.35;
	text-align: center;
	white-space: nowrap;
}

.filter-pill--active {
	background: #7A59FF;
	color: #fff;
}

.filter-pill--active .filter-pill-text {
	color: #fff;
}

.online-card {
	display: flex;
	align-items: center;
	justify-content: space-between;
	background: #fff;
	border-radius: 24rpx;
	padding: 28rpx 32rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	margin-top: var(--shell-section-gap);
}

.online-left {
	flex: 1;
	min-width: 0;
	padding-right: 24rpx;
	display: flex;
	flex-direction: column;
	justify-content: center;
}

.online-title {
	display: block;
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.online-desc {
	display: block;
	font-size: 22rpx;
	color: #999;
	margin-top: 8rpx;
	line-height: 1.45;
}

.online-card :deep(.u-switch) {
	flex-shrink: 0;
}

.action-bar {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.reset-btn {
	flex: 0 0 30%;
	height: var(--shell-ctrl-h);
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 999rpx;
	border: 2rpx solid #7A59FF;
	background: #fff;
	box-sizing: border-box;
	font-size: 28rpx;
	font-weight: 600;
	color: #7A59FF;
}

.confirm-btn {
	flex: 1;
	height: var(--shell-ctrl-h);
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 999rpx;
	background: linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%);
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
	font-size: 28rpx;
	font-weight: 600;
	color: #fff;
}
</style>
