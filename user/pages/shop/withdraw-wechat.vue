<template>
	<view class="shell-page sub-page bind-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="微信收款码"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/withdraw')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN || APP-PLUS -->
		<u-navbar
			title="微信收款码"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/withdraw')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#333', fontWeight: '600', fontSize: '17px' }"
		/>
		<!-- #endif -->

		<view class="shell-card form-card">
			<text class="tip">请上传本人微信收款二维码，提现审核通过后将按此码打款。</text>
			<view class="qr-box" @click="onPick">
				<image v-if="wxImg" class="qr-img" :src="wxImg" mode="aspectFit" />
				<view v-else class="qr-empty">
					<u-icon name="camera-fill" color="#C8C9CC" :size="36" />
					<text class="qr-empty-text">点击上传收款码</text>
				</view>
			</view>
			<text v-if="wxImg" class="reupload" @click="onPick">重新上传</text>
		</view>

		<view class="shell-fixed-bar submit-bar">
			<view :class="['submit-btn', saving && 'submit-btn--disabled']" @click="onSave">
				<text>保存</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { goBackOrHome } from '@/common/nav.js'
import {
	prefetchShopWithdrawMeta,
	getShopWithdrawMeta,
	saveShopWithdrawWechat,
	uploadFileToAlioss
} from '@/common/mock.js'

const wxImg = ref('')
const saving = ref(false)

onShow(() => {
	if (!ensurePageAccess('/pages/shop/withdraw-wechat')) return
	prefetchShopWithdrawMeta().then((data) => {
		wxImg.value = (data || getShopWithdrawMeta()).wxImg || ''
	})
})

function onPick() {
	uni.chooseImage({
		count: 1,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success(res) {
			const path = res.tempFilePaths?.[0]
			if (!path) return
			uni.showLoading({ title: '上传中', mask: true })
			uploadFileToAlioss(path)
				.then((url) => {
					wxImg.value = url
				})
				.catch((e) => {
					uni.showToast({ title: e?.message || '上传失败', icon: 'none' })
				})
				.finally(() => uni.hideLoading())
		},
		fail() {
			uni.showToast({ title: '选择图片失败', icon: 'none' })
		}
	})
}

function onSave() {
	if (saving.value) return
	if (!wxImg.value) {
		uni.showToast({ title: '请先上传微信收款码', icon: 'none' })
		return
	}
	saving.value = true
	saveShopWithdrawWechat(wxImg.value)
		.then(() => {
			uni.showToast({ title: '保存成功', icon: 'success' })
			setTimeout(() => goBackOrHome('/pages/shop/withdraw'), 800)
		})
		.catch((e) => {
			uni.showToast({ title: e?.message || '保存失败', icon: 'none' })
		})
		.finally(() => {
			saving.value = false
		})
}
</script>

<style lang="scss" scoped>
.bind-page {
	padding-bottom: calc(140rpx + env(safe-area-inset-bottom));
}

.form-card {
	margin: 24rpx;
	padding: 32rpx;
	background: #fff;
	border-radius: 24rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
	box-sizing: border-box;
}

.tip {
	display: block;
	font-size: 26rpx;
	color: #999;
	line-height: 1.6;
	margin-bottom: 28rpx;
}

.qr-box {
	width: 100%;
	height: 420rpx;
	border-radius: 20rpx;
	background: #F7F8FA;
	border: 2rpx dashed #DCDFE6;
	overflow: hidden;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
}

.qr-img {
	width: 100%;
	height: 100%;
}

.qr-empty {
	display: flex;
	flex-direction: column;
	align-items: center;
	gap: 16rpx;
}

.qr-empty-text {
	font-size: 26rpx;
	color: #C8C9CC;
}

.reupload {
	display: block;
	margin-top: 24rpx;
	text-align: center;
	font-size: 26rpx;
	color: #7A59FF;
}

.submit-bar {
	padding: 16rpx 24rpx calc(16rpx + env(safe-area-inset-bottom));
}

.submit-btn {
	height: 96rpx;
	border-radius: 999rpx;
	background: linear-gradient(135deg, #D4B896 0%, #B8956F 45%, #A8866E 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
}

.submit-btn--disabled {
	opacity: 0.6;
}
</style>
