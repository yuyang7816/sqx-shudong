<template>
	<view class="shell-page shell-page--tab staff-page">
		<!-- #ifdef H5 -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="选人" :leftIcon="''" :autoBack="false" bgColor="transparent" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #left>
				<u-icon name="grid" color="#7A59FF" :size="22" @click="goPage('/pages/staff/filter')" />
			</template>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="选人" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #left>
				<u-icon name="grid" color="#7A59FF" :size="22" @click="goPage('/pages/staff/filter')" />
			</template>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="选人" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #left>
				<u-icon name="grid" color="#7A59FF" :size="22" @click="goPage('/pages/staff/filter')" />
			</template>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 搜索筛选 -->
		<view class="search-row">
			<view class="search-wrap">
				<u-search v-model="keyword" placeholder="搜索店员..." :showAction="false" bgColor="#fff" shape="round"
					height="36" />
			</view>
		</view>

		<!-- 大神榜单 2-1-3 -->
		<view class="shell-card podium-card">
			<view class="podium-head">
				<u-icon name="integral-fill" color="#7A59FF" :size="18" />
				<text class="podium-title">大神榜单</text>
				<view class="rank-tabs">
					<text :class="['rank-tab', rankType === 'female' && 'rank-tab--active']"
						@click="onRankTypeChange('female')">女神榜</text>
					<text :class="['rank-tab', rankType === 'male' && 'rank-tab--active']"
						@click="onRankTypeChange('male')">男神榜</text>
				</view>
			</view>
			<view v-if="currentPodium.length === 0" class="podium-empty">
				<text class="podium-empty-text">暂无</text>
			</view>
			<view v-else :class="['podium', 'podium--n' + currentPodium.length]">
				<view v-for="item in currentPodium" :key="item.rank"
					:class="['podium-item', 'podium-item--' + item.rank]" @click="goStaffDetail(item)">
					<view :class="['podium-avatar-wrap', item.rank === 1 && 'podium-avatar-wrap--first']">
						<view v-if="item.rank === 1" class="crown">★</view>
						<!-- TODO: replace placeholder image -->
						<image class="podium-avatar" :src="item.avatar" mode="aspectFill" />
					</view>
					<view :class="['podium-rank', 'podium-rank--' + item.rank]">{{ item.rank }}</view>
					<text class="podium-name">{{ item.name }}</text>
				</view>
			</view>
		</view>

		<!-- 推荐店员 -->
		<view class="section-head">
			<u-icon name="account-fill" color="#7A59FF" :size="18" />
			<text>推荐店员</text>
		</view>
		<view v-for="item in list" :key="item.id" class="staff-card shell-card" @click="goStaffDetail(item)">
			<view class="heart-btn" @click.stop="toggleFavorite(item)">
				<u-icon :name="item.liked ? 'heart-fill' : 'heart'" :color="item.liked ? '#FF6B6B' : '#ccc'"
					:size="20" />
			</view>
			<view class="staff-cover-wrap">
				<!-- TODO: replace placeholder image -->
				<image class="staff-cover" :src="item.avatar || LOGO" mode="aspectFill" />
				<view class="staff-badge" :style="{ background: item.badgeColor }">{{ item.badge }}</view>
				<view :class="['shell-online', !item.online && 'shell-online--off']">
					{{ item.online ? '在线' : '离线' }}
				</view>
			</view>
			<view class="staff-info">
				<view class="staff-top">
					<view class="staff-name">{{ item.name }}</view>
					<view :class="['gender-age', isFemaleStaff(item) ? 'gender-age--f' : 'gender-age--m']">
						<u-icon
							:name="isFemaleStaff(item) ? 'woman' : 'man'"
							:color="isFemaleStaff(item) ? '#FF6B9D' : '#4A90E2'"
							:size="12"
						/>
						<view class="age-sep">·</view>
						<view class="age-num">{{ item.age }}</view>
					</view>
				</view>
				<view class="tag-wrap tag-wrap--skill">
					<view v-for="t in item.tags" :key="t" class="skill-tag">{{ t }}</view>
				</view>
				<view class="staff-distance">
					<u-icon name="map-fill" color="#bbb" :size="12" />
					<view>{{ item.distance || item.region || '—' }}</view>
				</view>
				<view class="staff-quote">{{ item.quote }}</view>
				<view v-if="item.styleTags && item.styleTags.length" class="tag-wrap tag-wrap--style">
					<view v-for="t in item.styleTags" :key="t" class="style-tag">{{ t }}</view>
				</view>
				<view class="staff-bottom">
					<view class="staff-price-wrap">
						<view class="staff-price shell-brand-text">¥{{ item.price }}起</view>
					</view>
				</view>
			</view>
		</view>
		<view v-if="!pager.loading && list.length === 0" class="empty-tip">未找到匹配的店员</view>
		<view v-if="list.length > 0" class="load-more-tip">
			{{ pager.loading ? '加载中...' : (pager.hasMore ? '上拉加载更多' : '没有更多了') }}
		</view>
	</view>
</template>

<script setup>
	import {
		ref,
		computed,
		reactive,
		watch
	} from 'vue'
	import {
		onShow,
		onPullDownRefresh,
		onReachBottom,
		onPageScroll
	} from '@dcloudio/uni-app'
	import {
		LOGO
	} from '@/common/shell-theme.js'
	import {
		rankPodium,
		rankPodiumMale,
		getStaffFilter,
		toggleFavoriteStaff,
		loadStaffPageData,
		fetchStaffListPage
	} from '@/common/mock.js'
	import {
		createListPager
	} from '@/common/list-page.js'
	import {
		goPage
	} from '@/common/nav.js'

	const keyword = ref('')
	const isNavScrolled = ref(false)
	const rankType = ref('female')
	const list = ref([])
	const activeFilter = ref(getStaffFilter())
	const podiumFemale = ref([])
	const podiumMale = ref([])
	const pager = reactive(createListPager())
	let searchTimer = null

	const currentPodium = computed(() => (rankType.value === 'female' ? podiumFemale.value : podiumMale.value))

	/** 兼容 女/female/2 与 男/male/1 */
	function isFemaleStaff(item) {
		const g = String(item?.gender ?? '').trim().toLowerCase()
		if (g === '男' || g === 'male' || g === '1' || g === 'm') return false
		return true
	}

	async function loadList({
		reset = false
	} = {}) {
		if (pager.loading) return
		if (!reset && !pager.hasMore) return
		pager.loading = true
		try {
			const page = reset ? 1 : pager.page
			const result = await fetchStaffListPage({
				page,
				limit: pager.limit,
				keyword: keyword.value,
				filter: activeFilter.value,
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

	function refreshPodium() {
		podiumFemale.value = rankPodium.map(i => ({
			...i
		}))
		podiumMale.value = rankPodiumMale.map(i => ({
			...i
		}))
	}

	onShow(() => {
		isNavScrolled.value = false
		activeFilter.value = getStaffFilter()
		Promise.resolve(loadStaffPageData(rankType.value)).finally(refreshPodium)
		loadList({
			reset: true
		})
	})

	onPageScroll(({ scrollTop }) => {
		isNavScrolled.value = scrollTop > 8
	})

	onPullDownRefresh(async () => {
		pager.refreshing = true
		await Promise.resolve(loadStaffPageData(rankType.value)).finally(refreshPodium)
		await loadList({
			reset: true
		})
	})

	onReachBottom(async () => {
		await loadList({
			reset: false
		})
	})

	watch(keyword, () => {
		clearTimeout(searchTimer)
		searchTimer = setTimeout(() => {
			loadList({
				reset: true
			})
		}, 300)
	})

	function onRankTypeChange(type) {
		rankType.value = type
		Promise.resolve(loadStaffPageData(type)).finally(refreshPodium)
	}

	function goStaffDetail(item) {
		if (item.id) {
			goPage(`/pages/staff/detail?id=${item.id}`)
			return
		}
		if (item.name) {
			goPage(`/pages/staff/detail?name=${encodeURIComponent(item.name)}`)
			return
		}
		goPage('/pages/staff/detail')
	}

	function toggleFavorite(item) {
		item.liked = toggleFavoriteStaff({
			...item,
			id: item.id,
			staffId: item.id,
			staffName: item.name,
			badge: item.badge,
			serviceTags: (item.tags || []).map(label => ({
				label,
				color: '#7A59FF'
			})),
			quote: item.quote,
			online: item.online
		})
		uni.showToast({
			title: item.liked ? '已收藏' : '已取消收藏',
			icon: 'none'
		})
	}
</script>

<style lang="scss" scoped>
	.staff-page {
		background: #F5F7FF;
	}

	.search-row {
		padding: 8rpx 24rpx 20rpx;
	}

	.search-wrap {
		width: 100%;
	}

	.podium-card {
		background: linear-gradient(180deg, #F0EBFF 0%, #fff 60%);
	}

	.podium-head {
		display: flex;
		align-items: center;
		gap: 8rpx;
		margin-bottom: 16rpx;
	}

	.podium-title {
		flex: 1;
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	.rank-tabs {
		display: flex;
		gap: 12rpx;
	}

	.rank-tab {
		font-size: 24rpx;
		color: #999;
		padding: 0 20rpx;
		height: 48rpx;
		line-height: 48rpx;
		border-radius: 999rpx;
		box-sizing: border-box;
	}

	.rank-tab--active {
		background: #7A59FF;
		color: #fff;
	}

	.podium-empty {
		display: flex;
		align-items: center;
		justify-content: center;
		min-height: 220rpx;
		padding: 8rpx 0 4rpx;
	}

	.podium-empty-text {
		font-size: 28rpx;
		color: #bbb;
	}

	.podium {
		display: flex;
		align-items: flex-end;
		justify-content: center;
		gap: 48rpx;
		padding: 8rpx 0 4rpx;
	}

	/* 满员时用 2-1-3 均分；1～2 人时不拉伸，整组居中 */
	.podium--n3 {
		gap: 24rpx;
	}

	.podium-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		position: relative;
		flex: 0 0 auto;
		width: 160rpx;
		min-height: 220rpx;
		justify-content: flex-end;
	}

	.podium--n3 .podium-item {
		flex: 1;
		width: auto;
		max-width: 200rpx;
	}

	.podium--n3 .podium-item--1 {
		order: 2;
	}

	.podium--n3 .podium-item--2 {
		order: 1;
	}

	.podium--n3 .podium-item--3 {
		order: 3;
	}

	/* 两人时仍保持「2 左 1 右」，但整组居中 */
	.podium--n2 .podium-item--1 {
		order: 2;
	}

	.podium--n2 .podium-item--2 {
		order: 1;
	}

	.crown {
		position: absolute;
		top: -20rpx;
		left: 50%;
		transform: translateX(-50%);
		color: #FFB800;
		font-size: 32rpx;
		line-height: 1;
		z-index: 2;
	}

	.podium-avatar-wrap {
		position: relative;
		border-radius: 50%;
		padding: 4rpx;
		background: #fff;
	}

	.podium-avatar-wrap--first {
		background: linear-gradient(135deg, #FFD700, #FF6B9D, #7A59FF, #4A90E2);
		padding: 6rpx;
	}

	.podium-item--1 .podium-avatar {
		width: 120rpx;
		height: 120rpx;
	}

	.podium-item--2 .podium-avatar {
		width: 96rpx;
		height: 96rpx;
	}

	.podium-item--3 .podium-avatar {
		width: 88rpx;
		height: 88rpx;
	}

	.podium-avatar {
		border-radius: 50%;
		display: block;
		background: #f5f5f5;
	}

	.podium-rank {
		width: 40rpx;
		height: 40rpx;
		border-radius: 50%;
		color: #fff;
		font-size: 22rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-top: -20rpx;
		z-index: 1;
		border: 3rpx solid #fff;
	}

	.podium-rank--1,
	.podium-rank--2 {
		background: #7A59FF;
	}

	.podium-rank--3 {
		background: #FF9500;
	}

	.podium-name {
		font-size: 26rpx;
		color: #7A59FF;
		font-weight: 500;
		margin-top: 12rpx;
		text-align: center;
		min-height: 36rpx;
		line-height: 36rpx;
	}

	.section-head {
		display: flex;
		align-items: center;
		gap: 8rpx;
		padding: 16rpx 24rpx 8rpx;
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	.staff-card {
		position: relative;
		display: flex;
		gap: 20rpx;
		align-items: stretch;
	}

	.staff-cover-wrap {
		position: relative;
		flex-shrink: 0;
	}

	.staff-cover {
		width: 200rpx;
		height: 260rpx;
		border-radius: 16rpx;
		background: #f5f5f5;
	}

	.staff-badge {
		position: absolute;
		top: 8rpx;
		left: 8rpx;
		color: #fff;
		font-size: 20rpx;
		padding: 4rpx 12rpx;
		border-radius: 8rpx;
		font-weight: 500;
	}

	.staff-info {
		flex: 1;
		min-width: 0;
		display: flex;
		flex-direction: column;
	}

	.staff-top {
		display: flex;
		flex-direction: row;
		flex-wrap: nowrap;
		align-items: center;
		height: 36rpx;
		margin-bottom: 12rpx;
		padding-right: 40rpx;
	}

	.staff-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
		line-height: 36rpx;
		height: 36rpx;
		flex-shrink: 1;
		min-width: 0;
		margin-right: 8rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.gender-age {
		display: flex;
		flex-direction: row;
		flex-wrap: nowrap;
		align-items: center;
		justify-content: center;
		height: 32rpx;
		border-radius: 8rpx;
		padding: 0 10rpx;
		box-sizing: border-box;
		flex-shrink: 0;
	}

	.gender-age--f {
		background: #FFF0F5;
	}

	.gender-age--m {
		background: #E8F3FF;
	}

	.age-sep,
	.age-num {
		font-size: 20rpx;
		line-height: 1;
		flex-shrink: 0;
	}

	.age-sep {
		color: #ccc;
		margin: 0 4rpx;
	}

	.age-num {
		color: #999;
	}

	.heart-btn {
		position: absolute;
		top: 28rpx;
		right: 28rpx;
		z-index: 2;
		padding: 4rpx;
	}

	.tag-wrap {
		display: flex;
		flex-wrap: wrap;
		gap: 8rpx;
	}

	.tag-wrap--skill {
		margin-bottom: 12rpx;
	}

	.tag-wrap--style {
		margin-bottom: 12rpx;
	}

	.skill-tag {
		display: inline-flex;
		align-items: center;
		background: #F0EBFF;
		color: #7A59FF;
		font-size: 22rpx;
		padding: 0 12rpx;
		height: 40rpx;
		border-radius: 8rpx;
		line-height: 1;
		box-sizing: border-box;
	}

	.style-tag {
		display: inline-flex;
		align-items: center;
		border: 1rpx solid #E0E0E0;
		color: #666;
		font-size: 22rpx;
		padding: 0 12rpx;
		height: 40rpx;
		border-radius: 8rpx;
		line-height: 1;
		background: #fff;
		box-sizing: border-box;
	}

	.staff-distance {
		display: flex;
		align-items: center;
		gap: 4rpx;
		font-size: 22rpx;
		color: #999;
		margin-bottom: 8rpx;
	}

	.staff-quote {
		font-size: 24rpx;
		color: #999;
		line-height: 34rpx;
		margin-bottom: 8rpx;
		overflow: hidden;
		text-overflow: ellipsis;
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		word-break: break-all;
	}

	.staff-bottom {
		display: flex;
		align-items: center;
		justify-content: flex-end;
		margin-top: auto;
		padding-top: 4rpx;
	}

	.staff-price-wrap {
		display: flex;
		align-items: baseline;
		flex-shrink: 0;
		white-space: nowrap;
	}

	.staff-price {
		font-size: 32rpx;
		font-weight: 700;
	}

	.empty-tip {
		text-align: center;
		padding: 48rpx 24rpx;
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
