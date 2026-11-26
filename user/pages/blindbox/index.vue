<template>
	<view class="shell-page shell-page--tab blindbox-page">
		<!-- #ifdef H5 -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="树洞" :leftIcon="''" :autoBack="false" bgColor="transparent" :placeholder="true"
			:titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<view class="nav-history-btn" @click="onHistory">
					<u-icon name="clock" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="树洞" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<view class="nav-history-btn nav-history-btn--mp" @click="onHistory">
					<u-icon name="clock" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :class="{ 'tab-navbar--scrolled': isNavScrolled }" title="树洞" :leftIcon="''" :autoBack="false" bgColor="transparent" :safeAreaInsetTop="true"
			:placeholder="true" :titleStyle="{ color: '#7A59FF', fontWeight: '600', fontSize: '17px' }">
			<template #right>
				<view class="nav-history-btn" @click="onHistory">
					<u-icon name="clock" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 卡片1：服务选择 -->
		<view class="shell-card card-select">
			<view class="form-section">
				<view class="section-title">性别选择</view>
				<view class="pill-row">
					<view v-for="g in genders" :key="g.key"
						:class="['gender-pill', gender === g.key && 'gender-pill--active']" @click="gender = g.key">
						<!-- TODO: replace placeholder image -->
						<up-icon v-if="g.key==1" name="man" :color="gender===g.key?'#ffffff':'#333333'"
							size="20"></up-icon>
						<up-icon v-if="g.key==2" name="woman" :color="gender===g.key?'#ffffff':'#333333'"
							size="20"></up-icon>
						<text>{{ g.label }}</text>
					</view>
				</view>
			</view>

			<view class="form-section">
				<view class="section-title">服务类型</view>
				<view v-if="serviceTypes.length" class="tag-wrap">
					<view v-for="s in serviceTypes" :key="s.key"
						:class="['option-pill', service === s.key && 'option-pill--active']"
						@click="onSelectService(s)">{{ s.label }}
					</view>
				</view>
				<view v-else class="option-empty">{{ catalogLoading ? '服务加载中...' : '暂无可选服务' }}</view>
			</view>

			<view class="form-section">
				<view class="section-title">店员等级</view>
				<view v-if="levels.length" class="tag-wrap">
					<view v-for="l in levels" :key="l" :class="['level-pill', level === l && 'level-pill--active']"
						@click="level = l">{{ l }}</view>
				</view>
				<view v-else class="option-empty">{{ catalogLoading ? '等级加载中...' : '暂无可选等级' }}</view>
			</view>

			<view class="form-section form-section--last">
				<view class="section-title">服务时长</view>
				<view v-if="durations.length" class="duration-grid">
					<view v-for="d in durations" :key="d"
						:class="['duration-item', duration === d && 'duration-item--active']" @click="duration = d">
						{{ d }}
					</view>
				</view>
				<view v-else class="option-empty">请先选择服务类型</view>
			</view>
		</view>

		<!-- 卡片2：联系信息 -->
		<view class="shell-card card-contact">
			<view class="form-section">
				<view class="section-title">联系微信</view>
				<u-input v-model="wechat" placeholder="如果不是微信请在备注中说明" border="none" :customStyle="inputStyle" />
				<view class="warn-tip">
					<u-icon name="info-circle" color="#FA3534" :size="12" />
					<text>请确保微信号搜索权限打开，确保微信可以正常添加</text>
				</view>
			</view>

			<view class="form-section">
				<view class="section-title">备注要求</view>
				<u-textarea v-model="remark" placeholder="请输入备注（选填）" border="none" :height="80"
					:customStyle="textareaStyle" />
			</view>

			<view class="form-section form-section--last exclude-row">
				<text class="exclude-label">排除接过单的店员</text>
				<view class="yes-no-track">
					<view :class="['yn-seg', exclude && 'yn-seg--active']" @click="exclude = true">是</view>
					<view :class="['yn-seg', !exclude && 'yn-seg--active']" @click="exclude = false">否</view>
				</view>
			</view>
		</view>

		<!-- 卡片3：支付方式 -->
		<view class="shell-card pay-card">
			<view class="section-title">支付方式</view>
			<payment-methods v-model="payType" :coin-balance="coinBalance" wechat-sub="推荐使用" alipay-sub="推荐使用" />
		</view>

		<!-- 固定底栏 -->
		<view class="shell-fixed-bar pay-bar">
			<view class="pay-left">
				<text class="pay-label">应付总额</text>
				<text class="pay-amount">¥ {{ formattedPrice }}</text>
			</view>
			<view class="submit-btn" @click="submitOrder">确认下单</view>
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
		onShow,
		onPageScroll
	} from '@dcloudio/uni-app'
	import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
	import {
		showAppModal,
		confirmPayAction
	} from '@/common/dialog.js'
	import { detectPayClient, ensureWechatJsapiReady, invokeWalletPay } from '@/common/pay.js'
	import { formatPayTypeLabel } from '@/common/pay-label.js'
	import {
		goPage
	} from '@/common/nav.js'
	import {
		blindboxPriceTable,
		buildBlindboxOrderDraft,
		calcOrderCreateTotalFromCatalog,
		fetchBlindboxServiceCatalog,
		fetchStaffLevelOptions,
		getWalletBalance,
		saveCommittedOrderDraft,
		abandonCashOrder,
		waitForOrderReady,
		walletCanAfford
	} from '@/common/mock.js'
	import PaymentMethods from '@/components/payment/payment-methods.vue'

	const gender = ref(1)
	const isNavScrolled = ref(false)
	const service = ref('')
	const level = ref('')
	const duration = ref('')
	const wechat = ref('')
	const remark = ref('')
	const exclude = ref(false)
	const payType = ref('wechat')
	const catalogLoading = ref(false)
	const submitting = ref(false)
	const serviceTypes = ref([])
	const levels = ref([])

	const inputStyle = {
		background: '#F5F6F7',
		borderRadius: '12px',
		padding: '10px 12px',
		fontSize: '14px'
	}
	const textareaStyle = {
		background: '#F5F6F7',
		borderRadius: '12px',
		padding: '10px 12px',
		fontSize: '14px'
	}

	const coinBalance = ref(0)

	const genders = [{
			key: 2,
			label: '小姐姐'
		},
		{
			key: 1,
			label: '小哥哥'
		}
	]

	const currentService = computed(() =>
		serviceTypes.value.find(item => item.key === service.value) || null
	)

	const durations = computed(() => {
		const prices = currentService.value?.prices || []
		return prices.map(p => p.duration).filter(Boolean)
	})

	const totalAmount = computed(() => {
		if (currentService.value && duration.value) {
			return calcOrderCreateTotalFromCatalog(currentService.value, duration.value)
		}
		return 0
	})

	const formattedPrice = computed(() => Number(totalAmount.value || 0).toFixed(2))

	function syncServiceSelection() {
		const list = serviceTypes.value
		if (!list.length) {
			service.value = ''
			duration.value = ''
			return
		}
		const hit = list.find(item => item.key === service.value) || list[0]
		service.value = hit.key
		syncDurationForService(hit)
	}

	function syncDurationForService(item) {
		const durs = (item?.prices || []).map(p => p.duration).filter(Boolean)
		if (!durs.length) {
			duration.value = ''
			return
		}
		if (durs.includes(duration.value)) return
		duration.value = durs.includes('1小时') ? '1小时' : durs[0]
	}

	function syncLevelSelection() {
		const list = levels.value
		if (!list.length) {
			level.value = ''
			return
		}
		if (!list.includes(level.value)) {
			level.value = list[0]
		}
	}

	function onSelectService(item) {
		service.value = item.key
		syncDurationForService(item)
	}

	async function loadOptions() {
		catalogLoading.value = true
		try {
			const [catalog, levelNames] = await Promise.all([
				fetchBlindboxServiceCatalog(),
				fetchStaffLevelOptions()
			])
			serviceTypes.value = Array.isArray(catalog) ? catalog : []
			levels.value = Array.isArray(levelNames) ? levelNames : []
			syncServiceSelection()
			syncLevelSelection()
		} catch (e) {
			console.warn('[blindbox] options:', e?.message || e)
			if (!serviceTypes.value.length) {
				serviceTypes.value = Object.keys(blindboxPriceTable.durationBase).length ?
					[{
						key: 'default',
						label: '默认服务',
						prices: Object.keys(blindboxPriceTable.durationBase).map(d => ({
							duration: d,
							price: blindboxPriceTable.durationBase[d]
						})),
						startPrice: blindboxPriceTable.durationBase['1小时'] || 0
					}] :
					[]
			}
			if (!levels.value.length) {
				levels.value = Object.keys(blindboxPriceTable.levelMultiplier)
			}
			syncServiceSelection()
			syncLevelSelection()
			uni.showToast({
				title: e?.message || '选项加载失败',
				icon: 'none'
			})
		} finally {
			catalogLoading.value = false
		}
	}

	onShow(() => {
		isNavScrolled.value = false
		coinBalance.value = getWalletBalance()
		loadOptions()
	})

	onPageScroll(({ scrollTop }) => {
		isNavScrolled.value = scrollTop > 8
	})

	function onHistory() {
		uni.navigateTo({
			url: '/pages/order/list'
		})
	}

	async function submitOrder() {
		if (submitting.value) return
		if (!currentService.value) {
			uni.showToast({
				title: '暂无可下单服务',
				icon: 'none'
			})
			return
		}
		if (!duration.value) {
			uni.showToast({
				title: '请选择服务时长',
				icon: 'none'
			})
			return
		}
		if (!level.value) {
			uni.showToast({
				title: '请选择店员等级',
				icon: 'none'
			})
			return
		}
		if (!wechat.value.trim()) {
			uni.showToast({
				title: '请填写联系微信',
				icon: 'none'
			})
			return
		}
		if (!(totalAmount.value > 0)) {
			uni.showToast({
				title: '价格无效，请重新选择',
				icon: 'none'
			})
			return
		}
		const serviceLabel = currentService.value.label || service.value
		const payLabel = payType.value === 'coin'
			? `金币支付（${totalAmount.value}）`
			: formatPayTypeLabel(payType.value)
		const ok = await confirmPayAction({
			title: '确认盲盒下单',
			content: `服务「${serviceLabel}」· ${duration.value}，使用${payLabel}，是否确认？`
		})
		if (!ok) return

		if (payType.value === 'coin' && !walletCanAfford(totalAmount.value)) {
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
		const orderDraft = buildBlindboxOrderDraft({
			gender: gender.value,
			genderLabel: genders.find(g => g.key === gender.value)?.label || '',
			service: serviceLabel,
			serviceKey: currentService.value.key || service.value,
			serviceLabel,
			level: level.value,
			duration: duration.value,
			wechat: wechat.value.trim(),
			remark: remark.value.trim(),
			excludeStaff: exclude.value,
			payType: payType.value,
			client,
			total: totalAmount.value
		})
		submitting.value = true
		uni.showLoading({
			title: '下单中...',
			mask: true
		})
		let orderKey = ''
		try {
			if (payType.value === 'wechat') {
				await ensureWechatJsapiReady()
			}
			const saved = await saveCommittedOrderDraft(orderDraft)
			orderKey = saved?.orderNo || saved?.id || orderDraft.orderNo
			const payParams = saved?.payParams || saved?.payInfo
			if (payType.value !== 'coin' && payParams && !payParams.mock) {
				uni.showLoading({ title: '拉起支付...', mask: true })
				try {
					await invokeWalletPay({
						payType: saved?.payType || payType.value,
						client: payParams.client || client,
						payParams
					})
				} catch (payErr) {
					await abandonCashOrder(orderKey)
					throw payErr
				}
				uni.showLoading({ title: '确认支付结果...', mask: true })
				await waitForOrderReady(orderKey)
			}
			if (payType.value === 'coin') {
				coinBalance.value = getWalletBalance()
			}
			uni.hideLoading()
			uni.showToast({
				title: payType.value === 'coin' ? '下单成功' : '支付成功',
				icon: 'success'
			})
			setTimeout(() => {
				goPage(`/pages/order/detail?id=${encodeURIComponent(orderKey)}`)
			}, 600)
		} catch (e) {
			uni.hideLoading()
			uni.showToast({ title: e?.message || '下单失败', icon: 'none' })
		} finally {
			submitting.value = false
		}
	}
</script>

<style lang="scss" scoped>
	.blindbox-page {
		--shell-section-gap: 32rpx;
		--shell-ctrl-h: 72rpx;
		--shell-tag-h: 56rpx;
		/* 固定应付栏 + 原生 tabBar + 安全区 */
		padding-bottom: calc(320rpx + env(safe-area-inset-bottom));
	}

	.nav-history-btn {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		border: 2rpx solid rgba(122, 89, 255, 0.35);
		display: flex;
		align-items: center;
		justify-content: center;
		background: #fff;
	}

	.nav-history-btn--mp {
		margin-right: 12rpx;
	}

	.card-select,
	.card-contact,
	.pay-card {
		margin-bottom: 24rpx;
	}

	.form-section {
		margin-bottom: var(--shell-section-gap);
	}

	.form-section--last {
		margin-bottom: 0;
	}

	.section-title {
		font-size: 28rpx;
		font-weight: 600;
		color: #333;
		margin-bottom: 20rpx;
	}

	.pill-row {
		display: flex;
		gap: 20rpx;
	}

	.gender-pill {
		flex: 1;
		height: var(--shell-ctrl-h);
		border-radius: 16rpx;
		background: #F5F6F7;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 10rpx;
		font-size: 28rpx;
		color: #333;
	}

	.gender-pill--active {
		background: #7A59FF;
		color: #fff;
	}

	.tag-wrap {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
	}

	.option-pill,
	.level-pill {
		min-height: var(--shell-tag-h);
		padding: 0 24rpx;
		border-radius: 999rpx;
		background: #F5F6F7;
		font-size: 26rpx;
		color: #666;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.option-pill--active,
	.level-pill--active {
		background: rgba(122, 89, 255, 0.12);
		color: #7A59FF;
		font-weight: 600;
	}

	.duration-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 16rpx;
	}

	.duration-item {
		height: var(--shell-ctrl-h);
		border-radius: 16rpx;
		background: #F5F6F7;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 26rpx;
		color: #666;
	}

	.duration-item--active {
		background: rgba(122, 89, 255, 0.12);
		color: #7A59FF;
		font-weight: 600;
	}

	.option-empty {
		font-size: 24rpx;
		color: #999;
		padding: 8rpx 0;
	}

	.warn-tip {
		display: flex;
		align-items: flex-start;
		gap: 8rpx;
		margin-top: 12rpx;
		font-size: 22rpx;
		color: #FA3534;
		line-height: 1.5;
	}

	.exclude-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 24rpx;
	}

	.exclude-label {
		font-size: 28rpx;
		color: #333;
		font-weight: 600;
	}

	.yes-no-track {
		display: flex;
		background: #F5F6F7;
		border-radius: 999rpx;
		padding: 4rpx;
	}

	.yn-seg {
		min-width: 72rpx;
		height: 52rpx;
		border-radius: 999rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		font-size: 24rpx;
		color: #999;
		padding: 0 16rpx;
	}

	.yn-seg--active {
		background: #7A59FF;
		color: #fff;
		font-weight: 600;
	}

	.pay-bar {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 24rpx;
	}

	.pay-left {
		display: flex;
		flex-direction: column;
		gap: 4rpx;
	}

	.pay-label {
		font-size: 22rpx;
		color: #999;
	}

	.pay-amount {
		font-size: 40rpx;
		font-weight: 700;
		color: #7A59FF;
	}

	.submit-btn {
		min-width: 240rpx;
		height: 80rpx;
		border-radius: 999rpx;
		background: #7A59FF;
		color: #fff;
		font-size: 30rpx;
		font-weight: 600;
		display: flex;
		align-items: center;
		justify-content: center;
		padding: 0 36rpx;
	}
</style>
