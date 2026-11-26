<template>
	<view class="shell-page sub-page profile-detail-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="个人资料"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="个人资料"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="个人资料"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/profile/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->

		<view class="avatar-section">
			<view class="avatar-wrap" @click="onAvatarClick">
				<image class="avatar-img" :src="form.avatar" mode="aspectFill" />
				<view class="camera-badge">
					<u-icon name="camera-fill" color="#fff" :size="12" />
				</view>
			</view>
			<text class="avatar-hint">点击头像更换</text>
		</view>

		<view class="info-card">
			<view class="info-row" @click="onEditNickname">
				<text class="info-label">昵称</text>
				<view class="info-right">
					<text class="info-value">{{ form.nickname }}</text>
					<u-icon name="edit-pen" color="#7A59FF" :size="14" />
				</view>
			</view>
			<view class="info-divider" />
			<view class="info-row">
				<text class="info-label">手机号</text>
				<view class="info-right">
					<text class="info-value info-value--muted">{{ maskPhone(form.phone) }}</text>
				</view>
			</view>
		</view>

		<view class="save-bar">
			<view class="save-btn" :class="{ 'save-btn--disabled': saving }" @click="onSave">
				{{ saving ? '保存中...' : '保存' }}
			</view>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { LOGO } from '@/common/shell-theme.js'
import { getCurrentUserProfile } from '@/common/auth.js'
import { showAppModal } from '@/common/dialog.js'
import { fetchCurrentUser, saveUserProfile } from '@/common/mock.js'
import { goBackOrHome } from '@/common/nav.js'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'

const saving = ref(false)
const form = reactive({
	avatar: LOGO,
	nickname: '',
	phone: ''
})

function maskPhone(phone = '') {
	const p = String(phone || '')
	if (p.length < 7) return p || '--'
	return `${p.slice(0, 3)}****${p.slice(-4)}`
}

function fillForm(profile) {
	if (!profile) return
	form.avatar = profile.avatar || LOGO
	form.nickname = profile.nickname || ''
	form.phone = profile.phone || ''
}

onShow(() => {
	fillForm(getCurrentUserProfile())
	fetchCurrentUser()
		.then((profile) => {
			if (profile) fillForm(profile)
			else fillForm(getCurrentUserProfile())
		})
		.catch(() => {})
})

function onAvatarClick() {
	uni.chooseImage({
		count: 1,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success: (res) => {
			form.avatar = res.tempFilePaths?.[0] || form.avatar
		}
	})
}

function onEditNickname() {
	showAppModal({
		title: '修改昵称',
		editable: true,
		maxlength: 20,
		placeholderText: '请输入昵称',
		content: form.nickname,
		success: (res) => {
			if (!res.confirm) return
			const next = String(res.content || '').trim()
			if (!next) {
				uni.showToast({ title: '昵称不能为空', icon: 'none' })
				return
			}
			form.nickname = next
		}
	})
}

async function onSave() {
	if (saving.value) return
	const nickname = String(form.nickname || '').trim()
	if (!nickname) {
		uni.showToast({ title: '请填写昵称', icon: 'none' })
		return
	}
	saving.value = true
	try {
		const saved = await saveUserProfile({
			nickname,
			avatar: form.avatar
		})
		fillForm(saved || getCurrentUserProfile())
		uni.showToast({ title: '资料已保存', icon: 'success' })
		setTimeout(() => {
			goBackOrHome('/pages/profile/index')
		}, 600)
	} catch (e) {
		uni.showToast({
			title: e?.message || '保存失败',
			icon: 'none'
		})
	} finally {
		saving.value = false
	}
}
</script>

<style lang="scss" scoped>
.profile-detail-page {
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.avatar-section {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 24rpx 0 36rpx;
}

.avatar-wrap {
	position: relative;
	width: 192rpx;
	height: 192rpx;
}

.avatar-img {
	width: 192rpx;
	height: 192rpx;
	border-radius: 50%;
	border: 6rpx solid #fff;
	box-shadow: 0 8rpx 32rpx rgba(122, 89, 255, 0.15);
}

.camera-badge {
	position: absolute;
	right: 0;
	bottom: 0;
	width: 52rpx;
	height: 52rpx;
	border-radius: 50%;
	background: #7A59FF;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 4rpx solid #fff;
	box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.35);
}

.avatar-hint {
	margin-top: 16rpx;
	font-size: 24rpx;
	color: #B0B0B0;
	line-height: 1.4;
}

.info-card {
	background: #fff;
	border-radius: 24rpx;
	margin: 0 24rpx 32rpx;
	padding: 0 32rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.info-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	min-height: 96rpx;
	padding: 20rpx 0;
}

.info-divider {
	height: 1rpx;
	background: #F2F2F2;
}

.info-label {
	font-size: 28rpx;
	color: #666;
	flex-shrink: 0;
	line-height: 1.4;
}

.info-right {
	display: flex;
	align-items: center;
	gap: 12rpx;
	flex: 1;
	min-width: 0;
	justify-content: flex-end;
}

.info-value {
	font-size: 28rpx;
	color: #333;
	max-width: 70%;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.info-value--muted {
	color: #999;
}

.save-bar {
	position: fixed;
	left: 0;
	right: 0;
	bottom: 0;
	padding: 16rpx 32rpx calc(16rpx + env(safe-area-inset-bottom));
	background: rgba(245, 247, 255, 0.96);
}

.save-btn {
	height: 88rpx;
	border-radius: 999rpx;
	background: #7A59FF;
	color: #fff;
	font-size: 30rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
}

.save-btn--disabled {
	opacity: 0.6;
}
</style>
