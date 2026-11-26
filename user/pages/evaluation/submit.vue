<template>
	<view class="shell-page sub-page eval-submit-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="提交评价"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="提交评价"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="提交评价"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->

		<view class="eval-stack">
			<!-- 关联订单 -->
			<view class="shell-card order-card" @click="onOrderClick">
				<view class="form-section">
					<view class="block-title">关联订单</view>
					<view class="order-head">
						<image class="order-avatar" :src="orderInfo.staffAvatar || LOGO" mode="aspectFill" />
						<view class="order-body">
							<text class="order-staff">{{ orderInfo.staffName }}</text>
							<text class="order-service">{{ orderInfo.serviceLabel }}</text>
							<text class="order-no">订单号 {{ orderInfo.orderNo }}</text>
						</view>
						<view class="order-side">
							<text class="order-price">¥{{ orderInfo.amount }}</text>
							<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
						</view>
					</view>
				</view>
			</view>

			<!-- 星级评分 -->
			<view class="shell-card form-card">
				<view class="form-section">
					<view class="block-title">星级评分</view>
					<view class="rate-row">
						<u-rate
							v-model="score"
							activeColor="#FFB800"
							inactiveColor="#E8E8E8"
							:size="24"
							:gutter="8"
						/>
						<text :class="['rate-hint', scoreHintClass]">{{ scoreHint }}</text>
					</view>
				</view>
			</view>

			<!-- 评价内容 -->
			<view class="shell-card form-card">
				<view class="form-section">
					<view class="block-title block-title--counter">
						<text>评价内容</text>
						<text class="char-counter">{{ contentLength }}/200</text>
					</view>
					<view class="textarea-wrap">
						<u-textarea
							v-model="content"
							placeholder="分享你的体验，帮助其他用户了解服务..."
							:maxlength="200"
							height="160"
							border="none"
							:customStyle="textareaStyle"
						/>
					</view>
				</view>
			</view>
		</view>

		<!-- 提交评价 -->
		<view class="shell-fixed-bar submit-bar">
			<u-button
				type="primary"
				text="提交评价"
				color="#7A59FF"
				:customStyle="submitBtnStyle"
				@click="onSubmit"
			/>
		</view>
	</view>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { LOGO } from '@/common/shell-theme.js'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	getEvaluationSubmitContext,
	buildEvaluationSubmitPayload,
	saveEvaluationSubmitDraft,
	markUserOrderEvaluated
} from '@/common/mock.js'

const score = ref(0)
const content = ref('')
const submitting = ref(false)

const orderInfo = reactive({
	orderNo: 'SM8291038',
	orderId: 'o3',
	staffId: 's2',
	staffName: 'Sarah Zhang',
	staffAvatar: '',
	serviceType: '深度聊天',
	serviceLabel: '深度聊天 | 1小时服务',
	amount: '120.00'
})

const contentLength = computed(() => content.value.length)

const scoreHint = computed(() => {
	if (score.value <= 0) return '请选择评分'
	if (score.value >= 4) return '非常满意'
	if (score.value === 3) return '一般'
	return '有待改进'
})

const scoreHintClass = computed(() => {
	if (score.value <= 0) return 'rate-hint--idle'
	if (score.value >= 4) return 'rate-hint--good'
	if (score.value === 3) return 'rate-hint--mid'
	return 'rate-hint--low'
})

const textareaStyle = {
	padding: '20rpx 24rpx',
	fontSize: '28rpx',
	lineHeight: '1.5',
	background: 'transparent'
}

const submitBtnStyle = {
	width: '100%',
	height: '44px',
	borderRadius: '22px',
	fontSize: '16px',
	fontWeight: '600'
}

onLoad((query) => {
	const ctx = getEvaluationSubmitContext(query || {})
	orderInfo.orderNo = ctx.orderNo
	orderInfo.orderId = ctx.orderId
	orderInfo.staffId = ctx.staffId
	orderInfo.staffName = ctx.staffName
	orderInfo.staffAvatar = ctx.staffAvatar || ''
	orderInfo.serviceType = ctx.serviceType
	orderInfo.serviceLabel = ctx.serviceLabel || ctx.serviceType
	orderInfo.amount = ctx.amount
})

onShow(() => {
	ensurePageAccess('/pages/evaluation/submit')
})

function onOrderClick() {
	goPage(`/pages/order/detail?id=${encodeURIComponent(orderInfo.orderNo)}`)
}

async function onSubmit() {
	if (submitting.value) return
	if (score.value < 1) {
		uni.showToast({ title: '请先选择星级评分', icon: 'none' })
		return
	}
	const payload = buildEvaluationSubmitPayload({
		orderNo: orderInfo.orderNo,
		orderId: orderInfo.orderId,
		staffId: orderInfo.staffId,
		staffName: orderInfo.staffName,
		serviceType: orderInfo.serviceType,
		serviceLabel: orderInfo.serviceLabel,
		score: score.value,
		content: content.value
	})
	submitting.value = true
	try {
		await saveEvaluationSubmitDraft(payload)
		markUserOrderEvaluated(orderInfo.orderNo)
		uni.showToast({ title: '评价已提交', icon: 'success' })
		setTimeout(() => {
			goPage('/pages/evaluation/center', 'redirectTo')
		}, 600)
	} catch (e) {
		uni.showToast({
			title: e?.message || '评价提交失败',
			icon: 'none'
		})
	} finally {
		submitting.value = false
	}
}
</script>

<style lang="scss" scoped>
.eval-submit-page {
	--shell-section-gap: 28rpx;
	min-height: 100vh;
	background: #F5F7FF;
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
	box-sizing: border-box;
}

.eval-stack {
	display: flex;
	flex-direction: column;
	gap: var(--shell-section-gap);
	padding-top: 8rpx;
}

.eval-stack .shell-card {
	margin: 0 24rpx;
}

.form-section {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}

.block-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.block-title--counter {
	display: flex;
	align-items: center;
	justify-content: space-between;
}

.char-counter {
	font-size: 24rpx;
	font-weight: 400;
	color: #999;
	line-height: 1;
}

.order-card:active {
	opacity: 0.92;
}

.order-head {
	display: flex;
	align-items: center;
	gap: 20rpx;
}

.order-avatar {
	width: 80rpx;
	height: 80rpx;
	border-radius: 50%;
	flex-shrink: 0;
	background: #F5F6F7;
}

.order-body {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.order-staff {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.order-service {
	font-size: 24rpx;
	color: #999;
	line-height: 1.3;
}

.order-no {
	font-size: 22rpx;
	color: #BBB;
	line-height: 1.3;
}

.order-side {
	flex-shrink: 0;
	display: flex;
	flex-direction: column;
	align-items: flex-end;
	justify-content: center;
	gap: 8rpx;
	min-height: 80rpx;
}

.order-price {
	font-size: 32rpx;
	font-weight: 700;
	color: #7A59FF;
	line-height: 1;
	white-space: nowrap;
}

.rate-row {
	display: flex;
	align-items: center;
	gap: 24rpx;
	min-height: 48rpx;
}

.rate-hint {
	font-size: 26rpx;
	line-height: 1;
}

.rate-hint--idle {
	color: #999;
}

.rate-hint--good {
	color: #FF9500;
	font-weight: 500;
}

.rate-hint--mid {
	color: #999;
}

.rate-hint--low {
	color: #FA3534;
}

.textarea-wrap {
	width: 100%;
	min-height: 200rpx;
	background: #F0EBFF;
	border-radius: 20rpx;
	overflow: hidden;
	box-sizing: border-box;
}

.submit-bar {
	box-sizing: border-box;
}
</style>
