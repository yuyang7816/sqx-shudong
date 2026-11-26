<template>
	<view class="shell-page sub-page help-detail-page">
		<!-- #ifdef H5 -->
		<u-navbar :title="navTitle" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/help/index')" bgColor="#F5F7FF" :placeholder="true"
			:titleStyle="navTitleStyle" />
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :title="navTitle" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/help/index')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle" />
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :title="navTitle" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/help/index')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="navTitleStyle" />
		<!-- #endif -->

		<view class="shell-card detail-card">
			<text class="detail-title">{{ doc.title }}</text>
			<view v-if="doc.content" class="detail-parse-wrap">
				<u-parse
					:content="doc.content"
					:previewImg="true"
					:selectable="true"
					:tagStyle="tagStyle"
					containerStyle="overflow:hidden;max-width:100%;"
				/>
			</view>
			<view v-else class="detail-empty">暂无内容</view>
		</view>
	</view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { fetchHelpDetail } from '@/common/mock.js'
import { goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }
const doc = ref({ title: '', content: '' })
const navTitle = computed(() => {
	const t = doc.value.title || '帮助详情'
	return t.length > 10 ? `${t.slice(0, 10)}…` : t
})

const tagStyle = {
	p: 'margin: 0 0 16px; font-size: 15px; line-height: 1.75; color: #555;',
	img: 'max-width: 100% !important; height: auto !important; display: block; margin: 12px 0; border-radius: 8px;',
	div: 'max-width: 100%; overflow: hidden;',
	h1: 'font-size: 20px; font-weight: 700; color: #333; margin: 12px 0;',
	h2: 'font-size: 18px; font-weight: 700; color: #333; margin: 12px 0;',
	h3: 'font-size: 16px; font-weight: 700; color: #333; margin: 10px 0;',
	span: 'line-height: 1.75;',
	li: 'margin: 6px 0; line-height: 1.7; color: #555;'
}

onLoad(async (query) => {
	const id = query?.id
	if (!id) {
		uni.showToast({ title: '参数错误', icon: 'none' })
		return
	}
	try {
		doc.value = await fetchHelpDetail(id)
	} catch (e) {
		uni.showToast({ title: e?.message || '加载失败', icon: 'none' })
	}
})
</script>

<style lang="scss" scoped>
.help-detail-page {
	min-height: 100vh;
	background: linear-gradient(180deg, #F5F7FF 0%, #FAFBFF 100%);
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}
.detail-card {
	margin: 24rpx;
	padding: 36rpx 28rpx 40rpx;
	overflow: hidden;
}
.detail-title {
	display: block;
	font-size: 36rpx;
	font-weight: 700;
	color: #333;
	margin-bottom: 28rpx;
	line-height: 1.45;
}
.detail-parse-wrap {
	width: 100%;
	overflow: hidden;
	word-break: break-word;
}
.detail-parse-wrap :deep(img),
.detail-parse-wrap :deep(._img),
.detail-parse-wrap :deep(image) {
	max-width: 100% !important;
	height: auto !important;
	display: block;
}
.detail-parse-wrap :deep(p),
.detail-parse-wrap :deep(div),
.detail-parse-wrap :deep(section) {
	max-width: 100%;
	overflow: hidden;
	word-break: break-word;
}
.detail-empty {
	color: #999;
	font-size: 26rpx;
}
</style>
