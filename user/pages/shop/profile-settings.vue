<template>
	<view class="shell-page sub-page profile-settings-page">
		<!-- #ifdef H5 -->
		<u-navbar
			title="资料设置"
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
			title="资料设置"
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
			title="资料设置"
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

		<!-- 头像区 -->
		<view class="avatar-section">
			<view class="avatar-wrap" @click="onAvatarClick">
				<image class="avatar-img" :src="form.avatar" mode="aspectFill" />
				<view class="camera-badge">
					<u-icon name="camera-fill" color="#fff" :size="12" />
				</view>
			</view>
			<text class="avatar-hint">点击头像更换</text>
		</view>

		<!-- 资料信息卡 -->
		<view class="info-card">
			<view class="info-row" @click="onEditNickname">
				<text class="info-label">昵称</text>
				<view class="info-right">
					<text class="info-value">{{ form.nickname }}</text>
					<u-icon name="edit-pen" color="#7A59FF" :size="14" />
				</view>
			</view>
			<view class="info-divider" />
			<view class="info-row" @click="onEditSignature">
				<text class="info-label">个性签名</text>
				<view class="info-right info-right--signature">
					<text class="info-value info-value--ellipsis">{{ form.signature }}</text>
					<u-icon name="edit-pen" color="#7A59FF" :size="14" />
				</view>
			</view>
			<view class="info-divider" />
			<view class="info-row" @click="goPage('/pages/shop/service-manage')">
				<text class="info-label">服务项目管理</text>
				<view class="info-right">
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
			<view class="info-divider" />
			<view class="info-row" @click="openTagPicker">
				<text class="info-label">个人标签</text>
				<view class="info-right info-right--tags">
					<view v-if="form.tags.length" class="tag-pills">
						<view v-for="tag in form.tags" :key="tag" class="tag-pill">{{ tag }}</view>
					</view>
					<text v-else class="info-placeholder">请选择</text>
					<u-icon name="arrow-right" color="#C8C9CC" :size="14" />
				</view>
			</view>
			<view class="info-divider" />
			<view class="info-row" @click="onRegionClick">
				<text class="info-label">地区</text>
				<view class="info-right">
					<text class="info-value">{{ form.region || '请选择' }}</text>
				</view>
			</view>
			<view class="info-divider" />
			<view class="info-row info-row--last" @click="onHoroscopeClick">
				<text class="info-label">星座</text>
				<view class="info-right">
					<text class="info-value">{{ form.horoscope || '请选择' }}</text>
				</view>
			</view>
		</view>

		<!-- 展示素材：主图 + 其他图，最多 6 张 -->
		<view class="media-section">
			<view class="media-header">
				<text class="media-title">展示素材</text>
				<text class="media-hint">主图 + 其他图，最多 {{ maxMedia }} 张</text>
			</view>
			<view class="media-grid">
				<view
					:class="['media-item', 'media-item--main', !mainPhoto && 'media-item--empty']"
					@click="onPickMain"
				>
					<template v-if="mainPhoto">
						<image class="media-img" :src="mainPhoto" mode="aspectFill" />
						<text class="main-tag">主图</text>
						<view class="media-del" @click.stop="onClearMain">
							<u-icon name="close" color="#fff" :size="12" />
						</view>
					</template>
					<template v-else>
						<view class="media-add">
							<u-icon name="camera-fill" color="#C8C9CC" :size="24" />
							<text class="slot-label">主图</text>
						</view>
					</template>
				</view>

				<view
					v-for="(photo, idx) in extraPhotos"
					:key="photo.id"
					class="media-item"
					@click="onPreviewMedia(photo.url)"
				>
					<image class="media-img" :src="photo.url" mode="aspectFill" />
					<view class="media-del" @click.stop="onDeleteExtra(idx)">
						<u-icon name="close" color="#fff" :size="12" />
					</view>
				</view>

				<view
					v-if="imageCount < maxMedia"
					class="media-item media-item--add"
					@click="onAddExtra"
				>
					<view class="media-add">
						<u-icon name="plus" color="#C8C9CC" :size="24" />
					</view>
				</view>
			</view>
		</view>

		<!-- 保存修改 -->
		<view class="shell-fixed-bar save-bar">
			<u-button
				text="保存修改"
				color="#7A59FF"
				:customStyle="saveBtnStyle"
				@click="onSave"
			/>
		</view>

		<!-- 标签多选 -->
		<u-popup :show="showTagPicker" mode="bottom" round="24" @close="closeTagPicker">
			<view class="tag-sheet" @click.stop>
				<view class="tag-sheet-head">
					<text class="tag-sheet-title">选择个人标签</text>
					<text class="tag-sheet-hint">最多选 {{ maxTags }} 个</text>
				</view>
				<view class="tag-sheet-list">
					<view
						v-for="tag in optionLists.tags"
						:key="tag"
						:class="['tag-sheet-item', draftTags.includes(tag) && 'tag-sheet-item--on']"
						@click="toggleDraftTag(tag)"
					>
						<text>{{ tag }}</text>
						<u-icon
							:name="draftTags.includes(tag) ? 'checkmark-circle-fill' : 'checkmark-circle'"
							:color="draftTags.includes(tag) ? '#7A59FF' : '#C8C9CC'"
							:size="18"
						/>
					</view>
				</view>
				<view class="tag-sheet-actions">
					<view class="tag-sheet-btn tag-sheet-btn--ghost" @click="closeTagPicker">取消</view>
					<view class="tag-sheet-btn" @click="confirmTagPicker">确定</view>
				</view>
			</view>
		</u-popup>

		<app-dialog-host />
	</view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { ensurePageAccess } from '@/common/auth.js'
import AppDialogHost from '@/components/dialog/app-dialog-host.vue'
import { LOGO } from '@/common/shell-theme.js'
import {
	ensureShopProfileLoaded,
	ensureShopProfileOptionsLoaded,
	getShopProfileSettings,
	saveShopProfileSettings,
	shopProfileHoroscopeOptions,
	shopProfileRegionOptions,
	shopProfileTagOptions
} from '@/common/mock.js'
import { showAppActionSheet, showAppModal } from '@/common/dialog.js'
import { goPage, goBackOrHome } from '@/common/nav.js'

const maxMedia = 6
const maxTags = 3
let photoSeq = 1

const form = reactive({
	avatar: LOGO,
	nickname: '',
	signature: '',
	tags: [],
	region: '',
	horoscope: ''
})

const mainPhoto = ref('')
const extraPhotos = ref([])
const showTagPicker = ref(false)
const draftTags = ref([])

const optionLists = reactive({
	tags: [...shopProfileTagOptions],
	regions: [...shopProfileRegionOptions],
	horoscopes: [...shopProfileHoroscopeOptions]
})

const imageCount = computed(() => (mainPhoto.value ? 1 : 0) + extraPhotos.value.length)

function applyMediaFromList(list) {
	const images = (Array.isArray(list) ? list : [])
		.filter(m => m && m.type === 'image' && m.url)
		.slice(0, maxMedia)
	mainPhoto.value = images[0]?.url || ''
	extraPhotos.value = images.slice(1).map((m, i) => ({
		id: m.id || `media${i + 2}`,
		url: m.url
	}))
}

function buildMediaPayload() {
	const media = []
	if (mainPhoto.value) {
		media.push({
			id: 'media1',
			type: 'image',
			url: mainPhoto.value
		})
	}
	extraPhotos.value.forEach((p, i) => {
		media.push({
			id: p.id || `media${i + 2}`,
			type: 'image',
			url: p.url
		})
	})
	return media
}

function resolveDefaultRegion(current) {
	const regions = optionLists.regions
	if (!regions.length) return current || ''
	if (current && regions.includes(current)) return current
	return regions[0]
}

function applySettings(data) {
	if (!data) return
	form.avatar = data.avatar || LOGO
	form.nickname = data.nickname || ''
	form.signature = data.signature || ''
	form.tags = [...(data.tags || [])]
	form.region = resolveDefaultRegion(data.region || '')
	form.horoscope = data.horoscope || ''
	applyMediaFromList(data.media)
}

async function loadPage() {
	await ensureShopProfileOptionsLoaded()
	optionLists.tags = [...shopProfileTagOptions]
	optionLists.regions = [...shopProfileRegionOptions]
	optionLists.horoscopes = [...shopProfileHoroscopeOptions]
	await ensureShopProfileLoaded()
	applySettings(getShopProfileSettings())
}

onLoad(() => {
	applySettings(getShopProfileSettings())
	loadPage()
})

onShow(() => {
	if (!ensurePageAccess('/pages/shop/profile-settings')) return
})

const saveBtnStyle = {
	width: '100%',
	height: '44px',
	borderRadius: '16px',
	background: 'linear-gradient(90deg, #9B7FFF 0%, #7A59FF 55%, #6B4AE8 100%)',
	fontSize: '16px',
	fontWeight: '600',
	border: 'none'
}

function onAvatarClick() {
	uni.chooseImage({
		count: 1,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success(res) {
			form.avatar = res.tempFilePaths?.[0] || LOGO
		},
		fail() {
			uni.showToast({ title: '选择图片失败', icon: 'none' })
		}
	})
}

function onEditNickname() {
	showAppModal({
		title: '修改昵称',
		editable: true,
		maxlength: 20,
		placeholderText: '请输入昵称',
		content: form.nickname,
		success(res) {
			if (res.confirm && (res.content || '').trim()) {
				form.nickname = res.content.trim()
			}
		}
	})
}

function onEditSignature() {
	showAppModal({
		title: '修改个性签名',
		editable: true,
		multiline: true,
		inputHeight: 144,
		maxlength: 120,
		placeholderText: '请输入个性签名',
		content: form.signature,
		success(res) {
			if (res.confirm) {
				form.signature = (res.content || '').trim()
			}
		}
	})
}

function pickFromOptions(list, title, onPick) {
	if (!list.length) {
		uni.showToast({ title: `${title}暂无选项，请联系管理员配置`, icon: 'none' })
		return
	}
	showAppActionSheet({
		itemList: list,
		success(res) {
			onPick(list[res.tapIndex])
		}
	})
}

function openTagPicker() {
	if (!optionLists.tags.length) {
		uni.showToast({ title: '标签暂无选项，请联系管理员配置', icon: 'none' })
		return
	}
	draftTags.value = [...form.tags]
	showTagPicker.value = true
}

function closeTagPicker() {
	showTagPicker.value = false
}

function toggleDraftTag(tag) {
	const idx = draftTags.value.indexOf(tag)
	if (idx >= 0) {
		draftTags.value.splice(idx, 1)
		return
	}
	if (draftTags.value.length >= maxTags) {
		uni.showToast({ title: `最多选择 ${maxTags} 个标签`, icon: 'none' })
		return
	}
	draftTags.value.push(tag)
}

function confirmTagPicker() {
	form.tags = [...draftTags.value]
	closeTagPicker()
}

function onRegionClick() {
	pickFromOptions(optionLists.regions, '地区', (region) => {
		form.region = region
	})
}

function onHoroscopeClick() {
	pickFromOptions(optionLists.horoscopes, '星座', (horoscope) => {
		form.horoscope = horoscope
	})
}

function chooseLocalImages(count, onPicked) {
	uni.chooseImage({
		count,
		sizeType: ['compressed'],
		sourceType: ['album', 'camera'],
		success(res) {
			const paths = (res.tempFilePaths || []).slice(0, count)
			if (paths.length) onPicked(paths)
		},
		fail() {
			uni.showToast({ title: '选择图片失败', icon: 'none' })
		}
	})
}

function onPickMain() {
	chooseLocalImages(1, (paths) => {
		mainPhoto.value = paths[0]
		uni.showToast({ title: '已设为主图', icon: 'none' })
	})
}

function onClearMain() {
	showAppModal({
		title: '删除主图',
		content: '确定删除主图吗？',
		success(res) {
			if (!res.confirm) return
			if (extraPhotos.value.length) {
				mainPhoto.value = extraPhotos.value[0].url
				extraPhotos.value.splice(0, 1)
			} else {
				mainPhoto.value = ''
			}
		}
	})
}

function onAddExtra() {
	const remain = maxMedia - imageCount.value
	if (remain <= 0) {
		uni.showToast({ title: '素材已满', icon: 'none' })
		return
	}
	// 尚无主图时，第一张自动作为主图
	chooseLocalImages(remain, (paths) => {
		paths.forEach((url) => {
			if (!mainPhoto.value) {
				mainPhoto.value = url
			} else if (extraPhotos.value.length < maxMedia - 1) {
				extraPhotos.value.push({ id: `media${Date.now()}_${photoSeq++}`, url })
			}
		})
		uni.showToast({ title: '已添加', icon: 'none' })
	})
}

function onDeleteExtra(idx) {
	showAppModal({
		title: '删除素材',
		content: '确定删除这张展示图吗？',
		success(res) {
			if (!res.confirm) return
			extraPhotos.value.splice(idx, 1)
		}
	})
}

function onPreviewMedia(url) {
	const urls = buildMediaPayload().map(m => m.url)
	if (!urls.length) return
	uni.previewImage({ urls, current: url })
}

function onSave() {
	const payload = saveShopProfileSettings({
		avatar: form.avatar,
		nickname: form.nickname.trim() || form.nickname,
		signature: form.signature.trim(),
		tags: [...form.tags],
		region: resolveDefaultRegion(form.region),
		horoscope: form.horoscope,
		media: buildMediaPayload()
	})
	console.log('shopProfileSettings', payload)
	uni.showToast({ title: '资料已保存', icon: 'success' })
	setTimeout(() => {
		goBackOrHome('/pages/shop/workbench')
	}, 800)
}
</script>

<style lang="scss" scoped>
.profile-settings-page {
	padding-bottom: calc(160rpx + env(safe-area-inset-bottom));
}

.avatar-section {
	display: flex;
	flex-direction: column;
	align-items: center;
	padding: 24rpx 0 36rpx;
}

.avatar-wrap {
	position: relative;
	width: 192rpx;
	height: 192rpx;
}

.avatar-img {
	width: 192rpx;
	height: 192rpx;
	border-radius: 50%;
	border: 6rpx solid #fff;
	box-shadow: 0 8rpx 32rpx rgba(122, 89, 255, 0.15);
}

.camera-badge {
	position: absolute;
	right: 0;
	bottom: 0;
	width: 52rpx;
	height: 52rpx;
	border-radius: 50%;
	background: #7A59FF;
	display: flex;
	align-items: center;
	justify-content: center;
	border: 4rpx solid #fff;
	box-shadow: 0 4rpx 12rpx rgba(122, 89, 255, 0.35);
}

.avatar-hint {
	margin-top: 16rpx;
	font-size: 24rpx;
	color: #B0B0B0;
	line-height: 1.4;
}

.info-card {
	background: #fff;
	border-radius: 24rpx;
	margin: 0 24rpx 32rpx;
	padding: 0 32rpx;
	box-shadow: 0 4rpx 24rpx rgba(122, 89, 255, 0.06);
}

.info-row {
	display: flex;
	align-items: center;
	justify-content: space-between;
	min-height: 96rpx;
	padding: 20rpx 0;
}

.info-label {
	font-size: 28rpx;
	color: #666;
	font-weight: 400;
	flex-shrink: 0;
	line-height: 1.4;
}

.info-right {
	display: flex;
	align-items: center;
	gap: 12rpx;
	flex: 1;
	min-width: 0;
	justify-content: flex-end;
}

.info-right--signature {
	max-width: 72%;
}

.info-right--tags {
	max-width: 70%;
}

.info-value {
	font-size: 28rpx;
	color: #333;
	line-height: 1.4;
}

.info-placeholder {
	font-size: 28rpx;
	color: #C8C9CC;
}

.info-value--ellipsis {
	overflow: hidden;
	text-overflow: ellipsis;
	white-space: nowrap;
	max-width: 420rpx;
}

.info-divider {
	height: 1rpx;
	background: #F0F0F0;
}

.tag-pills {
	display: flex;
	flex-wrap: wrap;
	justify-content: flex-end;
	gap: 8rpx;
	min-width: 0;
}

.tag-pill {
	display: inline-flex;
	align-items: center;
	height: 40rpx;
	padding: 0 16rpx;
	border-radius: 999rpx;
	background: #F0EBFF;
	color: #7A59FF;
	font-size: 22rpx;
	line-height: 1;
	flex-shrink: 0;
}

.media-section {
	margin: 0 24rpx 32rpx;
}

.media-header {
	display: flex;
	align-items: center;
	justify-content: space-between;
	margin-bottom: 24rpx;
}

.media-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #333;
	line-height: 1.4;
}

.media-hint {
	font-size: 24rpx;
	color: #B0B0B0;
}

.media-grid {
	display: flex;
	flex-wrap: wrap;
	gap: 16rpx;
}

.media-item {
	position: relative;
	width: calc((100% - 32rpx) / 3);
	aspect-ratio: 1;
	border-radius: 16rpx;
	overflow: hidden;
	box-sizing: border-box;
}

.media-img {
	width: 100%;
	height: 100%;
	display: block;
}

.media-del {
	position: absolute;
	top: 8rpx;
	right: 8rpx;
	width: 36rpx;
	height: 36rpx;
	border-radius: 50%;
	background: rgba(0, 0, 0, 0.45);
	display: flex;
	align-items: center;
	justify-content: center;
	z-index: 2;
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
	z-index: 1;
}

.media-item--main.media-item--empty,
.media-item--add {
	border: 2rpx dashed #D4CBF5;
	background: #FAFAFA;
}

.media-add {
	display: flex;
	flex-direction: column;
	align-items: center;
	justify-content: center;
	gap: 8rpx;
	width: 100%;
	height: 100%;
}

.slot-label {
	font-size: 22rpx;
	color: #999;
}

.save-bar {
	background: transparent;
	box-shadow: none;
	padding: 16rpx 40rpx calc(24rpx + env(safe-area-inset-bottom));
}

.tag-sheet {
	padding: 24rpx 24rpx calc(24rpx + env(safe-area-inset-bottom));
	background: #F5F7FF;
}

.tag-sheet-head {
	display: flex;
	align-items: baseline;
	justify-content: space-between;
	padding: 8rpx 8rpx 20rpx;
}

.tag-sheet-title {
	font-size: 30rpx;
	font-weight: 600;
	color: #2F2A45;
}

.tag-sheet-hint {
	font-size: 24rpx;
	color: #8F8AA8;
}

.tag-sheet-list {
	background: #fff;
	border-radius: 20rpx;
	overflow: hidden;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.08);
}

.tag-sheet-item {
	min-height: 92rpx;
	display: flex;
	align-items: center;
	justify-content: space-between;
	padding: 0 28rpx;
	box-sizing: border-box;
	border-bottom: 1rpx solid rgba(122, 89, 255, 0.08);
	font-size: 28rpx;
	color: #2F2A45;
}

.tag-sheet-item:last-child {
	border-bottom: none;
}

.tag-sheet-item--on {
	color: #7A59FF;
	font-weight: 600;
	background: rgba(122, 89, 255, 0.04);
}

.tag-sheet-actions {
	display: flex;
	gap: 16rpx;
	margin-top: 20rpx;
}

.tag-sheet-btn {
	flex: 1;
	height: 88rpx;
	border-radius: 20rpx;
	background: linear-gradient(135deg, #9B7FFF 0%, #7A59FF 100%);
	color: #fff;
	font-size: 28rpx;
	font-weight: 600;
	display: flex;
	align-items: center;
	justify-content: center;
}

.tag-sheet-btn--ghost {
	background: #fff;
	color: #7A59FF;
	box-shadow: 0 8rpx 24rpx rgba(122, 89, 255, 0.06);
}
</style>
