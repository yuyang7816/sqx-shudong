<template>
	<view class="shell-page sub-page settings-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="设置"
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
			title="设置"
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
			title="设置"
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

		<view class="settings-stack">
			<view class="settings-hero shell-card">
				<view class="settings-hero__icon">
					<u-icon name="setting-fill" color="#7A59FF" :size="24" />
				</view>
				<view class="settings-hero__info">
					<text class="settings-hero__title">账号与服务设置</text>
					<text class="settings-hero__desc">统一管理协议、反馈渠道和账号安全操作。</text>
				</view>
			</view>

			<view class="shell-card settings-card">
				<view class="card-title">通用设置</view>
				<view
					v-for="(item, idx) in generalItems"
					:key="item.label"
					:class="['settings-row', idx < generalItems.length - 1 && 'settings-row--border']"
					@click="onItem(item)"
				>
					<view class="settings-left">
						<view class="settings-icon" :style="{ background: item.bg }">
							<image v-if="item.image" class="settings-coin-icon" :src="item.image" mode="aspectFill" />
							<u-icon v-else :name="item.icon" :color="item.color" :size="18" />
						</view>
						<view class="settings-copy">
							<text class="settings-label">{{ item.label }}</text>
							<text v-if="item.desc" class="settings-desc">{{ item.desc }}</text>
						</view>
					</view>
					<view class="settings-right">
						<text v-if="item.value" class="settings-value">{{ item.value }}</text>
						<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
					</view>
				</view>
			</view>

			<view v-if="latestFeedback" class="shell-card settings-card">
				<view class="card-title">最近反馈</view>
				<view class="settings-row" @click="goPage('/pages/feedback/index?from=settings')">
					<view class="settings-left">
						<view class="settings-icon" style="background: #EEF4FF;">
							<u-icon name="chat" color="#5B8CFF" :size="18" />
						</view>
						<view class="settings-copy">
							<text class="settings-label">{{ latestFeedback.typeLabel }}</text>
							<text class="settings-desc">{{ latestFeedback.detail }}</text>
						</view>
					</view>
					<view class="settings-right settings-right--stack">
						<text class="settings-value">{{ latestFeedback.statusText }}</text>
						<text class="settings-subvalue">{{ latestFeedback.submittedAt }}</text>
					</view>
				</view>
			</view>

			<view class="shell-card settings-card settings-card--danger">
				<view class="card-title">账号安全</view>
				<view class="settings-row" @click="goPage('/pages/settings/account-cancel')">
					<view class="settings-left">
						<view class="settings-icon" style="background: #FFF1F1;">
							<u-icon name="close-circle" color="#F56C6C" :size="18" />
						</view>
						<view class="settings-copy">
							<text class="settings-label settings-label--danger">注销账号</text>
							<text class="settings-desc">申请后将进入账号注销流程，请谨慎操作。</text>
						</view>
					</view>
					<view class="settings-right">
						<u-icon name="arrow-right" color="#F56C6C" :size="14" />
					</view>
				</view>
				<view class="settings-row settings-row--danger" @click="onLogout">
					<view class="settings-left">
						<view class="settings-icon" style="background: #FFF1F1;">
							<u-icon name="arrow-leftward" color="#F56C6C" :size="18" />
						</view>
						<view class="settings-copy">
							<text class="settings-label settings-label--danger">退出登录</text>
							<text class="settings-desc">退出当前账号并返回登录页。</text>
						</view>
					</view>
					<view class="settings-right">
						<u-icon name="arrow-right" color="#F56C6C" :size="14" />
					</view>
				</view>
			</view>

			<app-dialog-host />
		</view>
	</view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess, logout } from '@/common/auth.js'
import { showAppModal } from '@/common/dialog.js'
import { getLatestFeedback } from '@/common/mock.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }
const cacheSizeMB = ref(12.6)
const latestFeedback = ref(null)

onShow(() => {
	if (!ensurePageAccess('/pages/settings/index')) return
	latestFeedback.value = getLatestFeedback('settings') || getLatestFeedback('wallet') || getLatestFeedback('agreement')
})

const generalItems = computed(() => [
	{
		label: '用户协议',
		desc: '查看平台服务条款与使用规范。',
		icon: 'file-text',
		color: '#7A59FF',
		bg: '#F0EBFF',
		route: '/pages/agreement/index?type=user'
	},
	{
		label: '隐私协议',
		desc: '了解个人信息收集与保护规则。',
		icon: 'lock',
		color: '#5B8CFF',
		bg: '#EEF4FF',
		route: '/pages/agreement/index?type=privacy'
	},
	{
		label: '充值协议',
		desc: '了解充值规则、余额说明与消费注意事项。',
		image: '/static/images/public/jinbi.png',
		bg: '#FFF4E8',
		route: '/pages/agreement/index?type=recharge'
	},
	{
		label: '投诉建议',
		desc: '提交体验问题、投诉内容或功能建议。',
		icon: 'chat',
		color: '#5B8CFF',
		bg: '#EEF4FF',
		route: '/pages/feedback/index?from=settings'
	},
	{
		label: '清空缓存',
		desc: '清理本地缓存，释放存储空间。',
		icon: 'trash',
		color: '#909399',
		bg: '#F5F6F7',
		value: `${cacheSizeMB.value.toFixed(1)}MB`,
		action: 'cache'
	}
])

function onItem(item) {
	if (item.action === 'cache') {
		cacheSizeMB.value = 0
		uni.showToast({ title: '缓存已清空', icon: 'success' })
		return
	}
	goPage(item.route)
}

function onLogout() {
	showAppModal({
		title: '退出登录',
		content: '确定退出当前账号吗？',
			success(res) {
				if (!res.confirm) return
				logout()
				uni.showToast({ title: '已退出登录', icon: 'success' })
				setTimeout(() => {
					goPage('/pages/profile/index', 'switchTab')
				}, 300)
			}
		})
}
</script>

<style lang="scss" scoped>
.settings-page {
	padding-bottom: calc(32rpx + env(safe-area-inset-bottom));
}

.settings-stack {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
	padding: 20rpx 24rpx 0;
}

.settings-hero {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 28rpx;
}

.settings-hero__icon {
	width: 80rpx;
	height: 80rpx;
	border-radius: 22rpx;
	background: #F0EBFF;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.settings-hero__info {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 8rpx;
}

.settings-hero__title {
	font-size: 32rpx;
	font-weight: 700;
	color: #333;
	line-height: 1.35;
}

.settings-hero__desc {
	font-size: 24rpx;
	color: #909399;
	line-height: 1.55;
}

.settings-card {
	padding: 8rpx 28rpx;
}

.settings-card--danger {
	padding-bottom: 0;
}

.card-title {
	padding: 20rpx 0 12rpx;
	font-size: 28rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.settings-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	gap: 20rpx;
	padding: 24rpx 0;
}

.settings-row--border {
	border-bottom: 1rpx solid #F0F1F5;
}

.settings-left {
	flex: 1;
	min-width: 0;
	display: flex;
	align-items: center;
	gap: 18rpx;
}

.settings-icon {
	width: 64rpx;
	height: 64rpx;
	border-radius: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.settings-coin-icon {
	width: 36rpx;
	height: 36rpx;
}

.settings-copy {
	flex: 1;
	min-width: 0;
	display: flex;
	flex-direction: column;
	gap: 6rpx;
}

.settings-label {
	font-size: 28rpx;
	font-weight: 500;
	color: #333;
	line-height: 1.35;
}

.settings-label--danger {
	color: #F56C6C;
}

.settings-desc {
	font-size: 24rpx;
	color: #909399;
	line-height: 1.5;
}

.settings-right {
	display: flex;
	align-items: center;
	gap: 8rpx;
	flex-shrink: 0;
}

.settings-right--stack {
	flex-direction: column;
	align-items: flex-end;
	gap: 6rpx;
}

.settings-value {
	font-size: 24rpx;
	color: #999;
}

.settings-subvalue {
	font-size: 22rpx;
	color: #C0C4CC;
}
</style>
