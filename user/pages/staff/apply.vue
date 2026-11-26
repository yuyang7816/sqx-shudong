<template>
	<view class="shell-page sub-page apply-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="申请入驻"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef MP-WEIXIN -->
		<u-navbar
			title="申请入驻"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->
		<!-- #ifdef APP-PLUS -->
		<u-navbar
			title="申请入驻"
			leftIcon="arrow-left"
			leftIconColor="#7A59FF"
			:autoBack="false"
			@leftClick="goBackOrHome('/pages/confession/index')"
			bgColor="#F5F7FF"
			:safeAreaInsetTop="true"
			:placeholder="true"
			:titleStyle="navTitleStyle"
		>
			<template #right>
				<u-icon name="bell" color="#7A59FF" :size="22" @click="goPage('/pages/message/center')" />
			</template>
		</u-navbar>
		<!-- #endif -->

		<!-- 渐变横幅 -->
		<view class="hero-banner">
			<view class="hero-text">
				<text class="hero-title">加入 SoulMate</text>
				<text class="hero-sub">开启您的情感陪伴之旅，遇见更好的自己。</text>
			</view>
			<view class="hero-star">
				<u-icon name="star-fill" color="rgba(255,255,255,0.35)" :size="48" />
			</view>
		</view>

		<!-- 入驻须知 -->
		<view class="notice-box">
			<view class="notice-head">
				<u-icon name="info-circle-fill" color="#7A59FF" :size="16" />
				<text class="notice-title">入驻须知</text>
			</view>
			<view class="notice-list">
				<view v-for="(item, idx) in noticeItems" :key="idx" class="notice-item">
					<view class="notice-dot" />
					<text class="notice-text">{{ item }}</text>
				</view>
			</view>
		</view>

		<!-- 已提交：审核态回显 -->
		<view v-if="submittedDraft" class="shell-card status-card">
			<view class="status-head">
				<view :class="['status-badge', submittedDraft.status === 'rejected' && 'status-badge--reject', submittedDraft.status === 'approved' && 'status-badge--ok']">
					<u-icon
						:name="submittedDraft.status === 'approved' ? 'checkmark-circle-fill' : (submittedDraft.status === 'rejected' ? 'close-circle-fill' : 'clock-fill')"
						:color="submittedDraft.status === 'approved' ? '#67C23A' : (submittedDraft.status === 'rejected' ? '#F56C6C' : '#E6A23C')"
						:size="14"
					/>
					<text>{{ submittedDraft.statusText || '审核中' }}</text>
				</view>
				<text class="status-head-tip">{{ statusTip }}</text>
			</view>
			<view class="status-divider" />
			<view class="status-rows">
				<view v-for="(row, idx) in statusRows" :key="row.label" :class="['status-row', idx === statusRows.length - 1 && 'status-row--last']">
					<text class="status-label">{{ row.label }}</text>
					<text class="status-value">{{ row.value }}</text>
				</view>
			</view>
			<view v-if="echoPhotos.length" class="echo-photos">
				<text class="field-label">照片墙</text>
				<view class="photo-grid">
					<view v-for="(url, idx) in echoPhotos" :key="idx" class="photo-slot photo-slot--filled">
						<image class="photo-img" :src="url" mode="aspectFill" />
						<text v-if="idx === 0" class="main-tag">主图</text>
					</view>
				</view>
			</view>
			<view v-if="submittedDraft.auditRemark" class="audit-remark">
				<text class="field-label">审核备注</text>
				<text class="audit-remark-text">{{ submittedDraft.auditRemark }}</text>
			</view>
		</view>

		<template v-else>
		<!-- 基础信息 -->
		<view class="shell-card form-card">
			<view class="card-head card-head--purple">
				<view class="head-bar head-bar--purple" />
				<text class="head-title">基础信息</text>
			</view>

			<view class="form-section">
				<text class="field-label">圈名/昵称</text>
				<view class="input-field">
					<u-input
						v-model="form.nickname"
						placeholder="请输入您的店员名称"
						border="none"
						:customStyle="inputStyle"
					/>
				</view>
			</view>

			<view class="form-section">
				<view class="field-row">
					<view class="field-col">
						<text class="field-label">性别</text>
						<picker :range="genderOptions" :value="genderIndex" @change="onGenderChange">
							<view class="picker-field">
								<text>{{ genderOptions[genderIndex] }}</text>
								<u-icon name="arrow-down" color="#999" :size="12" />
							</view>
						</picker>
					</view>
					<view class="field-col">
						<text class="field-label">年龄</text>
						<view class="input-field">
							<u-input
								v-model="form.age"
								type="number"
								placeholder="20"
								border="none"
								:customStyle="inputStyle"
							/>
						</view>
					</view>
				</view>
			</view>

			<view class="form-section form-section--last">
				<text class="field-label">个性签名</text>
				<u-textarea
					v-model="form.signature"
					placeholder="一句话介绍自己..."
					border="none"
					maxlength="100"
					height="100"
					:customStyle="textareaStyle"
				/>
			</view>
		</view>

		<!-- 实名认证 -->
		<view class="shell-card form-card">
			<view class="card-head card-head--orange">
				<view class="head-bar head-bar--orange" />
				<text class="head-title">实名认证</text>
			</view>

			<view class="form-section">
				<text class="field-label">真实姓名</text>
				<view class="input-field">
					<u-input
						v-model="form.realName"
						placeholder="请输入真实姓名"
						border="none"
						:customStyle="inputStyle"
					/>
				</view>
			</view>

			<view class="form-section">
				<text class="field-label">手机号</text>
				<view class="phone-row">
					<view class="input-field phone-input-wrap">
						<u-input
							v-model="form.phone"
							type="number"
							maxlength="11"
							placeholder="请输入手机号"
							border="none"
							:customStyle="inputStyle"
						/>
					</view>
					<view
						:class="['code-btn', (codeCountdown > 0 || sendingCode) && 'code-btn--disabled']"
						@click="onGetCode"
					>{{ codeBtnText }}</view>
				</view>
			</view>

			<view class="form-section form-section--last">
				<text class="field-label">验证码</text>
				<view class="input-field">
					<u-input
						v-model="form.verifyCode"
						type="number"
						maxlength="6"
						placeholder="请输入验证码"
						border="none"
						:customStyle="inputStyle"
					/>
				</view>
			</view>
		</view>

		<!-- 照片墙 -->
		<view class="shell-card form-card">
			<view class="card-head card-head--purple">
				<view class="head-bar head-bar--purple" />
				<text class="head-title">照片墙</text>
			</view>

			<view class="photo-grid">
				<view class="photo-slot photo-slot--main" @click="onPickMain">
					<template v-if="mainPhoto">
						<image class="photo-img" :src="mainPhoto" mode="aspectFill" />
						<text class="main-tag">主图</text>
					</template>
					<template v-else>
						<u-icon name="camera-fill" color="#C8C9CC" :size="28" />
						<text class="slot-label">主图</text>
					</template>
				</view>

				<view
					v-for="(photo, idx) in extraPhotos"
					:key="photo.id"
					class="photo-slot photo-slot--filled"
				>
					<image class="photo-img" :src="photo.url" mode="aspectFill" />
					<view class="photo-del" @click.stop="removePhoto(idx)">
						<u-icon name="close" color="#fff" :size="10" />
					</view>
				</view>

				<view
					v-if="extraPhotos.length < 5"
					class="photo-slot photo-slot--add"
					@click="onAddPhoto"
				>
					<u-icon name="plus" color="#C8C9CC" :size="28" />
				</view>
			</view>
		</view>
		</template>

		<!-- 固定底栏 -->
		<view class="shell-fixed-bar submit-bar">
			<view v-if="submittedDraft && submittedDraft.status === 'pending'" class="submit-btn submit-btn--outline" @click="goProfile">
				<text>返回个人中心</text>
			</view>
			<view v-else-if="submittedDraft && submittedDraft.status === 'rejected'" class="submit-btn" @click="resetToReapply">
				<text>重新填写申请</text>
				<u-icon name="play-right-fill" color="#fff" :size="12" />
			</view>
			<view v-else-if="submittedDraft && submittedDraft.status === 'approved'" class="submit-btn" @click="goProfile">
				<text>返回个人中心</text>
			</view>
			<view v-else class="submit-btn" :class="submitting && 'submit-btn--disabled'" @click="onSubmit">
				<text>{{ submitting ? '提交中...' : '立即提交申请' }}</text>
				<u-icon v-if="!submitting" name="play-right-fill" color="#fff" :size="12" />
			</view>
		</view>
	</view>
</template>

<script setup>
import { ref, computed } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { goPage, goBackOrHome } from '@/common/nav.js'
import {
	staffApplyNoticeItems,
	staffApplyGenderOptions,
	submitStaffApplication,
	prefetchStaffApplicationCurrent,
	getStaffApplyDraft,
	uploadFileToAlioss,
	sendSmsCode
} from '@/common/mock.js'

const navTitleStyle = { color: '#7A59FF', fontWeight: '600', fontSize: '17px' }

const noticeItems = staffApplyNoticeItems
const genderOptions = staffApplyGenderOptions
const genderIndex = ref(0)
const verifySent = ref(false)
const sendingCode = ref(false)
const submitting = ref(false)
const submittedDraft = ref(null)
let photoSeq = 1

const form = ref({
	nickname: '',
	age: '20',
	signature: '',
	realName: '',
	phone: '',
	verifyCode: ''
})

const mainPhoto = ref('')
const extraPhotos = ref([])

const codeCountdown = ref(0)
let codeTimer = null

const codeBtnText = computed(() => {
	if (sendingCode.value) return '发送中...'
	return codeCountdown.value > 0 ? `${codeCountdown.value}s` : '获取验证码'
})

const statusTip = computed(() => {
	const status = submittedDraft.value?.status
	if (status === 'approved') return '申请已通过，可前往店员工作台'
	if (status === 'rejected') return '申请未通过，可修改后重新提交'
	return '您的入驻申请已受理，请耐心等待审核'
})

const statusRows = computed(() => {
	const d = submittedDraft.value
	if (!d) return []
	return [
		{ label: '申请编号', value: d.applyNo || '-' },
		{ label: '圈名/昵称', value: d.nickname || '-' },
		{ label: '性别', value: d.gender || '-' },
		{ label: '年龄', value: d.age || '-' },
		{ label: '个性签名', value: d.signature || '-' },
		{ label: '真实姓名', value: d.realName || '-' },
		{ label: '手机号', value: d.phone || '-' },
		{ label: '提交时间', value: d.submitTime || '-' }
	]
})

const echoPhotos = computed(() => {
	const d = submittedDraft.value
	if (!d) return []
	const list = []
	if (d.mainPhoto) list.push(d.mainPhoto)
	const extras = Array.isArray(d.extraPhotos) ? d.extraPhotos : []
	extras.forEach((item) => {
		const url = typeof item === 'string' ? item : item?.url
		if (url && !list.includes(url)) list.push(url)
	})
	return list
})

const inputStyle = {
	background: 'transparent',
	padding: '0 24rpx',
	height: '88rpx',
	fontSize: '28rpx'
}

const textareaStyle = {
	background: '#F5F6F7',
	borderRadius: '16rpx',
	padding: '24rpx',
	fontSize: '28rpx',
	minHeight: '100px'
}

function applyDraftToView(draft) {
	if (!draft) {
		submittedDraft.value = null
		return
	}
	// pending / approved 展示回显；rejected 也先展示，允许点「重新填写」
	if (draft.status === 'pending' || draft.status === 'approved' || draft.status === 'rejected') {
		submittedDraft.value = { ...draft }
		return
	}
	submittedDraft.value = null
}

function fillFormFromDraft(draft) {
	if (!draft) return
	form.value.nickname = draft.nickname || ''
	form.value.age = draft.age ? String(draft.age) : '20'
	form.value.signature = draft.signature || ''
	form.value.realName = draft.realName || ''
	form.value.phone = draft.phone || ''
	form.value.verifyCode = ''
	const gIdx = genderOptions.indexOf(draft.gender)
	genderIndex.value = gIdx >= 0 ? gIdx : 0
	mainPhoto.value = draft.mainPhoto || ''
	const extras = Array.isArray(draft.extraPhotos) ? draft.extraPhotos : []
	extraPhotos.value = extras.map((item, idx) => ({
		id: photoSeq++,
		url: typeof item === 'string' ? item : item?.url
	})).filter(p => !!p.url)
}

async function loadCurrentApplication() {
	try {
		const remote = await prefetchStaffApplicationCurrent()
		const draft = remote || getStaffApplyDraft()
		applyDraftToView(draft)
	} catch (e) {
		applyDraftToView(getStaffApplyDraft())
	}
}

onShow(() => {
	loadCurrentApplication()
})

function goProfile() {
	goPage('/pages/profile/index', 'switchTab')
}

function resetToReapply() {
	const draft = submittedDraft.value
	fillFormFromDraft(draft)
	submittedDraft.value = null
	verifySent.value = false
}

function onGenderChange(e) {
	genderIndex.value = Number(e.detail.value)
}

function startCodeCountdown(seconds = 60) {
	if (codeTimer) {
		clearInterval(codeTimer)
		codeTimer = null
	}
	codeCountdown.value = seconds
	codeTimer = setInterval(() => {
		codeCountdown.value -= 1
		if (codeCountdown.value <= 0) {
			clearInterval(codeTimer)
			codeTimer = null
		}
	}, 1000)
}

async function onGetCode() {
	if (codeCountdown.value > 0 || sendingCode.value) return
	const phone = form.value.phone.trim()
	if (!/^1\d{10}$/.test(phone)) {
		uni.showToast({ title: '请输入正确手机号', icon: 'none' })
		return
	}
	sendingCode.value = true
	try {
		const data = await sendSmsCode(phone)
		verifySent.value = true
		startCodeCountdown(60)
		const tip = data?.devCode ? `验证码已发送（开发码 ${data.devCode}）` : '验证码已发送'
		uni.showToast({ title: tip, icon: 'none', duration: 2500 })
	} catch (e) {
		uni.showToast({ title: e?.message || '验证码发送失败', icon: 'none' })
	} finally {
		sendingCode.value = false
	}
}

function chooseLocalImages(count, onPicked) {
	uni.chooseImage({
		count,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success: (res) => {
			const paths = (res.tempFilePaths || []).slice(0, count)
			if (paths.length) onPicked(paths)
		}
	})
}

function onPickMain() {
	chooseLocalImages(1, (paths) => {
		mainPhoto.value = paths[0]
		uni.showToast({ title: '已设为主图', icon: 'none' })
	})
}

function onAddPhoto() {
	const remain = 5 - extraPhotos.value.length
	if (remain <= 0) return
	chooseLocalImages(remain, (paths) => {
		paths.forEach((url) => {
			extraPhotos.value.push({ id: photoSeq++, url })
		})
	})
}

function removePhoto(idx) {
	extraPhotos.value.splice(idx, 1)
}

async function uploadAllPhotos() {
	uni.showLoading({ title: '上传图片中...', mask: true })
	try {
		let main = mainPhoto.value
		if (main) {
			main = await uploadFileToAlioss(main)
			mainPhoto.value = main
		}
		const uploadedExtras = []
		for (const item of extraPhotos.value) {
			const url = await uploadFileToAlioss(item.url)
			uploadedExtras.push({ id: item.id, url })
		}
		extraPhotos.value = uploadedExtras
		return {
			mainPhoto: main || uploadedExtras[0]?.url || '',
			extraPhotos: uploadedExtras
		}
	} finally {
		uni.hideLoading()
	}
}

async function onSubmit() {
	if (submitting.value) return
	if (!form.value.nickname.trim()) {
		uni.showToast({ title: '请输入店员名称', icon: 'none' })
		return
	}
	if (!form.value.realName.trim()) {
		uni.showToast({ title: '请输入真实姓名', icon: 'none' })
		return
	}
	if (!/^1\d{10}$/.test(form.value.phone.trim())) {
		uni.showToast({ title: '请输入正确手机号', icon: 'none' })
		return
	}
	if (!verifySent.value) {
		uni.showToast({ title: '请先获取验证码', icon: 'none' })
		return
	}
	if (!form.value.verifyCode.trim()) {
		uni.showToast({ title: '请输入验证码', icon: 'none' })
		return
	}
	if (!mainPhoto.value && extraPhotos.value.length === 0) {
		uni.showToast({ title: '请至少上传一张照片', icon: 'none' })
		return
	}

	submitting.value = true
	try {
		const photos = await uploadAllPhotos()
		const vo = await submitStaffApplication({
			nickname: form.value.nickname.trim(),
			gender: genderOptions[genderIndex.value],
			age: form.value.age,
			signature: form.value.signature.trim(),
			realName: form.value.realName.trim(),
			phone: form.value.phone.trim(),
			smsCode: form.value.verifyCode.trim(),
			verifyCode: form.value.verifyCode.trim(),
			verifySent: verifySent.value,
			mainPhoto: photos.mainPhoto,
			extraPhotos: photos.extraPhotos
		})
		submittedDraft.value = { type: 'staffApply', ...vo }
		uni.showToast({ title: '申请已提交', icon: 'success' })
	} catch (e) {
		uni.showToast({ title: e?.message || '申请提交失败', icon: 'none' })
	} finally {
		submitting.value = false
	}
}
</script>

<style lang="scss" scoped>
.apply-page {
	--shell-section-gap: 32rpx;
	--shell-label-gap: 16rpx;
	--shell-ctrl-h: 88rpx;
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.hero-banner {
	margin: 16rpx 24rpx 24rpx;
	padding: 36rpx 32rpx;
	border-radius: 24rpx;
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 55%, #5A3AE0 100%);
	display: flex;
	align-items: center;
	justify-content: space-between;
	position: relative;
	overflow: hidden;
	box-sizing: border-box;
}
.hero-text {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: 12rpx;
	z-index: 1;
}
.hero-title {
	font-size: 36rpx;
	font-weight: 700;
	color: #fff;
	line-height: 1.3;
}
.hero-sub {
	font-size: 24rpx;
	color: rgba(255, 255, 255, 0.85);
	line-height: 1.5;
}
.hero-star {
	position: absolute;
	right: 24rpx;
	top: 50%;
	transform: translateY(-50%);
	opacity: 0.9;
}

.notice-box {
	margin: 0 24rpx 24rpx;
	padding: 28rpx 32rpx;
	border-radius: 20rpx;
	background: #F0EBFF;
	box-sizing: border-box;
}
.notice-head {
	display: flex;
	align-items: center;
	gap: 10rpx;
	margin-bottom: 16rpx;
}
.notice-title {
	font-size: 28rpx;
	font-weight: 600;
	color: #7A59FF;
}
.notice-list {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}
.notice-item {
	display: flex;
	align-items: flex-start;
	gap: 12rpx;
}
.notice-dot {
	width: 8rpx;
	height: 8rpx;
	border-radius: 2rpx;
	background: #7A59FF;
	margin-top: 12rpx;
	flex-shrink: 0;
}
.notice-text {
	font-size: 24rpx;
	color: #7A59FF;
	line-height: 1.6;
	flex: 1;
}

.form-card {
	display: flex;
	flex-direction: column;
	gap: var(--shell-section-gap);
}

.card-head {
	display: flex;
	align-items: center;
	gap: 12rpx;
}
.head-bar {
	width: 6rpx;
	height: 28rpx;
	border-radius: 3rpx;
	flex-shrink: 0;
}
.head-bar--purple {
	background: #7A59FF;
}
.head-bar--orange {
	background: #FF9500;
}
.head-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
}

.form-section {
	display: flex;
	flex-direction: column;
	gap: var(--shell-label-gap);
}
.form-section--last {
	margin-bottom: 0;
}

.field-label {
	font-size: 26rpx;
	color: #666;
	line-height: 1.4;
}

.field-row {
	display: flex;
	gap: 20rpx;
}
.field-col {
	flex: 1;
	display: flex;
	flex-direction: column;
	gap: var(--shell-label-gap);
	min-width: 0;
}

.input-field {
	height: var(--shell-ctrl-h);
	background: #F5F6F7;
	border-radius: 16rpx;
	box-sizing: border-box;
	overflow: hidden;
	display: flex;
	align-items: center;
}

.picker-field {
	height: var(--shell-ctrl-h);
	background: #F5F6F7;
	border-radius: 16rpx;
	padding: 0 24rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	box-sizing: border-box;
	font-size: 28rpx;
	color: #333;
}

.phone-row {
	display: flex;
	align-items: center;
	gap: 16rpx;
}
.phone-input-wrap {
	flex: 1;
	min-width: 0;
}
.code-btn {
	flex-shrink: 0;
	height: var(--shell-ctrl-h);
	min-width: 200rpx;
	padding: 0 24rpx;
	display: flex;
	align-items: center;
	justify-content: center;
	border-radius: 16rpx;
	background: #F0EBFF;
	color: #7A59FF;
	font-size: 26rpx;
	font-weight: 500;
	box-sizing: border-box;
	white-space: nowrap;
}
.code-btn--disabled {
	color: #999;
	background: #F5F6F7;
}

.photo-grid {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}
.photo-slot {
	width: calc((100% - 32rpx) / 3);
	aspect-ratio: 1;
	border-radius: 16rpx;
	box-sizing: border-box;
	position: relative;
	overflow: hidden;
}
.photo-slot--main,
.photo-slot--add {
	border: 2rpx dashed #D8D8E0;
	background: #FAFAFC;
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
}
.slot-label {
	font-size: 22rpx;
	color: #999;
}
.photo-slot--filled {
	border: none;
}
.photo-img {
	width: 100%;
	height: 100%;
	display: block;
}
.main-tag {
	position: absolute;
	left: 0;
	bottom: 0;
	right: 0;
	background: rgba(122, 89, 255, 0.75);
	color: #fff;
	font-size: 20rpx;
	text-align: center;
	padding: 4rpx 0;
}
.photo-del {
	position: absolute;
	top: 6rpx;
	right: 6rpx;
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	background: rgba(250, 53, 52, 0.92);
	display: flex;
	align-items: center;
	justify-content: center;
}

.submit-bar {
	padding: 16rpx 32rpx calc(16rpx + env(safe-area-inset-bottom));
	background: linear-gradient(180deg, rgba(245, 247, 255, 0) 0%, #F5F7FF 32%);
	box-shadow: none;
}
.submit-btn {
	width: 100%;
	height: 96rpx;
	line-height: 1;
	border-radius: 48rpx;
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 55%, #5A3AE0 100%);
	display: flex;
	align-items: center;
	justify-content: center;
	gap: 12rpx;
	color: #fff;
	font-size: 32rpx;
	font-weight: 600;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.35);
}
.submit-btn--outline {
	background: #fff;
	color: #7A59FF;
	border: 2rpx solid #7A59FF;
	box-shadow: none;
}
.submit-btn--disabled {
	opacity: 0.6;
}

.status-card {
	display: flex;
	flex-direction: column;
	gap: 24rpx;
}
.status-head {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
}
.status-badge {
	align-self: flex-start;
	display: flex;
	align-items: center;
	gap: 8rpx;
	padding: 8rpx 16rpx;
	border-radius: 999rpx;
	background: #FFF7E8;
	color: #E6A23C;
	font-size: 24rpx;
	font-weight: 600;
}
.status-badge--ok {
	background: #F0F9EB;
	color: #67C23A;
}
.status-badge--reject {
	background: #FEF0F0;
	color: #F56C6C;
}
.status-head-tip {
	font-size: 28rpx;
	color: #333;
	font-weight: 600;
}
.status-divider {
	height: 1rpx;
	background: #F0F0F5;
}
.status-rows {
	display: flex;
	flex-direction: column;
}
.status-row {
	display: flex;
	justify-content: space-between;
	gap: 24rpx;
	padding: 16rpx 0;
	border-bottom: 1rpx solid #F5F5F8;
}
.status-row--last {
	border-bottom: none;
}
.status-label {
	flex-shrink: 0;
	font-size: 26rpx;
	color: #999;
}
.status-value {
	flex: 1;
	text-align: right;
	font-size: 26rpx;
	color: #333;
	word-break: break-all;
}
.echo-photos {
	display: flex;
	flex-direction: column;
	gap: 16rpx;
}
.audit-remark {
	display: flex;
	flex-direction: column;
	gap: 12rpx;
	padding: 20rpx;
	border-radius: 16rpx;
	background: #FEF0F0;
}
.audit-remark-text {
	font-size: 26rpx;
	color: #F56C6C;
	line-height: 1.5;
}
</style>
