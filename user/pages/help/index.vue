<template>
	<view class="shell-page sub-page help-page">
		<!-- #ifdef H5 -->
		<u-navbar title="帮助中心" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')" bgColor="#F5F7FF" :placeholder="true"
			:titleStyle="navTitleStyle" />
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="帮助中心" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle" />
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="帮助中心" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle" />
		<!-- #endif -->

		<view v-if="loading" class="help-empty">加载中...</view>
		<view v-else-if="!flatList.length" class="help-empty">暂无帮助内容</view>
		<view v-else class="help-stack">
			<view v-for="section in flatList" :key="section.classifyId" class="help-section">
				<text class="help-section-title">{{ section.classifyName }}</text>
				<view class="shell-card help-card">
					<view
						v-for="(item, idx) in section.articles"
						:key="item.id"
						:class="['help-cell', idx < section.articles.length - 1 && 'help-cell--border']"
						@click="goPage(`/pages/help/detail?id=${item.id}`)"
					>
						<text class="help-cell-title">{{ item.title }}</text>
						<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
					</view>
				</view>
			</view>
		</view>
	</view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { fetchHelpList } from '@/common/mock.js'
import { goBackOrHome, goPage } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }
const groups = ref([])
const loading = ref(true)

const flatList = computed(() =>
	(groups.value || []).filter(g => Array.isArray(g.articles) && g.articles.length > 0)
)

onShow(async () => {
	loading.value = true
	try {
		groups.value = await fetchHelpList()
	} catch (e) {
		uni.showToast({ title: e?.message || '加载失败', icon: 'none' })
		groups.value = []
	} finally {
		loading.value = false
	}
})
</script>

<style lang="scss" scoped>
.help-page {
	min-height: 100vh;
	background: linear-gradient(180deg, #F5F7FF 0%, #FAFBFF 100%);
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}
.help-stack {
	padding: 8rpx 24rpx 24rpx;
}
.help-section {
	margin-top: 28rpx;
}
.help-section-title {
	display: block;
	padding: 0 8rpx 16rpx;
	font-size: 26rpx;
	font-weight: 600;
	color: #8B849C;
}
.help-card {
	padding: 0 8rpx;
	overflow: hidden;
}
.help-cell {
	display: flex;
	align-items: center;
	justify-content: space-between;
	min-height: 96rpx;
	padding: 28rpx 24rpx;
	box-sizing: border-box;
}
.help-cell--border {
	border-bottom: 1rpx solid #F0F0F5;
}
.help-cell-title {
	flex: 1;
	padding-right: 20rpx;
	font-size: 30rpx;
	color: #333;
	line-height: 1.45;
}
.help-empty {
	padding: 120rpx 40rpx;
	text-align: center;
	color: #999;
	font-size: 26rpx;
}
</style>
