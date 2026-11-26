<template>
	<view class="shell-page sub-page order-settings-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="接单设置"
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
			title="接单设置"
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
			title="接单设置"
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

		<!-- 自动接单 + 数量上限 -->
		<view class="settings-card settings-card--first">
			<view class="setting-row setting-row--switch">
				<view class="setting-left">
					<text class="setting-label">自动接单</text>
					<text class="setting-desc">开启后，符合条件的盲盒订单将由系统自动分配给你</text>
				</view>
				<u-switch
					v-model="form.autoAccept"
					activeColor="#7A59FF"
					inactiveColor="#E5E5E5"
					:size="22"
				/>
			</view>
			<view class="setting-divider" />
			<view class="setting-row setting-row--link" @click="onLimitClick">
				<text class="setting-label">接单数量上限</text>
				<view class="setting-right">
					<text class="setting-value">{{ limitDisplay }}</text>
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
		</view>

		<!-- 时间与规则 -->
		<view class="settings-card">
			<text class="section-header">时间与规则</text>
			<view class="setting-row setting-row--link" @click="openTimeSlotEditor">
				<view class="setting-left">
					<text class="setting-label">接单时段</text>
					<text class="setting-desc">自行设置每日可接单时间，支持跨午夜</text>
				</view>
				<view class="setting-right">
					<text class="setting-value">{{ form.timeSlot }}</text>
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
			<view class="setting-divider" />
			<view class="setting-row setting-row--link" @click="onKeywordsClick">
				<view class="setting-left">
					<text class="setting-label">拒单关键词</text>
					<text class="setting-desc">订单留言命中后不参与盲盒自动接单</text>
				</view>
				<view class="setting-right">
					<text :class="['setting-value', keywordsMuted && 'setting-value--muted']">
						{{ keywordsDisplay }}
					</text>
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
		</view>

		<!-- 保存配置 -->
		<view class="shell-fixed-bar save-bar">
			<u-button
				text="保存配置"
				color="#7A59FF"
				:loading="saving"
				:customStyle="saveBtnStyle"
				@click="onSave"
			/>
		</view>

		<!-- 自定义接单时段 -->
		<u-popup :show="timeSlotVisible" mode="bottom" round="16" @close="timeSlotVisible = false">
			<view class="slot-sheet">
				<view class="slot-sheet__header">
					<text class="slot-sheet__cancel" @click="timeSlotVisible = false">取消</text>
					<text class="slot-sheet__title">设置接单时段</text>
					<text class="slot-sheet__confirm" @click="confirmTimeSlot">确定</text>
				</view>
				<view class="slot-sheet__row" @click="showStartPicker = true">
					<text class="slot-sheet__label">开始时间</text>
					<view class="slot-sheet__value-wrap">
						<text class="slot-sheet__value">{{ draftStart }}</text>
						<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
					</view>
				</view>
				<view class="slot-sheet__row" @click="showEndPicker = true">
					<text class="slot-sheet__label">结束时间</text>
					<view class="slot-sheet__value-wrap">
						<text class="slot-sheet__value">{{ draftEnd }}</text>
						<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
					</view>
				</view>
				<view class="slot-sheet__tips">
					<text class="slot-sheet__tip" @click="applyAllDay">设为全天（00:00 - 24:00）</text>
					<text class="slot-sheet__hint">结束早于开始时按跨午夜处理，如 22:00 - 06:00</text>
				</view>
			</view>
		</u-popup>

		<u-datetime-picker
			:show="showStartPicker"
			v-model="startPickerValue"
			mode="time"
			title="开始时间"
			:maxHour="23"
			@confirm="onStartConfirm"
			@cancel="showStartPicker = false"
			@close="showStartPicker = false"
		/>
		<u-datetime-picker
			:show="showEndPicker"
			v-model="endPickerValue"
			mode="time"
			title="结束时间"
			:maxHour="23"
			@confirm="onEndConfirm"
			@cancel="showEndPicker = false"
			@close="showEndPicker = false"
		/>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import {
	formatKeywordsDisplay,
	formatOrderLimitDisplay,
	loadShopOrderSettings,
	saveShopOrderSettingsAsync,
	shopOrderLimitOptions
} from '@/common/mock.js'
import { showAppActionSheet, showAppModal } from '@/common/dialog.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const saving = ref(false)
const limitOptions = ref([...shopOrderLimitOptions])
const timeSlotVisible = ref(false)
const showStartPicker = ref(false)
const showEndPicker = ref(false)
const draftStart = ref('10:00')
const draftEnd = ref('22:00')
const startPickerValue = ref('10:00')
const endPickerValue = ref('22:00')

const form = reactive({
	autoAccept: true,
	orderLimit: 5,
	timeSlot: '10:00 - 22:00',
	keywords: ''
})

const limitDisplay = computed(() => formatOrderLimitDisplay(form.orderLimit))
const keywordsDisplay = computed(() => formatKeywordsDisplay(form.keywords))
const keywordsMuted = computed(() => !(form.keywords || '').trim())

function parseTimeSlot(slot) {
	const text = String(slot || '').trim()
	const parts = text.split('-').map(s => s.trim()).filter(Boolean)
	if (parts.length !== 2) {
		return { start: '10:00', end: '22:00' }
	}
	return { start: parts[0], end: parts[1] }
}

function padTime(value) {
	const text = String(value || '').trim()
	if (/^\d{1,2}:\d{2}$/.test(text)) {
		const [h, m] = text.split(':')
		return `${String(h).padStart(2, '0')}:${m}`
	}
	return text
}

function normalizePickerTime(value) {
	if (typeof value === 'string' && value.includes(':')) {
		return padTime(value)
	}
	// u-datetime-picker time 模式可能回传时间戳或 HH:mm
	if (typeof value === 'number' && Number.isFinite(value)) {
		const d = new Date(value)
		return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
	}
	if (value && typeof value === 'object') {
		const h = value.hour ?? value.hours
		const m = value.minute ?? value.minutes
		if (h != null && m != null) {
			return `${String(h).padStart(2, '0')}:${String(m).padStart(2, '0')}`
		}
	}
	return padTime(String(value || '00:00'))
}

function applySettings(data) {
	if (!data) return
	form.autoAccept = !!data.autoAccept
	form.orderLimit = data.orderLimit
	form.timeSlot = data.timeSlot || '10:00 - 22:00'
	form.keywords = data.keywords || ''
	if (Array.isArray(data.orderLimitOptions) && data.orderLimitOptions.length) {
		limitOptions.value = data.orderLimitOptions
	}
	if (!limitOptions.value.includes(form.orderLimit)) {
		form.orderLimit = limitOptions.value[0]
	}
}

async function refreshSettings() {
	try {
		const data = await loadShopOrderSettings()
		applySettings(data)
	} catch (e) {
		uni.showToast({ title: e?.message || '加载失败', icon: 'none' })
	}
}

onLoad(() => {
	refreshSettings()
})

onShow(() => {
	if (!ensurePageAccess('/pages/shop/order-settings')) return
})

const saveBtnStyle = {
	width: '100%',
	height: '44px',
	borderRadius: '22px',
	background: 'linear-gradient(90deg, #9B7FFF 0%, #7A59FF 55%, #6B4AE8 100%)',
	fontSize: '16px',
	fontWeight: '600',
	border: 'none'
}

function onLimitClick() {
	showAppActionSheet({
		itemList: limitOptions.value.map(formatOrderLimitDisplay),
		success(res) {
			form.orderLimit = limitOptions.value[res.tapIndex]
		}
	})
}

function openTimeSlotEditor() {
	const { start, end } = parseTimeSlot(form.timeSlot)
	draftStart.value = start
	draftEnd.value = end === '24:00' ? '24:00' : padTime(end)
	startPickerValue.value = draftStart.value === '24:00' ? '00:00' : draftStart.value
	endPickerValue.value = draftEnd.value === '24:00' ? '23:59' : draftEnd.value
	timeSlotVisible.value = true
}

function onStartConfirm(e) {
	draftStart.value = normalizePickerTime(e?.value ?? startPickerValue.value)
	showStartPicker.value = false
}

function onEndConfirm(e) {
	draftEnd.value = normalizePickerTime(e?.value ?? endPickerValue.value)
	showEndPicker.value = false
}

function applyAllDay() {
	draftStart.value = '00:00'
	draftEnd.value = '24:00'
	startPickerValue.value = '00:00'
	endPickerValue.value = '23:59'
}

function confirmTimeSlot() {
	const start = padTime(draftStart.value)
	const end = draftEnd.value === '24:00' ? '24:00' : padTime(draftEnd.value)
	if (!/^\d{2}:\d{2}$/.test(start) || !/^\d{2}:\d{2}$/.test(end)) {
		uni.showToast({ title: '请选择有效时间', icon: 'none' })
		return
	}
	form.timeSlot = `${start} - ${end}`
	timeSlotVisible.value = false
}

function onKeywordsClick() {
	showAppModal({
		title: '拒单关键词',
		editable: true,
		multiline: true,
		inputHeight: 132,
		maxlength: 120,
		placeholderText: '多个关键词用逗号分隔，命中订单留言则不自动接单',
		content: form.keywords,
		success(res) {
			if (res.confirm) {
				form.keywords = (res.content || '').trim()
			}
		}
	})
}

async function onSave() {
	if (saving.value) return
	saving.value = true
	try {
		await saveShopOrderSettingsAsync({
			autoAccept: form.autoAccept,
			orderLimit: form.orderLimit,
			timeSlot: form.timeSlot,
			keywords: (form.keywords || '').trim()
		})
		uni.showToast({ title: '配置已保存', icon: 'success' })
		setTimeout(() => {
			goBackOrHome('/pages/shop/workbench')
		}, 800)
	} catch (e) {
		uni.showToast({ title: e?.message || '保存失败', icon: 'none' })
	} finally {
		saving.value = false
	}
}
</script>

<style lang="scss" scoped>
.order-settings-page {
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.settings-card {
	background: #fff;
	border-radius: 24rpx;
	margin: 0 24rpx 24rpx;
	padding: 0 32rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.settings-card--first {
	margin-top: 16rpx;
}

.section-header {
	display: block;
	font-size: 24rpx;
	color: #999;
	padding: 24rpx 0 4rpx;
	line-height: 1.4;
}

.setting-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	min-height: 96rpx;
	padding: 20rpx 0;
}

.setting-row--switch {
	align-items: center;
}

.setting-left {
	flex: 1;
	min-width: 0;
	padding-right: 24rpx;
}

.setting-label {
	font-size: 28rpx;
	color: #333;
	font-weight: 500;
	line-height: 1.4;
}

.setting-desc {
	display: block;
	font-size: 22rpx;
	color: #999;
	margin-top: 8rpx;
	line-height: 1.45;
}

.setting-right {
	display: flex;
	align-items: center;
	gap: 6rpx;
	flex-shrink: 0;
	max-width: 46%;
}

.setting-value {
	font-size: 28rpx;
	color: #333;
	line-height: 1.4;
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
}

.setting-value--muted {
	color: #999;
}

.setting-divider {
	height: 1rpx;
	background: #F0F0F0;
}

.save-bar {
	background: transparent;
	box-shadow: none;
	padding-top: 16rpx;
}

.slot-sheet {
	padding: 8rpx 32rpx calc(24rpx + env(safe-area-inset-bottom));
}

.slot-sheet__header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	height: 96rpx;
}

.slot-sheet__title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.slot-sheet__cancel,
.slot-sheet__confirm {
	font-size: 28rpx;
	padding: 8rpx 4rpx;
}

.slot-sheet__cancel {
	color: #999;
}

.slot-sheet__confirm {
	color: #7A59FF;
	font-weight: 600;
}

.slot-sheet__row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	min-height: 96rpx;
	border-bottom: 1rpx solid #F0F0F0;
}

.slot-sheet__label {
	font-size: 28rpx;
	color: #333;
}

.slot-sheet__value-wrap {
	display: flex;
	align-items: center;
	gap: 6rpx;
}

.slot-sheet__value {
	font-size: 28rpx;
	color: #7A59FF;
	font-weight: 500;
}

.slot-sheet__tips {
	padding: 24rpx 0 8rpx;
}

.slot-sheet__tip {
	display: inline-block;
	font-size: 26rpx;
	color: #7A59FF;
	padding: 8rpx 0;
}

.slot-sheet__hint {
	display: block;
	font-size: 22rpx;
	color: #999;
	line-height: 1.5;
	margin-top: 8rpx;
}
</style>
