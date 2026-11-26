<template>
	<view class="shell-page sub-page feedback-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="投诉建议"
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
			title="投诉建议"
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
			title="投诉建议"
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

		<view class="feedback-stack">
			<!-- 选择类型 2x2 -->
			<view class="form-section">
				<view class="block-title">选择类型</view>
				<view class="type-grid">
					<view
						v-for="item in feedbackTypes"
						:key="item.key"
						:class="['type-card', selectedType === item.key && 'type-card--active']"
						@click="selectedType = item.key"
					>
						<u-icon
							:name="item.icon"
							:color="selectedType === item.key ? '#FFFFFF' : '#7A59FF'"
							:size="20"
						/>
						<text class="type-label">{{ item.label }}</text>
					</view>
				</view>
			</view>

			<!-- 详情说明 -->
			<view class="form-section">
				<view class="block-title">详情说明</view>
				<view class="textarea-card">
					<u-textarea
						v-model="detail"
						placeholder="请详细描述您的体验或建议..."
						:maxlength="500"
						height="180"
						border="none"
						:count="false"
						:customStyle="textareaStyle"
					/>
					<text class="char-counter char-counter--inner">{{ detailLength }}/500</text>
				</view>
			</view>

			<!-- 证据上传 -->
			<view class="form-section">
				<view class="block-title block-title--counter">
					<text>证据上传</text>
					<text class="upload-limit">最多3张</text>
				</view>
				<view class="upload-row">
					<view
						v-for="(img, idx) in imageList"
						:key="`${img}-${idx}`"
						class="upload-preview"
					>
						<!-- TODO: replace placeholder image -->
						<image class="upload-thumb" :src="img" mode="aspectFill" />
						<view class="upload-remove" @click.stop="onRemoveImage(idx)">
							<u-icon name="close" color="#FFFFFF" :size="10" />
						</view>
					</view>
					<view
						v-if="imageList.length < 3"
						class="upload-add"
						@click="onAddImage"
					>
						<u-icon name="plus" color="#7A59FF" :size="24" />
						<text class="upload-add-text">添加图片</text>
					</view>
				</view>
			</view>

			<!-- 联系方式 -->
			<view class="form-section">
				<view class="block-title">联系方式</view>
				<view class="input-card">
					<u-input
						v-model="contact"
						placeholder="邮箱或手机号码"
						border="none"
						:customStyle="inputStyle"
					/>
				</view>
			</view>
		</view>

		<!-- 提交反馈 -->
		<view class="shell-fixed-bar submit-bar">
			<view class="submit-btn" @click="onSubmit">提交反馈</view>
			<text class="submit-tip">提交后我们将在 1-3 个工作日内处理并给予答复。</text>
		</view>
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import {
	feedbackTypeOptions,
	getFeedbackContext,
	buildFeedbackPayload,
	saveFeedbackDraft
} from '@/common/mock.js'
import { goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }

const feedbackTypes = feedbackTypeOptions
const selectedType = ref('feature')
const detail = ref('')
const contact = ref('')
const imageList = ref([])
const entryFrom = ref('')

const detailLength = computed(() => detail.value.length)

const textareaStyle = {
	padding: '24rpx 28rpx 56rpx',
	fontSize: '28rpx',
	lineHeight: '1.6',
	background: 'transparent'
}

const inputStyle = {
	padding: '0 28rpx',
	fontSize: '28rpx',
	height: '44px',
	background: 'transparent'
}

onLoad((query) => {
	const ctx = getFeedbackContext(query || {})
	selectedType.value = ctx.defaultType
	detail.value = ctx.defaultDetail
	contact.value = ctx.defaultContact
	entryFrom.value = ctx.from
})

onShow(() => {
	ensurePageAccess('/pages/feedback/index')
})

function onAddImage() {
	if (imageList.value.length >= 3) {
		uni.showToast({ title: '最多上传3张图片', icon: 'none' })
		return
	}
	uni.chooseImage({
		count: 3 - imageList.value.length,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success: (res) => {
			const remain = 3 - imageList.value.length
			imageList.value.push(...res.tempFilePaths.slice(0, remain))
		},
		fail: () => {
			if (imageList.value.length < 3) {
				imageList.value.push(LOGO)
			}
		}
	})
}

function onRemoveImage(idx) {
	imageList.value.splice(idx, 1)
}

function onSubmit() {
	const text = detail.value.trim()
	if (!text) {
		uni.showToast({ title: '请填写详情说明', icon: 'none' })
		return
	}
	const payload = buildFeedbackPayload({
		type: selectedType.value,
		detail: text,
		contact: contact.value,
		images: [...imageList.value],
		from: entryFrom.value
	})
	saveFeedbackDraft(payload)
	console.log('[feedback] submit', payload)
	uni.showToast({ title: '反馈已提交', icon: 'success' })
	setTimeout(() => {
		// 有上一页回上一页（聊天/设置/钱包等），无栈再回首页；禁止硬跳设置
		goBackOrHome('/pages/confession/index')
	}, 800)
}
</script>

<style lang="scss" scoped>
.feedback-page {
	--shell-section-gap: 32rpx;
	--shell-ctrl-h: 88rpx;
	min-height: 100vh;
	background: #F5F7FF;
	padding-bottom: calc(240rpx + env(safe-area-inset-bottom));
	box-sizing: border-box;
}

.feedback-stack {
	display: flex;
	flex-direction: column;
	gap: var(--shell-section-gap);
	padding: 16rpx 32rpx 0;
	box-sizing: border-box;
}

.form-section {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}

.block-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333333;
	line-height: 1.4;
}

.block-title--counter {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.char-counter,
.upload-limit {
	font-size: 24rpx;
	font-weight: 400;
	color: #999999;
	line-height: 1;
}

.type-grid {
	display: grid;
	grid-template-columns: repeat(2, 1fr);
	gap: 20rpx;
}

.type-card {
	display: flex;
	align-items: center;
	justify-content: flex-start;
	gap: 16rpx;
	height: var(--shell-ctrl-h);
	padding: 0 28rpx;
	border-radius: 20rpx;
	background: #F0EBFF;
	border: 2rpx solid rgba(122, 89, 255, 0.12);
	box-sizing: border-box;
}

.type-card--active {
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 50%, #5A3AE0 100%);
	border-color: transparent;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
}

.type-label {
	font-size: 28rpx;
	font-weight: 500;
	color: #7A59FF;
	line-height: 1.2;
}

.type-card--active .type-label {
	color: #FFFFFF;
}

.textarea-card {
	position: relative;
	min-height: 360rpx;
	background: #FFFFFF;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.1);
	overflow: hidden;
	box-sizing: border-box;
}

.char-counter--inner {
	position: absolute;
	right: 28rpx;
	bottom: 20rpx;
	pointer-events: none;
}

.upload-row {
	display: flex;
	flex-wrap: wrap;
	gap: 20rpx;
	align-items: flex-start;
}

.upload-add,
.upload-preview {
	width: 200rpx;
	height: 200rpx;
	border-radius: 20rpx;
	box-sizing: border-box;
	flex-shrink: 0;
}

.upload-add {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	border: 2rpx dashed #C8B8F0;
	background: #FAFAFE;
}

.upload-add:active {
	opacity: 0.85;
}

.upload-add-text {
	font-size: 24rpx;
	color: #999999;
	line-height: 1.2;
}

.upload-preview {
	position: relative;
	overflow: hidden;
	background: #F5F6F7;
}

.upload-thumb {
	width: 100%;
	height: 100%;
	display: block;
}

.upload-remove {
	position: absolute;
	top: 8rpx;
	right: 8rpx;
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.5);
	display: flex;
	align-items: center;
	justify-content: center;
}

.input-card {
	background: #FFFFFF;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.1);
	overflow: hidden;
	box-sizing: border-box;
	min-height: var(--shell-ctrl-h);
	display: flex;
	align-items: center;
}

.submit-bar {
	background: transparent;
	box-shadow: none;
	padding-top: 0;
	display: flex;
	flex-direction: column;
	align-items: stretch;
}

.submit-tip {
	display: block;
	text-align: center;
	font-size: 24rpx;
	color: #999999;
	line-height: 1.5;
	margin-top: 16rpx;
	padding: 0 8rpx;
}

.submit-btn {
	width: 100%;
	height: var(--shell-ctrl-h);
	border-radius: 999rpx;
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 50%, #5A3AE0 100%);
	color: #FFFFFF;
	font-size: 32rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
}

.submit-btn:active {
	opacity: 0.92;
}
</style>
