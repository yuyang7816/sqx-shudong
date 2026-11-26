<template>
	<view class="shell-page sub-page order-list-page">
		<!-- #ifdef H5 -->
		<u-navbar title="订单管理" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')" bgColor="#F5F7FF" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="订单管理" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="订单管理" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/shop/workbench')" bgColor="#F5F7FF" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center?from=shop')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 订单状态 Tab -->
		<view class="tabs-wrap">
			<u-tabs class="order-tabs" :list="tabList" :current="tabIdx" :scrollable="true" lineColor="#7A59FF"
				:lineWidth="32" :lineHeight="4" :activeStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '15px' }"
				:inactiveStyle="{ color: '#999', fontSize: '15px' }" :itemStyle="{ height: '44px', padding: '0 14px' }"
				@change="onTabChange" />
		</view>

		<!-- 空列表态 -->
		<view v-if="filteredOrders.length === 0" class="empty-state empty-state--list">
			<u-icon name="empty-order" color="#C8C9CC" :size="48" />
			<text class="empty-text">{{ listEmptyText }}</text>
		</view>

		<!-- 订单卡片列表 -->
		<view v-for="item in filteredOrders" :key="item.id" class="order-card" @click="onCardClick(item)">
			<view class="order-head">
				<image class="order-avatar" :src="item.customerAvatar || LOGO" mode="aspectFill" />
				<view class="order-user">
					<text class="order-name">{{ item.customerName }}</text>
					<view class="order-time-row">
						<u-icon name="clock" color="#999" :size="12" />
						<text class="order-time">{{ item.listTime || item.orderTimeShort }}</text>
					</view>
				</view>
				<view :class="['status-badge', `status-badge--${item.status}`]">
					<text class="status-badge-text">{{ item.statusText || item.status }}</text>
				</view>
			</view>

			<view class="service-block">
				<view class="service-row">
					<text class="service-label">服务项目</text>
					<text class="service-value">{{ item.serviceType }}</text>
				</view>
				<view class="service-row">
					<text class="service-label">服务时长</text>
					<text class="service-value">{{ item.duration }}</text>
				</view>
				<view class="service-row">
					<text class="service-label">订单类型</text>
					<text class="service-value">{{ item.tagLabel || item.tagType || '-' }}</text>
				</view>
			</view>

			<view class="order-foot">
				<text class="order-price">¥ {{ item.amount }}</text>
				<view v-if="item.status === 'pending'" class="order-actions" @click.stop>
					<u-button text="退款" plain hairline color="#F56C6C" :customStyle="rejectBtnStyle"
						@click="onRefund(item)" />
					<u-button text="立即接单" color="#7A59FF" :customStyle="acceptBtnStyle" @click="onAccept(item)" />
				</view>
				<view v-else-if="item.status === 'in_progress'" class="order-actions" @click.stop>
					<u-button text="退款" plain hairline color="#F56C6C" :customStyle="rejectBtnStyle"
						@click="onRefund(item)" />
					<u-button text="完成订单" color="#7A59FF" :customStyle="acceptBtnStyle" @click="onComplete(item)" />
				</view>
				<view v-else-if="item.status === 'completed' || item.status === 'after_sales'" class="order-actions" @click.stop>
					<u-button text="退款" plain hairline color="#F56C6C" :customStyle="rejectBtnStyle"
						@click="onRefund(item)" />
					<u-button text="联系用户" color="#7A59FF" :customStyle="acceptBtnStyle" @click="onContact(item)" />
				</view>
			</view>
		</view>

		<!-- 列表底部提示 -->
		<view v-if="filteredOrders.length > 0" class="empty-state">
			<u-icon name="empty-order" color="#C8C9CC" :size="48" />
			<text class="empty-text">{{ footerEmptyText }}</text>
		</view>

		<app-dialog-host />
	</view>
</template>

<script setup>
	import {
		ref,
		computed
	} from 'vue'
	import {
		onLoad,
		onShow
	} from '@dcloudio/uni-app'
	import {
		ensurePageAccess
	} from '@/common/auth.js'
	import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
	import {
		LOGO
	} from '@/common/shell-theme.js'
	import {
		showAppModal
	} from '@/common/dialog.js'
	import {
		goPage,
		goBackOrHome
	} from '@/common/nav.js'
	import {
		createShopOrderList,
		loadShopOrderList,
		acceptShopOrder,
		rejectShopOrder,
		completeShopOrder,
		refundShopOrder
	} from '@/common/mock.js'

	const tabList = [{
			name: '全部'
		},
		{
			name: '待接单'
		},
		{
			name: '进行中'
		},
		{
			name: '已完成'
		},
		{
			name: '已退款'
		}
	]

	const tabIdx = ref(0)
	const orderList = ref([])
	const listLoading = ref(false)

	const statusMap = ['all', 'pending', 'in_progress', 'completed', 'refunded']

	const filteredOrders = computed(() => {
		const key = statusMap[tabIdx.value]
		if (key === 'all') return orderList.value
		return orderList.value.filter(o => o.status === key)
	})

	const footerEmptyText = computed(() => {
		const key = statusMap[tabIdx.value]
		const map = {
			all: '暂无更多订单',
			pending: '暂无更多待处理订单',
			in_progress: '暂无更多进行中订单',
			completed: '暂无更多已完成订单',
			refunded: '暂无更多已退款订单'
		}
		return map[key] || '暂无更多订单'
	})

	const listEmptyText = computed(() => {
		const key = statusMap[tabIdx.value]
		const map = {
			all: '暂无订单',
			pending: '暂无待接单订单',
			in_progress: '暂无进行中订单',
			completed: '暂无已完成订单',
			refunded: '暂无已退款订单'
		}
		return map[key] || '暂无订单'
	})

	const rejectBtnStyle = {
		minWidth: '72px',
		height: '32px',
		borderRadius: '16px',
		fontSize: '12px',
		fontWeight: '500',
		borderColor: '#E0E0E0',
		color: '#666666',
		backgroundColor: '#FFFFFF',
		margin: '0',
		padding: '0 12px'
	}

	const acceptBtnStyle = {
		minWidth: '72px',
		height: '32px',
		borderRadius: '16px',
		fontSize: '12px',
		fontWeight: '500',
		background: 'linear-gradient(135deg, #7049f6 0%, #8e72ff 55%, #9B7FFF 100%)',
		border: 'none',
		boxShadow: '0 4px 12px rgba(122, 89, 255, 0.35)',
		margin: '0',
		padding: '0 12px'
	}

	async function reloadOrders() {
		if (listLoading.value) return
		listLoading.value = true
		try {
			orderList.value = await loadShopOrderList({
				force: true
			})
		} catch (e) {
			orderList.value = createShopOrderList()
			uni.showToast({
				title: e?.message || '订单加载失败',
				icon: 'none'
			})
		} finally {
			listLoading.value = false
		}
	}

	onLoad((query) => {
		if (query?.tab) {
			const idx = statusMap.indexOf(query.tab)
			if (idx >= 0) tabIdx.value = idx
		}
	})

	onShow(async () => {
		if (!ensurePageAccess('/pages/shop/order-list')) return
		await reloadOrders()
	})

	function onTabChange(e) {
		tabIdx.value = typeof e === 'number' ? e : e.index
	}

	function onCardClick(item) {
		goPage(`${"/pages/shop/order-detail"}?id=${encodeURIComponent(item.id)}`)
	}

	function onReject(item) {
		showAppModal({
			title: '拒绝订单',
			content: `确定要拒绝 ${item.customerName} 的订单吗？`,
			success(res) {
				if (res.confirm) {
					rejectShopOrder(item.id || item.orderNo).then(() => {
						reloadOrders()
						uni.showToast({
							title: '已拒绝订单',
							icon: 'none'
						})
					}).catch((e) => {
						uni.showToast({
							title: e?.message || '拒单失败',
							icon: 'none'
						})
					})
				}
			}
		})
	}

	function onAccept(item) {
		acceptShopOrder(item.id || item.orderNo).then((mapped) => {
			uni.showToast({
				title: '接单成功',
				icon: 'success'
			})
			const orderKey = mapped?.id || mapped?.orderNo || item.id || item.orderNo
			setTimeout(() => {
				goPage(`${"/pages/shop/order-detail"}?id=${encodeURIComponent(orderKey)}`)
			}, 600)
		}).catch((e) => {
			uni.showToast({
				title: e?.message || '接单失败',
				icon: 'none'
			})
		})
	}

	function onContact(item) {
		goPage(
			`/pages/chat/detail?orderId=${encodeURIComponent(item.id)}&role=shop&name=${encodeURIComponent(item.customerName)}`
			)
	}

	function onComplete(item) {
		showAppModal({
			title: '完成订单',
			content: `确认 ${item.customerName} 的订单已完成？`,
			success(res) {
				if (!res.confirm) return
				completeShopOrder(item.id || item.orderNo).then(() => {
					reloadOrders()
					uni.showToast({
						title: '订单已完成',
						icon: 'success'
					})
				}).catch((e) => {
					uni.showToast({
						title: e?.message || '完成失败',
						icon: 'none'
					})
				})
			}
		})
	}

	function onRefund(item) {
		showAppModal({
			title: '退款',
			content: `确定退款给 ${item.customerName}？金币将退回用户钱包。`,
			success(res) {
				if (!res.confirm) return
				refundShopOrder(item.id || item.orderNo).then(() => {
					reloadOrders()
					uni.showToast({
						title: '已退款',
						icon: 'success'
					})
				}).catch((e) => {
					uni.showToast({
						title: e?.message || '退款失败',
						icon: 'none'
					})
				})
			}
		})
	}
</script>

<style lang="scss" scoped>
	.order-list-page {
		min-height: 100vh;
		background: #F5F7FF;
		padding-bottom: calc(48rpx + env(safe-area-inset-bottom));
		box-sizing: border-box;
	}

	.tabs-wrap {
		background: #fff;
		margin: 0;
		padding: 0 4rpx;
		border-bottom: 1rpx solid #EEEEF2;
	}

	.order-card {
		background: #fff;
		border-radius: 24rpx;
		margin: 20rpx 24rpx 0;
		padding: 28rpx 28rpx 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.08);
		box-sizing: border-box;
	}

	.order-head {
		position: relative;
		display: flex;
		align-items: flex-start;
		gap: 20rpx;
		margin-bottom: 24rpx;
		padding-right: 140rpx;
	}

	.order-avatar {
		width: 80rpx;
		height: 80rpx;
		border-radius: 50%;
		flex-shrink: 0;
	}

	.order-user {
		flex: 1;
		min-width: 0;
	}

	.order-name {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
		display: block;
		line-height: 1.4;
	}

	.order-time-row {
		display: flex;
		align-items: center;
		gap: 6rpx;
		margin-top: 6rpx;
	}

	.order-time {
		font-size: 24rpx;
		color: #999;
		line-height: 1.2;
	}

	.order-tag {
		position: absolute;
		top: 0;
		right: 0;
		flex-shrink: 0;
		padding: 0 20rpx;
		height: 44rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
	}

	.status-badge {
		position: absolute;
		top: 0;
		right: 0;
		flex-shrink: 0;
		padding: 0 20rpx;
		height: 44rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
		background: #F0EBFF;
	}

	.status-badge--pending {
		background: #FFF4E8;
	}

	.status-badge--pending .status-badge-text {
		color: #E87D0D;
	}

	.status-badge--in_progress {
		background: #F0EBFF;
	}

	.status-badge--in_progress .status-badge-text {
		color: #7A59FF;
	}

	.status-badge--completed {
		background: #EAF8EF;
	}

	.status-badge--completed .status-badge-text {
		color: #34C759;
	}

	.status-badge--refunded {
		background: #FFEEEE;
	}

	.status-badge--refunded .status-badge-text {
		color: #F56C6C;
	}

	.status-badge--cancelled,
	.status-badge--rejected {
		background: #F5F5F5;
	}

	.status-badge--cancelled .status-badge-text,
	.status-badge--rejected .status-badge-text {
		color: #999;
	}

	.status-badge-text {
		font-size: 22rpx;
		font-weight: 500;
		line-height: 1;
		display: block;
		color: #7A59FF;
	}

	.order-tag--blindbox {
		background: #FFF4E8;
	}

	.order-tag--blindbox .order-tag-text {
		color: #FF9500;
	}

	.order-tag--designated {
		background: #F0EBFF;
	}

	.order-tag--designated .order-tag-text {
		color: #7A59FF;
	}

	.order-tag-text {
		font-size: 22rpx;
		font-weight: 500;
		line-height: 1;
		display: block;
	}

	.service-block {
		background: #F5F3FF;
		border-radius: 16rpx;
		padding: 24rpx 28rpx;
		margin-bottom: 24rpx;
	}

	.service-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
	}

	.service-row+.service-row {
		margin-top: 16rpx;
	}

	.service-label {
		font-size: 26rpx;
		color: #999;
	}

	.service-value {
		font-size: 26rpx;
		color: #333;
		font-weight: 500;
	}

	.order-foot {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
	}

	.order-price {
		font-size: 40rpx;
		font-weight: 700;
		color: #7A59FF;
		white-space: nowrap;
		line-height: 1;
		flex-shrink: 0;
	}

	.order-actions {
		display: flex;
		align-items: center;
		gap: 16rpx;
		flex-shrink: 0;
	}

	.empty-state {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		padding: 48rpx 24rpx 64rpx;
		gap: 16rpx;
	}

	.empty-state--list {
		padding: 120rpx 24rpx;
	}

	.empty-text {
		font-size: 26rpx;
		color: #C8C9CC;
	}
</style>