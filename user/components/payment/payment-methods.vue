<template>
	<view :class="['payment-methods', compact && 'payment-methods--compact']">
		<view
			v-for="item in visibleMethods"
			:key="item.key"
			:class="['pay-item', compact && 'pay-item--compact']"
			@click="selectMethod(item.key)"
		>
			<view :class="['pay-icon-wrap', `pay-icon-wrap--${item.key}`, compact && 'pay-icon-wrap--compact']">
				<image v-if="item.key === 'coin'" class="pay-icon-image" src="/static/images/public/jinbi.png" mode="aspectFill" />
				<u-icon v-else :name="item.icon" :color="item.iconColor" :size="compact ? 20 : 24" />
			</view>
			<view class="pay-info">
				<text class="pay-name">{{ item.label }}</text>
				<text v-if="item.sub" :class="['pay-sub', item.subMuted && 'pay-sub--muted']">{{ item.sub }}</text>
			</view>
			<view :class="['pay-check', modelValue === item.key && 'pay-check--on']">
				<u-icon v-if="modelValue === item.key" name="checkmark" color="#fff" :size="10" />
			</view>
		</view>
	</view>
</template>

<script setup>
import { computed, watch } from 'vue'

const props = defineProps({
	modelValue: {
		type: String,
		default: ''
	},
	showCoin: {
		type: Boolean,
		default: true
	},
	coinBalance: {
		type: [Number, String],
		default: 0
	},
	coinLabel: {
		type: String,
		default: '金币支付'
	},
	coinSub: {
		type: String,
		default: ''
	},
	wechatLabel: {
		type: String,
		default: '微信支付'
	},
	wechatSub: {
		type: String,
		default: ''
	},
	alipayLabel: {
		type: String,
		default: '支付宝支付'
	},
	alipaySub: {
		type: String,
		default: ''
	},
	compact: {
		type: Boolean,
		default: false
	}
})

const emit = defineEmits(['update:modelValue', 'change'])

const isWechatBrowser = (() => {
	// #ifdef H5
	return typeof window !== 'undefined' && /micromessenger/i.test(window.navigator.userAgent)
	// #endif
	return false
})()

const canUseWechat = (() => {
	// #ifdef APP-PLUS
	return true
	// #endif
	// #ifdef MP-WEIXIN
	return true
	// #endif
	// #ifdef H5
	return isWechatBrowser
	// #endif
	return false
})()

const canUseAlipay = (() => {
	// #ifdef APP-PLUS
	return true
	// #endif
	// #ifdef H5
	return !isWechatBrowser
	// #endif
	return false
})()

const visibleMethods = computed(() => {
	const methods = []
	if (props.showCoin) {
		methods.push({
			key: 'coin',
			label: props.coinLabel,
			sub: props.coinSub || `余额: ${formatBalance(props.coinBalance)}`,
			subMuted: false
		})
	}
	if (canUseWechat) {
		methods.push({
			key: 'wechat',
			label: props.wechatLabel,
			sub: props.wechatSub,
			subMuted: true,
			icon: 'weixin-fill',
			iconColor: '#07C160'
		})
	}
	if (canUseAlipay) {
		methods.push({
			key: 'alipay',
			label: props.alipayLabel,
			sub: props.alipaySub,
			subMuted: true,
			icon: 'zhifubao-circle-fill',
			iconColor: '#1677FF'
		})
	}
	return methods
})

watch(visibleMethods, (list) => {
	if (!list.length) return
	if (!list.some(item => item.key === props.modelValue)) {
		selectMethod(list[0].key)
	}
}, { immediate: true })

function formatBalance(value) {
	const n = Number(value)
	if (!Number.isFinite(n)) return '0'
	return Number.isInteger(n) ? String(n) : n.toFixed(2)
}

function selectMethod(key) {
	emit('update:modelValue', key)
	emit('change', key)
}
</script>

<style lang="scss" scoped>
.payment-methods {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}

.pay-item {
	display: flex;
	align-items: center;
	gap: 20rpx;
	padding: 24rpx 24rpx;
	border-radius: 20rpx;
	background: #fff;
	border: 2rpx solid #ECECF2;
	box-sizing: border-box;
}

.pay-icon-wrap {
	width: 64rpx;
	height: 64rpx;
	border-radius: 18rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	flex-shrink: 0;
}

.pay-icon-wrap--coin {
	background: #FFF6E8;
}

.pay-icon-wrap--wechat {
	background: #EAF8F0;
}

.pay-icon-wrap--alipay {
	background: #EDF4FF;
}

.pay-icon-image {
	width: 40rpx;
	height: 40rpx;
	border-radius: 50%;
}

.pay-info {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 4rpx;
	min-width: 0;
}

.pay-name {
	font-size: 28rpx;
	color: #333;
	line-height: 1.35;
}

.pay-sub {
	font-size: 24rpx;
	color: #7A59FF;
	line-height: 1.3;
}

.pay-sub--muted {
	color: #999;
}

.pay-check {
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	border: 2rpx solid #DADCE5;
	display: flex;
	align-items: center;
	justify-content: center;
	box-sizing: border-box;
	flex-shrink: 0;
	background: #fff;
}

.pay-check--on {
	background: #7A59FF;
	border-color: #7A59FF;
}

.payment-methods--compact {
	gap: 10rpx;
}

.pay-item--compact {
	gap: 14rpx;
	padding: 14rpx 16rpx;
	border-radius: 14rpx;
}

.pay-icon-wrap--compact {
	width: 48rpx;
	height: 48rpx;
	border-radius: 12rpx;
}

.payment-methods--compact .pay-name {
	font-size: 26rpx;
}

.payment-methods--compact .pay-sub {
	font-size: 22rpx;
}

.payment-methods--compact .pay-check {
	width: 32rpx;
	height: 32rpx;
}

.payment-methods--compact .pay-icon-image {
	width: 32rpx;
	height: 32rpx;
}
</style>
