<template>
	<view class="shell-page sub-page publish-page">
		<!-- #ifdef H5 -->
		<u-navbar title="发布表白" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')" bgColor="#F5F7FF"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar title="发布表白" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')" bgColor="#F5F7FF"
			:safeAreaInsetTop="true" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar title="发布表白" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')" bgColor="#F5F7FF"
			:safeAreaInsetTop="true" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 选择表白对象 -->
		<view class="section">
			<view class="section-title">选择表白对象</view>
			<view class="search-row">
				<u-search v-model="keyword" class="search-box" placeholder="搜索店员昵称或ID" :showAction="false" bgColor="#F0EBFF"
					shape="round" :height="36" searchIconColor="#7A59FF" color="#333" placeholderColor="#999" />
				<view class="filter-btn" @click="openStaffFilter">
					<u-icon name="grid-fill" color="#7A59FF" :size="18" />
					<text class="filter-btn__text">筛选</text>
				</view>
			</view>
			<view v-if="filteredTargets.length" class="target-scroll">
				<view v-for="item in filteredTargets" :key="item.id" class="target-item"
					@click="selectedTargetId = item.id" @longpress="onTargetDetail(item)">
					<view :class="['target-avatar-wrap', selectedTargetId === item.id && 'target-avatar-wrap--active']">
						<image class="target-avatar" :src="item.avatar || LOGO" mode="aspectFill" />
					</view>
					<text
						:class="['target-name', selectedTargetId === item.id && 'target-name--active']">{{ item.name }}</text>
				</view>
			</view>
			<view v-else class="target-empty">
				<text>未找到「{{ keyword.trim() }}」相关店员</text>
			</view>
		</view>

		<!-- 礼物选择 -->
		<view class="section">
			<view class="section-title">礼物选择</view>
			<scroll-view scroll-y class="gift-scroll" :show-scrollbar="false">
				<view class="gift-grid">
					<view v-for="g in gifts" :key="g.id"
						:class="['gift-card', selectedGiftId === g.id && 'gift-card--active']"
						@click="selectedGiftId = g.id">
						<view class="gift-icon-wrap">
							<image class="gift-icon" :src="g.image || LOGO" mode="aspectFill" />
						</view>
						<text class="gift-name">{{ g.name }}</text>
						<view class="gift-price-row">
							<image class="coin-badge" src="/static/images/public/jinbi.png" mode="aspectFill"></image>
							<text class="gift-coin">{{ g.coins }}</text>
						</view>
					</view>
					<view v-if="!gifts.length" class="gift-empty">
						<text class="gift-empty-text">暂无可选礼物</text>
					</view>
				</view>
			</scroll-view>
		</view>

		<!-- 表白文案 -->
		<view class="section">
			<view class="section-head-row">
				<text class="section-title section-title--inline">表白文案</text>
				<view class="anon-row">
					<text class="anon-label">匿名发布</text>
					<u-switch v-model="anonymous" activeColor="#7A59FF" size="20" />
				</view>
			</view>
			<view class="textarea-wrap">
				<u-textarea v-model="content" placeholder="写下你想对TA说的话..." border="none" maxlength="200" count
					:height="120" :customStyle="textareaStyle" />
			</view>
		</view>

		<!-- 支付方式 -->
		<view class="section">
			<view class="section-title">支付方式</view>
			<payment-methods v-model="payType" :coin-balance="coinBalance" wechat-sub="推荐使用" alipay-sub="推荐使用" />
		</view>

		<!-- 确认发布 -->
		<view class="shell-fixed-bar submit-bar">
			<view class="submit-btn" @click="onSubmit">确认发布</view>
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
	import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
	import { ensurePageAccess } from '@/common/auth.js'
	import {
		LOGO
	} from '@/common/shell-theme.js'
	import {
		loadConfessionPublishTargets,
		loadConfessionGifts,
		getWalletBalance,
		walletCanAfford,
		submitConfessionPublish,
		refreshConfessionWallAfterPay,
		abandonCashConfession
	} from '@/common/mock.js'
	import { showAppModal, confirmPayAction } from '@/common/dialog.js'
	import { goPage, goBackOrHome } from '@/common/nav.js'
	import { detectPayClient, ensureWechatJsapiReady, invokeWalletPay } from '@/common/pay.js'
	import { formatPayTypeLabel } from '@/common/pay-label.js'
	import PaymentMethods from '@/components/payment/payment-methods.vue'

	const keyword = ref('')
	const selectedTargetId = ref('')
	const selectedGiftId = ref('')
	const content = ref('')
	const anonymous = ref(false)
	const payType = ref('coin')
	const coinBalance = ref(0)

	const targets = ref([])
	const gifts = ref([])
	let giftsReady = false
	let skipShowRefresh = false

	async function refreshTargets(preferId = '') {
		const list = await loadConfessionPublishTargets()
		targets.value = list
		const prefer = preferId || selectedTargetId.value
		if (prefer && list.some(t => t.id === prefer)) {
			selectedTargetId.value = prefer
		} else if (list[0]) {
			selectedTargetId.value = list[0].id
		} else {
			selectedTargetId.value = ''
		}
	}

	onLoad(async (query) => {
		skipShowRefresh = true
		await refreshTargets(query?.targetId || '')
		if (query?.name && !query?.targetId) {
			const hit = targets.value.find(t => t.name === decodeURIComponent(query.name))
			if (hit) selectedTargetId.value = hit.id
		}
		gifts.value = await loadConfessionGifts()
		giftsReady = true
		if (gifts.value[0] && !selectedGiftId.value) selectedGiftId.value = gifts.value[0].id
	})

	onShow(async () => {
		if (!ensurePageAccess('/pages/confession/publish')) return
		coinBalance.value = getWalletBalance()
		if (skipShowRefresh) {
			skipShowRefresh = false
			return
		}
		// 从筛选页返回时重新按条件拉店员
		await refreshTargets()
		if (!giftsReady) {
			gifts.value = await loadConfessionGifts()
			giftsReady = true
			if (gifts.value[0] && !selectedGiftId.value) selectedGiftId.value = gifts.value[0].id
		}
	})

	const textareaStyle = {
		background: 'transparent',
		borderRadius: '0',
		padding: '12px 16px',
		fontSize: '14px',
		color: '#333'
	}

	const filteredTargets = computed(() => {
		const kw = keyword.value.trim().toLowerCase()
		if (!kw) return targets.value
		return targets.value.filter(t =>
			(t.name || '').toLowerCase().includes(kw) ||
			String(t.id || '').toLowerCase().includes(kw)
		)
	})

	const selectedTarget = computed(() => targets.value.find(t => t.id === selectedTargetId.value) || targets.value[0])
	const selectedGift = computed(() => gifts.value.find(g => g.id === selectedGiftId.value) || gifts.value[0])

	function onTargetDetail(item) {
		goPage(`/pages/staff/detail?name=${encodeURIComponent(item.name)}`)
	}

	function openStaffFilter() {
		goPage('/pages/staff/filter')
	}

	async function onSubmit() {
		if (!selectedTarget.value) {
			uni.showToast({
				title: '请选择表白对象',
				icon: 'none'
			})
			return
		}
		if (!content.value.trim()) {
			uni.showToast({
				title: '请填写表白文案',
				icon: 'none'
			})
			return
		}
		const gift = selectedGift.value
		const payLabel = payType.value === 'coin'
			? `金币支付（${gift.coins}）`
			: formatPayTypeLabel(payType.value)
		const ok = await confirmPayAction({
			title: '确认发布表白',
			content: `向「${selectedTarget.value.name}」赠送「${gift.name}」，使用${payLabel}，是否确认？`
		})
		if (!ok) return

		if (payType.value === 'coin' && !walletCanAfford(gift.coins)) {
			showAppModal({
				title: '金币不足',
				content: '是否前往充值？',
				success: (r) => {
					if (r.confirm) goPage('/pages/wallet/index')
				}
			})
			return
		}

		const client = detectPayClient()
		const draft = {
			to: selectedTarget.value.name,
			targetId: selectedTarget.value.id,
			content: content.value.trim(),
			gift: gift.name,
			giftId: gift.id,
			giftCat: gift.cat,
			coins: gift.coins,
			price: gift.price,
			payType: payType.value,
			client,
			anonymous: anonymous.value
		}

		uni.showLoading({ title: '提交中...', mask: true })
		try {
			if (payType.value === 'wechat') {
				await ensureWechatJsapiReady()
			}
			const vo = await submitConfessionPublish(draft)
			uni.hideLoading()
			if (payType.value !== 'coin') {
				const payParams = vo?.payParams || {}
				if (payParams.mock) {
					uni.showToast({ title: '模拟支付已下单', icon: 'none' })
				} else {
					uni.showLoading({ title: '拉起支付...', mask: true })
					try {
						await invokeWalletPay({
							payType: vo.payType || payType.value,
							client: vo.client || client,
							payParams
						})
					} catch (payErr) {
						await abandonCashConfession(vo?.confessionNo)
						throw payErr
					}
					uni.hideLoading()
				}
				uni.showToast({ title: '支付成功', icon: 'success' })
				await refreshConfessionWallAfterPay()
			} else {
				coinBalance.value = getWalletBalance()
				uni.showToast({ title: '发布成功', icon: 'success' })
			}
			setTimeout(() => uni.switchTab({
				url: '/pages/confession/index'
			}), 800)
		} catch (e) {
			uni.hideLoading()
			uni.showToast({
				title: e?.message || '发布失败',
				icon: 'none'
			})
		}
	}
</script>

<style lang="scss" scoped>
	.publish-page {
		--shell-section-gap: 32rpx;
		--shell-ctrl-h: 88rpx;
		padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
	}

	.section {
		margin: 0 24rpx var(--shell-section-gap);
		display: flex;
		flex-direction: column;
		gap: 16rpx;
	}

	.section:first-of-type {
		margin-top: 8rpx;
	}

	.section-title {
		font-size: 30rpx;
		font-weight: 700;
		color: #333;
		line-height: 1.4;
	}

	.section-title--inline {
		margin-bottom: 0;
	}

	.section-head-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		min-height: 48rpx;
	}

	.anon-row {
		display: flex;
		align-items: center;
		gap: 12rpx;
	}

	.anon-label {
		font-size: 26rpx;
		color: #666;
	}

	.search-row {
		display: flex;
		align-items: center;
		gap: 16rpx;
	}

	.search-box {
		flex: 1;
		min-width: 0;
	}

	.filter-btn {
		height: 72rpx;
		padding: 0 24rpx;
		border-radius: 999rpx;
		background: #F3EEFF;
		border: 2rpx solid #E4D9FF;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		flex-shrink: 0;
		box-sizing: border-box;
	}

	.filter-btn__text {
		font-size: 26rpx;
		font-weight: 600;
		color: #7A59FF;
		line-height: 1;
	}

	.target-scroll {
		display: flex;
		flex-direction: row;
		flex-wrap: nowrap;
		overflow-x: auto;
		gap: 32rpx;
		padding: 8rpx 4rpx 4rpx;
		-webkit-overflow-scrolling: touch;
	}

	.target-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 12rpx;
		flex-shrink: 0;
		width: 120rpx;
	}

	.target-avatar-wrap {
		width: 112rpx;
		height: 112rpx;
		border-radius: 50%;
		padding: 6rpx;
		border: 4rpx solid transparent;
		box-sizing: border-box;
	}

	.target-avatar-wrap--active {
		border-color: #7A59FF;
		box-shadow: 0 0 0 4rpx rgba(122, 89, 255, 0.18);
	}

	.target-avatar {
		width: 100%;
		height: 100%;
		border-radius: 50%;
	}

	.target-name {
		font-size: 26rpx;
		color: #666;
		text-align: center;
		line-height: 1.3;
	}

	.target-name--active {
		color: #7A59FF;
		font-weight: 600;
	}

	.target-empty {
		display: flex;
		flex-direction: column;
		align-items: center;
		padding: 32rpx 16rpx;
		font-size: 26rpx;
		color: #909399;
	}

	.gift-scroll {
		max-height: 440rpx;
	}

	.gift-grid {
		display: grid;
		grid-template-columns: repeat(3, minmax(0, 1fr));
		gap: 16rpx;
	}

	.gift-empty {
		grid-column: 1 / -1;
		padding: 40rpx 0;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.gift-empty-text {
		font-size: 26rpx;
		color: #909399;
	}

	.gift-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		padding: 24rpx 12rpx 20rpx;
		border-radius: 20rpx;
		background: #F5F3FF;
		border: 2rpx solid transparent;
		box-sizing: border-box;
		min-width: 0;
		min-height: 200rpx;
	}

	.gift-card--active {
		background: #FFF5EB;
		border-color: #FF9F43;
	}

	.gift-icon-wrap {
		width: 80rpx;
		height: 80rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: #fff;
		border-radius: 16rpx;
		box-shadow: 0 2rpx 8rpx rgba(122, 89, 255, 0.08);
	}

	.gift-icon {
		width: 52rpx;
		height: 52rpx;
		border-radius: 8rpx;
	}

	.gift-name {
		font-size: 24rpx;
		color: #333;
		font-weight: 500;
		text-align: center;
		line-height: 1.3;
	}

	.gift-price-row {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 6rpx;
		margin-top: auto;
	}

	.coin-badge {
		width: 28rpx;
		height: 28rpx;
	}

	.gift-coin {
		font-size: 26rpx;
		color: #A66E44;
		font-weight: 600;
		line-height: 1;
	}

	.textarea-wrap {
		background: #F0EBFF;
		border-radius: 20rpx;
		overflow: hidden;
		padding: 4rpx 4rpx 8rpx;
		min-height: 240rpx;
	}

	::v-deep .u-textarea__count {
		background-color: transparent !important;
	}

	.submit-bar {
		background: transparent;
		box-shadow: none;
		padding-top: 16rpx;
		padding-left: 24rpx;
		padding-right: 24rpx;
	}

	.submit-btn {
		width: 100%;
		height: var(--shell-ctrl-h);
		border-radius: 999rpx;
		background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 50%, #5A3AE0 100%);
		color: #fff;
		font-size: 32rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
	}
</style>
