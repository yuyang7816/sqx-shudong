<template>
	<view class="shell-page sub-page cancel-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="注销账号"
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
			title="注销账号"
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
			title="注销账号"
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

		<view class="cancel-stack">
			<view class="shell-card cancel-hero">
				<view class="cancel-icon-wrap">
					<u-icon name="close-circle-fill" color="#F56C6C" :size="26" />
				</view>
				<text class="cancel-title">注销后账号将无法恢复</text>
				<text class="cancel-desc">请在确认余额、订单和历史记录处理完毕后再提交申请，避免影响后续服务使用。</text>
			</view>

			<view class="shell-card cancel-card">
				<view class="card-title">注销前请确认</view>
				<view v-for="(item, idx) in notices" :key="idx" :class="['notice-row', idx < notices.length - 1 && 'notice-row--border']">
					<view class="notice-dot">{{ idx + 1 }}</view>
					<text class="notice-text">{{ item }}</text>
				</view>
			</view>

			<view class="shell-card cancel-card">
				<view class="card-title">处理方式</view>
				<view class="action-row" @click="goPage('/pages/feedback/index?from=cancel-account')">
					<view class="action-left">
						<view class="action-icon">
							<u-icon name="chat" color="#7A59FF" :size="18" />
						</view>
						<view class="action-copy">
							<text class="action-label">联系平台提交申请</text>
							<text class="action-desc">通过投诉建议页提交注销申请，客服会进一步核验身份。</text>
						</view>
					</view>
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>

			<view v-if="latestCancelRequest" class="shell-card cancel-card">
				<view class="card-title">当前申请状态</view>
				<view class="status-row">
					<view class="status-pill">{{ latestCancelRequest.statusText }}</view>
					<text class="status-time">{{ latestCancelRequest.submittedAt }}</text>
				</view>
				<text class="status-detail">{{ latestCancelRequest.detail }}</text>
			</view>
		</view>

		<view class="shell-fixed-bar cancel-bar">
			<view class="cancel-btn" @click="onSubmit">申请注销账号</view>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import { showAppModal } from '@/common/dialog.js'
import { getLatestFeedback } from '@/common/mock.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }
const latestCancelRequest = ref(null)

const notices = [
	'账号注销后，个人资料、订单记录、反馈记录等内容将无法继续查询。',
	'若钱包内仍有金币余额、未完结订单或售后事项，请先处理完成后再发起申请。',
	'注销申请提交后将由人工客服审核，审核期间可能需要补充身份校验信息。'
]

onShow(() => {
	if (!ensurePageAccess('/pages/settings/account-cancel')) return
	latestCancelRequest.value = getLatestFeedback('cancel-account')
})

function onSubmit() {
	showAppModal({
		title: '确认申请注销',
		content: '是否前往投诉建议页提交注销申请？',
		success: (res) => {
			if (res.confirm) {
				goPage('/pages/feedback/index?from=cancel-account')
			}
		}
	})
}
</script>

<style lang="scss" scoped>
.cancel-page {
	padding-bottom: calc(180rpx + env(safe-area-inset-bottom));
}

.cancel-stack {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
	padding: 20rpx 24rpx 0;
}

.cancel-hero {
	display: flex;
	flex-direction: column;
	align-items: center;
	text-align: center;
	gap: 16rpx;
	padding: 40rpx 32rpx;
}

.cancel-icon-wrap {
	width: 96rpx;
	height: 96rpx;
	border-radius: 50%;
	background: #FFF1F1;
	display: flex;
	align-items: center;
	justify-content: center;
}

.cancel-title {
	font-size: 34rpx;
	font-weight: 700;
	color: #333;
	line-height: 1.4;
}

.cancel-desc {
	font-size: 25rpx;
	color: #909399;
	line-height: 1.65;
}

.cancel-card {
	padding: 8rpx 28rpx;
}

.card-title {
	padding: 20rpx 0 12rpx;
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.notice-row {
	display: flex;
	align-items: flex-start;
	gap: 16rpx;
	padding: 24rpx 0;
}

.notice-row--border,
.action-row {
	border-bottom: 1rpx solid #F0F1F5;
}

.notice-dot {
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	background: #F0EBFF;
	color: #7A59FF;
	font-size: 22rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.notice-text {
	flex: 1;
	font-size: 26rpx;
	color: #666;
	line-height: 1.65;
}

.action-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 20rpx;
	padding: 24rpx 0;
	border-bottom: none;
}

.action-left {
	flex: 1;
	min-width: 0;
	display: flex;
	align-items: center;
	gap: 18rpx;
}

.action-icon {
	width: 64rpx;
	height: 64rpx;
	border-radius: 18rpx;
	background: #F0EBFF;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.action-copy {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.action-label {
	font-size: 28rpx;
	font-weight: 500;
	color: #333;
	line-height: 1.35;
}

.action-desc {
	font-size: 24rpx;
	color: #909399;
	line-height: 1.5;
}

.status-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 16rpx;
	padding: 12rpx 0 16rpx;
}

.status-pill {
	padding: 10rpx 20rpx;
	border-radius: 999rpx;
	background: #FFF1F1;
	color: #F56C6C;
	font-size: 24rpx;
	font-weight: 600;
	line-height: 1;
}

.status-time {
	font-size: 22rpx;
	color: #C0C4CC;
	line-height: 1.2;
}

.status-detail {
	font-size: 25rpx;
	color: #666;
	line-height: 1.65;
	padding-bottom: 20rpx;
}

.cancel-bar {
	background: transparent;
	box-shadow: none;
	padding: 16rpx 24rpx;
}

.cancel-btn {
	width: 100%;
	height: 88rpx;
	border-radius: 999rpx;
	background: linear-gradient(135deg, #FF8A8A 0%, #F56C6C 100%);
	color: #fff;
	font-size: 30rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
	box-shadow: 0 10rpx 26rpx rgba(245, 108, 108, 0.28);
}
</style>
