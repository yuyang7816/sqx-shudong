<template>
	<view class="shell-page sub-page bind-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="支付宝账号"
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
			title="支付宝账号"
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
			<text class="tip">请填写与支付宝实名一致的姓名，以及用于收款的手机号。</text>

			<view class="field">
				<text class="field-label">真实姓名</text>
				<view class="field-input-wrap">
					<u-input
						v-model="form.name"
						placeholder="请输入真实姓名"
						border="none"
						:customStyle="inputStyle"
					/>
				</view>
			</view>

			<view class="field field--last">
				<text class="field-label">手机号</text>
				<view class="field-input-wrap">
					<u-input
						v-model="form.phone"
						type="number"
						maxlength="11"
						placeholder="请输入手机号"
						border="none"
						:customStyle="inputStyle"
					/>
				</view>
			</view>
		</view>

		<view class="shell-fixed-bar submit-bar">
			<view :class="['submit-btn', saving && 'submit-btn--disabled']" @click="onSave">
				<text>保存</text>
			</view>
		</view>
	</view>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import { goBackOrHome } from '@/common/nav.js'
import {
	prefetchShopWithdrawMeta,
	getShopWithdrawMeta,
	saveShopWithdrawAlipay
} from '@/common/mock.js'

const form = reactive({
	name: '',
	phone: ''
})
const saving = ref(false)
const inputStyle = {
	background: 'transparent',
	padding: '0',
	fontSize: '30rpx'
}

onShow(() => {
	if (!ensurePageAccess('/pages/shop/withdraw-alipay')) return
	prefetchShopWithdrawMeta().then((data) => {
		const meta = data || getShopWithdrawMeta()
		form.name = meta.alipayName || ''
		form.phone = meta.alipayPhone || ''
	})
})

function onSave() {
	if (saving.value) return
	const name = String(form.name || '').trim()
	const phone = String(form.phone || '').trim()
	if (!name) {
		uni.showToast({ title: '请填写真实姓名', icon: 'none' })
		return
	}
	if (!/^1\d{10}$/.test(phone)) {
		uni.showToast({ title: '请填写正确手机号', icon: 'none' })
		return
	}
	saving.value = true
	saveShopWithdrawAlipay({ name, phone })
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

.field {
	margin-bottom: 28rpx;
}

.field--last {
	margin-bottom: 0;
}

.field-label {
	display: block;
	font-size: 26rpx;
	color: #666;
	margin-bottom: 12rpx;
}

.field-input-wrap {
	padding: 20rpx 24rpx;
	background: #F7F8FA;
	border-radius: 16rpx;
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
