<template>
	<view class="shell-page sub-page agreement-page">
		<!-- #ifdef H5 -->
		<u-navbar
			:title="navTitle"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/settings/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			:title="navTitle"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/settings/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			:title="navTitle"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/settings/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		/>
		<!-- #endif -->

		<view class="agreement-header">
			<view class="gavel-circle">
				<u-icon name="file-text-fill" color="#FFFFFF" :size="28" />
			</view>
			<text class="agreement-main-title">{{ doc.title }}</text>
			<text v-if="doc.intro" class="agreement-intro">{{ doc.intro }}</text>
			<text v-if="doc.updateDate" class="agreement-meta">更新于 {{ doc.updateDate }}</text>
		</view>

		<view class="agreement-card shell-card">
			<!-- 管理端 CMS 富文本 -->
			<rich-text v-if="doc.htmlContent" class="agreement-html" :nodes="doc.htmlContent" />

			<!-- 无 HTML 时的兜底结构（仅用户协议旧数据） -->
			<template v-else>
				<view v-if="doc.serviceDesc" class="agreement-section">
					<view class="section-head">
						<view class="section-bar" />
						<text class="section-title">内容说明</text>
					</view>
					<text class="section-body">{{ doc.serviceDesc }}</text>
				</view>
				<view v-if="doc.privacyText" class="agreement-section agreement-section--last">
					<view class="privacy-box">
						<view class="privacy-icon-wrap">
							<u-icon name="lock-fill" color="#7A59FF" :size="18" />
						</view>
						<text class="privacy-text">{{ doc.privacyText }}</text>
					</view>
				</view>
			</template>
		</view>
	</view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { goBackOrHome } from '@/common/nav.js'
import { getAgreementDocument, prefetchAgreementDocument } from '@/common/mock.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }

const agreementType = ref('user')
const doc = ref(getAgreementDocument('user'))

const navTitle = computed(() => {
	if (agreementType.value === 'privacy') return '隐私协议'
	if (agreementType.value === 'recharge') return '充值协议'
	return '用户协议'
})

onLoad(async (query) => {
	const type = normalizeType(query?.type, query?.from)
	agreementType.value = type
	doc.value = getAgreementDocument(type)
	try {
		const remote = await prefetchAgreementDocument(type)
		if (remote) doc.value = remote
	} catch (e) {
		/* ignore */
	}
})

function normalizeType(type, from) {
	const t = String(type || '').trim().toLowerCase()
	if (t === 'privacy' || t === 'recharge' || t === 'user') return t
	// 兼容旧链接 from=wallet
	if (from === 'wallet') return 'recharge'
	return 'user'
}
</script>

<style lang="scss" scoped>
.agreement-page {
	background: linear-gradient(180deg, #F5F7FF 0%, #FAFBFF 100%);
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
}

.agreement-header {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 8rpx 48rpx 0;
	text-align: center;
}

.gavel-circle {
	width: 128rpx;
	height: 128rpx;
	border-radius: 50%;
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	margin-bottom: 28rpx;
	box-shadow: 0 8rpx 28rpx rgba(122, 89, 255, 0.28);
}

.agreement-main-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #3D3566;
	line-height: 1.45;
	margin-bottom: 16rpx;
}

.agreement-intro {
	font-size: 26rpx;
	color: #999;
	line-height: 1.65;
	max-width: 620rpx;
}

.agreement-meta {
	margin-top: 12rpx;
	font-size: 22rpx;
	color: #B0B0B8;
}

.agreement-card {
	margin-top: 24rpx;
	padding: 32rpx 28rpx 28rpx;
}

.agreement-html {
	display: block;
	font-size: 28rpx;
	color: #444;
	line-height: 1.75;
	word-break: break-word;
}

.agreement-section {
	margin-bottom: 32rpx;
}

.agreement-section--last {
	margin-bottom: 0;
}

.section-head {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 16rpx;
}

.section-bar {
	width: 8rpx;
	height: 28rpx;
	border-radius: 8rpx;
	background: #7A59FF;
}

.section-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.section-body {
	font-size: 26rpx;
	color: #666;
	line-height: 1.7;
}

.privacy-box {
	display: flex;
	gap: 16rpx;
	padding: 24rpx;
	border-radius: 16rpx;
	background: #F7F5FF;
}

.privacy-icon-wrap {
	width: 48rpx;
	height: 48rpx;
	border-radius: 12rpx;
	background: #EFEAFF;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.privacy-text {
	flex: 1;
	font-size: 26rpx;
	color: #555;
	line-height: 1.7;
}
</style>
