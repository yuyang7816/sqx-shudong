<template>
	<view class="shell-page sub-page staff-detail-page">
		<!-- #ifdef H5 -->
		<u-navbar :title="''" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false" bgColor="transparent"
			:placeholder="false">
			<template #left>
				<view class="nav-btn" @click="onBack">
					<u-icon name="arrow-left" color="#7A59FF" :size="18" />
				</view>
			</template>
			<template #right>
				<view class="nav-btn" @click="goPage('/pages/message/center')">
					<u-icon name="bell" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar :title="''" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false" bgColor="transparent"
			:safeAreaInsetTop="true" :placeholder="false">
			<template #left>
				<view class="nav-btn" @click="onBack">
					<u-icon name="arrow-left" color="#7A59FF" :size="18" />
				</view>
			</template>
			<template #right>
				<view class="nav-btn" @click="goPage('/pages/message/center')">
					<u-icon name="bell" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar :title="''" leftIcon="arrow-left" leftIconColor="#7A59FF" :autoBack="false" bgColor="transparent"
			:safeAreaInsetTop="true" :placeholder="false">
			<template #left>
				<view class="nav-btn" @click="onBack">
					<u-icon name="arrow-left" color="#7A59FF" :size="18" />
				</view>
			</template>
			<template #right>
				<view class="nav-btn" @click="goPage('/pages/message/center')">
					<u-icon name="bell" color="#7A59FF" :size="18" />
				</view>
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 封面轮播 -->
		<view class="hero-wrap">
			<swiper
				class="hero-swiper"
				circular
				:indicator-dots="heroGallery.length > 1"
				indicator-color="rgba(255,255,255,0.45)"
				indicator-active-color="#FFFFFF"
				:autoplay="heroGallery.length > 1"
				:interval="4000"
				:duration="400"
			>
				<swiper-item
					v-for="(url, idx) in heroGallery"
					:key="`${url}-${idx}`"
					@click="onPreviewHero(idx)"
				>
					<image class="hero-cover" :src="url" mode="aspectFill" />
				</swiper-item>
			</swiper>
		</view>

		<!-- 资料白卡 overlap -->
		<view class="profile-card">
			<view class="profile-top">
				<view class="avatar-wrap">
					<!-- TODO: replace placeholder image -->
					<image class="profile-avatar" :src="staff.avatar" mode="aspectFill" />
					<view v-if="staff.online" class="online-dot" />
				</view>
				<view class="profile-actions">
					<view class="action-circle action-circle--heart" @click="onFavorite">
						<u-icon :name="isFavorite ? 'heart-fill' : 'heart'" color="#FF6B9D" :size="18" />
					</view>
					<!-- #ifdef MP-WEIXIN -->
					<button class="action-circle action-circle--share share-trigger" open-type="share" hover-class="none">
						<u-icon name="share" color="#7A59FF" :size="18" />
					</button>
					<!-- #endif -->
					<!-- #ifndef MP-WEIXIN -->
					<view class="action-circle action-circle--share" @click="onShare">
						<u-icon name="share" color="#7A59FF" :size="18" />
					</view>
					<!-- #endif -->
				</view>
			</view>
			<view class="name-row">
				<text class="profile-name">{{ staff.name }}</text>
				<u-icon :name="staff.gender === 'male' ? 'man' : 'woman'" color="#FF6B9D" :size="18" />
			</view>
			<view class="meta-row">
				<text class="profile-meta">{{ staff.age }}岁 · {{ staff.zodiac }} · {{ staff.city }}</text>
				<view class="badge-pill">{{ staff.badge }}</view>
			</view>
			<view class="quote-box">
				<text class="quote-text">{{ displayQuote }}</text>
			</view>
		</view>

		<!-- 服务标签 -->
		<view class="section-block">
			<view class="section-head">
				<u-icon name="tags" color="#7A59FF" :size="18" />
				<text class="section-title">服务标签</text>
			</view>
			<view class="tag-list">
				<view v-for="tag in staff.serviceTags" :key="tag.label" class="service-tag"
					:style="{ background: tag.bg, color: tag.color }">{{ tag.label }}</view>
			</view>
		</view>

		<!-- 服务价目表 -->
		<view class="section-block">
			<view class="section-head">
				<image class="coin-icon coin-icon--head" src="/static/images/public/jinbi.png" mode="aspectFill" />
				<text class="section-title">服务价目表</text>
			</view>
			<view class="price-card">
				<view v-for="(item, idx) in staff.priceList" :key="item.id"
					:class="['price-item', idx < staff.priceList.length - 1 && 'price-item--border']">
					<view class="price-left">
						<image
							v-if="item.iconUrl"
							class="price-icon"
							:src="item.iconUrl"
							mode="aspectFill"
						/>
						<view v-else class="price-icon price-icon--placeholder" />
						<text class="price-name">{{ item.name }}</text>
					</view>
					<text class="price-value">{{ item.price }}起</text>
				</view>
			</view>
		</view>

		<!-- 用户评价（公开） -->
		<view class="section-block">
			<view class="section-head">
				<u-icon name="star-fill" color="#FFB800" :size="18" />
				<text class="section-title">用户评价</text>
				<text v-if="reviewSummary.total > 0" class="section-extra" @click="goAllReviews">共{{ reviewSummary.total }}条</text>
			</view>

			<view v-if="reviewSummary.total > 0" class="review-summary">
				<text class="review-summary-score">{{ reviewSummary.score }}</text>
				<view class="review-summary-meta">
					<u-rate
						:modelValue="reviewSummary.scoreRounded"
						readonly
						activeColor="#FFB800"
						inactiveColor="#E8E8E8"
						:size="16"
						:gutter="2"
					/>
					<text class="review-summary-hint">综合评分</text>
				</view>
			</view>

			<view v-if="!reviewsLoading && previewReviews.length === 0" class="review-empty">
				<text class="review-empty-text">暂无评价，下单体验后欢迎留下第一条评价</text>
			</view>

			<view v-for="item in previewReviews" :key="item.id" class="public-review-card">
				<view class="public-review-head">
					<image class="public-review-avatar" :src="item.avatar || staff.avatar" mode="aspectFill" />
					<view class="public-review-user">
						<text class="public-review-name">{{ item.userName || '神秘用户' }}</text>
						<text class="public-review-time">{{ item.time }}</text>
					</view>
					<u-rate
						:modelValue="item.rating"
						readonly
						activeColor="#E8A317"
						inactiveColor="#E8E8E8"
						:size="12"
						:gutter="2"
					/>
				</view>
				<text class="public-review-content">{{ item.content }}</text>
				<view v-if="item.images && item.images.length" class="public-review-images">
					<image
						v-for="(img, imgIdx) in item.images"
						:key="`${item.id}_${imgIdx}`"
						class="public-review-img"
						:src="img"
						mode="aspectFill"
						@click="onPreviewReviewImages(item.images, imgIdx)"
					/>
				</view>
				<text v-if="item.orderInfo" class="public-review-order">服务：{{ item.orderInfo }}</text>
				<view v-if="item.merchantReply" class="public-merchant-reply">
					<text class="public-merchant-label">店员回复</text>
					<text class="public-merchant-text">{{ item.merchantReply }}</text>
				</view>
			</view>

			<view v-if="showMoreReviews" class="review-more" @click="goAllReviews">
				<text class="review-more-text">更多评价</text>
				<u-icon name="arrow-right" color="#999" :size="14" />
			</view>
		</view>

		<!-- 固定底栏 -->
		<view class="shell-fixed-bar action-bar">
			<view class="tip-btn" @click="openTipPopup">
				<image class="coin-icon coin-icon--btn" src="/static/images/public/jinbi.png" mode="aspectFill" />
				<text class="tip-text">打赏</text>
			</view>
			<view class="order-btn" @click="goOrderCreate">
				<u-icon name="star-fill" color="#fff" :size="18" />
				<text class="order-text">立即下单</text>
			</view>
		</view>

		<u-popup :show="showTipPopup" mode="bottom" round="24" @close="closeTipPopup">
			<view class="tip-popup" @click.stop>
				<view class="sheet-header">
					<text class="sheet-title">打赏店员</text>
					<view class="close-btn" @click="closeTipPopup">
						<u-icon name="close" color="#999" :size="16" />
					</view>
				</view>

				<view class="tab-row">
					<view
						v-for="(tab, idx) in tipTabs"
						:key="tab.key"
						:class="['tab-item', activeTipTab === idx && 'tab-item--active']"
						@click="activeTipTab = idx"
					>
						<text :class="['tab-text', activeTipTab === idx && 'tab-text--active']">{{ tab.label }}</text>
						<view v-if="activeTipTab === idx" class="tab-line" />
					</view>
				</view>

				<scroll-view scroll-y class="gift-scroll" :show-scrollbar="false">
					<view v-if="activeTipTab === 0" class="gift-grid">
						<view
							v-for="g in tipGifts"
							:key="g.id"
							:class="['gift-card', selectedGiftId === g.id && 'gift-card--active']"
							@click="selectedGiftId = g.id"
						>
							<view class="gift-icon-wrap">
								<image class="gift-icon" :src="g.image || staff.avatar" mode="aspectFill" />
							</view>
							<text class="gift-name">{{ g.name }}</text>
							<view class="gift-price-row">
								<image class="coin-icon" src="/static/images/public/jinbi.png" mode="aspectFill" />
								<text class="gift-coin">{{ g.coins }}</text>
							</view>
						</view>
						<view v-if="!tipGifts.length" class="tip-empty">
							<text class="tip-empty-text">暂无打赏礼物</text>
						</view>
					</view>

					<view v-else class="gift-grid">
						<view
							v-for="a in tipAmounts"
							:key="a"
							:class="['gift-card', 'amount-card', selectedAmount === a && 'gift-card--active']"
							@click="selectedAmount = a"
						>
							<text class="amount-value">{{ a }}</text>
							<view class="gift-price-row">
								<image class="coin-icon" src="/static/images/public/jinbi.png" mode="aspectFill" />
								<text class="gift-coin">金币</text>
							</view>
						</view>
						<view v-if="!tipAmounts.length" class="tip-empty">
							<text class="tip-empty-text">暂无金额档位</text>
						</view>
					</view>

					<view class="form-section">
						<view class="message-row">
							<text class="field-label">留言</text>
							<view class="anon-inline" @click.stop>
								<text class="anon-label">匿名</text>
								<u-switch v-model="tipAnonymous" activeColor="#7A59FF" :size="18" />
							</view>
						</view>
						<view class="textarea-wrap">
							<u-textarea
								v-model="tipMessage"
								placeholder="写下你的鼓励吧..."
								border="none"
								maxlength="50"
								:height="64"
								:customStyle="tipTextareaStyle"
							/>
						</view>
					</view>
				</scroll-view>

				<view class="tip-footer">
					<view class="tip-pay-section">
						<view class="pay-head">
							<text class="field-label">支付方式</text>
							<text class="recharge-link" @click="goRecharge">去充值</text>
						</view>
						<payment-methods
							v-model="tipPayType"
							compact
							:coin-balance="tipCoinBalance"
							wechat-sub=""
							alipay-sub=""
						/>
					</view>

					<view class="confirm-btn" @click="onTipConfirm">
						<text class="confirm-text">确认打赏</text>
					</view>
				</view>
			</view>
		</u-popup>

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
		onShow,
		onShareAppMessage,
		onShareTimeline
	} from '@dcloudio/uni-app'
	import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
	import { showAppModal, confirmPayAction } from '@/common/dialog.js'
	import { detectPayClient, ensureWechatJsapiReady, invokeWalletPay } from '@/common/pay.js'
	import { formatPayTypeLabel } from '@/common/pay-label.js'
	import PaymentMethods from '@/components/payment/payment-methods.vue'
	import {
		loadStaffDetailProfile,
		isFavoriteStaff,
		toggleFavoriteStaff,
		getWalletBalance,
		loadStaffTipGifts,
		loadStaffTipAmounts,
		consumeWalletCoins,
		abandonCashOrder,
		walletCanAfford,
		getStaffPublicReviews,
		getStaffPublicReviewSummary,
		loadFavoriteList,
		fetchShareMeta
	} from '@/common/mock.js'
	import { goPage, goBackOrHome } from '@/common/nav.js'
	import { LOGO } from '@/common/shell-theme.js'

	const staff = ref({
		id: '',
		name: '',
		avatar: '',
		cover: '',
		quote: '',
		serviceTags: [],
		priceList: [],
		gallery: []
	})
	const isFavorite = ref(false)
	const showTipPopup = ref(false)
	const tipCoinBalance = ref(0)
	const activeTipTab = ref(0)
	const tipGifts = ref([])
	const tipAmounts = ref([])
	const selectedGiftId = ref('')
	const selectedAmount = ref(0)
	const tipMessage = ref('')
	const tipAnonymous = ref(false)
	const tipPayType = ref('coin')
	const tipTabs = [
		{ key: 'gift', label: '礼物打赏' },
		{ key: 'amount', label: '金额打赏' }
	]
	const reviewSummary = ref({
		score: '0.0',
		scoreRounded: 0,
		total: 0,
		goodCount: 0,
		mediumCount: 0
	})
	const reviewList = ref([])
	const reviewsLoading = ref(false)
	const REVIEW_PREVIEW_LIMIT = 3

	const previewReviews = computed(() => reviewList.value.slice(0, REVIEW_PREVIEW_LIMIT))
	const showMoreReviews = computed(() => Number(reviewSummary.value.total || 0) > REVIEW_PREVIEW_LIMIT)

	const heroGallery = computed(() => {
		const list = Array.isArray(staff.value.gallery)
			? staff.value.gallery.filter(Boolean)
			: []
		if (list.length) return list.slice(0, 6)
		const fallback = staff.value.cover || staff.value.avatar
		return fallback ? [fallback] : []
	})

	const shareImage = computed(() => heroGallery.value[0] || staff.value.avatar || LOGO)

	const shareGenderLabel = computed(() => {
		const g = staff.value.gender
		if (g === 'male' || g === '男') return '男'
		if (g === 'female' || g === '女') return '女'
		return g || ''
	})

	const shareTitle = computed(() => {
		const s = staff.value
		const parts = [s.name || '店员']
		if (shareGenderLabel.value) parts.push(shareGenderLabel.value)
		if (s.age != null && s.age !== '') parts.push(`${s.age}岁`)
		return parts.join(' · ')
	})

	const shareText = computed(() => {
		const s = staff.value
		const bits = []
		if (shareGenderLabel.value) bits.push(shareGenderLabel.value)
		if (s.age != null && s.age !== '') bits.push(`${s.age}岁`)
		if (s.zodiac) bits.push(s.zodiac)
		if (s.city) bits.push(s.city)
		const meta = bits.length ? bits.join(' · ') : ''
		const name = s.name || '店员'
		return meta
			? `推荐店员「${name}」，${meta}，一起来星尘树洞认识TA～`
			: `推荐店员「${name}」，一起来星尘树洞认识TA～`
	})

	const sharePath = computed(() => {
		const id = staff.value.id
		return id
			? `/pages/staff/detail?id=${encodeURIComponent(id)}`
			: '/pages/staff/detail'
	})

	const displayQuote = computed(() => {
		const q = staff.value.quote || ''
		return q.replace(/^「/, '').replace(/」$/, '')
	})

	const tipCost = computed(() => {
		if (activeTipTab.value === 0) {
			const gift = tipGifts.value.find(item => item.id === selectedGiftId.value)
			return gift ? gift.coins : 0
		}
		return selectedAmount.value
	})

	const selectedGiftName = computed(() => {
		const gift = tipGifts.value.find(item => item.id === selectedGiftId.value)
		return gift ? gift.name : ''
	})

	const tipTextareaStyle = {
		background: 'transparent',
		borderRadius: '0',
		padding: '10px 12px',
		fontSize: '13px',
		color: '#333',
		lineHeight: '18px'
	}

	function applyTipOptions({ gifts, amounts }) {
		if (Array.isArray(gifts)) {
			tipGifts.value = gifts
		}
		if (Array.isArray(amounts) && amounts.length) {
			tipAmounts.value = amounts
		}
		if (!selectedGiftId.value || !tipGifts.value.some(g => g.id === selectedGiftId.value)) {
			selectedGiftId.value = tipGifts.value[0]?.id || ''
		}
		if (!selectedAmount.value || !tipAmounts.value.includes(selectedAmount.value)) {
			selectedAmount.value = tipAmounts.value[0] || 0
		}
	}

	async function loadStaffReviews(staffId) {
		if (!staffId) return
		reviewsLoading.value = true
		try {
			const [summary, list] = await Promise.all([
				getStaffPublicReviewSummary(staffId),
				getStaffPublicReviews(staffId, 1, REVIEW_PREVIEW_LIMIT, 'all')
			])
			reviewSummary.value = summary || reviewSummary.value
			reviewList.value = Array.isArray(list) ? list : []
		} catch (e) {
			console.warn('[staff-detail] reviews', e?.message || e)
			reviewList.value = []
		} finally {
			reviewsLoading.value = false
		}
	}

	onLoad(async (query) => {
		staff.value = await loadStaffDetailProfile(query || {})
		isFavorite.value = !!(staff.value.liked || staff.value.favorite || isFavoriteStaff(staff.value.id))
		applyTipOptions({
			gifts: staff.value.tipGifts,
			amounts: staff.value.tipAmounts
		})
		loadStaffReviews(staff.value.id)
		const [gifts, amounts] = await Promise.all([
			loadStaffTipGifts(),
			loadStaffTipAmounts(),
			loadFavoriteList()
		])
		applyTipOptions({ gifts, amounts })
		isFavorite.value = !!(staff.value.liked || staff.value.favorite || isFavoriteStaff(staff.value.id))
		if (query?.openTip === '1') {
			showTipPopup.value = true
		}
	})

	onShow(() => {
		tipCoinBalance.value = getWalletBalance()
		if (staff.value.id) {
			loadStaffReviews(staff.value.id)
			isFavorite.value = !!(staff.value.liked || staff.value.favorite || isFavoriteStaff(staff.value.id))
		}
	})

	function onBack() {
		goBackOrHome('/pages/confession/index')
	}

	function goAllReviews() {
		const id = staff.value.id
		if (!id) return
		const name = encodeURIComponent(staff.value.name || '')
		goPage(`/pages/staff/reviews?id=${encodeURIComponent(id)}&name=${name}`)
	}

	function onPreviewReviewImages(urls, idx) {
		const list = (urls || []).filter(Boolean)
		if (!list.length) return
		uni.previewImage({
			urls: list,
			current: list[idx] || list[0]
		})
	}

	function onPreviewHero(idx) {
		const urls = heroGallery.value
		if (!urls.length) return
		uni.previewImage({
			urls,
			current: urls[idx] || urls[0]
		})
	}

	function onFavorite() {
		isFavorite.value = toggleFavoriteStaff(staff.value)
		uni.showToast({ title: isFavorite.value ? '已收藏' : '已取消收藏', icon: 'none' })
	}

	onShareAppMessage(() => ({
		title: shareTitle.value,
		path: sharePath.value,
		imageUrl: shareImage.value
	}))

	onShareTimeline(() => ({
		title: shareText.value || shareTitle.value,
		query: staff.value.id ? `id=${encodeURIComponent(staff.value.id)}` : '',
		imageUrl: shareImage.value
	}))

	function extractH5Origin(h5ShareUrl = '') {
		const m = String(h5ShareUrl || '').match(/^(https?:\/\/[^/#?]+)/i)
		return m ? m[1] : ''
	}

	async function resolveStaffH5ShareUrl() {
		const path = sharePath.value
		// #ifdef H5
		if (typeof window !== 'undefined' && window.location) {
			const { origin, pathname, hash } = window.location
			if (hash && hash.startsWith('#/')) {
				return `${origin}${pathname.replace(/\/$/, '') || ''}#${path}`
			}
			return `${origin}${path}`
		}
		// #endif
		try {
			const meta = await fetchShareMeta()
			const origin = extractH5Origin(meta?.h5ShareUrl)
			if (origin) return `${origin}/#${path}`
		} catch (e) {
			console.warn('[staff-detail] share url', e?.message || e)
		}
		return path
	}

	function copyShare(text) {
		uni.setClipboardData({
			data: text,
			success: () => uni.showToast({ title: '分享内容已复制', icon: 'none' })
		})
	}

	async function onShare() {
		const title = shareTitle.value
		const text = shareText.value
		const imageUrl = shareImage.value
		const url = await resolveStaffH5ShareUrl()
		const clipboard = `${text}\n${url}`
		// #ifdef H5
		if (typeof navigator !== 'undefined' && navigator.share) {
			navigator.share({
				title,
				text,
				url
			}).catch(() => copyShare(clipboard))
			return
		}
		copyShare(clipboard)
		// #endif
		// #ifdef APP-PLUS
		uni.share({
			provider: 'weixin',
			scene: 'WXSceneSession',
			type: 0,
			href: url,
			title,
			summary: text,
			imageUrl,
			success: () => uni.showToast({ title: '已调起分享', icon: 'none' }),
			fail: () => copyShare(clipboard)
		})
		// #endif
	}

	function openTipPopup() {
		resetTipForm()
		showTipPopup.value = true
		tipCoinBalance.value = getWalletBalance()
	}

	function closeTipPopup() {
		showTipPopup.value = false
	}

	function resetTipForm() {
		activeTipTab.value = 0
		selectedGiftId.value = tipGifts.value[0]?.id || ''
		selectedAmount.value = tipAmounts.value[0] || 0
		tipMessage.value = ''
		tipAnonymous.value = false
		tipPayType.value = 'coin'
	}

	function goRecharge() {
		goPage('/pages/wallet/index')
	}

	async function onTipConfirm() {
		const cost = tipCost.value
		if (!cost) {
			uni.showToast({
				title: activeTipTab.value === 0 ? '请选择礼物' : '请选择金额',
				icon: 'none'
			})
			return
		}
		const isGift = activeTipTab.value === 0
		const tipLabel = isGift ? selectedGiftName.value : `${cost}金币`
		const payLabel = tipPayType.value === 'coin'
			? `金币支付（${cost}）`
			: formatPayTypeLabel(tipPayType.value)
		const ok = await confirmPayAction({
			title: '确认打赏',
			content: `向「${staff.value.name}」打赏「${tipLabel}」，使用${payLabel}，是否确认？`
		})
		if (!ok) return

		if (tipPayType.value === 'coin' && !walletCanAfford(cost)) {
			showAppModal({
				title: '余额不足',
				content: '是否前往充值？',
				success: (res) => {
					if (res.confirm) goRecharge()
				}
			})
			return
		}
		const client = detectPayClient()
		const payload = {
			staffId: staff.value.id,
			staffName: staff.value.name,
			type: isGift ? 'gift' : 'amount',
			giftId: isGift ? selectedGiftId.value : null,
			giftName: isGift ? selectedGiftName.value : null,
			amount: cost,
			message: tipMessage.value.trim(),
			anonymous: tipAnonymous.value,
			payType: tipPayType.value,
			client
		}
		uni.showLoading({ title: '提交中...', mask: true })
		try {
			if (tipPayType.value === 'wechat') {
				await ensureWechatJsapiReady()
			}
			const result = await consumeWalletCoins({
				title: `打赏·${staff.value.name}`,
				coins: cost,
				link: 'tip',
				sub: isGift ? selectedGiftName.value : `${cost}金币`,
				staffId: staff.value.id,
				staffName: staff.value.name,
				giftId: payload.giftId,
				giftName: payload.giftName,
				message: payload.message,
				anonymous: payload.anonymous,
				payType: tipPayType.value,
				client
			})
			const orderKey = result?.orderNo || result?.id || ''
			const payParams = result?.payParams || result?.payInfo
			if (tipPayType.value !== 'coin' && payParams && !payParams.mock) {
				uni.showLoading({ title: '拉起支付...', mask: true })
				try {
					await invokeWalletPay({
						payType: result?.payType || tipPayType.value,
						client: payParams.client || client,
						payParams
					})
				} catch (payErr) {
					await abandonCashOrder(orderKey)
					throw payErr
				}
			}
			uni.hideLoading()
			tipCoinBalance.value = getWalletBalance()
			uni.showToast({
				title: tipPayType.value === 'coin' ? `已打赏${tipLabel}` : '支付成功',
				icon: tipPayType.value === 'coin' ? 'success' : 'none'
			})
			closeTipPopup()
		} catch (e) {
			uni.hideLoading()
			uni.showToast({ title: e?.message || '打赏失败', icon: 'none' })
		}
	}

	function goOrderCreate() {
		const s = staff.value
		goPage(
			`/pages/order/create?staffId=${s.id}&staffName=${encodeURIComponent(s.staffName || s.name)}&name=${encodeURIComponent(s.name)}`
		)
	}
</script>

<style lang="scss" scoped>
	.staff-detail-page {
		padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
		background: linear-gradient(180deg, #F5F7FF 0%, #F8F8FF 35%, #fff 55%);
	}

	.nav-btn {
		width: 64rpx;
		height: 64rpx;
		border-radius: 50%;
		background: rgba(240, 235, 255, 0.92);
		display: flex;
		align-items: center;
		justify-content: center;
		box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.12);
	}

	.hero-wrap {
		width: 100%;
		height: 480rpx;
		position: relative;
		z-index: 0;
		overflow: hidden;
		background: #EDE7FF;
	}

	.hero-swiper {
		width: 100%;
		height: 100%;
	}

	.hero-cover {
		width: 100%;
		height: 100%;
		display: block;
	}

	.profile-card {
		position: relative;
		z-index: 1;
		margin: -96rpx 32rpx 0;
		padding: 0 28rpx 32rpx;
		background: #fff;
		border-radius: 32rpx;
		box-shadow: 0 8rpx 32rpx rgba(122, 89, 255, 0.1);
	}

	.profile-top {
		display: flex;
		align-items: flex-start;
		justify-content: space-between;
		margin-bottom: 12rpx;
	}

	.avatar-wrap {
		position: relative;
		margin-top: -72rpx;
		flex-shrink: 0;
	}

	.profile-avatar {
		width: 152rpx;
		height: 152rpx;
		border-radius: 50%;
		border: 6rpx solid #fff;
		display: block;
		box-shadow: 0 4rpx 16rpx rgba(0, 0, 0, 0.1);
	}

	.online-dot {
		position: absolute;
		right: 6rpx;
		bottom: 6rpx;
		width: 22rpx;
		height: 22rpx;
		background: #19BE6B;
		border-radius: 50%;
		border: 4rpx solid #fff;
	}

	.profile-actions {
		display: flex;
		align-items: center;
		gap: 16rpx;
		padding-top: 16rpx;
	}

	.action-circle {
		width: 68rpx;
		height: 68rpx;
		border-radius: 50%;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.action-circle--heart {
		background: #FFF0F5;
	}

	.action-circle--share {
		background: #F0EBFF;
	}

	.share-trigger {
		padding: 0;
		margin: 0;
		border: none;
		line-height: 1;
		overflow: visible;
	}

	.share-trigger::after {
		border: none;
	}

	.name-row {
		display: flex;
		align-items: center;
		gap: 8rpx;
		margin-bottom: 12rpx;
	}

	.profile-name {
		font-size: 38rpx;
		font-weight: 700;
		color: #333;
	}

	.meta-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 16rpx;
		margin-bottom: 24rpx;
	}

	.profile-meta {
		font-size: 26rpx;
		color: #999;
		flex: 1;
		min-width: 0;
	}

	.badge-pill {
		display: inline-flex;
		align-items: center;
		flex-shrink: 0;
		padding: 8rpx 20rpx;
		border-radius: 999rpx;
		background: #FFF4E8;
		color: #FF9500;
		font-size: 24rpx;
		font-weight: 500;
	}

	.quote-box {
		background: #F8F8FA;
		border-left: 6rpx solid #7A59FF;
		border-radius: 0 12rpx 12rpx 0;
		padding: 20rpx 24rpx;
	}

	.quote-text {
		font-size: 26rpx;
		color: #666;
		line-height: 1.65;
	}

	.section-block {
		margin: 32rpx 32rpx 0;
	}

	.section-head {
		display: flex;
		align-items: center;
		gap: 12rpx;
		margin-bottom: 16rpx;
	}

	.section-title {
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
	}

	.tag-list {
		display: flex;
		flex-wrap: wrap;
		gap: 16rpx;
	}

	.service-tag {
		padding: 12rpx 28rpx;
		border-radius: 999rpx;
		font-size: 26rpx;
		line-height: 1.2;
	}

	.price-card {
		background: #fff;
		border-radius: 24rpx;
		padding: 4rpx 28rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
		border: 1rpx solid rgba(122, 89, 255, 0.06);
	}

	.price-item {
		display: flex;
		align-items: center;
		justify-content: space-between;
		padding: 28rpx 0;
		gap: 16rpx;
	}

	.price-item--border {
		border-bottom: 1rpx solid #F0F0F0;
	}

	.price-left {
		flex: 1;
		min-width: 0;
		display: flex;
		align-items: center;
		gap: 20rpx;
	}

	.price-icon {
		width: 64rpx;
		height: 64rpx;
		border-radius: 16rpx;
		flex-shrink: 0;
		background: #F4F5F7;
	}

	.price-icon--placeholder {
		background: #EDEEF2;
	}

	.price-name {
		flex: 1;
		min-width: 0;
		font-size: 30rpx;
		font-weight: 600;
		color: #333;
		line-height: 1.4;
		overflow: hidden;
		text-overflow: ellipsis;
		white-space: nowrap;
	}

	.price-value {
		font-size: 34rpx;
		font-weight: 700;
		color: #A66E44;
		flex-shrink: 0;
		white-space: nowrap;
	}

	.section-extra {
		margin-left: auto;
		font-size: 24rpx;
		color: #999;
		line-height: 1.2;
	}

	.review-summary {
		display: flex;
		align-items: center;
		gap: 20rpx;
		margin-bottom: 8rpx;
		padding: 24rpx 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
		box-sizing: border-box;
	}

	.review-summary-score {
		font-size: 56rpx;
		font-weight: 700;
		color: #333;
		line-height: 1;
	}

	.review-summary-meta {
		display: flex;
		flex-direction: column;
		gap: 8rpx;
	}

	.review-summary-hint {
		font-size: 22rpx;
		color: #999;
	}

	.review-empty {
		padding: 40rpx 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-sizing: border-box;
	}

	.review-empty-text {
		font-size: 26rpx;
		color: #999;
		line-height: 1.5;
		text-align: center;
		display: block;
	}

	.public-review-card {
		margin-top: 16rpx;
		padding: 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
		box-sizing: border-box;
	}

	.public-review-head {
		display: flex;
		align-items: flex-start;
		gap: 16rpx;
		margin-bottom: 16rpx;
	}

	.public-review-avatar {
		width: 72rpx;
		height: 72rpx;
		border-radius: 50%;
		flex-shrink: 0;
		background: #F0EBFF;
	}

	.public-review-user {
		flex: 1;
		min-width: 0;
	}

	.public-review-name {
		display: block;
		font-size: 28rpx;
		font-weight: 600;
		color: #333;
		line-height: 1.4;
	}

	.public-review-time {
		display: block;
		margin-top: 4rpx;
		font-size: 22rpx;
		color: #999;
	}

	.public-review-content {
		display: block;
		font-size: 28rpx;
		color: #444;
		line-height: 1.6;
	}

	.public-review-images {
		display: flex;
		flex-wrap: wrap;
		gap: 12rpx;
		margin-top: 16rpx;
	}

	.public-review-img {
		width: 160rpx;
		height: 160rpx;
		border-radius: 12rpx;
		background: #F5F5F5;
	}

	.public-review-order {
		display: block;
		margin-top: 12rpx;
		font-size: 22rpx;
		color: #999;
	}

	.public-merchant-reply {
		margin-top: 16rpx;
		padding: 16rpx 20rpx;
		background: #F7F5FF;
		border-radius: 16rpx;
	}

	.public-merchant-label {
		display: block;
		font-size: 22rpx;
		color: #7A59FF;
		margin-bottom: 6rpx;
	}

	.public-merchant-text {
		display: block;
		font-size: 26rpx;
		color: #555;
		line-height: 1.5;
	}

	.review-more {
		margin-top: 16rpx;
		height: 88rpx;
		padding: 0 28rpx;
		background: #fff;
		border-radius: 24rpx;
		box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		box-sizing: border-box;
	}

	.review-more-text {
		font-size: 28rpx;
		color: #666;
		font-weight: 500;
		line-height: 1;
	}

	.action-bar {
		display: flex;
		align-items: center;
		gap: 20rpx;
		border-radius: 32rpx 32rpx 0 0;
		padding: 20rpx 32rpx calc(20rpx + env(safe-area-inset-bottom));
	}

	.tip-btn {
		flex: 0 0 28%;
		height: 88rpx;
		border-radius: 44rpx;
		background: #FFF0F5;
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
	}

	.coin-icon {
		width: 28rpx;
		height: 28rpx;
		flex-shrink: 0;
	}

	.coin-icon--btn {
		width: 32rpx;
		height: 32rpx;
	}

	.coin-icon--head {
		width: 30rpx;
		height: 30rpx;
	}

	.coin-icon--sm {
		width: 24rpx;
		height: 24rpx;
	}

	.tip-text {
		font-size: 28rpx;
		font-weight: 600;
		color: #FF6B9D;
	}

	.order-btn {
		flex: 1;
		height: 88rpx;
		border-radius: 44rpx;
		background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 50%, #5A3AE0 100%);
		display: flex;
		align-items: center;
		justify-content: center;
		gap: 8rpx;
		box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
	}

	.order-text {
		font-size: 28rpx;
		font-weight: 600;
		color: #fff;
	}

	.tip-popup {
		background: #fff;
		border-radius: 32rpx 32rpx 0 0;
		padding: 24rpx 28rpx calc(20rpx + env(safe-area-inset-bottom));
		display: flex;
		flex-direction: column;
		gap: 16rpx;
		max-height: 78vh;
		box-sizing: border-box;
	}

	.gift-scroll {
		flex: 1;
		min-height: 180rpx;
		max-height: 34vh;
		height: 34vh;
	}

	.tip-footer {
		display: flex;
		flex-direction: column;
		gap: 16rpx;
		flex-shrink: 0;
		padding-top: 4rpx;
	}

	.sheet-header {
		display: flex;
		align-items: center;
		justify-content: space-between;
		min-height: 44rpx;
		flex-shrink: 0;
	}

	.sheet-title {
		font-size: 32rpx;
		font-weight: 700;
		color: #1a1a1a;
		line-height: 1.3;
	}

	.close-btn {
		width: 56rpx;
		height: 56rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		flex-shrink: 0;
	}

	.tab-row {
		display: flex;
		align-items: flex-end;
		border-bottom: 1rpx solid #F0F0F0;
		flex-shrink: 0;
	}

	.tab-item {
		flex: 1;
		position: relative;
		padding-bottom: 12rpx;
		display: flex;
		flex-direction: column;
		align-items: center;
	}

	.tab-item--active {
		font-weight: 600;
	}

	.tab-text {
		font-size: 28rpx;
		color: #999;
		line-height: 1.4;
	}

	.tab-text--active {
		color: #7A59FF;
		font-weight: 600;
	}

	.tab-line {
		position: absolute;
		bottom: 0;
		left: 50%;
		transform: translateX(-50%);
		width: 56rpx;
		height: 6rpx;
		border-radius: 3rpx;
		background: #7A59FF;
	}

	.gift-grid {
		display: grid;
		grid-template-columns: repeat(3, 1fr);
		gap: 16rpx;
	}

	.tip-empty {
		grid-column: 1 / -1;
		padding: 40rpx 0;
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.tip-empty-text {
		font-size: 26rpx;
		color: #999;
	}

	.gift-card {
		display: flex;
		flex-direction: column;
		align-items: center;
		justify-content: center;
		gap: 6rpx;
		padding: 16rpx 10rpx 14rpx;
		border-radius: 16rpx;
		background: #fff;
		border: 2rpx solid #F0F0F0;
		min-height: 152rpx;
	}

	.gift-card--active {
		background: #F5F3FF;
		border-color: #7A59FF;
	}

	.gift-icon-wrap {
		width: 56rpx;
		height: 56rpx;
		display: flex;
		align-items: center;
		justify-content: center;
		overflow: hidden;
	}

	.gift-icon {
		width: 48rpx;
		height: 48rpx;
		border-radius: 12rpx;
	}

	.gift-name {
		font-size: 22rpx;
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
		margin-top: 2rpx;
	}

	.gift-coin {
		font-size: 22rpx;
		color: #666;
		font-weight: 500;
		line-height: 1.2;
	}

	.amount-card {
		gap: 8rpx;
	}

	.amount-value {
		font-size: 32rpx;
		font-weight: 700;
		color: #333;
		line-height: 1.2;
	}

	.form-section {
		display: flex;
		flex-direction: column;
		gap: 10rpx;
		margin-top: 20rpx;
		padding-bottom: 8rpx;
	}

	.message-row {
		display: flex;
		align-items: center;
		justify-content: space-between;
		min-height: 40rpx;
	}

	.anon-inline {
		display: flex;
		align-items: center;
		gap: 10rpx;
	}

	.field-label {
		font-size: 24rpx;
		color: #999;
		line-height: 1.4;
	}

	.textarea-wrap {
		background: #F7F8FA;
		border-radius: 14rpx;
		overflow: hidden;
		min-height: 96rpx;
	}

	.anon-label {
		font-size: 24rpx;
		color: #666;
		line-height: 1.4;
	}

	.tip-pay-section {
		display: flex;
		flex-direction: column;
		gap: 10rpx;
	}

	.pay-head {
		display: flex;
		align-items: center;
		justify-content: space-between;
		min-height: 36rpx;
	}

	.recharge-link {
		font-size: 24rpx;
		color: #7A59FF;
		font-weight: 600;
		flex-shrink: 0;
		line-height: 1.4;
	}

	.confirm-btn {
		width: 100%;
		height: 84rpx;
		border-radius: 42rpx;
		background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 55%, #5A3AE0 100%);
		box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
		display: flex;
		align-items: center;
		justify-content: center;
	}

	.confirm-text {
		font-size: 30rpx;
		font-weight: 600;
		color: #fff;
		line-height: 1;
	}
</style>
