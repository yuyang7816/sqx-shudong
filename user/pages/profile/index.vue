<template>
	<view class="shell-page shell-page--tab profile-page">
		<!-- #ifdef H5 -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="我的" :leftIcon="''" :autoBack="false" bgColor="transparent" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<view class="nav-bell" @click="goPage('/pages/message/center')">
					<u-icon name="bell" color="#7A59FF" :size="22" />
					<view v-if="messageUnread > 0" class="bell-badge">
						<text class="bell-badge-text">{{ messageUnread > 99 ? '99+' : messageUnread }}</text>
					</view>
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="我的" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<view class="nav-bell" @click="goPage('/pages/message/center')">
					<u-icon name="bell" color="#7A59FF" :size="22" />
					<view v-if="messageUnread > 0" class="bell-badge">
						<text class="bell-badge-text">{{ messageUnread > 99 ? '99+' : messageUnread }}</text>
					</view>
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="我的" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<view class="nav-bell" @click="goPage('/pages/message/center')">
					<u-icon name="bell" color="#7A59FF" :size="22" />
					<view v-if="messageUnread > 0" class="bell-badge">
						<text class="bell-badge-text">{{ messageUnread > 99 ? '99+' : messageUnread }}</text>
					</view>
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 渐变用户卡 -->
		<view class="header-card">
			<view class="header-setting" @click="isUserLoggedIn ? onSettings() : onLogin()">
				<u-icon name="setting" color="#fff" :size="22" />
			</view>
			<view class="header-top" @click="onHeaderProfile">
				<!-- TODO: replace placeholder image -->
				<image class="header-avatar" :src="profile.avatar" mode="aspectFill" />
				<view class="header-info">
					<text class="header-name">{{ isUserLoggedIn ? profile.nickname : '立即登录' }}</text>
					<text class="header-id">{{ isUserLoggedIn ? `ID: ${profile.userId}` : '登录后查看订单、钱包与收藏' }}</text>
				</view>
			</view>
			<view class="wallet-box">
				<view class="wallet-left">
					<text class="wallet-label">金币余额</text>
					<view class="wallet-amount-row">
						<image class="coin-icon" src="/static/images/public/jinbi.png" mode="aspectFill" />
						<text class="wallet-num">{{ coinBalanceText }}</text>
						<text class="wallet-unit">金币</text>
					</view>
				</view>
				<view class="recharge-btn" @click="isUserLoggedIn ? onRecharge() : onLogin()">
					{{ isUserLoggedIn ? '充值' : '去登录' }}</view>
			</view>
			<!-- <view v-if="isUserLoggedIn" class="level-section">
				<view class="level-head">
					<text class="level-text">LV.{{ profile.level }}</text>
					<text class="level-num">{{ profile.exp }}/{{ profile.expMax }}</text>
				</view>
				<view class="level-progress">
					<view class="level-progress__fill" :style="{ width: levelPercent + '%' }" />
				</view>
			</view> -->
		</view>

		<!-- 四宫格快捷入口 -->
		<view class="shell-card quick-grid">
			<view v-for="q in quickItems" :key="q.label" class="quick-item" @click="goPage(q.route)">
				<view class="quick-icon" :style="{ background: q.bg }">
					<u-icon :name="q.icon" :color="q.color" :size="24" />
				</view>
				<text class="quick-label">{{ q.label }}</text>
			</view>
		</view>

		<!-- 菜单列表 -->
		<view class="shell-card menu-card">
			<view v-for="(m, idx) in menuItems" :key="m.label"
				:class="['menu-row', idx < menuItems.length - 1 && 'menu-row--border']" @click="onMenu(m)">
				<view class="menu-left">
					<view class="menu-icon" :style="{ background: m.bg }">
						<u-icon :name="m.icon" :color="m.color" :size="18" />
					</view>
					<text class="menu-label">{{ m.label }}</text>
				</view>
				<view class="menu-right">
					<text v-if="m.value" class="menu-value">{{ m.value }}</text>
					<u-icon v-if="m.isLink" name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
		</view>

		<!-- 切换店员端 -->
		<view v-if="isUserLoggedIn && canSwitchShop" class="switch-bar">
			<view class="switch-btn" @click="goPage('/pages/shop/workbench', 'reLaunch')">
				<view class="switch-icon">
					<u-icon name="arrow-leftward" color="#7A59FF" :size="14" />
					<u-icon name="arrow-rightward" color="#7A59FF" :size="14" />
				</view>
				<text class="switch-text">切换至店员端</text>
			</view>
		</view>
	</view>
</template>

<script setup>
	import {
		computed,
		onUnmounted,
		ref
	} from 'vue'
	import {
		onShow,
		onPageScroll
	} from '@dcloudio/uni-app'
	import {
		getCurrentUserProfile,
		hasShopAccess,
		isLoggedIn
	} from '@/common/auth.js'
	import {
		getStaffApplyDraft,
		userProfileMock,
		formatCoinBalance,
		calcLevelPercent,
		getWalletBalance,
		fetchCurrentUser,
		refreshMessageUnreadBadge,
		getCachedMessageUnreadTotal,
		applyProfileTabBarMessageBadge,
		onMessageUnreadUpdated,
		openCustomerService
	} from '@/common/mock.js'
	import {
		goPage
	} from '@/common/nav.js'

	const profile = ref({
		...userProfileMock
	})
	const isNavScrolled = ref(false)
	const staffApplyStatus = ref('')
	const isUserLoggedIn = ref(false)
	const canSwitchShop = ref(false)
	const messageUnread = ref(getCachedMessageUnreadTotal('user'))

	const offMessageUnread = onMessageUnreadUpdated((data) => {
		messageUnread.value = Number(data?.unreadTotal) || 0
	})
	onUnmounted(() => {
		offMessageUnread && offMessageUnread()
	})

	function applyLocalProfile() {
		isUserLoggedIn.value = isLoggedIn('user')
		const currentProfile = getCurrentUserProfile()
		const currentPhone = currentProfile?.phone || ''
		profile.value = currentProfile ?
			{
				...userProfileMock,
				...currentProfile
			} :
			{
				...userProfileMock
			}
		const staffDraft = getStaffApplyDraft()
		staffApplyStatus.value =
			currentProfile?.staffApplicationStatus ||
			(staffDraft && staffDraft.phone === currentPhone ? staffDraft.statusText : '') ||
			''
		canSwitchShop.value = isUserLoggedIn.value && hasShopAccess()
		profile.value.coinBalance = isUserLoggedIn.value ? getWalletBalance() : 0
	}

	onShow(() => {
		isNavScrolled.value = false
		applyLocalProfile()
		if (!isUserLoggedIn.value) {
			messageUnread.value = 0
			applyProfileTabBarMessageBadge(0)
			return
		}
		fetchCurrentUser()
			.then(() => {
				applyLocalProfile()
			})
			.catch(() => {})
		refreshMessageUnreadBadge('user')
			.then((data) => {
				messageUnread.value = data.unreadTotal || 0
			})
			.catch(() => {
				messageUnread.value = getCachedMessageUnreadTotal('user')
				applyProfileTabBarMessageBadge(messageUnread.value)
			})
	})

	onPageScroll(({ scrollTop }) => {
		isNavScrolled.value = scrollTop > 8
	})

	const coinBalanceText = computed(() => formatCoinBalance(profile.value.coinBalance))
	const levelPercent = computed(() => calcLevelPercent(profile.value.exp, profile.value.expMax))

	const quickItems = [{
			label: '我的订单',
			icon: 'order',
			color: '#7A59FF',
			bg: '#F0EBFF',
			route: "/pages/order/list"
		},
		{
			label: '我的钱包',
			icon: 'rmb-circle',
			color: '#A66E44',
			bg: '#FFF4E8',
			route: "/pages/wallet/index"
		},
		{
			label: '我的表白',
			icon: 'heart-fill',
			color: '#FF6B9D',
			bg: '#FFEEEE',
			route: "/pages/confession/mine"
		},
		{
			label: '我的收藏',
			icon: 'heart',
			color: '#FF6B6B',
			bg: '#FFEEEE',
			route: "/pages/favorite/index"
		}
	]

	const menuItems = computed(() => [{
			label: '帮助中心',
			icon: 'question-circle',
			color: '#5B8CFF',
			bg: '#EEF4FF',
			route: '/pages/help/index',
			isLink: true
		},
		{
			label: '分享好友',
			icon: 'share',
			color: '#7A59FF',
			bg: '#F0EBFF',
			route: '/pages/share/index',
			isLink: true
		},
		{
			label: '联系客服',
			icon: 'kefu-ermai',
			color: '#07C160',
			bg: '#E8F8EF',
			action: 'cs',
			isLink: true
		},
		{
			label: '投诉建议',
			icon: 'chat',
			color: '#909399',
			bg: '#F5F6F7',
			route: '/pages/feedback/index',
			isLink: true
		},
		{
			label: canSwitchShop.value ? '店员资料' : '成为店员',
			icon: 'account',
			color: '#909399',
			bg: '#F5F6F7',
			route: canSwitchShop.value ? '/pages/shop/profile-settings' : '/pages/staff/apply',
			isLink: true,
			value: !canSwitchShop.value && staffApplyStatus.value ? staffApplyStatus.value : undefined
		}
	])

	function onSettings() {
		goPage('/pages/settings/index')
	}

	function onRecharge() {
		goPage('/pages/wallet/index')
	}

	function onLogin() {
		goPage('/pages/login/index')
		return
	}

	function onHeaderProfile() {
		if (!isUserLoggedIn.value) {
			onLogin()
			return
		}
		goPage('/pages/profile/detail')
	}

	async function onMenu(m) {
		if (m.action === 'cs') {
			if (!isUserLoggedIn.value) {
				onLogin()
				return
			}
			await openCustomerService()
			return
		}
		if (!isUserLoggedIn.value && m.route && m.route !== '/pages/help/index') {
			onLogin()
			return
		}
		goPage(m.route)
	}
</script>

<style lang="scss" scoped>
	.profile-page {
		padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
	}

	.nav-bell {
		position: relative;
		width: 48rpx;
		height: 48rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		margin-right: 12rpx;
	}

	.bell-badge {
		position: absolute;
		top: -4rpx;
		right: -10rpx;
		min-width: 28rpx;
		height: 28rpx;
		padding: 0 6rpx;
		border-radius: 999rpx;
		background: #FF3B30;
		border: 2rpx solid #fff;
		display: flex;
		align-items: center;
		justify-content: center;
		box-sizing: border-box;
	}

	.bell-badge-text {
		font-size: 16rpx;
		line-height: 1;
		color: #fff;
		font-weight: 600;
	}

	.header-card {
		position: relative;
		margin: 16rpx 24rpx 0;
		padding: 32rpx 28rpx 28rpx;
		border-radius: 24rpx;
		background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 55%, #5A3AE0 100%);
		color: #fff;
		box-shadow: 0 8rpx 32rpx rgba(122, 89, 255, 0.35);
	}

	.header-setting {
		position: absolute;
		top: 28rpx;
		right: 28rpx;
		width: 56rpx;
		height: 56rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		background: rgba(255, 255, 255, 0.22);
		border-radius: 50%;
	}

	.header-top {
		display: flex;
		align-items: center;
		gap: 20rpx;
		padding-right: 64rpx;
	}

	.header-avatar {
		width: 100rpx;
		height: 100rpx;
		border-radius: 50%;
		border: 4rpx solid rgba(255, 255, 255, 0.55);
		flex-shrink: 0;
	}

	.header-info {
		flex: 1;
		min-width: 0;
	}

	.header-name {
		font-size: 34rpx;
		font-weight: 600;
		display: block;
		line-height: 1.3;
	}

	.header-id {
		font-size: 24rpx;
		opacity: 0.82;
		margin-top: 6rpx;
		display: block;
	}

	.wallet-box {
		display: flex;
		align-items: center;
		justify-content: space-between;
		background: rgba(255, 255, 255, 0.16);
		border-radius: 16rpx;
		padding: 20rpx 24rpx;
		margin-top: 28rpx;
	}

	.wallet-label {
		font-size: 24rpx;
		opacity: 0.92;
		display: block;
		margin-bottom: 4rpx;
	}

	.wallet-amount-row {
		display: flex;
		align-items: baseline;
		gap: 8rpx;
	}

	.coin-icon {
		width: 32rpx;
		height: 32rpx;
		flex-shrink: 0;
	}

	.wallet-num {
		font-size: 40rpx;
		font-weight: 700;
		line-height: 1.2;
	}

	.wallet-unit {
		font-size: 24rpx;
		opacity: 0.9;
	}

	.recharge-btn {
		flex-shrink: 0;
		padding: 12rpx 36rpx;
		background: #fff;
		color: #7A59FF;
		font-size: 26rpx;
		font-weight: 600;
		border-radius: 999rpx;
		line-height: 1.4;
	}

	.level-section {
		margin-top: 24rpx;
	}

	.level-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		margin-bottom: 12rpx;
	}

	.level-text,
	.level-num {
		font-size: 22rpx;
		white-space: nowrap;
		line-height: 1.3;
	}

	.level-progress {
		width: 100%;
		height: 10rpx;
		border-radius: 999rpx;
		background: rgba(255, 255, 255, 0.28);
		overflow: hidden;
	}

	.level-progress__fill {
		height: 100%;
		border-radius: 999rpx;
		background: #fff;
	}

	.quick-grid {
		display: flex;
		justify-content: space-around;
		padding: 32rpx 12rpx 28rpx;
		margin-top: 24rpx;
	}

	.quick-item {
		display: flex;
		flex-direction: column;
		align-items: center;
		gap: 14rpx;
		flex: 1;
	}

	.quick-icon {
		width: 88rpx;
		height: 88rpx;
		border-radius: 20rpx;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.quick-label {
		font-size: 24rpx;
		color: #333;
		text-align: center;
	}

	.menu-card {
		padding: 4rpx 0;
		margin-top: 24rpx;
	}

	.menu-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 26rpx 28rpx;
		min-height: 96rpx;
		box-sizing: border-box;
	}

	.menu-row--border {
		border-bottom: 1rpx solid #F2F2F2;
	}

	.menu-left {
		display: flex;
		align-items: center;
		gap: 20rpx;
		flex: 1;
		min-width: 0;
	}

	.menu-icon {
		width: 56rpx;
		height: 56rpx;
		border-radius: 14rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.menu-label {
		font-size: 28rpx;
		color: #333;
	}

	.menu-right {
		display: flex;
		align-items: center;
		gap: 8rpx;
		flex-shrink: 0;
	}

	.menu-value {
		font-size: 26rpx;
		color: #999;
	}

	.switch-bar {
		padding: 24rpx 24rpx 8rpx;
	}

	.switch-btn {
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 12rpx;
		width: 100%;
		height: 88rpx;
		background: #F0EBFF;
		border-radius: 999rpx;
	}

	.switch-icon {
		display: flex;
		align-items: center;
		gap: 2rpx;
	}

	.switch-text {
		font-size: 28rpx;
		color: #7A59FF;
		font-weight: 500;
	}
</style>
