<template>
	<view class="shell-page sub-page service-manage-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="服务项目管理"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="服务项目管理"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="服务项目管理"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<view class="service-summary">
			<text class="summary-text">
				已启用
				<text class="summary-count">{{ enabledCount }}</text>
				/ 共 {{ serviceList.length }} 项 · 仅可开关，价格由平台配置
			</text>
		</view>

		<view class="service-card">
			<template v-for="(item, idx) in serviceList" :key="item.id">
				<view :class="['service-row', !item.enabled && 'service-row--disabled']">
					<view class="service-left">
						<view class="service-title-row">
							<image
								v-if="item.iconUrl"
								class="service-icon"
								:src="item.iconUrl"
								mode="aspectFill"
							/>
							<view v-else class="service-icon service-icon--placeholder">
								<u-icon name="grid-fill" color="#7A59FF" :size="18" />
							</view>
							<view class="service-name-col">
								<view class="service-name-row">
									<text class="service-name">{{ item.name }}</text>
									<view v-if="!item.enabled" class="service-status-tag">
										<text class="service-status-text">已关闭</text>
									</view>
								</view>
								<text class="service-price">¥{{ formatPrice(item.startPrice != null ? item.startPrice : item.price) }}起</text>
							</view>
						</view>
						<text v-if="item.priceSummary" class="service-summary-line">{{ item.priceSummary }}</text>
					</view>
					<u-switch
						v-model="item.enabled"
						activeColor="#7A59FF"
						inactiveColor="#E5E5E5"
						:size="22"
						:disabled="togglingId === item.id"
						@change="onSwitchChange(item)"
					/>
				</view>
				<view v-if="idx < serviceList.length - 1" class="service-divider" />
			</template>
		</view>

		<view v-if="!loading && serviceList.length === 0" class="empty-state">
			<u-icon name="list" color="#C8C9CC" :size="48" />
			<text class="empty-text">暂无可用服务，请联系平台配置</text>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { ensurePageAccess } from '@/common/auth.js'
import {
	createShopServiceList,
	ensureShopServiceListLoaded,
	saveShopServiceList
} from '@/common/mock.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const serviceList = reactive([])
const loading = ref(false)
const togglingId = ref(null)

const enabledCount = computed(() => serviceList.filter(item => item.enabled).length)

function formatPrice(price) {
	const n = Number(price)
	if (Number.isNaN(n)) return '0'
	return n % 1 === 0 ? String(n) : String(n)
}

function applyList(data) {
	serviceList.splice(0, serviceList.length, ...(Array.isArray(data) ? data : []))
}

async function loadList(force = false) {
	loading.value = true
	try {
		const remote = await ensureShopServiceListLoaded(force)
		applyList(remote && remote.length ? remote : createShopServiceList())
	} finally {
		loading.value = false
	}
}

onLoad(() => {
	loadList(true)
})

onShow(() => {
	if (!ensurePageAccess('/pages/shop/service-manage')) return
	loadList(true)
})

async function onSwitchChange(item) {
	const prev = !item.enabled
	togglingId.value = item.id
	try {
		const next = await saveShopServiceList(serviceList, {
			action: 'toggle',
			detail: { id: item.id, name: item.name, enabled: item.enabled }
		})
		if (Array.isArray(next) && next.length) {
			applyList(next)
		}
		uni.showToast({
			title: item.enabled ? '已开启' : '已关闭',
			icon: 'none'
		})
	} catch (e) {
		item.enabled = prev
	} finally {
		togglingId.value = null
	}
}
</script>

<style lang="scss" scoped>
.service-manage-page {
	--shell-card-gap: 24rpx;
	padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
	background: #F5F7FF;
	min-height: 100vh;
}

.service-summary {
	padding: 16rpx 32rpx 0;
}

.summary-text {
	font-size: 24rpx;
	color: #999;
	line-height: 1.5;
}

.summary-count {
	color: #7A59FF;
	font-weight: 600;
}

.service-card {
	background: #fff;
	border-radius: 24rpx;
	margin: 16rpx 24rpx var(--shell-card-gap);
	padding: 0 32rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.service-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	min-height: 104rpx;
	padding: 24rpx 0;
	gap: 16rpx;
}

.service-row--disabled .service-name {
	color: #C8C9CC;
}

.service-row--disabled .service-price,
.service-row--disabled .service-summary-line {
	color: #B8A8FF;
}

.service-left {
	flex: 1;
	min-width: 0;
}

.service-title-row {
	display: flex;
	align-items: center;
	gap: 16rpx;
	min-width: 0;
}

.service-icon {
	width: 64rpx;
	height: 64rpx;
	border-radius: 16rpx;
	flex-shrink: 0;
	background: #F1EEFF;
}

.service-icon--placeholder {
	display: flex;
	align-items: center;
	justify-content: center;
}

.service-name-col {
	flex: 1;
	min-width: 0;
}

.service-name-row {
	display: flex;
	align-items: center;
	gap: 12rpx;
	margin-bottom: 6rpx;
	min-width: 0;
}

.service-name {
	font-size: 28rpx;
	color: #333;
	font-weight: 500;
	line-height: 1.4;
	flex: 1;
	min-width: 0;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.service-status-tag {
	display: inline-flex;
	align-items: center;
	height: 36rpx;
	padding: 0 14rpx;
	border-radius: 999rpx;
	background: #F5F5F5;
	flex-shrink: 0;
}

.service-status-text {
	font-size: 20rpx;
	color: #999;
	line-height: 1;
}

.service-price {
	font-size: 26rpx;
	color: #7A59FF;
	font-weight: 600;
	line-height: 1.4;
}

.service-summary-line {
	display: block;
	margin-top: 10rpx;
	font-size: 22rpx;
	color: #999;
	line-height: 1.4;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.service-divider {
	height: 1rpx;
	background: #F0F0F0;
}

.empty-state {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	padding: 80rpx 48rpx;
	gap: 24rpx;
}

.empty-text {
	font-size: 26rpx;
	color: #999;
	line-height: 1.5;
	text-align: center;
}
</style>
