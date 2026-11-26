<template>
	<view>
		<u-popup
			:show="dialogState.visible && dialogState.mode === 'modal'"
			mode="center"
			round="24"
			:safeAreaInsetBottom="false"
			:closeOnClickOverlay="false"
			@close="closeAppDialogByCancel"
		>
			<view class="dialog-modal" @click.stop>
				<text v-if="dialogState.title" class="dialog-title">{{ dialogState.title }}</text>
				<text v-if="dialogState.content && !dialogState.editable" class="dialog-content">{{ dialogState.content }}</text>
				<view v-if="dialogState.editable && !dialogState.multiline" class="dialog-input-wrap">
					<u-input
						v-model="dialogState.inputValue"
						:placeholder="dialogState.placeholderText"
						:type="dialogState.inputType"
						border="none"
						:maxlength="dialogState.maxlength"
						:customStyle="inputStyle"
					/>
				</view>
				<view v-else-if="dialogState.editable" class="dialog-textarea-wrap">
					<u-textarea
						v-model="dialogState.inputValue"
						:placeholder="dialogState.placeholderText"
						border="none"
						:count="false"
						:maxlength="dialogState.maxlength"
						:height="dialogState.inputHeight"
						:customStyle="textareaStyle"
					/>
				</view>
				<view class="dialog-actions">
					<u-button
						v-if="dialogState.showCancel"
						:text="dialogState.cancelText"
						plain
						color="#7A59FF"
						:customStyle="cancelBtnStyle"
						@click="closeAppDialogByCancel"
					/>
					<u-button
						:text="dialogState.confirmText"
						color="#7A59FF"
						:customStyle="dialogState.showCancel ? confirmBtnStyle : confirmBtnStyleFull"
						@click="confirmAppDialog"
					/>
				</view>
			</view>
		</u-popup>

		<u-popup
			:show="dialogState.visible && dialogState.mode === 'action-sheet'"
			mode="bottom"
			round="24"
			:safeAreaInsetBottom="false"
			@close="closeAppDialogByCancel"
		>
			<view class="sheet-wrap" @click.stop>
				<view v-if="dialogState.title" class="sheet-head">
					<text class="sheet-title">{{ dialogState.title }}</text>
				</view>
				<view class="sheet-card">
					<view
						v-for="(item, idx) in dialogState.itemList"
						:key="`${item}-${idx}`"
						class="sheet-item"
						@click="chooseAppAction(idx)"
					>
						<text class="sheet-item-text">{{ item }}</text>
						<u-icon name="arrow-right" color="#C4BEDA" :size="14" />
					</view>
				</view>
				<view class="sheet-cancel" @click="closeAppDialogByCancel">
					<text class="sheet-cancel-text">取消</text>
				</view>
			</view>
		</u-popup>
	</view>
</template>

<script setup>
import {
	chooseAppAction,
	closeAppDialogByCancel,
	confirmAppDialog,
	dialogState
} from '@/common/dialog.js'

const textareaStyle = {
	padding: '24rpx 24rpx 0',
	fontSize: '28rpx',
	lineHeight: '1.7',
	background: 'transparent',
	color: '#2F2A45'
}

const inputStyle = {
	padding: '0 24rpx',
	height: '48px',
	fontSize: '28rpx',
	background: 'transparent',
	color: '#2F2A45'
}

const cancelBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '16px',
	fontSize: '15px',
	fontWeight: '600',
	borderWidth: '1px',
	background: '#FFFFFF'
}

const confirmBtnStyle = {
	flex: '1',
	height: '44px',
	borderRadius: '16px',
	fontSize: '15px',
	fontWeight: '600',
	border: 'none',
	boxShadow: '0 8px 20px rgba(122, 89, 255, 0.24)'
}

const confirmBtnStyleFull = {
	width: '100%',
	height: '44px',
	borderRadius: '16px',
	fontSize: '15px',
	fontWeight: '600',
	border: 'none',
	boxShadow: '0 8px 20px rgba(122, 89, 255, 0.24)'
}
</script>

<style lang="scss" scoped>
.dialog-modal {
	width: 560rpx;
	max-width: calc(100vw - 80rpx);
	padding: 34rpx 28rpx 28rpx;
	background: linear-gradient(180deg, #fcfbff 0%, #f6f3ff 100%);
	border-radius: 28rpx;
	box-sizing: border-box;
}

.dialog-title {
	display: block;
	font-size: 34rpx;
	font-weight: 700;
	color: #2f2a45;
	line-height: 1.35;
	text-align: center;
}

.dialog-content {
	display: block;
	margin-top: 18rpx;
	font-size: 26rpx;
	line-height: 1.65;
	color: #615c79;
	text-align: center;
}

.dialog-input-wrap {
	margin-top: 24rpx;
	background: #ffffff;
	border: 2rpx solid rgba(122, 89, 255, 0.08);
	border-radius: 18rpx;
	overflow: hidden;
	box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.7);
	box-sizing: border-box;
}

.dialog-textarea-wrap {
	margin-top: 24rpx;
	background: #ffffff;
	border: 2rpx solid rgba(122, 89, 255, 0.08);
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: inset 0 1px 0 rgba(255, 255, 255, 0.7);
	box-sizing: border-box;
}

.dialog-actions {
	display: flex;
	align-items: center;
	gap: 20rpx;
	margin-top: 28rpx;
}

.sheet-wrap {
	padding: 16rpx 20rpx 24rpx;
	background: #f5f7ff;
}

.sheet-head {
	padding: 8rpx 8rpx 16rpx;
}

.sheet-title {
	display: block;
	text-align: center;
	font-size: 24rpx;
	color: #8f8aa8;
	line-height: 1.4;
}

.sheet-card {
	background: #ffffff;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.08);
}

.sheet-item {
	min-height: 92rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 28rpx;
	box-sizing: border-box;
	border-bottom: 1rpx solid rgba(122, 89, 255, 0.08);
}

.sheet-item:last-child {
	border-bottom: none;
}

.sheet-item-text {
	font-size: 28rpx;
	font-weight: 500;
	color: #2f2a45;
	line-height: 1.4;
	text-align: left;
	flex: 1;
	min-width: 0;
}

.sheet-cancel {
	margin-top: 12rpx;
	min-height: 88rpx;
	border-radius: 20rpx;
	background: #ffffff;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.06);
	display: flex;
	align-items: center;
	justify-content: center;
}

.sheet-cancel-text {
	font-size: 28rpx;
	font-weight: 600;
	color: #7A59FF;
	line-height: 1.4;
}
</style>
