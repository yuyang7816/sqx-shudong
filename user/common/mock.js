import {
	LOGO
} from './shell-theme.js'
import {
	get,
	postJson,
	putJson,
	del
} from './httpRequest.js'
import config from './config.js'
import {
	DEFAULT_PAGE_SIZE,
	parsePageResult
} from './list-page.js'
import {
	connectChatSocket as openChatSocket,
	closeChatSocket as shutdownChatSocket,
	sendChatSocketMessage as rawSendChatSocketMessage,
	isChatSocketOpen,
	getChatSocketStatus,
	getChatSocketMeta,
	updateChatSocketContext
} from './chat-socket.js'

/**
 * mock 开关：false 时只走真实接口，失败不再回退本地假数据。
 */
export const USE_MOCK = false

const AUTH_STORAGE_KEY = 'appAuthState'
const AGREEMENT_CACHE_KEY = 'soulmateAgreementCache'
const FEEDBACK_CACHE_KEY = 'soulmateFeedbackCache'
const PROFILE_ME_CACHE_KEY = 'soulmateProfileMeCache'

/** 解析 SoulmateResult，code=0 返回 data */
function unwrapSoulmate(res, fallbackMsg = '请求失败') {
	if (!res || typeof res !== 'object') {
		throw new Error('网络异常')
	}
	if (res.code === 401) {
		throw new Error(res.msg || '未登录')
	}
	if (res.code !== 0) {
		throw new Error(res.msg || fallbackMsg)
	}
	return res.data
}

/** USE_MOCK=false 时只走真实接口，失败直接抛出 */
async function withMockFallback(apiFn, mockFn) {
	if (USE_MOCK) {
		return mockFn()
	}
	return apiFn()
}

// ---------- Soulmate API 适配：店员 / 订单 / 钱包 / 收藏 ----------
const STAFF_BADGE_COLORS = {
	金牌: '#FF9500',
	金牌店员: '#FF9500',
	银牌店员: '#909399',
	钻石店员: '#4A90E2',
	人气店员: '#7A59FF',
	新星: '#7A59FF',
	镇店: '#7A59FF',
	大神: '#FF6B6B',
	灵动店员: '#FF6B9D'
}

function resolveStaffBadgeColor(badge) {
	if (!badge) return '#FF9500'
	if (STAFF_BADGE_COLORS[badge]) return STAFF_BADGE_COLORS[badge]
	if (String(badge).includes('银')) return '#909399'
	if (String(badge).includes('钻石')) return '#4A90E2'
	if (String(badge).includes('大神')) return '#FF6B6B'
	return '#FF9500'
}

let _staffListLoading = null
/** 店员列表请求失败冷却，避免 fail 后立刻清锁导致狂重试 */
let _staffListFailAt = 0
const STAFF_LIST_RETRY_COOLDOWN_MS = 8000
let _staffRankLoading = {
	female: null,
	male: null
}
let _staffDetailCache = {}
let _favoriteListCache = null
let _favoriteListLoading = null
let _orderListCache = null
let _orderListLoading = null
let _orderDetailCache = {}
let _walletOverviewCache = null
let _walletTxCache = null
let _walletTxLoading = null
let _pendingTipMeta = null
let _confessionListCache = null
let _confessionListLoading = null
let _confessionGiftsLoading = null
let _staffApplicationCache = null
let _staffApplicationLoading = null
let _shopDashboardLoading = null
let _shopDashboardCache = null
let _shopDashboardChartBarsCache = null
let _shopPendingCountCache = null
let _shopOrderSettingsCache = null
let _shopOrderSettingsLoading = null
let _shopOrderListCache = null
let _shopOrderListLoading = null
let _shopEarningsCache = null
let _shopEarningsLoading = null
let _shopEarningsTxCache = null
let _shopEarningsTxLoading = null
let _shopProfileCache = null
let _shopProfileLoading = null
let _shopServiceListCache = null
let _shopServiceListLoading = null
let _messageCenterCache = {}
let _messageCenterLoading = {}
let _messageCategoryCache = {}
let _messageCategoryLoading = {}
let _messageCategoryMeta = {}
/** 消息分类未读：{ user: [{type,label,unreadCount}], shop: [...] } */
let _messageUnreadByRole = { user: null, shop: null }
let _messageUnreadTotal = { user: 0, shop: 0 }
let _chatSessionCache = {}
let _chatSessionLoading = {}
let _chatMessagesCache = {}
let _chatMessagesLoading = {}
let _reviewListCache = {}
let _reviewListLoading = {}
let _reviewSummaryCache = {}
let _reviewSummaryLoading = {}

const STAFF_APPLICATION_CACHE_KEY = 'soulmateStaffApplicationCache'

function hasAuthToken() {
	try {
		return !!uni.getStorageSync('token')
	} catch {
		return false
	}
}

function replaceArrayItems(target, items) {
	if (!Array.isArray(target) || !Array.isArray(items)) return
	target.length = 0
	target.push(...items)
}

/** 后端 StaffListVO → 选人页卡片字段 */
function mapStaffListVo(vo = {}) {
	const tags = Array.isArray(vo.tags) ? [...vo.tags] : []
	const styleTags = (Array.isArray(vo.styleTags) ? [...vo.styleTags] : [])
		.filter(t => t && !tags.includes(t))
	const region = vo.region || ''
	const badge = vo.badge || '金牌'
	return {
		id: vo.id || '',
		name: vo.name || '',
		age: vo.age ?? 20,
		gender: vo.gender || '女',
		zodiac: vo.zodiac || 'all',
		region,
		services: Array.isArray(vo.services) ? [...vo.services] : [],
		badge,
		badgeColor: resolveStaffBadgeColor(badge),
		avatar: vo.avatar || LOGO,
		tags,
		styleTags,
		distance: vo.distance || region || '—',
		quote: vo.quote || '',
		price: String(vo.price ?? '68'),
		online: !!vo.online,
		liked: !!(vo.liked ?? vo.favorite)
	}
}

/** 后端 StaffDetailVO → 店员资料页字段 */
function mapStaffDetailVo(vo = {}) {
	const gallery = Array.isArray(vo.gallery)
		? vo.gallery.map(u => String(u || '').trim()).filter(Boolean).slice(0, 6)
		: []
	const cover = vo.cover || gallery[0] || vo.avatar || LOGO
	const resolvedGallery = gallery.length ? gallery : (cover ? [cover] : [])
	return {
		id: vo.id || '',
		staffName: vo.staffName || vo.displayName || vo.name || '',
		name: vo.name || vo.displayName || '',
		age: vo.age ?? 20,
		zodiac: vo.zodiac || '',
		city: vo.city || '',
		badge: vo.badge || '金牌店员',
		gender: vo.gender || 'female',
		online: !!vo.online,
		avatar: vo.avatar || LOGO,
		cover,
		gallery: resolvedGallery,
		quote: vo.quote || '',
		serviceTags: Array.isArray(vo.serviceTags) ?
			vo.serviceTags.map(tag => ({
				label: tag.label || '',
				bg: tag.bg || '#F0EBFF',
				color: tag.color || '#7A59FF'
			})) : [],
		priceList: Array.isArray(vo.priceList) ?
			vo.priceList.map(item => ({
				id: item.id || '',
				name: item.name || '',
				iconUrl: item.iconUrl || '',
				desc: item.desc || '',
				price: item.price ?? 0
			})) : [],
		tipGifts: Array.isArray(vo.tipGifts) ?
			vo.tipGifts.map(g => ({
				id: String(g.id || ''),
				name: g.name || '',
				coins: g.coins ?? 0,
				cat: g.cat || '',
				image: g.image || g.giftImg || ''
			})) : [],
		tipAmounts: Array.isArray(vo.tipAmounts)
			? vo.tipAmounts.map(n => Number(n)).filter(n => n > 0)
			: [],
		liked: !!(vo.liked ?? vo.favorite),
		favorite: !!(vo.favorite ?? vo.liked)
	}
}

/** 后端 FavoriteVO → 收藏页卡片 */
function mapFavoriteVo(vo = {}) {
	return {
		id: vo.id || vo.staffId || `fav_${Date.now()}`,
		staffId: vo.staffId || '',
		staffName: vo.staffName || vo.name || '',
		name: vo.name || vo.staffName || '',
		avatar: vo.avatar || '',
		online: !!vo.online,
		statusText: vo.statusText || (vo.online ? '在线' : '离线'),
		level: vo.level || '金牌店员',
		levelType: vo.levelType || 'gold',
		tags: Array.isArray(vo.tags) ?
			vo.tags.map(tag => ({
				label: tag.label || '',
				type: tag.type || 'purple'
			})) : [],
		quote: vo.quote ? String(vo.quote).replace(/^「/, '').replace(/」$/, '') : '',
		variant: vo.variant || 'normal',
		actionStyle: vo.actionStyle || ''
	}
}

/** 订单状态文案映射 */
const ORDER_STATUS_TEXT = {
	unpaid: '待支付',
	pending: '待接单',
	in_progress: '进行中',
	completed: '已完成',
	cancelled: '已取消',
	refunded: '已退款',
	after_sales: '售后中',
	rejected: '已拒单'
}

function mapOrderListItemVo(vo = {}) {
	const status = vo.status || 'pending'
	return {
		id: vo.id || vo.orderNo || '',
		orderNo: vo.orderNo || vo.id || '',
		type: vo.type || vo.orderType || '',
		staff: vo.staff || vo.staffName || vo.staffDisplayName || '店员',
		staffAvatar: vo.staffAvatar || vo.avatar || '',
		service: vo.service || vo.serviceType || '服务订单',
		duration: vo.duration || '',
		serviceLabel: vo.serviceLabel || `${vo.service || vo.serviceType || '服务'} | ${vo.duration || ''}`,
		status,
		statusText: vo.statusText || ORDER_STATUS_TEXT[status] || status,
		evaluated: !!vo.evaluated,
		price: String(vo.price ?? vo.amount ?? '0'),
		staffId: vo.staffId || '',
		completeTime: vo.completeTime || undefined
	}
}

function mapOrderDetailVo(vo = {}) {
	const status = vo.status || 'pending'
	return {
		id: vo.id || vo.orderNo || '',
		orderNo: vo.orderNo || vo.id || '',
		status,
		statusText: vo.statusText || ORDER_STATUS_TEXT[status] || status,
		evaluated: !!vo.evaluated,
		title: vo.title || `${vo.serviceType || '服务订单'} - ${ORDER_STATUS_TEXT[status] || status}`,
		staffId: vo.staffId || '',
		staffName: vo.staffDisplayName || vo.staffName || '',
		staffAvatar: vo.staffAvatar || '',
		staffBadge: vo.staffBadge || '金牌店员',
		staffSkills: vo.staffSkills || '',
		staffOnline: vo.staffOnline != null ? !!vo.staffOnline : false,
		serviceType: vo.serviceType || vo.serviceLabel || '',
		duration: vo.duration || '',
		orderTime: vo.orderTime || '',
		amount: String(vo.amount ?? '0'),
		remark: vo.remark || '',
		notice: vo.notice || '如果店员在15分钟内未接单，系统将为您自动退款至钱包。',
		payType: vo.payType || ''
	}
}

function mapWalletTransactionVo(vo = {}) {
	return {
		id: vo.id || `wtx_${Date.now()}`,
		type: vo.type || 'consume',
		title: vo.title || '',
		desc: vo.desc || '',
		amount: vo.amount || (vo.coins >= 0 ? `+${vo.coins}` : String(vo.coins)),
		coins: vo.coins ?? 0,
		link: vo.link || '',
		sub: vo.sub || '',
		orderId: vo.orderId || '',
		staffId: vo.staffId || '',
		staffName: vo.staffName || ''
	}
}

function buildCreateOrderBody(draft = {}) {
	const type = draft.type || 'designated'
	const body = {
		type,
		payType: draft.payType || 'coin',
		client: draft.client || '',
		total: draft.total,
		remark: draft.remark,
		message: draft.message,
		duration: draft.duration
	}
	if (type === 'designated') {
		body.staffId = draft.staffId
		body.staffName = draft.staffName
		body.staffDisplayName = draft.staffDisplayName
		body.serviceKey = draft.serviceKey
		body.serviceLabel = draft.serviceLabel || draft.service
		body.service = draft.serviceLabel || draft.service
		body.contact = draft.contact
	}
	if (type === 'blindbox') {
		body.gender = draft.gender
		body.genderLabel = draft.genderLabel
		body.service = draft.serviceLabel || draft.service
		body.serviceKey = draft.serviceKey || ''
		body.serviceLabel = draft.serviceLabel || draft.service
		body.level = draft.level
		body.wechat = draft.wechat
		body.contact = draft.wechat
		body.excludeStaff = draft.excludeStaff ? '1' : '0'
	}
	if (type === 'tip') {
		body.staffId = draft.staffId
		body.staffName = draft.staffName
		body.amount = Math.abs(Number(draft.amount ?? draft.coins ?? 0))
		body.tipType = draft.tipType || (draft.giftId ? 'gift' : 'amount')
		body.giftId = draft.giftId
		body.giftName = draft.giftName
		body.message = draft.message
		body.anonymous = !!draft.anonymous
	}
	return body
}

// ---------- Soulmate API 适配：店员工作台 / 店铺管理 ----------

function hasShopAccess() {
	const raw = readAuthStorageRaw()
	return !!raw?.shopAccess
}

function isRemoteAssetUrl(url = '') {
	return /^https?:\/\//i.test(String(url || '').trim())
}

function parseAliossUploadBody(raw) {
	const body = typeof raw === 'string' ? JSON.parse(raw) : raw
	if (body?.code === 0 && body?.data) {
		return body.data
	}
	throw new Error(body?.msg || '上传失败')
}

function extensionFromMime(mime = '', fallback = 'bin') {
	const t = String(mime || '').toLowerCase()
	if (!t) return fallback
	if (t.includes('jpeg') || t === 'image/jpg') return 'jpg'
	if (t.includes('png')) return 'png'
	if (t.includes('gif')) return 'gif'
	if (t.includes('webp')) return 'webp'
	if (t.includes('bmp')) return 'bmp'
	if (t.includes('heic')) return 'heic'
	if (t.includes('heif')) return 'heif'
	if (t.includes('mp4') || t.includes('m4a') || t.includes('aac')) return 'm4a'
	if (t.includes('mpeg') || t.includes('mp3')) return 'mp3'
	if (t.includes('ogg')) return 'ogg'
	if (t.includes('wav')) return 'wav'
	if (t.includes('webm')) return 'webm'
	if (t.startsWith('image/')) return 'jpg'
	if (t.startsWith('audio/')) return 'mp3'
	return fallback
}

function resolveUploadFileName(blob, fileName = '') {
	const raw = String(fileName || '').trim()
	if (raw && raw.includes('.')) return raw.replace(/[\\/]/g, '_')
	const ext = extensionFromMime(blob && blob.type, 'bin')
	const base = raw && !raw.includes('.') ? raw.replace(/[\\/]/g, '_') : `upload_${Date.now()}`
	return `${base}.${ext}`
}

function normalizeVoiceFileName(fileName = '') {
	const raw = String(fileName || '').trim().replace(/[\\/]/g, '_')
	if (raw.toLowerCase().endsWith('.mp3')) return raw
	if (raw && !raw.includes('.')) return `${raw}.mp3`
	return `voice_${Date.now()}.mp3`
}

function getLocalUserDataDir() {
	try {
		if (typeof wx !== 'undefined' && wx.env && wx.env.USER_DATA_PATH) {
			return String(wx.env.USER_DATA_PATH).replace(/\/$/, '')
		}
	} catch (e) {}
	try {
		if (typeof plus !== 'undefined' && plus.io && typeof plus.io.convertLocalFileSystemURL === 'function') {
			return String(plus.io.convertLocalFileSystemURL('_doc')).replace(/\/$/, '')
		}
	} catch (e) {}
	return ''
}

/** App/小程序：复制到带正确后缀的临时文件，保证 multipart 原始文件名为 .mp3 */
function ensureLocalPathWithFileName(srcPath, fileName) {
	return new Promise((resolve) => {
		const name = normalizeVoiceFileName(fileName)
		const src = String(srcPath || '')
		if (!src || src.toLowerCase().endsWith('.mp3')) {
			resolve(src)
			return
		}
		if (typeof uni.getFileSystemManager !== 'function') {
			resolve(src)
			return
		}
		const baseDir = getLocalUserDataDir()
		if (!baseDir) {
			resolve(src)
			return
		}
		const dest = `${baseDir}/${name}`
		const fs = uni.getFileSystemManager()
		const done = (path) => resolve(path || src)
		try {
			fs.copyFile({
				srcPath: src,
				destPath: dest,
				success: () => done(dest),
				fail: () => {
					fs.readFile({
						filePath: src,
						success: (r) => {
							fs.writeFile({
								filePath: dest,
								data: r.data,
								success: () => done(dest),
								fail: () => done(src)
							})
						},
						fail: () => done(src)
					})
				}
			})
		} catch (e) {
			done(src)
		}
	})
}

/** H5 blob/data URL → FormData 上传（需正确后缀；勿默认成 webm，否则选图也会失败） */
function uploadBlobUrlToAlioss(blobUrl, fileName = '') {
	return new Promise(async (resolve, reject) => {
		try {
			const uploadBase = String(config.UPLOADHOST || config.APIHOST || '').replace(/\/$/, '')
			const token = uni.getStorageSync('token') || ''
			const resp = await fetch(blobUrl)
			const blob = await resp.blob()
			const name = resolveUploadFileName(blob, fileName)
			const form = new FormData()
			form.append('file', blob, name)
			const headers = {}
			if (token) {
				headers.token = token
				headers.Authorization = `Bearer ${token}`
			}
			const uploadResp = await fetch(`${uploadBase}/alioss/upload`, {
				method: 'POST',
				headers,
				body: form
			})
			const text = await uploadResp.text()
			resolve(parseAliossUploadBody(text))
		} catch (e) {
			reject(e instanceof Error ? e : new Error('上传失败'))
		}
	})
}

function uploadLocalPathToAlioss(filePath, options = {}) {
	return new Promise(async (resolve, reject) => {
		try {
			let path = String(filePath || '').trim()
			if (options.fileName) {
				path = await ensureLocalPathWithFileName(path, options.fileName)
			}
			const uploadBase = String(config.UPLOADHOST || config.APIHOST || '').replace(/\/$/, '')
			const token = uni.getStorageSync('token') || ''
			uni.uploadFile({
				url: `${uploadBase}/alioss/upload`,
				filePath: path,
				name: 'file',
				header: token ? {
					token,
					Authorization: `Bearer ${token}`
				} : {},
				success: (res) => {
					try {
						resolve(parseAliossUploadBody(res.data))
					} catch (e) {
						reject(e instanceof Error ? e : new Error('上传响应解析失败'))
					}
				},
				fail: (e) => reject(new Error(e?.errMsg || '上传失败'))
			})
		} catch (e) {
			reject(e instanceof Error ? e : new Error('上传失败'))
		}
	})
}

/** 本地临时路径 → POST /alioss/upload 返回 URL（默认走 UPLOADHOST） */
export function uploadFileToAlioss(filePath, options = {}) {
	return new Promise((resolve, reject) => {
		const path = String(filePath || '').trim()
		if (!path) {
			reject(new Error('文件路径无效'))
			return
		}
		if (isRemoteAssetUrl(path)) {
			resolve(path)
			return
		}
		// H5 选图/录音常为 blob:；必须按 MIME 生成正确后缀（之前误默认 webm，导致图片上传失败）
		if (path.startsWith('blob:') || path.startsWith('data:')) {
			uploadBlobUrlToAlioss(path, options.fileName)
				.then(resolve)
				.catch(reject)
			return
		}
		uploadLocalPathToAlioss(path, options)
			.then(resolve)
			.catch(reject)
	})
}

function mapShopOrderVo(vo = {}) {
	const status = vo.status || 'pending'
	return {
		id: vo.id || vo.orderNo || '',
		orderNo: vo.orderNo || vo.id || '',
		status,
		statusText: vo.statusText || ORDER_STATUS_TEXT[status] || status,
		customerName: vo.customerName || '',
		customerAvatar: vo.customerAvatar || '',
		listTime: vo.listTime || vo.orderTimeShort || '',
		orderTimeShort: vo.orderTimeShort || vo.listTime || '',
		orderTimeFull: vo.orderTimeFull || '',
		serviceType: vo.serviceType || '',
		duration: vo.duration || '',
		amount: String(vo.amount ?? '0'),
		tagType: vo.tagType || 'designated',
		tagLabel: vo.tagLabel || '指定服务',
		remark: vo.remark || '',
		timelineHint: vo.timelineHint || '请尽快处理',
		acceptedTime: vo.acceptedTime || '',
		completedTime: vo.completedTime || ''
	}
}

function mapShopDashboardProfile(vo = {}) {
	return {
		name: vo.name || shopWorkbenchProfile.name,
		statusText: vo.statusText || (vo.acceptOrder ? '在线中' : '暂停接单'),
		avatar: vo.avatar || LOGO,
		acceptOrder: vo.acceptOrder != null ? !!vo.acceptOrder : shopWorkbenchProfile.acceptOrder,
		todayOrders: vo.todayOrders ?? shopWorkbenchProfile.todayOrders,
		todayEarnings: String(vo.todayEarnings ?? shopWorkbenchProfile.todayEarnings)
	}
}

function mapShopTrendItem(vo = {}) {
	return {
		id: vo.id || `t_${Date.now()}`,
		date: vo.date || '',
		weekday: vo.weekday || '',
		orders: vo.orders ?? 0,
		tips: vo.tips ?? 0,
		income: String(vo.income ?? '0'),
		visitors: vo.visitors ?? 0,
		change: vo.change || '+0%',
		changeUp: vo.changeUp != null ? !!vo.changeUp : true,
		note: vo.note || '',
		link: vo.link || 'earnings'
	}
}

function mapShopChartBar(vo = {}) {
	return {
		id: vo.id || '',
		label: vo.label || '',
		orders: vo.orders ?? 0,
		pct: vo.pct ?? 0
	}
}

function applyShopDashboardVo(data = {}) {
	if (data.profile) {
		Object.assign(shopWorkbenchProfile, mapShopDashboardProfile(data.profile))
	}
	if (Array.isArray(data.stats) && data.stats.length) {
		replaceArrayItems(shopDashboardStats, data.stats.map(item => ({
			label: item.label || '',
			val: item.val || '',
			link: item.link || ''
		})))
	}
	if (Array.isArray(data.trend7Days)) {
		replaceArrayItems(shopDashboardTrend7Days, data.trend7Days.map(mapShopTrendItem))
	}
	if (Array.isArray(data.trend30Days)) {
		replaceArrayItems(shopDashboardTrend30Days, data.trend30Days.map(mapShopTrendItem))
	}
	if (Array.isArray(data.chartBars)) {
		_shopDashboardChartBarsCache = data.chartBars.map(mapShopChartBar)
	} else {
		_shopDashboardChartBarsCache = null
	}
	if (data.pendingCount != null) {
		_shopPendingCountCache = Number(data.pendingCount) || 0
	}
	_shopDashboardCache = data
	return data
}

function resetShopDashboardLocal() {
	Object.assign(shopWorkbenchProfile, {
		todayOrders: 0,
		todayEarnings: '0.0'
	})
	replaceArrayItems(shopDashboardStats, [{
		label: '总订单',
		val: '0',
		link: 'orders'
	}, {
		label: '打赏数',
		val: '0',
		link: 'orders'
	}, {
		label: '总收入',
		val: '¥ 0.0',
		link: 'earnings'
	}, {
		label: '访客量',
		val: '0',
		link: 'profile'
	}, {
		label: '收藏数',
		val: '0',
		link: 'profile'
	}, {
		label: '好评率',
		val: '—',
		link: 'evaluation'
	}])
	replaceArrayItems(shopDashboardTrend7Days, [])
	replaceArrayItems(shopDashboardTrend30Days, [])
	_shopDashboardChartBarsCache = []
	_shopPendingCountCache = 0
}

async function fetchShopDashboardFromApi(trend) {
	const params = {}
	if (trend) params.trend = trend
	const res = await get('/shop/dashboard', params)
	return applyShopDashboardVo(unwrapSoulmate(res, '看板数据加载失败'))
}

export function ensureShopDashboardLoaded(trend) {
	if (USE_MOCK) return Promise.resolve(_shopDashboardCache)
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopDashboardLoading) return _shopDashboardLoading
	_shopDashboardLoading = fetchShopDashboardFromApi(trend)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop dashboard:', e?.message || e)
			resetShopDashboardLocal()
			return null
		})
		.finally(() => {
			_shopDashboardLoading = null
		})
	return _shopDashboardLoading
}

/** 强制刷新看板（忽略进行中请求与缓存，工作台 onShow 用） */
export function refreshShopDashboard(trend) {
	if (USE_MOCK) return Promise.resolve(_shopDashboardCache)
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	_shopDashboardCache = null
	_shopDashboardLoading = null
	return fetchShopDashboardFromApi(trend)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop dashboard refresh:', e?.message || e)
			resetShopDashboardLocal()
			return null
		})
}

/** 店员端预拉：看板、订单、设置、收益、资料、服务项目 */
export function prefetchShopWorkbenchData() {
	if (USE_MOCK || !hasAuthToken() || !hasShopAccess()) return Promise.resolve()
	ensureShopDashboardLoaded()
	ensureShopOrderSettingsLoaded()
	ensureShopOrdersLoaded()
	ensureShopEarningsLoaded()
	ensureShopEarningsTransactionsLoaded()
	ensureShopProfileLoaded()
	ensureShopServiceListLoaded()
	return Promise.resolve()
}

/** 工作台 onShow 刷新快照（profile + pendingCount） */
export function refreshShopWorkbenchSnapshot() {
	const authProfile = readAuthStorageRaw()?.shopProfile || {}
	return {
		profile: {
			...shopWorkbenchProfile,
			name: shopWorkbenchProfile.name || authProfile.name || authProfile.displayName || '',
			avatar: shopWorkbenchProfile.avatar || authProfile.avatar || LOGO,
			statusText: shopWorkbenchProfile.statusText || authProfile.statusText || '暂停接单',
			acceptOrder: shopWorkbenchProfile.acceptOrder != null
				? shopWorkbenchProfile.acceptOrder
				: (authProfile.acceptOrder != null ? !!authProfile.acceptOrder : false)
		},
		pendingCount: countPendingShopOrders()
	}
}

function mapShopOrderSettingsVo(vo = {}) {
	const limitOptions = Array.isArray(vo.orderLimitOptions) && vo.orderLimitOptions.length
		? vo.orderLimitOptions.map(n => Number(n)).filter(n => Number.isFinite(n) && n > 0)
		: [...shopOrderLimitOptions]
	return {
		acceptOrder: vo.acceptOrder != null ? !!vo.acceptOrder : shopOrderSettingsDefaults.acceptOrder,
		autoAccept: vo.autoAccept != null ? !!vo.autoAccept : shopOrderSettingsDefaults.autoAccept,
		orderLimit: vo.orderLimit ?? shopOrderSettingsDefaults.orderLimit,
		timeSlot: vo.timeSlot || shopOrderSettingsDefaults.timeSlot,
		keywords: vo.keywords || '',
		soundNotify: vo.soundNotify != null ? !!vo.soundNotify : shopOrderSettingsDefaults.soundNotify,
		vibrateNotify: vo.vibrateNotify != null ? !!vo.vibrateNotify : shopOrderSettingsDefaults.vibrateNotify,
		orderLimitOptions: limitOptions,
		timeSlotOptions: []
	}
}

async function fetchShopOrderSettingsFromApi() {
	const res = await get('/shop/order-settings')
	const mapped = mapShopOrderSettingsVo(unwrapSoulmate(res, '接单设置加载失败'))
	_shopOrderSettingsCache = mapped
	uni.setStorageSync(SHOP_ORDER_SETTINGS_KEY, mapped)
	if (mapped.acceptOrder != null) {
		shopWorkbenchProfile.acceptOrder = mapped.acceptOrder
		shopWorkbenchProfile.statusText = mapped.acceptOrder ? '在线中' : '暂停接单'
	}
	return mapped
}

function ensureShopOrderSettingsLoaded() {
	if (USE_MOCK) return Promise.resolve(getShopOrderSettings())
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopOrderSettingsCache) return Promise.resolve(_shopOrderSettingsCache)
	if (_shopOrderSettingsLoading) return _shopOrderSettingsLoading
	_shopOrderSettingsLoading = fetchShopOrderSettingsFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop order-settings:', e?.message || e)
			return null
		})
		.finally(() => {
			_shopOrderSettingsLoading = null
		})
	return _shopOrderSettingsLoading
}

async function putShopOrderSettingsToApi(body = {}) {
	const res = await putJson('/shop/order-settings', body)
	const mapped = mapShopOrderSettingsVo(unwrapSoulmate(res, '接单设置保存失败'))
	_shopOrderSettingsCache = mapped
	uni.setStorageSync(SHOP_ORDER_SETTINGS_KEY, mapped)
	if (mapped.acceptOrder != null) {
		shopWorkbenchProfile.acceptOrder = mapped.acceptOrder
		shopWorkbenchProfile.statusText = mapped.acceptOrder ? '在线中' : '暂停接单'
	}
	return mapped
}

/** 工作台接单开关 → PUT /shop/order-settings；失败时回滚本地状态 */
export function saveShopAcceptOrder(acceptOrder) {
	const on = !!acceptOrder
	const prev = !!shopWorkbenchProfile.acceptOrder
	shopWorkbenchProfile.acceptOrder = on
	shopWorkbenchProfile.statusText = on ? '在线中' : '暂停接单'

	if (USE_MOCK || !hasAuthToken() || !hasShopAccess()) {
		saveShopOrderSettings({
			acceptOrder: on
		})
		return Promise.resolve(on)
	}

	return putShopOrderSettingsToApi({
		acceptOrder: on
	}).then(() => on).catch((e) => {
		shopWorkbenchProfile.acceptOrder = prev
		shopWorkbenchProfile.statusText = prev ? '在线中' : '暂停接单'
		uni.showToast({
			title: (e && e.message) || '接单开关保存失败',
			icon: 'none'
		})
		return Promise.reject(e)
	})
}

async function fetchShopOrdersFromApi(status, page = 1, limit = DEFAULT_PAGE_SIZE) {
	const params = {
		page,
		limit
	}
	if (status && status !== 'all') params.status = status
	const res = await get('/shop/orders', params)
	const pageVo = unwrapSoulmate(res, '店员订单加载失败') || {}
	const mapped = (pageVo.list || []).map(mapShopOrderVo)
	if (page <= 1) {
		_shopOrderListCache = mapped
		replaceArrayItems(shopOrderCatalog, mapped)
	} else {
		const exist = new Set((_shopOrderListCache || []).map(i => i.id || i.orderNo))
		const merged = [...(_shopOrderListCache || [])]
		mapped.forEach(item => {
			const key = item.id || item.orderNo
			if (!exist.has(key)) merged.push(item)
		})
		_shopOrderListCache = merged
		replaceArrayItems(shopOrderCatalog, merged)
	}
	mapped.forEach(item => {
		const key = item.id || item.orderNo
		if (!key) return
		const idx = shopOrderCatalog.findIndex(o => o.id === key || o.orderNo === key)
		if (idx >= 0) {
			shopOrderCatalog[idx] = { ...item }
		}
	})
	return parsePageResult({
		...pageVo,
		list: mapped
	}, page, limit)
}

function ensureShopOrdersLoaded() {
	if (USE_MOCK) return Promise.resolve(shopOrderCatalog)
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopOrderListLoading) return _shopOrderListLoading
	_shopOrderListLoading = fetchShopOrdersFromApi('all', 1, DEFAULT_PAGE_SIZE)
		.then((pageResult) => {
			_shopPendingCountCache = (pageResult?.list || []).filter(o => o.status === 'pending').length
			return pageResult
		})
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop orders:', e?.message || e)
			return null
		})
		.finally(() => {
			_shopOrderListLoading = null
		})
	return _shopOrderListLoading
}

async function fetchShopOrderDetailFromApi(orderId) {
	const res = await get(`/shop/orders/${encodeURIComponent(orderId)}`)
	return mapShopOrderVo(unwrapSoulmate(res, '订单详情加载失败'))
}

/** 店员接单 */
export function acceptShopOrder(orderId) {
	if (!orderId) return Promise.reject(new Error('订单号无效'))
	if (USE_MOCK) {
		const item = getShopOrderById(orderId)
		if (item) {
			item.status = 'in_progress'
			item.statusText = '进行中'
			item.timelineHint = '服务进行中'
			item.acceptedTime = item.acceptedTime || new Date().toISOString().slice(0, 19).replace('T', ' ')
		}
		return Promise.resolve(item)
	}
	if (!hasAuthToken() || !hasShopAccess()) {
		return Promise.reject(new Error('无店员权限'))
	}
	return postJson(`/shop/orders/${encodeURIComponent(orderId)}/accept`, {})
		.then(res => {
			const mapped = mapShopOrderVo(unwrapSoulmate(res, '接单失败'))
			_shopOrderListCache = null
			_shopOrderListLoading = null
			ensureShopOrdersLoaded()
			ensureShopDashboardLoaded()
			return mapped
		})
}

/** 店员确认完成订单 */
export function completeShopOrder(orderId) {
	if (!orderId) return Promise.reject(new Error('订单号无效'))
	if (USE_MOCK) {
		const item = getShopOrderById(orderId)
		if (item) {
			item.status = 'completed'
			item.statusText = '已完成'
			item.timelineHint = '订单已完成'
			item.completedTime = item.completedTime || new Date().toISOString().slice(0, 19).replace('T', ' ')
		}
		return Promise.resolve(item)
	}
	if (!hasAuthToken() || !hasShopAccess()) {
		return Promise.reject(new Error('无店员权限'))
	}
	return postJson(`/shop/orders/${encodeURIComponent(orderId)}/complete`, {})
		.then(res => {
			const mapped = mapShopOrderVo(unwrapSoulmate(res, '完成订单失败'))
			_shopOrderListCache = null
			_shopOrderListLoading = null
			ensureShopOrdersLoaded()
			ensureShopDashboardLoaded()
			return mapped
		})
}

/** 店员退款 */
export function refundShopOrder(orderId) {
	if (!orderId) return Promise.reject(new Error('订单号无效'))
	if (USE_MOCK) {
		const item = getShopOrderById(orderId)
		if (item) {
			item.status = 'refunded'
			item.statusText = '已退款'
			item.timelineHint = '已退款'
		}
		return Promise.resolve(item)
	}
	if (!hasAuthToken() || !hasShopAccess()) {
		return Promise.reject(new Error('无店员权限'))
	}
	return postJson(`/shop/orders/${encodeURIComponent(orderId)}/refund`, {})
		.then(res => {
			const mapped = mapShopOrderVo(unwrapSoulmate(res, '退款失败'))
			_shopOrderListCache = null
			_shopOrderListLoading = null
			ensureShopOrdersLoaded()
			ensureShopDashboardLoaded()
			return mapped
		})
}

/** 店员订单详情：每次进入都重新拉接口 */
export async function loadShopOrderDetail(orderId) {
	if (!orderId) return null
	if (USE_MOCK) return getShopOrderById(orderId)
	if (!hasAuthToken() || !hasShopAccess()) {
		throw new Error('无店员权限')
	}
	return fetchShopOrderDetailFromApi(String(orderId))
}

/** 店员拒单 */
export function rejectShopOrder(orderId) {
	if (!orderId) return Promise.reject(new Error('订单号无效'))
	if (USE_MOCK) {
		const idx = shopOrderCatalog.findIndex(o => o.id === orderId || o.orderNo === orderId)
		if (idx >= 0) shopOrderCatalog.splice(idx, 1)
		_shopOrderListCache = null
		return Promise.resolve(null)
	}
	if (!hasAuthToken() || !hasShopAccess()) {
		return Promise.reject(new Error('无店员权限'))
	}
	return postJson(`/shop/orders/${encodeURIComponent(orderId)}/reject`, {})
		.then(res => {
			unwrapSoulmate(res, '拒单失败')
			_shopOrderListCache = null
			ensureShopOrdersLoaded()
			ensureShopDashboardLoaded()
			return null
		})
}

function mapShopEarningTransactionVo(vo = {}, idx = 0) {
	const type = vo.type || 'income'
	const link = vo.link || (type === 'expense' ? 'withdraw' : 'order')
	const iconMap = {
		order: {
			icon: 'checkmark-circle',
			iconBg: '#F0EBFF',
			iconColor: '#7A59FF'
		},
		tip: {
			icon: 'star-fill',
			iconBg: '#F0EBFF',
			iconColor: '#7A59FF'
		},
		withdraw: {
			icon: 'rmb-circle',
			iconBg: '#FFEEEE',
			iconColor: '#FA3534'
		}
	}
	const icons = iconMap[link] || iconMap.order
	return {
		id: vo.id || `setx_${idx}`,
		title: vo.title || '',
		date: vo.date || '',
		amount: String(vo.amount ?? '0').replace(/^\+|-/, ''),
		type,
		status: vo.status || '',
		statusType: vo.statusType || 'done',
		sub: vo.sub || '',
		link,
		orderId: vo.orderId || '',
		...icons
	}
}

async function fetchShopEarningsFromApi() {
	const res = await get('/shop/earnings')
	const data = unwrapSoulmate(res, '收益数据加载失败')
	_shopEarningsCache = {
		withdrawable: data.withdrawable || shopEarningsSummary.withdrawable,
		totalAssets: data.totalAssets || shopEarningsSummary.totalAssets,
		pending: data.pending || shopEarningsSummary.pending,
		dailyStats: Array.isArray(data.dailyStats) ? data.dailyStats : [],
		monthlyStats: Array.isArray(data.monthlyStats) ? data.monthlyStats : [],
		levelName: data.levelName || '',
		shareRate: data.shareRate || '',
		platformRules: Array.isArray(data.platformRules) && data.platformRules.length
			? data.platformRules
			: shopEarningsPlatformRules.slice()
	}
	Object.assign(shopEarningsSummary, {
		withdrawable: _shopEarningsCache.withdrawable,
		totalAssets: _shopEarningsCache.totalAssets,
		pending: _shopEarningsCache.pending
	})
	replaceArrayItems(shopEarningsDailyStats, _shopEarningsCache.dailyStats || [])
	replaceArrayItems(shopEarningsMonthlyStats, _shopEarningsCache.monthlyStats || [])
	replaceArrayItems(shopEarningsPlatformRules, _shopEarningsCache.platformRules || [])
	return _shopEarningsCache
}

export function ensureShopEarningsLoaded() {
	if (USE_MOCK) return Promise.resolve(shopEarningsSummary)
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopEarningsLoading) return _shopEarningsLoading
	_shopEarningsLoading = fetchShopEarningsFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop earnings:', e?.message || e)
			return null
		})
		.finally(() => {
			_shopEarningsLoading = null
		})
	return _shopEarningsLoading
}

async function fetchShopEarningsTransactionsFromApi() {
	const res = await get('/shop/earnings/transactions', {
		page: 1,
		limit: DEFAULT_PAGE_SIZE
	})
	const pageVo = unwrapSoulmate(res, '收支明细加载失败')
	const mapped = (pageVo?.list || []).map(mapShopEarningTransactionVo)
	_shopEarningsTxCache = mapped
	replaceArrayItems(shopEarningsTransactionList, mapped)
	return mapped
}

export function ensureShopEarningsTransactionsLoaded() {
	if (USE_MOCK) return Promise.resolve(shopEarningsTransactionList)
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopEarningsTxLoading) return _shopEarningsTxLoading
	_shopEarningsTxLoading = fetchShopEarningsTransactionsFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop earnings tx:', e?.message || e)
			return null
		})
		.finally(() => {
			_shopEarningsTxLoading = null
		})
	return _shopEarningsTxLoading
}

/**
 * GET /shop/earnings/rank — 店员收益排行榜
 * @param {{ periodType?: string, date?: string, limit?: number }} params
 */
export async function fetchShopEarningsRank(params = {}) {
	const periodType = params.periodType || 'day'
	const date = params.date || undefined
	const limit = params.limit || 50
	if (USE_MOCK) {
		return buildMockEarningsRank(periodType, date)
	}
	if (!hasAuthToken() || !hasShopAccess()) {
		throw new Error('无店员权限')
	}
	const res = await get('/shop/earnings/rank', {
		periodType,
		date,
		limit
	})
	return unwrapSoulmate(res, '收益排行榜加载失败') || {
		periodType,
		date: date || '',
		periodLabel: '',
		total: 0,
		list: [],
		mine: null
	}
}

function buildMockEarningsRank(periodType, date) {
	const names = ['星辰', '晚风', '沐沐', '晴天', '南风', '青柠', '月影', '小鹿']
	const list = names.map((name, idx) => ({
		rank: idx + 1,
		staffNo: `S${1000 + idx}`,
		name,
		avatar: LOGO,
		badge: idx === 0 ? '钻石' : idx < 3 ? '金牌' : '银牌',
		earnings: (8888.8 - idx * 666.6).toFixed(1).replace(/\B(?=(\d{3})+(?!\d))/g, ','),
		isMe: idx === 2
	}))
	return {
		periodType: periodType || 'day',
		date: date || '',
		periodLabel: periodType === 'year' ? '本年' : periodType === 'month' ? '本月' : '今日',
		total: list.length,
		list,
		mine: list[2]
	}
}

function mapShopProfileVoToSettings(vo = {}) {
	return {
		avatar: vo.avatar || LOGO,
		nickname: vo.nickname || shopProfileSettingsDefaults.nickname,
		signature: vo.signature || shopProfileSettingsDefaults.signature,
		tags: Array.isArray(vo.tags) && vo.tags.length ? [...vo.tags] : [...shopProfileSettingsDefaults.tags],
		region: vo.region || shopProfileRegionOptions[0] || '',
		horoscope: vo.horoscope || shopProfileSettingsDefaults.horoscope,
		media: normalizeShopProfileMedia(vo.media)
	}
}

async function fetchShopProfileFromApi() {
	const res = await get('/shop/profile')
	const mapped = mapShopProfileVoToSettings(unwrapSoulmate(res, '店员资料加载失败'))
	_shopProfileCache = mapped
	uni.setStorageSync(SHOP_PROFILE_SETTINGS_KEY, mapped)
	return mapped
}

export function ensureShopProfileLoaded() {
	if (USE_MOCK) return Promise.resolve(getShopProfileSettings())
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopProfileCache) return Promise.resolve(_shopProfileCache)
	if (_shopProfileLoading) return _shopProfileLoading
	_shopProfileLoading = fetchShopProfileFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop profile:', e?.message || e)
			return null
		})
		.finally(() => {
			_shopProfileLoading = null
		})
	return _shopProfileLoading
}

async function putShopProfileToApi(body = {}) {
	const res = await putJson('/shop/profile', body)
	const mapped = mapShopProfileVoToSettings(unwrapSoulmate(res, '资料保存失败'))
	_shopProfileCache = mapped
	uni.setStorageSync(SHOP_PROFILE_SETTINGS_KEY, mapped)
	return mapped
}

function mapShopServiceVo(vo = {}) {
	const prices = Array.isArray(vo.prices) ? vo.prices.map(p => ({
		duration: p.duration || '',
		price: Number(p.price) || 0
	})) : []
	const startPrice = vo.startPrice != null
		? Number(vo.startPrice)
		: (prices.length ? Math.min(...prices.map(p => p.price)) : Number(vo.price) || 0)
	const priceSummary = prices.length
		? prices.map(p => `${p.duration}¥${p.price}`).join(' / ')
		: (startPrice ? `¥${startPrice}起` : '')
	return {
		id: vo.id,
		serviceKey: vo.serviceKey || '',
		name: vo.name || '',
		iconUrl: vo.iconUrl || '',
		price: startPrice,
		startPrice,
		prices,
		priceSummary,
		duration: prices[0]?.duration || vo.duration || '',
		enabled: vo.enabled != null ? !!vo.enabled : true
	}
}

async function fetchShopServicesFromApi() {
	const res = await get('/shop/services')
	const list = unwrapSoulmate(res, '服务项目加载失败')
	const mapped = (Array.isArray(list) ? list : []).map(mapShopServiceVo)
	_shopServiceListCache = mapped
	uni.setStorageSync(SHOP_SERVICE_LIST_KEY, mapped)
	return mapped
}

export function ensureShopServiceListLoaded(force = false) {
	if (USE_MOCK) return Promise.resolve(getShopServiceList())
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (!force && _shopServiceListCache) return Promise.resolve(_shopServiceListCache)
	if (_shopServiceListLoading) return _shopServiceListLoading
	_shopServiceListLoading = fetchShopServicesFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] shop services:', e?.message || e)
			uni.showToast({
				title: e?.message || '服务项目加载失败',
				icon: 'none'
			})
			return null
		})
		.finally(() => {
			_shopServiceListLoading = null
		})
	return _shopServiceListLoading
}

async function syncShopServiceMutation(action, detail = {}) {
	if (action === 'toggle') {
		await putJson(`/shop/services/${encodeURIComponent(detail.id)}/toggle`, {
			enabled: !!detail.enabled
		}).then(res => unwrapSoulmate(res, '服务开关更新失败'))
		return
	}
	throw new Error('店员端仅支持开关服务，不可新增或改价')
}

/** POST /shop/withdraw — 提现申请 */
export function submitShopWithdraw(payload = {}) {
	const amount = parseFloat(String(payload.amount || '').replace(/,/g, ''))
	const channel = payload.channel || 'wechat'
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		return postJson('/shop/withdraw', {
			amount,
			channel,
			account: payload.account || ''
		}).then(res => {
			const data = unwrapSoulmate(res, '提现失败')
			_shopEarningsCache = null
			_shopEarningsTxCache = null
			_shopWithdrawMetaCache = null
			ensureShopEarningsLoaded()
			ensureShopEarningsTransactionsLoaded()
			prefetchShopWithdrawMeta().catch(() => null)
			return data
		})
	}
	const feeRate = Number(_shopWithdrawMetaCache?.feeRate) || 0.01
	let fee = Math.round(amount * feeRate * 100) / 100
	if (fee < 0.01 && amount > 0) fee = 0.01
	return Promise.resolve({
		amount: amount.toFixed(2),
		fee: fee.toFixed(2),
		actual: Math.max(amount - fee, 0).toFixed(2),
		channel,
		status: 'pending',
		message: '提现申请已提交，预计三天内到账'
	})
}

let _shopWithdrawMetaCache = null
let _shopWithdrawMetaLoading = null

function mapShopWithdrawMeta(vo = {}) {
	return {
		withdrawable: vo.withdrawable || '0.00',
		feeRate: String(vo.feeRate != null ? vo.feeRate : '0.01'),
		dailyLimit: Number(vo.dailyLimit) > 0 ? Number(vo.dailyLimit) : 1,
		todayCount: Number(vo.todayCount) || 0,
		wxImg: vo.wxImg || '',
		alipayName: vo.alipayName || '',
		alipayPhone: vo.alipayPhone || '',
		rules: Array.isArray(vo.rules) && vo.rules.length ? vo.rules.slice() : shopWithdrawRules.slice()
	}
}

/** GET /shop/withdraw/meta */
export function prefetchShopWithdrawMeta() {
	if (USE_MOCK) {
		const mock = mapShopWithdrawMeta({
			withdrawable: String(getShopWithdrawableAmount()),
			feeRate: '0.01',
			dailyLimit: 1,
			todayCount: 0,
			wxImg: '',
			alipayName: '',
			alipayPhone: '',
			rules: shopWithdrawRules
		})
		_shopWithdrawMetaCache = mock
		return Promise.resolve(mock)
	}
	if (!hasAuthToken() || !hasShopAccess()) return Promise.resolve(null)
	if (_shopWithdrawMetaLoading) return _shopWithdrawMetaLoading
	_shopWithdrawMetaLoading = get('/shop/withdraw/meta', {}).then(res => {
		const data = unwrapSoulmate(res, '提现信息加载失败')
		_shopWithdrawMetaCache = mapShopWithdrawMeta(data || {})
		return _shopWithdrawMetaCache
	}).catch(() => null).finally(() => {
		_shopWithdrawMetaLoading = null
	})
	return _shopWithdrawMetaLoading
}

export function getShopWithdrawMeta() {
	if (_shopWithdrawMetaCache) return { ..._shopWithdrawMetaCache }
	return mapShopWithdrawMeta({})
}

/** PUT /shop/withdraw/account/wechat */
export function saveShopWithdrawWechat(wxImg) {
	if (USE_MOCK) {
		_shopWithdrawMetaCache = {
			...getShopWithdrawMeta(),
			wxImg: String(wxImg || '')
		}
		return Promise.resolve(_shopWithdrawMetaCache)
	}
	return putJson('/shop/withdraw/account/wechat', { wxImg }).then(res => {
		_shopWithdrawMetaCache = mapShopWithdrawMeta(unwrapSoulmate(res, '保存微信收款码失败'))
		return _shopWithdrawMetaCache
	})
}

/** PUT /shop/withdraw/account/alipay */
export function saveShopWithdrawAlipay({ name, phone } = {}) {
	if (USE_MOCK) {
		_shopWithdrawMetaCache = {
			...getShopWithdrawMeta(),
			alipayName: String(name || ''),
			alipayPhone: String(phone || '')
		}
		return Promise.resolve(_shopWithdrawMetaCache)
	}
	return putJson('/shop/withdraw/account/alipay', { name, phone }).then(res => {
		_shopWithdrawMetaCache = mapShopWithdrawMeta(unwrapSoulmate(res, '保存支付宝账号失败'))
		return _shopWithdrawMetaCache
	})
}

/** 可提现余额（元） */
export function getShopWithdrawableAmount() {
	if (!USE_MOCK && _shopEarningsCache?.withdrawable) {
		return parseFloat(String(_shopEarningsCache.withdrawable).replace(/,/g, '')) || 0
	}
	ensureShopEarningsLoaded()
	const text = shopEarningsSummary.withdrawable || '0'
	return parseFloat(String(text).replace(/,/g, '')) || 0
}

export function getShopEarningsSummary() {
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		ensureShopEarningsLoaded()
		ensureShopEarningsTransactionsLoaded()
		if (_shopEarningsCache) {
			return {
				withdrawable: _shopEarningsCache.withdrawable || '0.00',
				totalAssets: _shopEarningsCache.totalAssets || '0.00',
				pending: _shopEarningsCache.pending || '0.00'
			}
		}
		return {
			withdrawable: '0.00',
			totalAssets: '0.00',
			pending: '0.00'
		}
	}
	return {
		...shopEarningsSummary
	}
}

export function getShopEarningsTransactions() {
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		ensureShopEarningsTransactionsLoaded()
		if (Array.isArray(_shopEarningsTxCache)) {
			return _shopEarningsTxCache.map(item => ({
				...item
			}))
		}
		return []
	}
	return shopEarningsTransactionList.map(item => ({
		...item
	}))
}

export function getShopEarningsDailyStats() {
	if (!USE_MOCK) {
		if (_shopEarningsCache?.dailyStats) {
			return _shopEarningsCache.dailyStats.map(item => ({
				...item
			}))
		}
		return []
	}
	return shopEarningsDailyStats.map(item => ({
		...item
	}))
}

export function getShopEarningsMonthlyStats() {
	if (!USE_MOCK) {
		if (_shopEarningsCache?.monthlyStats) {
			return _shopEarningsCache.monthlyStats.map(item => ({
				...item
			}))
		}
		return []
	}
	return shopEarningsMonthlyStats.map(item => ({
		...item
	}))
}

function mergeOrderVoToDetail(orderVo = {}, draft = {}, base = userOrderDefault) {
	const status = orderVo.status || 'pending'
	const isBlindbox = (draft.type || orderVo.orderType) === 'blindbox'
	return {
		...mergeOrderDraftToDetail(draft, base),
		id: orderVo.orderId || orderVo.orderNo || draft.id || draft.orderNo,
		orderNo: orderVo.orderNo || draft.orderNo,
		status,
		statusText: orderVo.statusText || ORDER_STATUS_TEXT[status] || '待接单',
		title: isBlindbox ?
			`心动盲盒 - ${ORDER_STATUS_TEXT[status] || '待接单'}` :
			`${draft.service || draft.serviceLabel || '指定服务'} - ${ORDER_STATUS_TEXT[status] || '待接单'}`,
		amount: String(orderVo.amount ?? draft.total ?? base.amount),
		staffId: orderVo.staffId || draft.staffId || base.staffId,
		staffName: orderVo.staffDisplayName || orderVo.staffName || draft.staffDisplayName || base.staffName,
		payType: orderVo.payType || draft.payType || base.payType,
		payInfo: orderVo.payInfo || orderVo.payParams || null,
		payParams: orderVo.payParams || orderVo.payInfo || null
	}
}

function cacheStaffDetail(profile) {
	if (!profile?.id) return
	_staffDetailCache[profile.id] = {
		...profile
	}
	staffDetailProfiles[profile.id] = {
		...profile
	}
}

/** 只读筛选条件，不触发任何网络请求（避免与 fetch 形成重试环） */
function readStaffFilter() {
	try {
		const raw = uni.getStorageSync(STAFF_FILTER_KEY)
		if (raw && typeof raw === 'object') {
			return {
				...defaultStaffFilter(),
				...raw
			}
		}
	} catch (e) {
		/* ignore */
	}
	return defaultStaffFilter()
}

async function fetchStaffListFromApi(filter = null, page = 1, limit = DEFAULT_PAGE_SIZE, keyword = '') {
	const activeFilter = filter || readStaffFilter()
	const params = {
		page,
		limit
	}
	if (activeFilter.gender === 'male') params.gender = 'male'
	if (activeFilter.gender === 'female') params.gender = 'female'
	if (activeFilter.zodiac && activeFilter.zodiac !== 'all') params.zodiac = activeFilter.zodiac
	if (activeFilter.region && activeFilter.region !== 'all') params.region = activeFilter.region
	if (activeFilter.service && activeFilter.service !== 'all') params.service = activeFilter.service
	if (activeFilter.onlineOnly) params.onlineOnly = true
	if (keyword) params.keyword = String(keyword).trim()

	const res = await get('/staffs', params)
	const pageVo = unwrapSoulmate(res, '店员列表加载失败') || {}
	const mapped = (pageVo.list || []).map(mapStaffListVo)
	if (page <= 1) {
		replaceArrayItems(staffList, mapped)
	} else {
		const exist = new Set(staffList.map(s => s.id))
		mapped.forEach(item => {
			if (!exist.has(item.id)) staffList.push(item)
		})
	}
	return parsePageResult({
		...pageVo,
		list: mapped
	}, page, limit)
}

function ensureStaffListLoaded() {
	if (USE_MOCK) return Promise.resolve(staffList)
	if (_staffListLoading) return _staffListLoading
	if (_staffListFailAt && Date.now() - _staffListFailAt < STAFF_LIST_RETRY_COOLDOWN_MS) {
		return Promise.resolve(staffList)
	}
	_staffListLoading = fetchStaffListFromApi(null, 1, DEFAULT_PAGE_SIZE)
		.then((mapped) => {
			_staffListFailAt = 0
			return mapped?.list || staffList
		})
		.catch((e) => {
			_staffListFailAt = Date.now()
			console.warn('[soulmate-api-adapter] staff list:', e?.message || e)
			return staffList
		})
		.finally(() => {
			_staffListLoading = null
		})
	return _staffListLoading
}

/** 选人页分页：reset=true 重新拉第 1 页 */
export async function fetchStaffListPage({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	keyword = '',
	filter = null,
	reset = false
} = {}) {
	if (USE_MOCK) {
		const all = applyStaffListFilter(staffList, filter || readStaffFilter(), keyword)
		const start = (page - 1) * limit
		const slice = all.slice(start, start + limit)
		return parsePageResult({
			list: slice,
			total: all.length,
			page,
			limit
		}, page, limit)
	}
	const curPage = reset ? 1 : page
	return fetchStaffListFromApi(filter, curPage, limit, keyword)
}

async function fetchStaffRankFromApi(rankType = 'female') {
	const res = await get('/staffs/rank', {
		rankType
	})
	const list = unwrapSoulmate(res, '排行榜加载失败') || []
	const mapped = list.map(item => ({
		rank: item.rank,
		id: item.id,
		name: item.name,
		avatar: item.avatar || LOGO
	}))
	const target = rankType === 'male' ? rankPodiumMale : rankPodium
	replaceArrayItems(target, mapped)
	return mapped
}

function ensureStaffRankLoaded(rankType = 'female') {
	if (USE_MOCK) return Promise.resolve()
	const key = rankType === 'male' ? 'male' : 'female'
	if (_staffRankLoading[key]) return _staffRankLoading[key]
	_staffRankLoading[key] = fetchStaffRankFromApi(key)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] staff rank:', e?.message || e)
		})
		.finally(() => {
			_staffRankLoading[key] = null
		})
	return _staffRankLoading[key]
}

async function fetchStaffDetailFromApi(staffId) {
	if (!staffId) return null
	const res = await get(`/staffs/${encodeURIComponent(staffId)}`, {})
	const vo = unwrapSoulmate(res, '店员详情加载失败')
	const mapped = mapStaffDetailVo(vo)
	cacheStaffDetail(mapped)
	return mapped
}

function ensureStaffDetailLoaded(staffId, { force = false } = {}) {
	if (USE_MOCK || !staffId) return Promise.resolve(null)
	if (!force && _staffDetailCache[staffId]) return Promise.resolve(_staffDetailCache[staffId])
	return fetchStaffDetailFromApi(staffId).catch((e) => {
		console.warn('[soulmate-api-adapter] staff detail:', e?.message || e)
		return _staffDetailCache[staffId] || null
	})
}

async function fetchFavoriteListFromApi(page = 1, limit = DEFAULT_PAGE_SIZE) {
	if (!hasAuthToken()) {
		const all = getFavoriteListMockLocal()
		const start = (page - 1) * limit
		const slice = all.slice(start, start + limit)
		return parsePageResult({
			list: slice,
			total: all.length,
			page,
			limit
		}, page, limit)
	}
	const res = await get('/favorites', {
		page,
		limit
	})
	const pageVo = unwrapSoulmate(res, '收藏列表加载失败') || {}
	const mapped = (pageVo.list || []).map(mapFavoriteVo)
	if (page <= 1) {
		_favoriteListCache = mapped
		saveFavoriteList(mapped)
	} else {
		const exist = new Set((_favoriteListCache || []).map(i => i.staffId || i.id))
		const merged = [...(_favoriteListCache || [])]
		mapped.forEach(item => {
			const key = item.staffId || item.id
			if (!exist.has(key)) merged.push(item)
		})
		_favoriteListCache = merged
		saveFavoriteList(merged)
	}
	return parsePageResult({
		...pageVo,
		list: mapped
	}, page, limit)
}

function getFavoriteListMockLocal() {
	try {
		const raw = uni.getStorageSync(FAVORITE_LIST_KEY)
		if (Array.isArray(raw)) {
			return raw.map(cloneFavoriteItem)
		}
	} catch {
		/* ignore */
	}
	if (!USE_MOCK) return []
	return favoriteListInitial.map(cloneFavoriteItem)
}

function ensureFavoriteListLoaded() {
	if (USE_MOCK) return Promise.resolve(getFavoriteListMockLocal())
	if (!hasAuthToken()) return Promise.resolve([])
	if (_favoriteListLoading) return _favoriteListLoading
	_favoriteListLoading = fetchFavoriteListFromApi(1, DEFAULT_PAGE_SIZE)
		.then((pageResult) => pageResult?.list || [])
		.catch((e) => {
			console.warn('[soulmate-api-adapter] favorites:', e?.message || e)
			return []
		})
		.finally(() => {
			_favoriteListLoading = null
		})
	return _favoriteListLoading
}

/** 收藏列表分页 */
export async function fetchFavoriteListPage({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (USE_MOCK) {
		const all = getFavoriteListMockLocal()
		const start = (curPage - 1) * limit
		const slice = all.slice(start, start + limit)
		return parsePageResult({
			list: slice,
			total: all.length,
			page: curPage,
			limit
		}, curPage, limit)
	}
	return fetchFavoriteListFromApi(curPage, limit)
}

async function fetchOrdersFromApi(page = 1, limit = DEFAULT_PAGE_SIZE, status = '') {
	if (!hasAuthToken()) {
		return parsePageResult({
			list: [],
			total: 0,
			page,
			limit
		}, page, limit)
	}
	const params = {
		page,
		limit
	}
	if (status && status !== 'all') params.status = status
	const res = await get('/orders', params)
	const pageVo = unwrapSoulmate(res, '订单列表加载失败') || {}
	// 用户「我的订单」只展示服务订单，排除打赏/表白礼物
	const mapped = (pageVo.list || [])
		.map(mapOrderListItemVo)
		.filter((o) => o.type !== 'tip' && o.type !== 'confessionGift')
	if (page <= 1) {
		_orderListCache = mapped
	} else {
		const exist = new Set((_orderListCache || []).map(i => i.orderNo || i.id))
		const merged = [...(_orderListCache || [])]
		mapped.forEach(item => {
			const key = item.orderNo || item.id
			if (!exist.has(key)) merged.push(item)
		})
		_orderListCache = merged
	}
	mapped.forEach(item => {
		_orderDetailCache[item.orderNo] = mapOrderDetailVo({
			...item,
			serviceType: item.service,
			amount: item.price,
			orderTime: item.completeTime || userOrderDefault.orderTime
		})
	})
	return parsePageResult({
		...pageVo,
		list: mapped
	}, page, limit)
}

function ensureOrdersLoaded() {
	if (USE_MOCK) return Promise.resolve(null)
	if (!hasAuthToken()) return Promise.resolve(null)
	if (_orderListLoading) return _orderListLoading
	_orderListLoading = fetchOrdersFromApi(1, DEFAULT_PAGE_SIZE)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] orders:', e?.message || e)
			return null
		})
		.finally(() => {
			_orderListLoading = null
		})
	return _orderListLoading
}

/** 用户订单分页（可按 status 筛选） */
export async function fetchUserOrderListPage({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	status = 'all',
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (USE_MOCK) {
		const all = createUserOrderList()
		const filtered = !status || status === 'all' ? all : all.filter(o => o.status === status)
		const start = (curPage - 1) * limit
		const slice = filtered.slice(start, start + limit)
		return parsePageResult({
			list: slice,
			total: filtered.length,
			page: curPage,
			limit
		}, curPage, limit)
	}
	return fetchOrdersFromApi(curPage, limit, status)
}

async function fetchOrderDetailFromApi(orderKey) {
	if (!hasAuthToken() || !orderKey) return null
	const res = await get(`/orders/${encodeURIComponent(orderKey)}`, {})
	const vo = unwrapSoulmate(res, '订单详情加载失败')
	return mapOrderDetailVo(vo)
}

/** 用户订单详情：每次进入都重新拉接口 */
export async function loadUserOrderDetail(id) {
	if (!id) return null
	if (USE_MOCK) return getUserOrderById(id)
	if (!hasAuthToken()) throw new Error('未登录')
	return fetchOrderDetailFromApi(String(id))
}

async function fetchWalletFromApi() {
	if (!hasAuthToken()) return null
	const res = await get('/wallet', {})
	const vo = unwrapSoulmate(res, '钱包加载失败')
	_walletOverviewCache = vo
	if (vo?.coinBalance != null) {
		setWalletBalance(vo.coinBalance)
	}
	if (Array.isArray(vo?.rechargeOptions) && vo.rechargeOptions.length) {
		replaceArrayItems(walletRechargeOptions, vo.rechargeOptions.map(opt => ({
			payClassifyId: opt.payClassifyId ?? opt.id ?? null,
			coins: opt.coins ?? opt.coin ?? 0,
			price: opt.price ?? opt.coins ?? 0,
			giveCoins: opt.giveCoins ?? 0
		})))
	}
	return vo
}

export function ensureWalletLoaded() {
	if (USE_MOCK) return Promise.resolve(null)
	if (!hasAuthToken()) return Promise.resolve(null)
	return fetchWalletFromApi().catch((e) => {
		console.warn('[soulmate-api-adapter] wallet:', e?.message || e)
		return null
	})
}

/** 刷新钱包余额与档位（支付回调后调用） */
export function refreshWalletOverview() {
	return fetchWalletFromApi()
}

async function fetchWalletTransactionsFromApi(page = 1, limit = DEFAULT_PAGE_SIZE, direction = '') {
	if (!hasAuthToken()) {
		const all = walletTransactionsSeed.map(t => ({
			...t
		}))
		const start = (page - 1) * limit
		return parsePageResult({
			list: all.slice(start, start + limit),
			total: all.length,
			page,
			limit
		}, page, limit)
	}
	const params = {
		page,
		limit
	}
	if (direction) params.direction = direction
	const res = await get('/wallet/transactions', params)
	const pageVo = unwrapSoulmate(res, '流水加载失败') || {}
	const mapped = (pageVo.list || []).map(mapWalletTransactionVo)
	if (page <= 1) {
		_walletTxCache = mapped
		uni.setStorageSync(WALLET_TX_KEY, mapped)
	} else {
		const exist = new Set((_walletTxCache || []).map(i => i.id))
		const merged = [...(_walletTxCache || [])]
		mapped.forEach(item => {
			if (!exist.has(item.id)) merged.push(item)
		})
		_walletTxCache = merged
		uni.setStorageSync(WALLET_TX_KEY, merged)
	}
	return parsePageResult({
		...pageVo,
		list: mapped
	}, page, limit)
}

function ensureWalletTransactionsLoaded() {
	if (USE_MOCK) return Promise.resolve(null)
	if (!hasAuthToken()) return Promise.resolve(null)
	if (_walletTxLoading) return _walletTxLoading
	_walletTxLoading = fetchWalletTransactionsFromApi(1, DEFAULT_PAGE_SIZE)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] wallet tx:', e?.message || e)
			return null
		})
		.finally(() => {
			_walletTxLoading = null
		})
	return _walletTxLoading
}

/** 钱包流水分页；direction: income|expense|'' */
export async function fetchWalletTransactionsPage({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	direction = '',
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (USE_MOCK) {
		let all = getWalletTransactions()
		if (direction === 'income') all = all.filter(t => t.coins > 0)
		if (direction === 'expense') all = all.filter(t => t.coins < 0)
		const start = (curPage - 1) * limit
		return parsePageResult({
			list: all.slice(start, start + limit),
			total: all.length,
			page: curPage,
			limit
		}, curPage, limit)
	}
	return fetchWalletTransactionsFromApi(curPage, limit, direction)
}

/**
 * 兼容旧调用：不再整包预拉。
 * 各业务页应在 onShow 里按需调用 loadXxx / ensureXxx。
 */
export function prefetchSoulmateCommerceData() {
	return Promise.resolve()
}

/** 选人页榜单预拉（列表改为分页按需加载） */
export function loadStaffPageData(rankType = 'female') {
	if (USE_MOCK) return Promise.resolve()
	return ensureStaffRankLoaded(rankType).catch(() => null)
}

/** @deprecated 请改用页面按需加载；保留空实现避免旧引用报错 */
export function prefetchMessageChatEvaluationData() {
	return Promise.resolve()
}

function readAuthStorageRaw() {
	try {
		const raw = uni.getStorageSync(AUTH_STORAGE_KEY)
		return raw && typeof raw === 'object' ? raw : null
	} catch {
		return null
	}
}

function writeAuthStorageRaw(state) {
	uni.setStorageSync(AUTH_STORAGE_KEY, state)
	if (state?.token) {
		uni.setStorageSync('token', state.token)
		uni.setStorageSync('phone', state.phone || '')
		uni.setStorageSync('userId', state.userProfile?.userId || '')
	} else {
		uni.removeStorageSync('token')
		uni.removeStorageSync('phone')
		uni.removeStorageSync('userId')
	}
}

/** 将 LoginResponse / UserMeVO 映射为页面使用的 userProfile 结构 */
function mapUserMeToProfile(userMe = {}, phone = '') {
	const coinBalance = Number(userMe.coinBalance ?? 0)
	return {
		...userProfileMock,
		userId: userMe.userId || userProfileMock.userId,
		nickname: userMe.nickname || userProfileMock.nickname,
		avatar: userMe.avatar || LOGO,
		phone: userMe.phone || phone,
		coinBalance,
		staffApplicationStatus: userMe.staffApplicationStatus || null
	}
}

function mapShopProfileVo(shopProfile) {
	if (!shopProfile) return null
	return {
		...shopWorkbenchProfile,
		name: shopProfile.name || shopWorkbenchProfile.name,
		avatar: shopProfile.avatar || LOGO,
		signature: shopProfile.signature || shopWorkbenchProfile.signature,
		staffId: shopProfile.staffId || ''
	}
}

/** 登录响应 → auth storage 结构（供 auth.js 持久化） */
export function mapLoginResponseToAuthState(loginData, phone = '') {
	const user = loginData?.user || {}
	const shopProfileVo = loginData?.shopProfile || user.shopProfile || null
	const userProfile = mapUserMeToProfile(user, phone)
	if (userProfile.coinBalance != null) {
		setWalletBalance(userProfile.coinBalance)
	}
	return {
		loggedIn: true,
		role: 'user',
		token: loginData?.token || '',
		phone: userProfile.phone || phone,
		shopAccess: !!user.hasShopAccess,
		userProfile,
		shopProfile: mapShopProfileVo(shopProfileVo),
		lastLoginAt: new Date().toISOString()
	}
}

/** POST /auth/sms/send — 发送短信验证码 */
export function sendSmsCode(phone) {
	return withMockFallback(
		() => postJson('/auth/sms/send', {
			phone: String(phone || '').trim()
		}).then(res => unwrapSoulmate(res, '验证码发送失败')),
		() => ({
			phone: String(phone || '').trim(),
			sent: true,
			devCode: '123456'
		})
	)
}

/** POST /auth/sms/login — 短信验证码登录 */
export function smsLogin({
	phone,
	code,
	openId = '',
	inviterCode = ''
}) {
	const invite = inviterCode || uni.getStorageSync('pendingInviterCode') || ''
	return withMockFallback(
		() => postJson('/auth/sms/login', {
			phone: String(phone || '').trim(),
			code: String(code || '').trim(),
			openId: openId || uni.getStorageSync('openId') || '',
			platform: 'soulmate',
			inviterCode: invite
		}).then(res => {
			const data = unwrapSoulmate(res, '登录失败')
			if (invite) {
				try { uni.removeStorageSync('pendingInviterCode') } catch (e) { /* ignore */ }
			}
			return mapLoginResponseToAuthState(data, phone)
		}),
		() => mapLoginResponseToAuthState({
			token: `mock_user_${Date.now()}`,
			user: mapUserMeToProfile({
				phone,
				userId: `U${String(phone).slice(-6)}`,
				nickname: `心动用户${String(phone).slice(-4)}`,
				coinBalance: confessionCoinBalance,
				hasShopAccess: String(phone).trim() === DEFAULT_APPROVED_STAFF_PHONE
			}, phone),
			shopProfile: String(phone).trim() === DEFAULT_APPROVED_STAFF_PHONE ? mapShopProfileVo({
				staffId: 's2',
				name: shopWorkbenchProfile.name,
				avatar: LOGO,
				signature: shopWorkbenchProfile.signature
			}) : null
		}, phone)
	)
}

/** POST /auth/wechat-mini/login — 微信小程序登录 */
export function wechatMiniLogin(body = {}) {
	const invite = body.inviterCode || uni.getStorageSync('pendingInviterCode') || ''
	return withMockFallback(
		() => postJson('/auth/wechat-mini/login', {
			loginCode: body.loginCode || body.code || '',
			phoneCode: body.phoneCode || body.phoneNumberCode || '',
			encryptedData: body.encryptedData || '',
			iv: body.iv || '',
			phone: body.phone || '',
			smsCode: body.smsCode || '',
			platform: body.platform || 'mp-weixin',
			inviterCode: invite
		}).then(res => {
			const data = unwrapSoulmate(res, '微信登录失败')
			if (invite) {
				try { uni.removeStorageSync('pendingInviterCode') } catch (e) { /* ignore */ }
			}
			return mapLoginResponseToAuthState(data, body.phone || data?.user?.phone || '')
		}),
		() => {
			const phone = body.phone || DEFAULT_APPROVED_STAFF_PHONE
			return mapLoginResponseToAuthState({
				token: `mock_wx_${Date.now()}`,
				user: mapUserMeToProfile({
					phone,
					hasShopAccess: false
				}, phone)
			}, phone)
		}
	)
}

/** POST /auth/logout — 退出登录 */
export function logoutSession() {
	return withMockFallback(
		() => postJson('/auth/logout', {}).then(res => unwrapSoulmate(res, '退出失败')),
		() => null
	)
}

/** GET /auth/me — 刷新当前用户聚合资料（含余额、店员权限、申请状态） */
export function fetchCurrentUser() {
	return withMockFallback(
		() => get('/auth/me', {}).then(res => {
			const userMe = unwrapSoulmate(res, '获取用户资料失败')
			uni.setStorageSync(PROFILE_ME_CACHE_KEY, userMe)
			const raw = readAuthStorageRaw()
			if (raw?.loggedIn && raw.token) {
				const next = {
					...raw,
					phone: userMe.phone || raw.phone,
					shopAccess: !!userMe.hasShopAccess,
					userProfile: mapUserMeToProfile(userMe, raw.phone),
					shopProfile: mapShopProfileVo(userMe.shopProfile)
				}
				writeAuthStorageRaw(next)
				if (userMe.coinBalance != null) {
					setWalletBalance(userMe.coinBalance)
				}
			}
			return mapUserMeToProfile(userMe, raw?.phone || '')
		}),
		() => {
			const raw = readAuthStorageRaw()
			return raw?.userProfile || null
		}
	)
}

/** PUT /user/profile — 更新用户昵称/头像 */
export async function saveUserProfile(payload = {}) {
	const nickname = String(payload.nickname || '').trim()
	if (!nickname) {
		throw new Error('昵称不能为空')
	}
	let avatar = payload.avatar || ''
	if (!USE_MOCK && hasAuthToken()) {
		if (avatar && !isRemoteAssetUrl(avatar)) {
			avatar = await uploadFileToAlioss(avatar)
		}
		const res = await putJson('/user/profile', {
			nickname,
			avatar
		})
		const userMe = unwrapSoulmate(res, '资料保存失败')
		uni.setStorageSync(PROFILE_ME_CACHE_KEY, userMe)
		const raw = readAuthStorageRaw()
		if (raw?.loggedIn && raw.token) {
			const next = {
				...raw,
				phone: userMe.phone || raw.phone,
				shopAccess: !!userMe.hasShopAccess,
				userProfile: mapUserMeToProfile(userMe, raw.phone),
				shopProfile: mapShopProfileVo(userMe.shopProfile)
			}
			writeAuthStorageRaw(next)
			if (userMe.coinBalance != null) {
				setWalletBalance(userMe.coinBalance)
			}
		}
		return mapUserMeToProfile(userMe, raw?.phone || '')
	}
	const raw = readAuthStorageRaw()
	const nextProfile = {
		...(raw?.userProfile || {}),
		nickname,
		avatar: avatar || raw?.userProfile?.avatar || LOGO
	}
	if (raw?.loggedIn) {
		writeAuthStorageRaw({
			...raw,
			userProfile: nextProfile
		})
	}
	return nextProfile
}

/** 同步读取当前用户资料（优先 auth 缓存，登录后由 /auth/me 刷新） */
export function getCurrentUser() {
	const raw = readAuthStorageRaw()
	if (raw?.loggedIn && raw.userProfile) {
		return {
			...raw.userProfile
		}
	}
	try {
		const cached = uni.getStorageSync(PROFILE_ME_CACHE_KEY)
		if (cached && typeof cached === 'object') {
			return mapUserMeToProfile(cached)
		}
	} catch {
		/* ignore */
	}
	return null
}

/** getCurrentUser 别名，供个人中心聚合读取 */
export function getProfile() {
	return getCurrentUser()
}

function mapAgreementVo(vo) {
	if (!vo) return null
	return {
		title: vo.title || agreementDocument.title,
		intro: vo.intro || '',
		htmlContent: vo.htmlContent || '',
		serviceDesc: vo.serviceDesc || agreementDocument.serviceDesc,
		conductRules: Array.isArray(vo.conductRules) ? [...vo.conductRules] : [],
		rechargeCards: Array.isArray(vo.rechargeCards) ? vo.rechargeCards.map((c, idx) => ({
			id: c.id || `rc${idx + 1}`,
			title: c.title,
			desc: c.desc
		})) : [],
		privacyText: vo.privacyText || '',
		updateDate: vo.updateDate || agreementDocument.updateDate,
		pdfFileName: agreementDocument.pdfFileName,
		version: vo.version || agreementDocument.version,
		type: vo.type || 'user'
	}
}

function agreementCacheKey(type = 'user') {
	return `${AGREEMENT_CACHE_KEY}:${normalizeAgreementType(type)}`
}

function normalizeAgreementType(type) {
	const t = String(type || 'user').trim().toLowerCase()
	if (t === 'privacy' || t === 'recharge' || t === 'user') return t
	return 'user'
}

function defaultAgreementByType(type) {
	const t = normalizeAgreementType(type)
	if (t === 'privacy') {
		return {
			title: '隐私协议',
			intro: '我们重视并保护您的个人隐私，请仔细阅读以下内容。',
			htmlContent: `<p>${agreementDocument.privacyText}</p>`,
			serviceDesc: '',
			conductRules: [],
			rechargeCards: [],
			privacyText: agreementDocument.privacyText,
			updateDate: agreementDocument.updateDate,
			version: agreementDocument.version,
			type: t
		}
	}
	if (t === 'recharge') {
		return {
			title: '充值协议',
			intro: '请在充值前仔细阅读以下条款。',
			htmlContent: '<p>充值金币仅用于平台内消费，不支持提现或转赠他人。请根据自身经济能力理性消费。</p>',
			serviceDesc: '充值金币仅用于平台内消费，不支持提现或转赠他人。',
			conductRules: [],
			rechargeCards: [],
			privacyText: '',
			updateDate: agreementDocument.updateDate,
			version: agreementDocument.version,
			type: t
		}
	}
	return {
		...agreementDocument,
		htmlContent: `<p>${agreementDocument.serviceDesc}</p>`,
		conductRules: agreementDocument.conductRules.map(r => r),
		rechargeCards: agreementDocument.rechargeCards.map(c => ({ ...c })),
		type: 'user'
	}
}

/** 后台拉取 GET /common/agreement?type=user|privacy|recharge */
export function prefetchAgreementDocument(type = 'user') {
	const normalized = normalizeAgreementType(type)
	if (USE_MOCK) {
		const local = defaultAgreementByType(normalized)
		uni.setStorageSync(agreementCacheKey(normalized), local)
		return Promise.resolve(local)
	}
	return get('/common/agreement', {
		type: normalized
	}).then(res => {
		const data = unwrapSoulmate(res, '协议加载失败')
		const mapped = mapAgreementVo(data)
		if (mapped) {
			mapped.type = normalized
			uni.setStorageSync(agreementCacheKey(normalized), mapped)
		}
		return mapped
	}).catch((e) => {
		console.warn('[soulmate-api-adapter] agreement fallback:', e?.message || e)
		return defaultAgreementByType(normalized)
	})
}

function readFeedbackCache() {
	try {
		const raw = uni.getStorageSync(FEEDBACK_CACHE_KEY)
		return raw && typeof raw === 'object' ? raw : {}
	} catch {
		return {}
	}
}

/** 后台拉取 GET /feedbacks/latest */
export function prefetchLatestFeedback(from = '') {
	if (USE_MOCK) return Promise.resolve(getLatestFeedback(from))
	const token = uni.getStorageSync('token')
	if (!token) return Promise.resolve(null)
	return get('/feedbacks/latest', from ? {
		from
	} : {}).then(res => {
		const data = unwrapSoulmate(res, '反馈加载失败')
		if (!data) return null
		const cache = readFeedbackCache()
		const key = from || '_all'
		cache[key] = {
			...data
		}
		uni.setStorageSync(FEEDBACK_CACHE_KEY, cache)
		return cache[key]
	}).catch(() => null)
}

/** 登录成功后只刷新当前用户聚合资料；其它业务数据按页面按需加载 */
export function refreshProfileCaches() {
	if (USE_MOCK) return Promise.resolve()
	return fetchCurrentUser().catch(() => null)
}

// 协议等匿名接口改为进入对应页面时再拉，模块加载时不再预拉

// ---------- Soulmate API 适配：表白墙 / 反馈 / 入驻申请 ----------

/** 后端 ConfessionCardVO → 表白墙卡片字段 */
function mapConfessionCardVo(vo = {}) {
	return {
		id: vo.id || vo.confessionNo || '',
		from: vo.from || vo.fromName || '匿名',
		to: vo.to || vo.toName || '',
		fromAvatar: vo.fromAvatar || '',
		toAvatar: vo.toAvatar || '',
		time: vo.time || '',
		status: vo.status || vo.statusText || '对方已收到',
		content: vo.content || '',
		gift: vo.gift || vo.giftName || '',
		giftCat: vo.giftCat || '',
		giftImage: vo.giftImage || vo.giftImg || '',
		price: vo.price != null ? String(vo.price) : '0'
	}
}

/** 草稿 → 列表卡片 */
function buildConfessionCardFromDraft(draft, apiResult) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	const time = apiResult?.time ||
		`${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
	const target = confessionPublishTargets.find(t => t.id === draft.targetId || t.name === draft.to)
		|| staffList.find(s => s.id === draft.targetId || s.name === draft.to)
	const gift = confessionGifts.find(g => g.name === draft.gift || g.id === draft.giftId)
	return {
		id: apiResult?.confessionNo || apiResult?.id || `c${Date.now()}`,
		from: draft.from || '我',
		to: draft.to || '沐沐',
		fromAvatar: apiResult?.fromAvatar || draft.fromAvatar || '',
		toAvatar: apiResult?.toAvatar || draft.toAvatar || target?.avatar || '',
		time,
		status: apiResult?.statusText || '对方已收到',
		content: draft.content,
		gift: draft.gift,
		giftCat: draft.giftCat,
		giftImage: apiResult?.giftImage || draft.giftImage || gift?.image || gift?.giftImg || '',
		price: draft.price
	}
}

function resolveConfessionTargetStaffId(draft = {}) {
	const byTarget = confessionPublishTargets.find(t => t.id === draft.targetId)
	if (byTarget?.staffId) return byTarget.staffId
	const byName = confessionPublishTargets.find(t => t.name === draft.to)
	if (byName?.staffId) return byName.staffId
	const fromStaff = staffList.find(s => s.name === draft.to || s.id === draft.targetId)
	if (fromStaff?.id) return fromStaff.id
	return draft.targetStaffId || draft.staffId || draft.targetId || ''
}

function resolveConfessionGiftId(draft = {}) {
	if (draft.giftId) return draft.giftId
	const byName = confessionGifts.find(g => g.name === draft.gift)
	return byName?.id || ''
}

function buildCreateConfessionBody(draft = {}) {
	return {
		targetStaffId: resolveConfessionTargetStaffId(draft),
		giftId: resolveConfessionGiftId(draft),
		content: (draft.content || '').trim(),
		anonymous: !!draft.anonymous,
		payType: draft.payType || 'coin',
		client: draft.client || ''
	}
}

async function fetchConfessionsFromApi(page = 1, limit = DEFAULT_PAGE_SIZE) {
	const res = await get('/confessions', {
		page,
		limit
	})
	const pageVo = unwrapSoulmate(res, '表白墙加载失败') || {}
	const mapped = (pageVo.list || []).map(mapConfessionCardVo)
	if (page <= 1) {
		_confessionListCache = mapped
		replaceArrayItems(confessionCards, mapped)
	} else {
		const exist = new Set((_confessionListCache || []).map(c => c.id))
		const merged = [...(_confessionListCache || [])]
		mapped.forEach(item => {
			if (!exist.has(item.id)) merged.push(item)
		})
		_confessionListCache = merged
		replaceArrayItems(confessionCards, merged)
	}
	return parsePageResult({
		...pageVo,
		list: mapped
	}, page, limit)
}

function ensureConfessionsLoaded() {
	if (USE_MOCK) return Promise.resolve(confessionCards)
	if (_confessionListLoading) return _confessionListLoading
	_confessionListLoading = fetchConfessionsFromApi(1, DEFAULT_PAGE_SIZE)
		.then((pageResult) => pageResult?.list || [])
		.catch((e) => {
			console.warn('[soulmate-api-adapter] confessions:', e?.message || e)
			return _confessionListCache || []
		})
		.finally(() => {
			_confessionListLoading = null
		})
	return _confessionListLoading
}

/** 表白墙分页 */
export async function fetchConfessionListPage({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (USE_MOCK) {
		const all = confessionCards.map(c => ({
			...c
		}))
		const start = (curPage - 1) * limit
		return parsePageResult({
			list: all.slice(start, start + limit),
			total: all.length,
			page: curPage,
			limit
		}, curPage, limit)
	}
	return fetchConfessionsFromApi(curPage, limit)
}

/** 我发出的表白 */
export async function fetchMyConfessions({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (USE_MOCK) {
		const all = confessionCards.map(c => ({ ...c }))
		const start = (curPage - 1) * limit
		return parsePageResult({
			list: all.slice(start, start + limit),
			total: all.length,
			page: curPage,
			limit
		}, curPage, limit)
	}
	const res = await get('/confessions/mine', { page: curPage, limit })
	const pageVo = unwrapSoulmate(res, '我的表白加载失败') || {}
	const mapped = (pageVo.list || []).map(mapConfessionCardVo)
	return parsePageResult({
		...pageVo,
		list: mapped
	}, curPage, limit)
}

/** 店员收到的表白 */
export async function fetchShopReceivedConfessions({
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (USE_MOCK) {
		const all = confessionCards.map(c => ({ ...c }))
		const start = (curPage - 1) * limit
		return parsePageResult({
			list: all.slice(start, start + limit),
			total: all.length,
			page: curPage,
			limit
		}, curPage, limit)
	}
	const res = await get('/shop/confessions', { page: curPage, limit })
	const pageVo = unwrapSoulmate(res, '收到的表白加载失败') || {}
	const mapped = (pageVo.list || []).map(mapConfessionCardVo)
	return parsePageResult({
		...pageVo,
		list: mapped
	}, curPage, limit)
}

async function fetchConfessionGiftsFromApi() {
	const res = await get('/confessions/gifts', {})
	const list = unwrapSoulmate(res, '表白礼物加载失败')
	const mapped = (Array.isArray(list) ? list : []).map(vo => ({
		id: vo.id || '',
		name: vo.name || '',
		coins: vo.coins ?? 0,
		cat: vo.cat || '',
		image: vo.image || vo.giftImg || '',
		price: vo.price != null ? String(vo.price) : String((vo.coins ?? 0) / 10)
	}))
	if (mapped.length) {
		replaceArrayItems(confessionGifts, mapped)
	}
	return mapped
}

function ensureConfessionGiftsLoaded() {
	if (USE_MOCK) return Promise.resolve(confessionGifts)
	if (_confessionGiftsLoading) return _confessionGiftsLoading
	_confessionGiftsLoading = fetchConfessionGiftsFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] confession gifts:', e?.message || e)
			return confessionGifts
		})
		.finally(() => {
			_confessionGiftsLoading = null
		})
	return _confessionGiftsLoading
}

async function submitConfessionFromDraft(draft) {
	const res = await postJson('/confessions', buildCreateConfessionBody(draft))
	const data = unwrapSoulmate(res, '发布表白失败')
	const payType = String(draft.payType || data?.payType || 'coin').toLowerCase()
	// 现金支付未完成前不上墙，不刷表白列表；支付成功后再刷新
	if (payType === 'coin' || !data?.payParams) {
		await Promise.all([
			fetchWalletFromApi().catch(() => null),
			fetchWalletTransactionsFromApi().catch(() => null),
			fetchCurrentUser().catch(() => null),
			fetchConfessionsFromApi().catch(() => null)
		])
	}
	return data
}

/** 发布表白（含微信/支付宝 payParams），供发布页直接调用 */
export async function submitConfessionPublish(draft = {}) {
	if (USE_MOCK) {
		return {
			confessionNo: `CF${Date.now()}`,
			status: draft.payType === 'coin' ? 'approved' : 'pending',
			statusText: draft.payType === 'coin' ? '对方已收到' : '待支付',
			payType: draft.payType || 'coin',
			client: draft.client || 'mp',
			payParams: draft.payType === 'coin' ? null : { mock: true }
		}
	}
	if (!hasAuthToken()) throw new Error('未登录')
	return submitConfessionFromDraft(draft)
}

/** 刷新表白墙（支付回调后） */
export async function refreshConfessionWallAfterPay() {
	if (USE_MOCK) return
	await Promise.all([
		fetchConfessionsFromApi().catch(() => null),
		fetchWalletFromApi().catch(() => null),
		fetchCurrentUser().catch(() => null)
	])
}

/** 取消待支付表白草稿 */
export async function abandonCashConfession(confessionNo) {
	const key = String(confessionNo || '').trim()
	if (!key || USE_MOCK || !hasAuthToken()) return
	try {
		await postJson(`/confessions/${encodeURIComponent(key)}/abandon`, {})
	} catch (e) {
		console.warn('[abandonCashConfession]', e?.message || e)
	}
}

function readStaffApplicationCache() {
	try {
		if (_staffApplicationCache) return _staffApplicationCache
		const raw = uni.getStorageSync(STAFF_APPLICATION_CACHE_KEY)
		return raw && typeof raw === 'object' ? raw : null
	} catch {
		return null
	}
}

function mapStaffApplicationVo(vo = {}) {
	return {
		applyNo: vo.applyNo || '',
		nickname: vo.nickname || '',
		gender: vo.gender || '',
		age: vo.age || '',
		signature: vo.signature || '',
		realName: vo.realName || '',
		phone: vo.phone || '',
		mainPhoto: vo.mainPhoto || '',
		extraPhotos: Array.isArray(vo.extraPhotos) ? [...vo.extraPhotos] : [],
		status: vo.status || 'pending',
		statusText: vo.statusText || '',
		submitTime: vo.submitTime || '',
		auditRemark: vo.auditRemark || '',
		auditTime: vo.auditTime || ''
	}
}

/** GET /staff-applications/current — 预拉当前店员申请 */
export function prefetchStaffApplicationCurrent() {
	if (USE_MOCK) return Promise.resolve(getStaffApplyDraft())
	if (!hasAuthToken()) return Promise.resolve(null)
	if (_staffApplicationLoading) return _staffApplicationLoading
	_staffApplicationLoading = get('/staff-applications/current', {}).then(res => {
		const data = unwrapSoulmate(res, '店员申请加载失败')
		if (!data) return null
		const mapped = mapStaffApplicationVo(data)
		_staffApplicationCache = mapped
		uni.setStorageSync(STAFF_APPLICATION_CACHE_KEY, mapped)
		return mapped
	}).catch(() => null).finally(() => {
		_staffApplicationLoading = null
	})
	return _staffApplicationLoading
}

async function submitStaffApplicationApi(form = {}) {
	const extraPhotos = Array.isArray(form.extraPhotos) ?
		form.extraPhotos.map(p => (typeof p === 'string' ? p : p?.url)).filter(Boolean) :
		[]
	const smsCode = form.smsCode || form.verifyCode || ''
	const res = await postJson('/staff-applications', {
		nickname: form.nickname || '',
		gender: form.gender || '',
		age: String(form.age || ''),
		signature: form.signature || '',
		realName: form.realName || '',
		phone: form.phone || '',
		smsCode,
		mainPhoto: form.mainPhoto || '',
		extraPhotos
	})
	return mapStaffApplicationVo(unwrapSoulmate(res, '店员申请提交失败'))
}

/** 发布表白草稿暂存 key（发布页 → 表白墙列表闭环） */
export const CONFESSION_DRAFT_KEY = 'confessionDraftPending'

/** 发布表白 · 可选店员 — 对齐 发布表白.png（沐沐/晴天/晚风 + 扩展） */
export const confessionPublishTargets = []

/** 发布表白 · 礼物价目 — 星辰梦境520 / 樱花告白99 / 爱意升空1314 */
export const confessionGifts = []

/** 发布表白 · 用户金币余额（mock） */
export const confessionCoinBalance = 1200

/** 打赏店员 · 礼物价目 — mock 兜底；API 模式走打赏管理礼物管理 */
export const staffTipGifts = [{
		id: 'tip-g1',
		name: '小红心',
		coins: 10,
		image: ''
	},
	{
		id: 'tip-g2',
		name: '送你花',
		coins: 50,
		image: ''
	},
	{
		id: 'tip-g3',
		name: '小蛋糕',
		coins: 100,
		image: ''
	},
	{
		id: 'tip-g4',
		name: '星辰',
		coins: 520,
		image: ''
	},
	{
		id: 'tip-g5',
		name: '火箭',
		coins: 1314,
		image: ''
	},
	{
		id: 'tip-g6',
		name: '皇冠',
		coins: 9999,
		image: ''
	}
]

/** 打赏店员 · 金额快捷选项 — mock 兜底；API 模式走金额打赏配置 */
export const staffTipAmounts = [10, 50, 100, 520, 1314, 9999]

let _tipGiftsLoading = null
let _tipAmountsLoading = null

async function fetchTipGiftsFromApi() {
	const res = await get('/tips/gifts', {})
	const list = unwrapSoulmate(res, '打赏礼物加载失败')
	const mapped = (Array.isArray(list) ? list : []).map(vo => ({
		id: String(vo.id || ''),
		name: vo.name || '',
		coins: vo.coins ?? 0,
		cat: vo.cat || '',
		image: vo.image || ''
	}))
	replaceArrayItems(staffTipGifts, mapped)
	return mapped
}

async function fetchTipAmountsFromApi() {
	const res = await get('/tips/amounts', {})
	const list = unwrapSoulmate(res, '打赏金额加载失败')
	const mapped = (Array.isArray(list) ? list : []).map(n => Number(n)).filter(n => n > 0)
	if (mapped.length) {
		replaceArrayItems(staffTipAmounts, mapped)
		return mapped.slice()
	}
	return staffTipAmounts.slice()
}

function ensureTipGiftsLoaded() {
	if (USE_MOCK) return Promise.resolve(staffTipGifts.map(g => ({ ...g })))
	if (_tipGiftsLoading) return _tipGiftsLoading
	_tipGiftsLoading = fetchTipGiftsFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] tip gifts:', e?.message || e)
			return staffTipGifts.map(g => ({ ...g }))
		})
		.finally(() => {
			_tipGiftsLoading = null
		})
	return _tipGiftsLoading
}

function ensureTipAmountsLoaded() {
	if (USE_MOCK) return Promise.resolve(staffTipAmounts.slice())
	if (_tipAmountsLoading) return _tipAmountsLoading
	_tipAmountsLoading = fetchTipAmountsFromApi()
		.catch((e) => {
			console.warn('[soulmate-api-adapter] tip amounts:', e?.message || e)
			return staffTipAmounts.slice()
		})
		.finally(() => {
			_tipAmountsLoading = null
		})
	return _tipAmountsLoading
}

/** 等待打赏礼物配置（打赏管理礼物管理） */
export async function loadStaffTipGifts() {
	if (!USE_MOCK) await ensureTipGiftsLoaded()
	return staffTipGifts.map(g => ({ ...g }))
}

/** 等待金额打赏档位配置 */
export async function loadStaffTipAmounts() {
	if (!USE_MOCK) await ensureTipAmountsLoaded()
	return staffTipAmounts.slice()
}

/** 表白墙卡片假数据 — 对齐 表白记录.png */
export const confessionCards = []

/** 表白墙列表初始数据（API 模式仅返回缓存，无假数据兜底） */
export function createConfessionList() {
	if (!USE_MOCK) {
		ensureConfessionsLoaded()
		if (Array.isArray(_confessionListCache)) {
			return _confessionListCache.map(c => ({
				...c
			}))
		}
		return []
	}
	return confessionCards.map(c => ({
		...c
	}))
}

/** 等待表白墙接口完成后再返回列表 */
export async function loadConfessionList() {
	if (USE_MOCK) return createConfessionList()
	await ensureConfessionsLoaded()
	return Array.isArray(_confessionListCache) ? _confessionListCache.map(c => ({ ...c })) : []
}

/** 表白发布对象：来自真实店员列表（应用当前筛选） */
export function getConfessionPublishTargets(filter = null) {
	const activeFilter = filter || getStaffFilter()
	const source = applyStaffListFilter(staffList, activeFilter)
	return source.map(s => ({
		id: s.id,
		staffId: s.id,
		name: s.name,
		avatar: s.avatar || LOGO,
		online: !!s.online,
		gender: s.gender || '',
		zodiac: s.zodiac || '',
		region: s.region || '',
		services: Array.isArray(s.services) ? [...s.services] : []
	}))
}

/** 等待店员列表，供发布表白选人（按筛选条件拉取） */
export async function loadConfessionPublishTargets() {
	const filter = getStaffFilter()
	if (USE_MOCK) {
		return getConfessionPublishTargets(filter)
	}
	try {
		const page = await fetchStaffListPage({
			page: 1,
			limit: 100,
			filter,
			reset: true
		})
		return (page.list || []).map(s => ({
			id: s.id,
			staffId: s.id,
			name: s.name,
			avatar: s.avatar || LOGO,
			online: !!s.online,
			gender: s.gender || '',
			zodiac: s.zodiac || '',
			region: s.region || '',
			services: Array.isArray(s.services) ? [...s.services] : []
		}))
	} catch (e) {
		console.warn('[soulmate-api-adapter] confession targets:', e?.message || e)
		await ensureStaffListLoaded()
		return getConfessionPublishTargets(filter)
	}
}

/** 等待表白礼物配置 */
export async function loadConfessionGifts() {
	if (!USE_MOCK) await ensureConfessionGiftsLoaded()
	return confessionGifts.map(g => ({ ...g }))
}

/** 将发布页草稿转为列表卡片（API 模式异步 POST /confessions） */
export function confessionFromDraft(draft) {
	const card = buildConfessionCardFromDraft(draft)
	if (!USE_MOCK && hasAuthToken() && draft?.content) {
		submitConfessionFromDraft(draft).then(data => {
			Object.assign(card, buildConfessionCardFromDraft(draft, {
				confessionNo: data?.confessionNo,
				statusText: data?.statusText || '对方已收到',
				fromAvatar: data?.fromAvatar,
				toAvatar: data?.toAvatar,
				giftImage: data?.giftImage
			}))
			// 写入缓存，刷新后仍可命中
			if (_confessionListCache && Array.isArray(_confessionListCache)) {
				const idx = _confessionListCache.findIndex(c => c.id === card.id)
				if (idx >= 0) {
					_confessionListCache.splice(idx, 1, { ...card })
				} else {
					_confessionListCache = [{ ...card }, ..._confessionListCache]
				}
				replaceArrayItems(confessionCards, _confessionListCache)
			}
		}).catch((e) => {
			uni.showToast({
				title: e?.message || '发布失败',
				icon: 'none'
			})
		})
	}
	return card
}

/** 榜单 Top3 — 顺序 2-1-3（对齐 选人中心.png 女神榜：温念念/小棠/小宣） */
export const rankPodium = []

/** 男神榜 Top3 — 顺序 2-1-3 */
export const rankPodiumMale = []

/** 推荐店员 — 对齐 选人中心.png（≥3 条，字段含角标/标签/距离/价格/在线） */
export const staffList = []

/** 筛选店员 · 暂存 key（筛选页 → 选人页闭环） */
export const STAFF_FILTER_KEY = 'staffFilterPending'

export const staffFilterGenderOptions = [{
		key: 'all',
		label: '不限'
	},
	{
		key: 'male',
		label: '小哥哥'
	},
	{
		key: 'female',
		label: '小姐姐'
	}
]

export const staffFilterZodiacOptions = [{
	key: 'all',
	label: '不限'
}]

export const staffFilterRegionOptions = [{
	key: 'all',
	label: '不限'
}]

export const staffFilterServiceOptions = [{
	key: 'all',
	label: '全部'
}]

function toFilterOptionList(values, allKey, allLabel) {
	const head = {
		key: allKey,
		label: allLabel
	}
	const seen = new Set()
	const rest = []
	;(Array.isArray(values) ? values : []).forEach((raw) => {
		const label = String(raw == null ? '' : raw).trim()
		if (!label || seen.has(label)) return
		seen.add(label)
		rest.push({
			key: label,
			label
		})
	})
	return [head, ...rest]
}

function rebuildStaffFilterZodiacOptions(horoscopes) {
	const next = toFilterOptionList(horoscopes, 'all', '不限')
	staffFilterZodiacOptions.splice(0, staffFilterZodiacOptions.length, ...next)
}

function rebuildStaffFilterRegionOptions(regions) {
	const next = toFilterOptionList(regions, 'all', '不限')
	staffFilterRegionOptions.splice(0, staffFilterRegionOptions.length, ...next)
}

function rebuildStaffFilterServiceOptions(services) {
	const head = {
		key: 'all',
		label: '全部'
	}
	const seen = new Set()
	const rest = []
	;(Array.isArray(services) ? services : []).forEach((item) => {
		const key = String((item && (item.serviceKey || item.key)) || '').trim()
		const label = String((item && (item.name || item.label)) || key).trim()
		if (!key || seen.has(key)) return
		seen.add(key)
		rest.push({
			key,
			label: label || key
		})
	})
	staffFilterServiceOptions.splice(0, staffFilterServiceOptions.length, head, ...rest)
}

/** 筛选页：星座/地区/服务动态拉取（字典 + 服务目录） */
export async function ensureStaffFilterOptionsLoaded() {
	const profileOpts = await ensureShopProfileOptionsLoaded()
	rebuildStaffFilterZodiacOptions(profileOpts.horoscopes)
	rebuildStaffFilterRegionOptions(profileOpts.regions)

	if (USE_MOCK) {
		rebuildStaffFilterServiceOptions([
			{ serviceKey: 'chat', name: '聊天' },
			{ serviceKey: 'voice', name: '语音' },
			{ serviceKey: 'wake', name: '叫醒' },
			{ serviceKey: 'sleep', name: '哄睡' },
			{ serviceKey: 'play', name: '陪玩' }
		])
		return {
			zodiac: [...staffFilterZodiacOptions],
			region: [...staffFilterRegionOptions],
			service: [...staffFilterServiceOptions]
		}
	}

	try {
		const res = await get('/common/service-catalog')
		const list = unwrapSoulmate(res, '服务目录加载失败')
		rebuildStaffFilterServiceOptions(Array.isArray(list) ? list : [])
	} catch (e) {
		console.warn('[soulmate-api-adapter] staff filter services:', e?.message || e)
		if (staffFilterServiceOptions.length <= 1) {
			rebuildStaffFilterServiceOptions([])
		}
	}
	return {
		zodiac: [...staffFilterZodiacOptions],
		region: [...staffFilterRegionOptions],
		service: [...staffFilterServiceOptions]
	}
}

export function defaultStaffFilter() {
	return {
		gender: 'all',
		zodiac: 'all',
		region: 'all',
		service: 'all',
		onlineOnly: false
	}
}

export function getStaffFilter() {
	return readStaffFilter()
}

export function saveStaffFilter(filter) {
	uni.setStorageSync(STAFF_FILTER_KEY, {
		...filter
	})
}

export function clearStaffFilter() {
	try {
		uni.removeStorageSync(STAFF_FILTER_KEY)
	} catch (e) {
		/* ignore */
	}
}

export function buildStaffFilterSummary(filter) {
	const parts = []
	const genderLabel = staffFilterGenderOptions.find((g) => g.key === filter.gender)?.label
	const zodiacLabel = staffFilterZodiacOptions.find((z) => z.key === filter.zodiac)?.label
	const regionLabel = staffFilterRegionOptions.find((r) => r.key === filter.region)?.label
	const serviceLabel = staffFilterServiceOptions.find((s) => s.key === filter.service)?.label
	if (filter.gender !== 'all') parts.push(genderLabel)
	if (filter.zodiac !== 'all') parts.push(zodiacLabel || filter.zodiac)
	if (filter.region !== 'all') parts.push(regionLabel || filter.region)
	if (filter.service !== 'all') parts.push(serviceLabel || filter.service)
	if (filter.onlineOnly) parts.push('仅在线')
	return parts.length ? parts.join(' · ') : '全部店员'
}

export function applyStaffListFilter(list, filter, keyword = '') {
	const kw = String(keyword || '').trim()
	return list.filter((s) => {
		if (kw) {
			const hit =
				s.name.includes(kw) ||
				s.tags.some((t) => t.includes(kw)) ||
				s.styleTags.some((t) => t.includes(kw))
			if (!hit) return false
		}
		if (filter.gender !== 'all') {
			const g = filter.gender === 'male' ? '男' : '女'
			if (s.gender !== g) return false
		}
		if (filter.zodiac !== 'all' && s.zodiac !== filter.zodiac) return false
		if (filter.region !== 'all' && s.region !== filter.region) return false
		if (filter.service !== 'all') {
			const services = s.services || []
			const hitService = services.includes(filter.service) ||
				services.includes(staffFilterServiceOptions.find((x) => x.key === filter.service)?.label)
			if (!hitService) return false
		}
		if (filter.onlineOnly && !s.online) return false
		return true
	})
}

const STAFF_DETAIL_TAG_PRESETS = {
	purple: {
		bg: '#F0EBFF',
		color: '#7A59FF'
	},
	pink: {
		bg: '#FFF0F5',
		color: '#FF6B9D'
	},
	blue: {
		bg: '#EEF4FF',
		color: '#4A90E2'
	},
	lavender: {
		bg: '#F5F0FF',
		color: '#9B7FFF'
	},
	orange: {
		bg: '#FFF4E8',
		color: '#FF9500'
	}
}

/** 店员资料页 · 完整档案（对齐 店员资料.png，支持 id/name 查询） */
export const staffDetailProfiles = {
	s2: {
		id: 's2',
		staffName: 'Luna',
		name: '沐沐',
		age: 22,
		zodiac: '双子座',
		city: '上海',
		badge: '金牌店员',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		gallery: [LOGO],
		quote: '「这里的风很温柔，你也是。愿意跟我分享你的故事吗？无论是开心的还是难过的，我都在这里听你说。」',
		serviceTags: [{
				label: '治愈音',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '深度聊天',
				...STAFF_DETAIL_TAG_PRESETS.pink
			},
			{
				label: '游戏陪玩',
				...STAFF_DETAIL_TAG_PRESETS.blue
			},
			{
				label: '叫醒哄睡',
				...STAFF_DETAIL_TAG_PRESETS.lavender
			}
		],
		priceList: [{
				id: 'p1',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 68
			},
			{
				id: 'p2',
				name: '深度连麦',
				desc: '1v1 语音倾诉陪伴',
				price: 88
			},
			{
				id: 'p3',
				name: '游戏陪玩',
				desc: '手游组队欢乐上分',
				price: 58
			}
		]
	},
	s1: {
		id: 's1',
		staffName: 'Momo',
		name: '小呆萌',
		age: 18,
		zodiac: '双鱼座',
		city: '杭州',
		badge: '金牌',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「莫文蔚的阴天，孙燕姿的雨天，都比不上你和我聊天。」',
		serviceTags: [{
				label: '文语连麦',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '电台哄睡',
				...STAFF_DETAIL_TAG_PRESETS.lavender
			},
			{
				label: '王者荣耀',
				...STAFF_DETAIL_TAG_PRESETS.blue
			}
		],
		priceList: [{
				id: 'p1',
				name: '文字聊天',
				desc: '温柔陪伴文字互动',
				price: 48
			},
			{
				id: 'p2',
				name: '语音连麦',
				desc: '实时语音倾诉',
				price: 68
			},
			{
				id: 'p3',
				name: '游戏陪玩',
				desc: '王者双排上分',
				price: 58
			}
		]
	},
	s3: {
		id: 's3',
		staffName: 'Star',
		name: '阿星',
		age: 20,
		zodiac: '射手座',
		city: '广州',
		badge: '大神',
		gender: 'male',
		online: false,
		avatar: LOGO,
		cover: LOGO,
		quote: '「带你上分不翻车，输了算我的。」',
		serviceTags: [{
				label: '王者荣耀',
				...STAFF_DETAIL_TAG_PRESETS.blue
			},
			{
				label: '和平精英',
				...STAFF_DETAIL_TAG_PRESETS.orange
			},
			{
				label: '连麦',
				...STAFF_DETAIL_TAG_PRESETS.purple
			}
		],
		priceList: [{
				id: 'p1',
				name: '游戏陪玩',
				desc: '手游组队带飞',
				price: 58
			},
			{
				id: 'p2',
				name: '语音连麦',
				desc: '边玩边聊不冷场',
				price: 68
			},
			{
				id: 'p3',
				name: '技术教学',
				desc: '复盘讲解上分思路',
				price: 88
			}
		]
	},
	s4: {
		id: 's4',
		staffName: 'Sunny',
		name: '晴天',
		age: 21,
		zodiac: '天秤座',
		city: '成都',
		badge: '人气店员',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「想把所有好天气都分你一半。」',
		serviceTags: [{
				label: '治愈音',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '深度聊天',
				...STAFF_DETAIL_TAG_PRESETS.pink
			},
			{
				label: '唱歌',
				...STAFF_DETAIL_TAG_PRESETS.lavender
			}
		],
		priceList: [{
				id: 'p1',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 58
			},
			{
				id: 'p2',
				name: '点歌',
				desc: '为你唱一首专属歌',
				price: 38
			},
			{
				id: 'p3',
				name: '深度连麦',
				desc: '1v1 语音倾诉',
				price: 78
			}
		]
	},
	s6: {
		id: 's6',
		staffName: 'Xuan',
		name: '小宣',
		age: 19,
		zodiac: '巨蟹座',
		city: '南京',
		badge: '新星',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「慢热但长情，愿意做你的树洞。」',
		serviceTags: [{
				label: '深度聊天',
				...STAFF_DETAIL_TAG_PRESETS.pink
			},
			{
				label: '叫醒哄睡',
				...STAFF_DETAIL_TAG_PRESETS.lavender
			},
			{
				label: '游戏陪玩',
				...STAFF_DETAIL_TAG_PRESETS.blue
			}
		],
		priceList: [{
				id: 'p1',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 52
			},
			{
				id: 'p2',
				name: '电台哄睡',
				desc: '睡前温柔电台',
				price: 48
			},
			{
				id: 'p3',
				name: '游戏陪玩',
				desc: '休闲手游组队',
				price: 45
			}
		]
	},
	s8: {
		id: 's8',
		staffName: 'Tang',
		name: '小棠',
		age: 21,
		zodiac: '白羊座',
		city: '深圳',
		badge: '镇店',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「想把所有好天气都分你一半。」',
		serviceTags: [{
				label: '视频通话',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '心动体验',
				...STAFF_DETAIL_TAG_PRESETS.pink
			},
			{
				label: '治愈聊天',
				...STAFF_DETAIL_TAG_PRESETS.lavender
			}
		],
		priceList: [{
				id: 'p1',
				name: '视频通话',
				desc: '面对面温柔陪伴',
				price: 128
			},
			{
				id: 'p2',
				name: '心动体验',
				desc: '专属心动互动',
				price: 98
			},
			{
				id: 'p3',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 68
			}
		]
	},
	s9: {
		id: 's9',
		staffName: 'Wind',
		name: '晚风',
		age: 22,
		zodiac: '天蝎座',
		city: '武汉',
		badge: '人气店员',
		gender: 'male',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「晚风轻轻，愿陪你说说话。」',
		serviceTags: [{
				label: '深度聊天',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '连麦',
				...STAFF_DETAIL_TAG_PRESETS.blue
			},
			{
				label: '游戏陪玩',
				...STAFF_DETAIL_TAG_PRESETS.orange
			}
		],
		priceList: [{
				id: 'p1',
				name: '深度连麦',
				desc: '1v1 语音倾诉',
				price: 68
			},
			{
				id: 'p2',
				name: '游戏陪玩',
				desc: '手游组队欢乐上分',
				price: 55
			},
			{
				id: 'p3',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 48
			}
		]
	},
	s7: {
		id: 's7',
		staffName: 'Nian',
		name: '温念念',
		age: 23,
		zodiac: '处女座',
		city: '北京',
		badge: '镇店',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「念念不忘，必有回响。」',
		serviceTags: [{
				label: '治愈音',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '心动体验',
				...STAFF_DETAIL_TAG_PRESETS.pink
			},
			{
				label: '深度聊天',
				...STAFF_DETAIL_TAG_PRESETS.lavender
			}
		],
		priceList: [{
				id: 'p1',
				name: '心动体验',
				desc: '专属心动互动',
				price: 98
			},
			{
				id: 'p2',
				name: '深度连麦',
				desc: '1v1 语音倾诉',
				price: 88
			},
			{
				id: 'p3',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 68
			}
		]
	},
	f1: {
		id: 'f1',
		staffName: 'Elena',
		name: 'Elena',
		age: 22,
		zodiac: '双鱼座',
		city: '上海',
		badge: '金牌店员',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「治愈之声，愿做你深夜的树洞。」',
		serviceTags: [{
				label: '治愈之声',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '甜美',
				...STAFF_DETAIL_TAG_PRESETS.pink
			}
		],
		priceList: [{
				id: 'p1',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 68
			},
			{
				id: 'p2',
				name: '深度连麦',
				desc: '1v1 语音倾诉',
				price: 88
			},
			{
				id: 'p3',
				name: '电台哄睡',
				desc: '睡前温柔电台',
				price: 58
			}
		]
	},
	f2: {
		id: 'f2',
		staffName: 'Jun',
		name: '阿俊',
		age: 24,
		zodiac: '摩羯座',
		city: '北京',
		badge: '银牌店员',
		gender: 'male',
		online: false,
		avatar: LOGO,
		cover: LOGO,
		quote: '「游戏开黑，高冷但不冷场。」',
		serviceTags: [{
				label: '游戏开黑',
				...STAFF_DETAIL_TAG_PRESETS.blue
			},
			{
				label: '高冷',
				...STAFF_DETAIL_TAG_PRESETS.blue
			}
		],
		priceList: [{
				id: 'p1',
				name: '游戏陪玩',
				desc: '手游组队欢乐上分',
				price: 58
			},
			{
				id: 'p2',
				name: '语音连麦',
				desc: '边玩边聊不冷场',
				price: 68
			},
			{
				id: 'p3',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 48
			}
		]
	},
	f3: {
		id: 'f3',
		staffName: 'Aria',
		name: 'Aria',
		age: 23,
		zodiac: '天秤座',
		city: '杭州',
		badge: '钻石店员',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「用音乐和交流治愈心灵...」',
		serviceTags: [{
				label: '歌手',
				...STAFF_DETAIL_TAG_PRESETS.orange
			},
			{
				label: '心理疏导',
				...STAFF_DETAIL_TAG_PRESETS.orange
			},
			{
				label: '深度聊天',
				...STAFF_DETAIL_TAG_PRESETS.purple
			}
		],
		priceList: [{
				id: 'p1',
				name: '点歌',
				desc: '为你唱一首专属歌',
				price: 78
			},
			{
				id: 'p2',
				name: '心理疏导',
				desc: '温柔倾听与疏导',
				price: 98
			},
			{
				id: 'p3',
				name: '深度连麦',
				desc: '1v1 语音倾诉',
				price: 88
			}
		]
	},
	f4: {
		id: 'f4',
		staffName: 'Mimi',
		name: 'Mimi',
		age: 20,
		zodiac: '巨蟹座',
		city: '成都',
		badge: '灵动店员',
		gender: 'female',
		online: true,
		avatar: LOGO,
		cover: LOGO,
		quote: '「助眠温柔声线，陪你入梦。」',
		serviceTags: [{
				label: '助眠',
				...STAFF_DETAIL_TAG_PRESETS.purple
			},
			{
				label: '温柔',
				...STAFF_DETAIL_TAG_PRESETS.purple
			}
		],
		priceList: [{
				id: 'p1',
				name: '电台哄睡',
				desc: '睡前温柔电台',
				price: 52
			},
			{
				id: 'p2',
				name: '普通陪伴',
				desc: '语音或文字聊天',
				price: 48
			},
			{
				id: 'p3',
				name: '叫醒服务',
				desc: '温柔叫醒不赖床',
				price: 38
			}
		]
	}
}

/** 我的收藏 · 初始列表（对齐 我的收藏.png，4 条） */
export const favoriteListInitial = []

export const FAVORITE_LIST_KEY = 'favoriteListDraft'

function cloneFavoriteItem(item) {
	return {
		...item,
		tags: Array.isArray(item.tags) ? item.tags.map(tag => ({ ...tag })) : []
	}
}

function buildFavoriteItemFromProfile(profile) {
	return {
		id: profile.id || `fav_${Date.now()}`,
		staffId: profile.id || profile.staffId || '',
		staffName: profile.staffName || profile.name,
		name: profile.name,
		avatar: profile.avatar || '',
		online: !!profile.online,
		statusText: profile.online ? '在线' : '离线',
		level: profile.badge || '金牌店员',
		levelType: 'gold',
		tags: Array.isArray(profile.serviceTags) ? profile.serviceTags.slice(0, 3).map(tag => ({
			label: tag.label,
			type: tag.color === '#4C8DFF' ? 'blue' : tag.color === '#A66E44' ? 'tan' : 'purple'
		})) : [],
		quote: profile.quote ? profile.quote.replace(/^「/, '').replace(/」$/, '') : '',
		variant: 'normal'
	}
}

export function getFavoriteList() {
	if (!USE_MOCK) {
		ensureFavoriteListLoaded()
		if (Array.isArray(_favoriteListCache)) {
			return _favoriteListCache.map(cloneFavoriteItem)
		}
		// 刷新后内存缓存为空时，先用本地草稿，避免收藏态闪成未收藏
		return getFavoriteListMockLocal()
	}
	try {
		const raw = uni.getStorageSync(FAVORITE_LIST_KEY)
		if (Array.isArray(raw)) {
			return raw.map(cloneFavoriteItem)
		}
	} catch (e) {
		/* ignore */
	}
	return favoriteListInitial.map(cloneFavoriteItem)
}

export async function loadFavoriteList() {
	if (!USE_MOCK) await ensureFavoriteListLoaded()
	return getFavoriteList()
}

export function saveFavoriteList(list) {
	const next = Array.isArray(list) ? list.map(cloneFavoriteItem) : []
	uni.setStorageSync(FAVORITE_LIST_KEY, next)
	return next
}

export function isFavoriteStaff(staffId) {
	if (!staffId) return false
	const key = String(staffId)
	return getFavoriteList().some(item => String(item.staffId || item.id || '') === key)
}

export function toggleFavoriteStaff(profileLike) {
	const staffId = profileLike.id || profileLike.staffId
	if (!staffId) return false

	if (USE_MOCK) {
		const list = getFavoriteList()
		const idx = list.findIndex(item => item.staffId === staffId)
		if (idx >= 0) {
			list.splice(idx, 1)
			saveFavoriteList(list)
			return false
		}
		list.unshift(buildFavoriteItemFromProfile(profileLike))
		saveFavoriteList(list)
		return true
	}

	const prev = isFavoriteStaff(staffId)
	const optimistic = !prev
	postJson('/favorites/toggle', {
		staffId
	}).then(res => {
		const data = unwrapSoulmate(res, '收藏操作失败')
		const favorited = !!data?.favorited
		const list = getFavoriteListMockLocal()
		const idx = list.findIndex(item => item.staffId === staffId)
		if (favorited && idx < 0) {
			list.unshift(buildFavoriteItemFromProfile(profileLike))
		} else if (!favorited && idx >= 0) {
			list.splice(idx, 1)
		}
		_favoriteListCache = list
		saveFavoriteList(list)
		const hit = staffList.find(item => item.id === staffId)
		if (hit) hit.liked = favorited
		if (_staffDetailCache[staffId]) {
			_staffDetailCache[staffId] = {
				..._staffDetailCache[staffId],
				liked: favorited,
				favorite: favorited
			}
		}
	}).catch((e) => {
		console.warn('[soulmate-api-adapter] toggle favorite:', e?.message || e)
		uni.showToast({
			title: e?.message || '收藏操作失败',
			icon: 'none'
		})
	})
	return optimistic
}

/** 按 id 或 name 解析店员资料（API 模式不回退假资料） */
export function getStaffDetailProfile(query = {}) {
	const id = query.id
	const name = query.name ? decodeURIComponent(String(query.name)) : ''

	const emptyProfile = () => ({
		id: id || '',
		name: name || '',
		avatar: LOGO,
		cover: LOGO,
		age: '',
		gender: '',
		badge: '',
		badgeColor: '#7A59FF',
		quote: '',
		online: false,
		liked: false,
		tags: [],
		styleTags: [],
		serviceTags: [],
		priceList: [],
		gallery: [LOGO],
		city: '',
		zodiac: '',
		signature: ''
	})

	if (!USE_MOCK) {
		if (id && _staffDetailCache[id]) {
			return { ..._staffDetailCache[id] }
		}
		if (id) {
			ensureStaffDetailLoaded(id)
			if (_staffDetailCache[id]) return { ..._staffDetailCache[id] }
		}
		ensureStaffListLoaded()
		const fromList = staffList.find(s => (id && s.id === id) || (name && s.name === name))
		if (fromList) {
			return {
				...emptyProfile(),
				...fromList,
				serviceTags: (fromList.tags || []).map(label => ({ label, color: '#7A59FF' }))
			}
		}
		if (id && staffDetailProfiles[id]) {
			return { ...staffDetailProfiles[id] }
		}
		return emptyProfile()
	}

	if (id && staffDetailProfiles[id]) {
		return {
			...staffDetailProfiles[id]
		}
	}
	const byName = Object.values(staffDetailProfiles).find(p => p.name === name)
	if (byName) {
		return {
			...byName
		}
	}
	return {
		...staffDetailProfiles.s2
	}
}

/** 异步加载店员详情（每次进入详情页强制拉接口） */
export async function loadStaffDetailProfile(query = {}) {
	const id = query?.id
	const name = query?.name ? decodeURIComponent(String(query.name)) : ''
	if (!USE_MOCK) {
		if (id) {
			await ensureStaffDetailLoaded(id, { force: true })
			if (_staffDetailCache[id]) return { ..._staffDetailCache[id] }
		}
		await ensureStaffListLoaded()
		const fromList = staffList.find(s => (id && s.id === id) || (name && s.name === name))
		if (fromList?.id) {
			await ensureStaffDetailLoaded(fromList.id, { force: true })
			if (_staffDetailCache[fromList.id]) return { ..._staffDetailCache[fromList.id] }
			return getStaffDetailProfile({ id: fromList.id })
		}
	}
	return getStaffDetailProfile(query)
}

/** 盲盒下单价目表 — 时长基础价 × 等级系数 */
export const blindboxPriceTable = {
	durationBase: {
		'15分钟': 15,
		'30分钟': 28,
		'1小时': 48,
		'1天': 168,
		'一周': 688
	},
	levelMultiplier: {
		'小哭包': 1,
		'小笨蛋': 1,
		'金牌': 1.2,
		'镇店': 1.5,
		'神级': 2,
		'小祖宗': 1.8,
		'锦鲤': 1.3,
		'文盲帅': 1.1
	},
	coinBalance: 0
}

/** 服务下单草稿暂存 key（确认下单 → 订单详情闭环） */
export const ORDER_DRAFT_KEY = 'orderDraftPending'

/** 服务下单 · 默认店员（设计图备注 placeholder 为 Luna） */
export const orderCreateDefaultStaff = {
	staffId: 's2',
	staffName: 'Luna',
	staffDisplayName: '沐沐'
}

/** 服务下单 · 6 项服务类型 — 对齐 服务下单.png 2 列 grid */
export const orderCreateServiceTypes = [{
		key: 'chat',
		label: '文字/语音聊天',
		icon: 'chat-fill'
	},
	{
		key: 'video',
		label: '视频通话',
		icon: 'camera-fill'
	},
	{
		key: 'heartbeat',
		label: '心动体验',
		icon: 'heart-fill'
	},
	{
		key: 'sing',
		label: '唱歌',
		icon: null
	},
	{
		key: 'vent',
		label: '受气包',
		icon: null
	},
	{
		key: 'radio',
		label: '电台哄睡',
		icon: 'volume-fill'
	}
]

/** 服务下单 · 5 档时长 pill */
export const orderCreateDurations = ['30分钟', '1小时', '2小时', '全天', '包周']

/** 服务下单价目表 — 服务基础价 × 时长系数（默认 文字/语音聊天 + 1小时 = ¥188） */
export const orderCreatePriceTable = {
	serviceBase: {
		chat: 188,
		video: 258,
		heartbeat: 168,
		sing: 128,
		vent: 98,
		radio: 158
	},
	durationMultiplier: {
		'30分钟': 0.55,
		'1小时': 1,
		'2小时': 1.85,
		'全天': 4.5,
		'包周': 15
	}
}

/** 计算服务下单应付总额（写死价目兜底） */
export function calcOrderCreateTotal(serviceKey, duration) {
	const base = orderCreatePriceTable.serviceBase[serviceKey] || 188
	const mul = orderCreatePriceTable.durationMultiplier[duration] || 1
	return Math.round(base * mul * 100) / 100
}

/** 按目录价目计算应付总额 */
export function calcOrderCreateTotalFromCatalog(serviceItem, duration) {
	if (!serviceItem) return 0
	const prices = Array.isArray(serviceItem.prices) ? serviceItem.prices : []
	const hit = prices.find(p => p.duration === duration)
	if (hit && hit.price != null) return Number(hit.price) || 0
	if (serviceItem.startPrice != null) return Number(serviceItem.startPrice) || 0
	return calcOrderCreateTotal(serviceItem.key || serviceItem.serviceKey, duration)
}

function mapOrderCatalogVo(vo = {}) {
	const prices = Array.isArray(vo.prices) ? vo.prices.map(p => ({
		duration: p.duration || '',
		price: Number(p.price) || 0
	})) : []
	return {
		id: vo.id,
		key: vo.serviceKey || '',
		serviceKey: vo.serviceKey || '',
		label: vo.name || '',
		name: vo.name || '',
		iconUrl: vo.iconUrl || '',
		icon: null,
		prices,
		startPrice: vo.startPrice != null
			? Number(vo.startPrice)
			: (prices.length ? Math.min(...prices.map(p => p.price)) : 0)
	}
}

/** 下单页：拉取店员已开启的服务目录 */
export function fetchOrderServiceCatalog(staffNo) {
	if (USE_MOCK) {
		return Promise.resolve(orderCreateServiceTypes.map(item => {
			const base = orderCreatePriceTable.serviceBase[item.key] || 188
			const prices = orderCreateDurations.map(d => ({
				duration: d,
				price: calcOrderCreateTotal(item.key, d)
			}))
			return {
				...item,
				serviceKey: item.key,
				name: item.label,
				iconUrl: '',
				prices,
				startPrice: base
			}
		}))
	}
	if (!staffNo) return Promise.resolve([])
	return get('/common/service-catalog', {
		staffNo
	}).then(res => {
		const list = unwrapSoulmate(res, '服务目录加载失败')
		return (Array.isArray(list) ? list : []).map(mapOrderCatalogVo)
	})
}

/** 盲盒页：全部启用服务目录（含时长价目） */
export function fetchBlindboxServiceCatalog() {
	if (USE_MOCK) {
		return fetchOrderServiceCatalog('mock')
	}
	return get('/common/service-catalog', {}).then(res => {
		const list = unwrapSoulmate(res, '服务目录加载失败')
		return (Array.isArray(list) ? list : []).map(mapOrderCatalogVo)
	})
}

/** 盲盒页：启用中的店员等级名称列表 */
export async function fetchStaffLevelOptions() {
	if (USE_MOCK) {
		return Object.keys(blindboxPriceTable.levelMultiplier)
	}
	const res = await get('/common/staff-levels')
	const list = unwrapSoulmate(res, '店员等级加载失败')
	return (Array.isArray(list) ? list : [])
		.map(item => (item && (item.name || item.levelName || '')).trim())
		.filter(Boolean)
}

/** 组装指定店员下单草稿 */
export function buildDesignatedOrderDraft(form) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	const orderNo =
		`SD${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}${String(now.getTime()).slice(-4)}`
	return {
		id: orderNo,
		orderNo,
		type: 'designated',
		staffId: form.staffId,
		staffName: form.staffName,
		staffDisplayName: form.staffDisplayName,
		service: form.serviceLabel,
		serviceKey: form.serviceKey,
		duration: form.duration,
		contact: form.contact,
		remark: form.remark,
		payType: form.payType,
		client: form.client || '',
		total: form.total,
		orderTime: `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}:${pad(now.getSeconds())}`
	}
}

/** 店员端订单假数据 — 字段对齐 订单管理.png / 订单详情(1).png */
export const shopOrderCatalog = []

/** 店员工作台 — 真实数据默认空值，避免接口失败时露出假数（接单默认关，勿误显示在线） */
export const shopWorkbenchProfile = {
	name: '',
	statusText: '暂停接单',
	avatar: LOGO,
	acceptOrder: false,
	todayOrders: 0,
	todayEarnings: '0.0'
}

/** 核心看板 KPI · 与工作台 dash-grid 一致，含跳转 link */
export const shopDashboardStats = [{
		label: '总订单',
		val: '0',
		link: 'orders'
	},
	{
		label: '打赏数',
		val: '0',
		link: 'orders'
	},
	{
		label: '总收入',
		val: '¥ 0.0',
		link: 'earnings'
	},
	{
		label: '访客量',
		val: '0',
		link: 'profile'
	},
	{
		label: '收藏数',
		val: '0',
		link: 'profile'
	},
	{
		label: '好评率',
		val: '—',
		link: 'evaluation'
	}
]

/** 核心看板 · 近7日趋势（接口填充） */
export const shopDashboardTrend7Days = []

/** 核心看板 · 近30日趋势（接口填充） */
export const shopDashboardTrend30Days = []

/** 柱状图高度与近7日订单数联动（oldest→newest） */
export function shopDashboardChartBars() {
	if (!USE_MOCK && Array.isArray(_shopDashboardChartBarsCache)) {
		return _shopDashboardChartBarsCache.map(item => ({ ...item }))
	}
	const days = [...shopDashboardTrend7Days].reverse()
	if (!days.length) return []
	const maxOrders = Math.max(...days.map((d) => d.orders), 1)
	return days.map((d) => {
		const m = String(d.date || '').match(/^(\d+)月(\d+)日$/)
		const label = m ? `${String(m[1]).padStart(2, '0')}-${String(m[2]).padStart(2, '0')}` : d.date
		return {
			label,
			orders: d.orders,
			pct: Math.round((d.orders / maxOrders) * 100),
			id: d.id
		}
	})
}

/** 接单设置 — 对齐 接单设置.png 默认虚拟配置 */
export const SHOP_ORDER_SETTINGS_KEY = 'shopOrderSettingsDraft'

export const shopOrderSettingsDefaults = {
	acceptOrder: false,
	autoAccept: true,
	orderLimit: 5,
	timeSlot: '10:00 - 22:00',
	keywords: '',
	soundNotify: true,
	vibrateNotify: false
}

export const shopOrderLimitOptions = [3, 5, 8, 10, 15, 20]

/** @deprecated 时段由店员自设，不再使用预设选项 */
export const shopOrderTimeSlotOptions = []

export function formatOrderLimitDisplay(limit) {
	return `${limit}单/日`
}

export function formatKeywordsDisplay(keywords) {
	const text = (keywords || '').trim()
	return text || '未设置'
}

export function getShopOrderSettings() {
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		if (_shopOrderSettingsCache) {
			return {
				..._shopOrderSettingsCache
			}
		}
		ensureShopOrderSettingsLoaded()
		if (_shopOrderSettingsCache) {
			return {
				..._shopOrderSettingsCache
			}
		}
	}
	try {
		const raw = uni.getStorageSync(SHOP_ORDER_SETTINGS_KEY)
		if (raw && typeof raw === 'object') {
			return {
				...shopOrderSettingsDefaults,
				...raw
			}
		}
	} catch (e) {
		/* 读取失败回退默认 */
	}
	return {
		...shopOrderSettingsDefaults
	}
}

/** 强制从接口拉取最新接单设置（含管理端可选项） */
export async function loadShopOrderSettings() {
	if (USE_MOCK || !hasAuthToken() || !hasShopAccess()) {
		return getShopOrderSettings()
	}
	return fetchShopOrderSettingsFromApi()
}

export function saveShopOrderSettings(settings) {
	const current = getShopOrderSettings()
	const payload = {
		...shopOrderSettingsDefaults,
		...current,
		...settings,
		updatedAt: Date.now()
	}
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		putShopOrderSettingsToApi({
			acceptOrder: payload.acceptOrder,
			autoAccept: payload.autoAccept,
			orderLimit: payload.orderLimit,
			timeSlot: payload.timeSlot,
			keywords: payload.keywords,
			soundNotify: payload.soundNotify,
			vibrateNotify: payload.vibrateNotify
		}).catch((e) => {
			uni.showToast({
				title: e?.message || '接单设置保存失败',
				icon: 'none'
			})
		})
	}
	uni.setStorageSync(SHOP_ORDER_SETTINGS_KEY, payload)
	_shopOrderSettingsCache = {
		...payload
	}
	if (payload.acceptOrder != null) {
		shopWorkbenchProfile.acceptOrder = payload.acceptOrder
		shopWorkbenchProfile.statusText = payload.acceptOrder ? '在线中' : '暂停接单'
	}
	return payload
}

/** 保存接单设置并等待接口结果 */
export async function saveShopOrderSettingsAsync(settings) {
	const current = getShopOrderSettings()
	const payload = {
		...shopOrderSettingsDefaults,
		...current,
		...settings,
		updatedAt: Date.now()
	}
	if (USE_MOCK || !hasAuthToken() || !hasShopAccess()) {
		uni.setStorageSync(SHOP_ORDER_SETTINGS_KEY, payload)
		_shopOrderSettingsCache = { ...payload }
		return payload
	}
	const mapped = await putShopOrderSettingsToApi({
		acceptOrder: payload.acceptOrder,
		autoAccept: payload.autoAccept,
		orderLimit: payload.orderLimit,
		timeSlot: payload.timeSlot,
		keywords: payload.keywords
	})
	return mapped
}

/** 资料设置 — 对齐 资料设置.png 默认虚拟配置 */
export const SHOP_PROFILE_SETTINGS_KEY = 'shopProfileSettingsDraft'

/** 默认选项（接口失败 / mock 时回退；正式环境由管理端 sys_dict 配置） */
export const shopProfileRegionOptions = ['上海', '北京', '广州', '深圳', '杭州', '成都']

export const shopProfileHoroscopeOptions = [
	'白羊座',
	'金牛座',
	'双子座',
	'巨蟹座',
	'狮子座',
	'处女座',
	'天秤座',
	'天蝎座',
	'射手座',
	'摩羯座',
	'水瓶座',
	'双鱼座'
]

export const shopProfileTagOptions = ['治愈音', '温柔声', '游戏陪玩', '连麦聊天', '情感树洞', '深度聊天']

const MAX_SHOP_PROFILE_MEDIA = 6

export const shopProfileMediaDefaults = [{
	id: 'media-add',
	type: 'add',
	url: ''
}]

function replaceOptionList(target, next) {
	if (!Array.isArray(next) || !next.length) return
	target.splice(0, target.length, ...next.map(v => String(v).trim()).filter(Boolean))
}

/** GET /common/shop-profile-options — 同步标签/地区/星座可选列表 */
export async function ensureShopProfileOptionsLoaded() {
	if (USE_MOCK) {
		return {
			tags: [...shopProfileTagOptions],
			regions: [...shopProfileRegionOptions],
			horoscopes: [...shopProfileHoroscopeOptions]
		}
	}
	try {
		const res = await get('/common/shop-profile-options')
		const data = unwrapSoulmate(res, '资料选项加载失败') || {}
		replaceOptionList(shopProfileTagOptions, data.tags)
		replaceOptionList(shopProfileRegionOptions, data.regions)
		replaceOptionList(shopProfileHoroscopeOptions, data.horoscopes)
		return {
			tags: [...shopProfileTagOptions],
			regions: [...shopProfileRegionOptions],
			horoscopes: [...shopProfileHoroscopeOptions]
		}
	} catch (e) {
		console.warn('[soulmate-api-adapter] shop profile options:', e?.message || e)
		return {
			tags: [...shopProfileTagOptions],
			regions: [...shopProfileRegionOptions],
			horoscopes: [...shopProfileHoroscopeOptions]
		}
	}
}

/** 展示素材：仅保留 image，未满时末尾补 add */
export function normalizeShopProfileMedia(list) {
	const images = (Array.isArray(list) ? list : [])
		.filter(m => m && m.type === 'image' && m.url)
		.slice(0, MAX_SHOP_PROFILE_MEDIA)
		.map((m, i) => ({
			id: m.id || `media${i + 1}`,
			type: 'image',
			url: m.url
		}))
	if (images.length < MAX_SHOP_PROFILE_MEDIA) {
		images.push({
			id: 'media-add',
			type: 'add',
			url: ''
		})
	}
	return images
}

export const shopProfileSettingsDefaults = {
	avatar: LOGO,
	nickname: '沐沐',
	signature: '这里的风很温柔...',
	tags: ['治愈音', '温柔声', '情感树洞'],
	region: '',
	horoscope: '双子座',
	media: shopProfileMediaDefaults.map(m => ({
		...m
	}))
}

export function getShopProfileSettings() {
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		if (_shopProfileCache) {
			return {
				..._shopProfileCache,
				tags: [...(_shopProfileCache.tags || [])],
				media: normalizeShopProfileMedia(_shopProfileCache.media)
			}
		}
		ensureShopProfileLoaded()
		if (_shopProfileCache) {
			return {
				..._shopProfileCache,
				tags: [...(_shopProfileCache.tags || [])],
				media: normalizeShopProfileMedia(_shopProfileCache.media)
			}
		}
	}
	try {
		const raw = uni.getStorageSync(SHOP_PROFILE_SETTINGS_KEY)
		if (raw && typeof raw === 'object') {
			return {
				...shopProfileSettingsDefaults,
				...raw,
				tags: Array.isArray(raw.tags) && raw.tags.length ? [...raw.tags] : [...shopProfileSettingsDefaults
					.tags],
				media: normalizeShopProfileMedia(raw.media)
			}
		}
	} catch (e) {
		/* 读取失败回退默认 */
	}
	return {
		...shopProfileSettingsDefaults,
		tags: [...shopProfileSettingsDefaults.tags],
		media: normalizeShopProfileMedia(shopProfileSettingsDefaults.media)
	}
}

export function saveShopProfileSettings(settings) {
	const payload = {
		...shopProfileSettingsDefaults,
		...settings,
		tags: Array.isArray(settings.tags) ? [...settings.tags] : [...shopProfileSettingsDefaults.tags],
		media: normalizeShopProfileMedia(settings.media),
		updatedAt: Date.now()
	}
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		(async () => {
			try {
				let avatar = payload.avatar
				if (avatar && !isRemoteAssetUrl(avatar)) {
					avatar = await uploadFileToAlioss(avatar)
					payload.avatar = avatar
				}
				const media = []
				for (const item of payload.media || []) {
					if (item.type !== 'image' || !item.url) continue
					if (!isRemoteAssetUrl(item.url)) {
						media.push({
							...item,
							url: await uploadFileToAlioss(item.url)
						})
					} else {
						media.push({
							...item
						})
					}
				}
				await putShopProfileToApi({
					avatar: payload.avatar,
					nickname: payload.nickname,
					signature: payload.signature,
					tags: payload.tags,
					region: payload.region,
					horoscope: payload.horoscope,
					media
				})
			} catch (e) {
				uni.showToast({
					title: e?.message || '资料保存失败',
					icon: 'none'
				})
			}
		})()
	}
	uni.setStorageSync(SHOP_PROFILE_SETTINGS_KEY, payload)
	return payload
}

/** 服务项目管理 — 资料设置入口缺图页，对齐 layout-spec list-card + switch */
export const SHOP_SERVICE_LIST_KEY = 'shopServiceListDraft'

export const shopServiceDurationOptions = ['30分钟', '1小时', '2小时', '全天', '包周']

/** 服务项目预设 — 对齐 orderCreatePriceTable 基础价与常用时长 */
export const shopServicePresetMap = {
	'文字/语音聊天': {
		price: 188,
		duration: '1小时'
	},
	'视频通话': {
		price: 258,
		duration: '1小时'
	},
	'心动体验': {
		price: 168,
		duration: '1小时'
	},
	'电台哄睡': {
		price: 158,
		duration: '2小时'
	},
	'游戏陪玩': {
		price: 128,
		duration: '1小时'
	},
	'唱歌': {
		price: 128,
		duration: '1小时'
	},
	'受气包': {
		price: 98,
		duration: '1小时'
	}
}

export const shopServiceAddOptions = [...Object.keys(shopServicePresetMap), '自定义名称']

export const shopServiceDefaults = [{
		id: 'svc1',
		name: '文字/语音聊天',
		price: 188,
		duration: '1小时',
		enabled: true
	},
	{
		id: 'svc2',
		name: '视频通话',
		price: 258,
		duration: '1小时',
		enabled: true
	},
	{
		id: 'svc3',
		name: '电台哄睡',
		price: 158,
		duration: '2小时',
		enabled: false
	},
	{
		id: 'svc4',
		name: '游戏陪玩',
		price: 128,
		duration: '1小时',
		enabled: true
	},
	{
		id: 'svc5',
		name: '心动体验',
		price: 168,
		duration: '1小时',
		enabled: true
	}
]

export function getShopServiceList() {
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		if (Array.isArray(_shopServiceListCache) && _shopServiceListCache.length) {
			return _shopServiceListCache.map(item => ({
				...item
			}))
		}
		ensureShopServiceListLoaded()
		if (Array.isArray(_shopServiceListCache) && _shopServiceListCache.length) {
			return _shopServiceListCache.map(item => ({
				...item
			}))
		}
	}
	try {
		const raw = uni.getStorageSync(SHOP_SERVICE_LIST_KEY)
		if (Array.isArray(raw) && raw.length >= 3) {
			return raw.map(item => ({
				...item
			}))
		}
	} catch (e) {
		/* 读取失败回退默认 */
	}
	return shopServiceDefaults.map(item => ({
		...item
	}))
}

export function createShopServiceList() {
	return getShopServiceList()
}

export function saveShopServiceList(list, meta = {}) {
	const payload = (Array.isArray(list) ? list : shopServiceDefaults).map(item => ({
		...item
	}))
	uni.setStorageSync(SHOP_SERVICE_LIST_KEY, payload)
	if (!USE_MOCK) {
		_shopServiceListCache = payload
	}
	if (!USE_MOCK && hasAuthToken() && hasShopAccess() && meta.action) {
		return syncShopServiceMutation(meta.action, meta.detail || {})
			.then(() => {
				_shopServiceListCache = null
				return fetchShopServicesFromApi()
			})
			.then((mapped) => mapped || payload)
			.catch((e) => {
				uni.showToast({
					title: e?.message || '服务项目保存失败',
					icon: 'none'
				})
				return Promise.reject(e)
			})
	}
	return Promise.resolve(payload)
}

/** 待接单数量（与 shopOrderCatalog pending 对齐） */
export function countPendingShopOrders() {
	if (!USE_MOCK && _shopPendingCountCache != null) {
		return _shopPendingCountCache
	}
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		ensureShopDashboardLoaded()
		if (_shopPendingCountCache != null) return _shopPendingCountCache
		ensureShopOrdersLoaded()
	}
	return shopOrderCatalog.filter(o => o.status === 'pending').length
}

/** 我的收益 · 摘要（对齐 earnings 页 summary-card） */
export const shopEarningsSummary = {
	withdrawable: '0.00',
	totalAssets: '0.00',
	pending: '0.00'
}

/** 收支明细 · 初始为空，接口加载后填充 */
export const shopEarningsTransactionList = []

export const shopEarningsDailyStats = []

export const shopEarningsMonthlyStats = []

export const shopEarningsPlatformRules = [
	'收益按您的店员等级统一分成；盲盒、指定订单、打赏礼物等均适用同一比例。',
	'提现申请将在 1-3 个工作日内审核到账。'
]

export function getShopEarningsPlatformRules() {
	if (!USE_MOCK && _shopEarningsCache?.platformRules?.length) {
		return _shopEarningsCache.platformRules.slice()
	}
	return shopEarningsPlatformRules.slice()
}

/** 提现账户 · 仅微信 / 支付宝 */
export const shopWithdrawAccounts = [{
		id: 'wechat',
		name: '微信',
		desc: '需上传微信收款码',
		channel: 'wechat',
		icon: 'weixin-fill',
		iconColor: '#07C160',
		iconBg: '#E8F8EF'
	},
	{
		id: 'alipay',
		name: '支付宝',
		desc: '需绑定姓名与手机号',
		channel: 'alipay',
		icon: 'zhifubao-circle-fill',
		iconColor: '#1677FF',
		iconBg: '#E8F3FF'
	}
]

export const shopWithdrawRules = [
	'申请提现后预计三天内到账；',
	'提现需扣除渠道手续费；',
	'每日提现次数以平台配置为准。'
]

/** 订单管理列表初始数据（API 模式无假数据） */
export function createShopOrderList() {
	if (!USE_MOCK && hasAuthToken() && hasShopAccess()) {
		ensureShopOrdersLoaded()
		if (Array.isArray(_shopOrderListCache)) {
			return _shopOrderListCache.map(o => ({
				...o
			}))
		}
		return []
	}
	if (!USE_MOCK) return []
	return shopOrderCatalog.map(o => ({
		...o
	}))
}

/** 强制拉取最新店员订单（页面 onShow 用） */
export async function loadShopOrderList({ force = true } = {}) {
	if (USE_MOCK) {
		return shopOrderCatalog.map(o => ({ ...o }))
	}
	if (!hasAuthToken() || !hasShopAccess()) {
		return []
	}
	if (force) {
		_shopOrderListCache = null
		_shopOrderListLoading = null
	}
	const pageResult = await fetchShopOrdersFromApi('all', 1, DEFAULT_PAGE_SIZE)
	_shopPendingCountCache = (pageResult?.list || []).filter(o => o.status === 'pending').length
	return (pageResult?.list || []).map(o => ({ ...o }))
}

export function getShopOrderById(id) {
	if (!USE_MOCK && id && hasAuthToken() && hasShopAccess()) {
		const key = String(id)
		const cached = (_shopOrderListCache || shopOrderCatalog).find(o => o.id === key || o.orderNo === key)
		if (cached) {
			return { ...cached }
		}
		return null
	}
	if (!USE_MOCK) return null
	if (!id) return shopOrderCatalog[0] || null
	return shopOrderCatalog.find(o => o.id === id || o.orderNo === id) || shopOrderCatalog[0] || null
}

// ---------- Soulmate API 适配：消息中心 / 聊天 / 评价 ----------

/** 从当前页面路由解析 role=user|shop */
function detectPageRole(defaultRole = 'user') {
	try {
		const pages = getCurrentPages()
		const cur = pages[pages.length - 1]
		const options = cur?.$page?.options || cur?.options || {}
		if (options.role === 'shop') return 'shop'
	} catch {
		/* ignore */
	}
	return defaultRole
}

function readStoredUserId() {
	try {
		const fromKey = String(uni.getStorageSync('userId') || '')
		if (fromKey && /^\d+$/.test(fromKey)) return fromKey
		const auth = uni.getStorageSync('appAuthState')
		const uid = auth?.userProfile?.userId
		return uid != null ? String(uid) : ''
	} catch {
		return ''
	}
}

function readStoredUserAvatar() {
	try {
		const auth = uni.getStorageSync('appAuthState')
		return auth?.userProfile?.avatar || auth?.shopProfile?.avatar || ''
	} catch {
		return ''
	}
}

function humanizeMessagePreview(raw) {
	if (raw == null) return ''
	if (typeof raw === 'object') {
		try {
			raw = JSON.stringify(raw)
		} catch (e) {
			return '您有一条新消息'
		}
	}
	const text = String(raw).trim()
	if (!text) return ''
	if (!text.startsWith('{')) return text
	try {
		const meta = JSON.parse(text)
		const bizType = meta.bizType || ''
		const sub = meta.sub || ''
		const staffName = meta.staffName || ''
		if (bizType === 'tip') {
			if (staffName && sub) {
				if (/金币$/.test(sub) || /^\d+金币$/.test(sub)) {
					return `您已成功打赏「${staffName}」${sub}`
				}
				return `您已成功送出「${sub}」给「${staffName}」`
			}
			if (sub) return `您已成功打赏「${sub}」`
			return '您有一条打赏通知'
		}
		if (sub) return String(sub)
		if (meta.orderId) return `订单 ${meta.orderId}`
		return '您有一条新的系统通知'
	} catch (e) {
		return text
	}
}

function mapMessageItemVo(vo = {}) {
	return {
		id: vo.id || '',
		type: vo.type || 'system',
		title: vo.title || '',
		preview: humanizeMessagePreview(vo.preview),
		time: vo.time || '',
		sortAt: vo.sortAt != null ? Number(vo.sortAt) || 0 : 0,
		unread: !!vo.unread,
		orderId: vo.orderId || '',
		staffId: vo.staffId || '',
		avatar: vo.avatar || vo.peerAvatar || '',
		chatRole: vo.chatRole === 'shop' ? 'shop' : 'user',
		linkRoute: vo.linkRoute || '',
		icon: vo.icon || 'bell-fill',
		iconColor: vo.iconColor || '#26A69A',
		iconBg: vo.iconBg || '#E8F8F5'
	}
}

function mapChatMessageVo(vo = {}) {
	const createTime = vo.createTime || ''
	const id = vo.id != null && String(vo.id) !== '' ? String(vo.id) : ''
	const type = vo.type || 'text'
	const content = vo.content || vo.text || ''
	const isMedia = type === 'image' || type === 'voice'
	return {
		id,
		type,
		self: !!vo.self,
		text: type === 'text' || type === 'card' ? content : content,
		url: isMedia && /^https?:\/\//i.test(String(content)) ? content : (vo.url || ''),
		avatar: vo.avatar || '',
		time: vo.time || (createTime ? String(createTime).slice(11, 16) : ''),
		createTime,
		ts: createTime ? Date.parse(String(createTime).replace(/-/g, '/')) || 0 : 0,
		read: vo.read !== false,
		duration: vo.duration != null ? Number(vo.duration) || 0 : 0,
		width: vo.width || '',
		height: vo.height || ''
	}
}

function mapReviewVo(vo = {}) {
	const rating = Number(vo.rating) || 0
	return {
		id: vo.id || '',
		userName: vo.userName || '',
		avatar: vo.avatar || LOGO,
		rating,
		level: vo.level || (rating >= 4 ? 'good' : rating === 3 ? 'medium' : 'medium'),
		content: vo.content || '',
		tags: Array.isArray(vo.tags) ? vo.tags : [],
		time: vo.time || '',
		orderId: vo.orderId || '',
		orderInfo: vo.orderInfo || '',
		merchantReply: vo.merchantReply || '',
		images: Array.isArray(vo.images) ? vo.images.filter(Boolean) : []
	}
}

function mapReviewSummaryVo(vo = {}) {
	return {
		score: vo.score || '5.0',
		scoreRounded: vo.scoreRounded != null ? vo.scoreRounded : Math.round(Number(vo.score) || 5),
		total: vo.total != null ? vo.total : 0,
		goodCount: vo.goodCount != null ? vo.goodCount : 0,
		mediumCount: vo.mediumCount != null ? vo.mediumCount : 0
	}
}

function chatContextKey(query = {}) {
	const role = query.role === 'shop' ? 'shop' : 'user'
	const orderId = query.orderId || DEFAULT_CHAT_ORDER_ID
	return `${role}:${orderId}`
}

/** GET /messages/center */
export async function getMessageCenter(role = 'user', { force = false } = {}) {
	const normalizedRole = 'user'
	if (force) {
		delete _messageCenterCache[normalizedRole]
		_messageCenterLoading[normalizedRole] = null
	}
	return withMockFallback(
		() => get('/messages/center', {
			role: normalizedRole
		}).then(res => {
			const data = unwrapSoulmate(res, '消息中心加载失败') || {}
			const preview = (data.previewList || []).map(mapMessageItemVo)
			const categories = mergeMessageCategories(data.categories || [])
			const unreadTotal = data.unreadTotal != null
				? Number(data.unreadTotal) || 0
				: categories.reduce((sum, c) => sum + (Number(c.unreadCount) || 0), 0)
			_messageCenterCache[normalizedRole] = preview
			_messageUnreadByRole[normalizedRole] = categories
			_messageUnreadTotal[normalizedRole] = unreadTotal
			return {
				categories,
				previewList: preview,
				unreadTotal
			}
		}),
		() => {
			const preview = createMessageCenterPreviewMock(normalizedRole)
			const categories = mergeMessageCategories([])
			_messageCenterCache[normalizedRole] = preview
			_messageUnreadByRole[normalizedRole] = categories
			_messageUnreadTotal[normalizedRole] = preview.filter(m => m.unread).length
			return {
				categories,
				previewList: preview,
				unreadTotal: _messageUnreadTotal[normalizedRole]
			}
		}
	)
}

/** GET /messages/unread — 角标轮询专用 */
export async function getMessageUnread(role = 'user') {
	const normalizedRole = 'user'
	return withMockFallback(
		() => get('/messages/unread', {
			role: normalizedRole
		}).then(res => {
			const data = unwrapSoulmate(res, '未读消息加载失败') || {}
			const categories = mergeMessageCategories(data.categories || [])
			const unreadTotal = data.unreadTotal != null
				? Number(data.unreadTotal) || 0
				: categories.reduce((sum, c) => sum + (Number(c.unreadCount) || 0), 0)
			_messageUnreadByRole[normalizedRole] = categories
			_messageUnreadTotal[normalizedRole] = unreadTotal
			return {
				categories,
				unreadTotal
			}
		}),
		() => {
			const categories = mergeMessageCategories([])
			_messageUnreadByRole[normalizedRole] = categories
			_messageUnreadTotal[normalizedRole] = 0
			return { categories, unreadTotal: 0 }
		}
	)
}

function mergeMessageCategories(apiCategories = []) {
	const unreadMap = {}
	;(apiCategories || []).forEach((c) => {
		if (c && c.type) unreadMap[c.type] = Number(c.unreadCount) || 0
	})
	return messageCategories.map((base) => ({
		...base,
		unreadCount: unreadMap[base.type] != null ? unreadMap[base.type] : 0
	}))
}

/** 用户端 TabBar「我的」角标（index=3） */
export function applyProfileTabBarMessageBadge(unreadTotal = 0) {
	const index = 3
	const total = Number(unreadTotal) || 0
	try {
		if (total > 0) {
			uni.setTabBarBadge({
				index,
				text: total > 99 ? '99+' : String(total)
			})
		} else {
			uni.removeTabBarBadge({ index })
		}
	} catch (e) {
		/* 非 tabBar 页调用可能失败，忽略 */
	}
}

const MESSAGE_UNREAD_EVENT = 'message-unread-updated'

export function emitMessageUnreadUpdated(payload) {
	try {
		uni.$emit(MESSAGE_UNREAD_EVENT, payload || {
			unreadTotal: getCachedMessageUnreadTotal('user'),
			categories: getCachedMessageCategories('user')
		})
	} catch (e) {
		/* ignore */
	}
}

export function onMessageUnreadUpdated(handler) {
	if (typeof handler !== 'function') return () => {}
	uni.$on(MESSAGE_UNREAD_EVENT, handler)
	return () => {
		try {
			uni.$off(MESSAGE_UNREAD_EVENT, handler)
		} catch (e) {
			/* ignore */
		}
	}
}

/** 刷新消息未读并同步 TabBar（走 /messages/unread） */
export async function refreshMessageUnreadBadge(role = 'user') {
	const normalizedRole = 'user'
	if (!hasAuthToken() || USE_MOCK) {
		applyProfileTabBarMessageBadge(0)
		const empty = { unreadTotal: 0, categories: mergeMessageCategories([]) }
		emitMessageUnreadUpdated(empty)
		return empty
	}
	try {
		const data = await getMessageUnread(normalizedRole)
		applyProfileTabBarMessageBadge(data.unreadTotal || 0)
		const payload = {
			unreadTotal: data.unreadTotal || 0,
			categories: data.categories || mergeMessageCategories([])
		}
		emitMessageUnreadUpdated(payload)
		return payload
	} catch (e) {
		console.warn('[soulmate-api-adapter] refresh message badge:', e?.message || e)
		const fallback = {
			unreadTotal: _messageUnreadTotal[normalizedRole] || 0,
			categories: _messageUnreadByRole[normalizedRole] || mergeMessageCategories([])
		}
		applyProfileTabBarMessageBadge(fallback.unreadTotal)
		return fallback
	}
}

export function getCachedMessageCategories(role = 'user') {
	return (_messageUnreadByRole.user || mergeMessageCategories([])).map((c) => ({ ...c }))
}

export function getCachedMessageUnreadTotal(role = 'user') {
	return _messageUnreadTotal.user || 0
}

function createMessageCenterPreviewMock(role = 'user') {
	const all = role === 'shop' ? shopMessageCenterAll : messageCenterAll
	const ids = role === 'shop' ? ['smsg1', 'smsg4', 'smsg7', 'smsg10'] : ['1', '2', '4', '7']
	return all.filter(m => ids.includes(m.id)).map(m => ({ ...m }))
}

function ensureMessageCenterLoaded(role = 'user', { force = false } = {}) {
	if (USE_MOCK) return Promise.resolve(createMessageCenterPreviewMock(role))
	if (!hasAuthToken()) return Promise.resolve([])
	if (force) {
		delete _messageCenterCache[role]
		_messageCenterLoading[role] = null
	}
	if (_messageCenterCache[role]) return Promise.resolve(_messageCenterCache[role])
	if (_messageCenterLoading[role]) return _messageCenterLoading[role]
	_messageCenterLoading[role] = getMessageCenter(role)
		.then((data) => data.previewList || [])
		.catch((e) => {
			console.warn('[soulmate-api-adapter] message center:', e?.message || e)
			return []
		})
		.finally(() => {
			_messageCenterLoading[role] = null
		})
	return _messageCenterLoading[role]
}

/** GET /messages/category */
export async function getMessageCategory(role = 'user', type = 'chat', page = 1, limit = 15, { force = false } = {}) {
	const cacheKey = `user:${type}`
	return withMockFallback(
		() => get('/messages/category', {
			role: 'user',
			type,
			page,
			limit
		}).then(res => {
			const pageVo = unwrapSoulmate(res, '消息分类加载失败') || {}
			const list = (pageVo.list || []).map(mapMessageItemVo)
			const total = pageVo.total != null ? Number(pageVo.total) || 0 : list.length
			if (page <= 1 || force) {
				_messageCategoryCache[cacheKey] = list
			} else if (Array.isArray(_messageCategoryCache[cacheKey])) {
				const seen = new Set(_messageCategoryCache[cacheKey].map(m => String(m.id)))
				list.forEach((m) => {
					if (!seen.has(String(m.id))) _messageCategoryCache[cacheKey].push(m)
				})
			} else {
				_messageCategoryCache[cacheKey] = list
			}
			_messageCategoryMeta[cacheKey] = {
				total,
				page,
				limit,
				hasMore: page * limit < total
			}
			return {
				list,
				total,
				page,
				limit,
				hasMore: page * limit < total
			}
		}),
		() => {
			const list = createMessageListByTypeMock(type, role)
			return {
				list,
				total: list.length,
				page: 1,
				limit,
				hasMore: false
			}
		}
	)
}

/** GET /messages/feed — 消息中心混合列表分页 */
export async function getMessageFeed(page = 1, limit = 15) {
	return withMockFallback(
		() => get('/messages/feed', {
			role: 'user',
			page,
			limit
		}).then(res => {
			const pageVo = unwrapSoulmate(res, '消息动态加载失败') || {}
			const list = (pageVo.list || []).map(mapMessageItemVo)
			const total = pageVo.total != null ? Number(pageVo.total) || 0 : list.length
			return {
				list,
				total,
				page,
				limit,
				hasMore: page * limit < total
			}
		}),
		() => ({
			list: createMessageCenterPreviewMock('user'),
			total: 0,
			page: 1,
			limit,
			hasMore: false
		})
	)
}

function createMessageListByTypeMock(type, role = 'user') {
	const all = role === 'shop' ? shopMessageCenterAll : messageCenterAll
	return all.filter(m => m.type === type).map(m => ({ ...m }))
}

function ensureMessageCategoryLoaded(type, role = 'user', { force = false } = {}) {
	if (USE_MOCK) return Promise.resolve(createMessageListByTypeMock(type, 'user'))
	if (!hasAuthToken()) return Promise.resolve([])
	const cacheKey = `user:${type}`
	if (force) {
		delete _messageCategoryCache[cacheKey]
		_messageCategoryLoading[cacheKey] = null
	}
	if (_messageCategoryCache[cacheKey] && !force) return Promise.resolve(_messageCategoryCache[cacheKey])
	if (_messageCategoryLoading[cacheKey]) return _messageCategoryLoading[cacheKey]
	_messageCategoryLoading[cacheKey] = getMessageCategory('user', type, 1, 15, { force: true })
		.then((pageVo) => pageVo.list || [])
		.catch((e) => {
			console.warn('[soulmate-api-adapter] message category:', e?.message || e)
			return []
		})
		.finally(() => {
			_messageCategoryLoading[cacheKey] = null
		})
	return _messageCategoryLoading[cacheKey]
}

/** POST /messages/read */
export async function markMessagesRead(payload = {}) {
	return withMockFallback(
		() => postJson('/messages/read', payload).then(res => {
			unwrapSoulmate(res, '标记已读失败')
			const role = 'user'
			const category = payload.category
			if (category) {
				const cacheKey = `${role}:${category}`
				if (Array.isArray(_messageCategoryCache[cacheKey])) {
					_messageCategoryCache[cacheKey] = _messageCategoryCache[cacheKey].map((m) => {
						if (payload.messageIds && payload.messageIds.length) {
							return payload.messageIds.includes(m.id) ? { ...m, unread: false } : m
						}
						return { ...m, unread: false }
					})
				}
				if (Array.isArray(_messageCenterCache[role])) {
					_messageCenterCache[role] = _messageCenterCache[role].map((m) => {
						if (m.type !== category) return m
						if (payload.messageIds && payload.messageIds.length) {
							return payload.messageIds.includes(m.id) ? { ...m, unread: false } : m
						}
						return { ...m, unread: false }
					})
				}
				if (Array.isArray(_messageUnreadByRole[role])) {
					_messageUnreadByRole[role] = _messageUnreadByRole[role].map((c) => {
						if (c.type !== category) return c
						if (payload.messageIds && payload.messageIds.length) {
							const next = Math.max(0, (Number(c.unreadCount) || 0) - payload.messageIds.length)
							return { ...c, unreadCount: next }
						}
						return { ...c, unreadCount: 0 }
					})
					_messageUnreadTotal[role] = _messageUnreadByRole[role].reduce(
						(sum, c) => sum + (Number(c.unreadCount) || 0),
						0
					)
					applyProfileTabBarMessageBadge(_messageUnreadTotal[role])
					emitMessageUnreadUpdated({
						unreadTotal: _messageUnreadTotal[role],
						categories: getCachedMessageCategories(role)
					})
				}
			}
			return true
		}),
		() => true
	)
}

function markMessageItemReadAsync(item = {}, role = 'user') {
	if (!item || !hasAuthToken() || USE_MOCK) return
	const body = {
		category: item.type,
		role
	}
	if (item.type === 'chat') {
		body.sessionId = item.id
	} else if (item.id) {
		body.messageIds = [String(item.id)]
	}
	markMessagesRead(body).catch((e) => {
		console.warn('[soulmate-api-adapter] mark read:', e?.message || e)
	})
}

/** 进入分类页后将该分类全部标为已读（统一未读角标） */
export async function markMessageCategoryRead(type, role = 'user') {
	if (!type || type === 'chat' || !hasAuthToken() || USE_MOCK) return false
	return markMessagesRead({ category: type, role }).catch(() => false)
}

/** 消息中心「全部已读」 */
export async function markAllMessagesRead(role = 'user') {
	if (!hasAuthToken() || USE_MOCK) {
		_messageUnreadByRole.user = mergeMessageCategories([])
		_messageUnreadTotal.user = 0
		applyProfileTabBarMessageBadge(0)
		emitMessageUnreadUpdated({
			unreadTotal: 0,
			categories: mergeMessageCategories([])
		})
		return true
	}
	return withMockFallback(
		() => postJson('/messages/read-all', {}).then(res => {
			unwrapSoulmate(res, '全部已读失败')
			_messageUnreadByRole.user = mergeMessageCategories([])
			_messageUnreadTotal.user = 0
			if (Array.isArray(_messageCenterCache.user)) {
				_messageCenterCache.user = _messageCenterCache.user.map((m) => ({ ...m, unread: false }))
			}
			Object.keys(_messageCategoryCache).forEach((key) => {
				if (Array.isArray(_messageCategoryCache[key])) {
					_messageCategoryCache[key] = _messageCategoryCache[key].map((m) => ({ ...m, unread: false }))
				}
			})
			applyProfileTabBarMessageBadge(0)
			emitMessageUnreadUpdated({
				unreadTotal: 0,
				categories: mergeMessageCategories([])
			})
			return true
		}),
		() => true
	)
}

/** GET /chats/sessions */
export async function getChatSessions(role = 'user', orderNo = '', page = 1, limit = 10) {
	const cacheKey = `${role}:${orderNo || '_all'}`
	return withMockFallback(
		() => {
			const params = {
				role,
				page,
				limit
			}
			if (orderNo) params.orderNo = orderNo
			return get('/chats/sessions', params).then(res => {
				const pageVo = unwrapSoulmate(res, '聊天会话加载失败') || {}
				const list = pageVo.list || []
				_chatSessionCache[cacheKey] = list
				if (orderNo && list[0]?.sessionId) {
					// 详情页按订单取会话：缓存单条，避免与列表数组混淆
					_chatSessionCache[`${role}:${orderNo}:one`] = list[0]
				}
				return list
			})
		},
		() => []
	)
}

function ensureChatSessionLoaded(role, orderNo, { force = false } = {}) {
	if (USE_MOCK || !hasAuthToken() || !orderNo) return Promise.resolve(null)
	const listKey = `${role}:${orderNo}`
	const oneKey = `${role}:${orderNo}:one`
	if (force) {
		delete _chatSessionCache[listKey]
		delete _chatSessionCache[oneKey]
		_chatSessionLoading[listKey] = null
	}
	if (!force && _chatSessionCache[oneKey]?.sessionId) {
		return Promise.resolve(_chatSessionCache[oneKey])
	}
	if (_chatSessionLoading[listKey]) return _chatSessionLoading[listKey]
	_chatSessionLoading[listKey] = getChatSessions(role, orderNo)
		.then(list => {
			const session = list?.[0] || null
			if (session?.sessionId) _chatSessionCache[oneKey] = session
			return session
		})
		.catch((e) => {
			console.warn('[soulmate-api-adapter] chat session:', e?.message || e)
			return null
		})
		.finally(() => {
			_chatSessionLoading[listKey] = null
		})
	return _chatSessionLoading[listKey]
}

/** GET /chats/{sessionId}/messages */
export async function getChatMessages(sessionId, page = 1, limit = 50) {
	if (!sessionId) return []
	return withMockFallback(
		() => get(`/chats/${encodeURIComponent(sessionId)}/messages`, {
			page,
			limit
		}).then(res => {
			const pageVo = unwrapSoulmate(res, '聊天记录加载失败') || {}
			const list = (pageVo.list || []).map(mapChatMessageVo)
			_chatMessagesCache[sessionId] = list
			return list
		}),
		() => []
	)
}

function ensureChatMessagesLoaded(sessionId, { force = false } = {}) {
	if (USE_MOCK || !hasAuthToken() || !sessionId) {
		return Promise.resolve(USE_MOCK ? soulMateChatMessages.map(m => ({ ...m })) : [])
	}
	if (force) {
		delete _chatMessagesCache[sessionId]
		_chatMessagesLoading[sessionId] = null
	}
	if (_chatMessagesCache[sessionId] && !force) return Promise.resolve(_chatMessagesCache[sessionId])
	if (_chatMessagesLoading[sessionId]) return _chatMessagesLoading[sessionId]
	_chatMessagesLoading[sessionId] = getChatMessages(sessionId)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] chat messages:', e?.message || e)
			return []
		})
		.finally(() => {
			_chatMessagesLoading[sessionId] = null
		})
	return _chatMessagesLoading[sessionId]
}

/** POST /chats/{sessionId}/messages */
export async function sendChatMessage(sessionId, payload = {}) {
	return withMockFallback(
		() => postJson(`/chats/${encodeURIComponent(sessionId)}/messages`, payload).then(res => {
			const vo = unwrapSoulmate(res, '发送消息失败') || {}
			const mapped = mapChatMessageVo(vo)
			if (sessionId && Array.isArray(_chatMessagesCache[sessionId])) {
				const exists = _chatMessagesCache[sessionId].some(m => String(m.id) === String(mapped.id))
				if (!exists) _chatMessagesCache[sessionId].push(mapped)
			}
			return mapped
		}),
		() => {
			const type = payload.type || 'text'
			const content = payload.content || ''
			const isMedia = type === 'image' || type === 'voice'
			return {
				id: Date.now(),
				type,
				self: true,
				text: content,
				url: isMedia && /^https?:\/\//i.test(String(content)) ? content : '',
				time: new Date().toTimeString().slice(0, 5),
				read: true,
				duration: payload.duration,
				width: payload.width || '',
				height: payload.height || ''
			}
		}
	)
}

/** DELETE /chats/{sessionId}/messages — 清空会话聊天记录 */
export async function clearChatMessages(sessionId) {
	const id = String(sessionId || '').trim()
	if (!id) throw new Error('会话未就绪')
	return withMockFallback(
		() => del(`/chats/${encodeURIComponent(id)}/messages`).then(res => {
			unwrapSoulmate(res, '清空聊天记录失败')
			delete _chatMessagesCache[id]
			return true
		}),
		() => {
			delete _chatMessagesCache[id]
			return true
		}
	)
}

/** WebSocket /chatSocket/{userId} — 心跳 / 重连 / 关闭 由 chat-socket.js 统一管理 */
export function connectChatSocket(options = {}) {
	if (USE_MOCK) return Promise.resolve(null)
	const userHandler = typeof options.onMessage === 'function' ? options.onMessage : null
	return openChatSocket({
		userId: options.userId || readStoredUserId(),
		sessionId: options.sessionId || '',
		peerUserId: options.peerUserId || '',
		force: !!options.force,
		onStatusChange: options.onStatusChange,
		onMessage: (json) => {
			// 无论能否 map，都通知页面拉服务端记录（避免缺字段时静默丢掉）
			const contentId = json && (json.chatContentId != null ? json.chatContentId : json.id)
			let mapped = null
			if (contentId != null && String(contentId) !== '') {
				const createTime = json.createTime || ''
				mapped = mapChatMessageVo({
					id: String(contentId),
					content: json.content,
					avatar: json.avatar || '',
					type: json.messageType === '3' || json.messageType === 3
						? 'voice'
						: (json.messageType === '2' || json.messageType === 2 ? 'image' : 'text'),
					self: false,
					createTime,
					time: createTime ? String(createTime).slice(11, 16) : '',
					duration: json.voiceLength ? Number(json.voiceLength) : undefined,
					width: json.width || '',
					height: json.height || ''
				})
				const meta = getChatSocketMeta()
				const sid = json.sessionNo || meta.sessionId
				if (sid) {
					if (!_chatMessagesCache[sid]) _chatMessagesCache[sid] = []
					const exists = _chatMessagesCache[sid].some(m => String(m.id) === String(mapped.id))
					if (!exists) _chatMessagesCache[sid].push(mapped)
				}
			} else {
				console.warn('[chat-socket] message without chatContentId, still notify page to reload')
			}
			if (userHandler) userHandler(mapped, json || {})
		}
	})
}

export function closeChatSocket(manual = true) {
	shutdownChatSocket(manual)
}

export function sendChatSocketMessage(payload = {}) {
	if (USE_MOCK || !isChatSocketOpen()) return Promise.resolve(false)
	const meta = getChatSocketMeta()
	return rawSendChatSocketMessage({
		...payload,
		userId: payload.userId || meta.peerUserId,
		chatConversationId: payload.chatConversationId || ''
	})
}

export {
	isChatSocketOpen,
	getChatSocketStatus,
	getChatSocketMeta,
	updateChatSocketContext
}

function decodeQueryName(raw) {
	if (!raw) return ''
	try {
		return decodeURIComponent(String(raw))
	} catch {
		return String(raw)
	}
}

function loadChatContextFromApi(query = {}, { force = false } = {}) {
	const role = query.role === 'shop' ? 'shop' : 'user'
	const orderId = query.orderId || ''
	const key = chatContextKey(query)
	const fallbackName = decodeQueryName(query.name) || '对方'
	if (USE_MOCK || !hasAuthToken()) return Promise.resolve(null)
	if (!orderId) {
		return Promise.resolve({
			orderId: '',
			sessionId: '',
			role,
			name: fallbackName,
			peerAvatar: '',
			selfAvatar: readStoredUserAvatar(),
			messages: []
		})
	}

	return ensureChatSessionLoaded(role, orderId, { force }).then(async (session) => {
		if (!session?.sessionId) {
			return {
				orderId,
				sessionId: '',
				role,
				staffId: query.staffId || '',
				name: fallbackName,
				peerAvatar: '',
				selfAvatar: readStoredUserAvatar(),
				online: false,
				timeDivider: formatChatClock(),
				appointmentCard: { ...chatAppointmentCard },
				messages: []
			}
		}
		const messages = await ensureChatMessagesLoaded(session.sessionId, { force: true })
		const ctx = {
			orderId,
			sessionId: session.sessionId,
			chatConversationId: session.chatConversationId || '',
			peerUserId: session.peerUserId || '',
			peerAvatar: session.peerAvatar || '',
			selfAvatar: readStoredUserAvatar(),
			role,
			staffId: query.staffId || session.staffId || '',
			name: session.peerName || fallbackName,
			online: true,
			timeDivider: messages[0]?.time || formatChatClock(),
			appointmentCard: { ...chatAppointmentCard },
			messages: messages.map(m => ({ ...m }))
		}
		_chatMessagesCache[`ctx:${key}`] = ctx
		return ctx
	}).catch((e) => {
		console.warn('[soulmate-api-adapter] chat context:', e?.message || e)
		return null
	})
}

function formatChatClock() {
	const d = new Date()
	return `${String(d.getHours()).padStart(2, '0')}:${String(d.getMinutes()).padStart(2, '0')}`
}

/** 异步加载聊天上下文（真实接口，不混入旧 mock 消息） */
export async function loadChatContext(query = {}, { force = true } = {}) {
	const fallbackName = decodeQueryName(query.name) || '对方'
	if (USE_MOCK) {
		return resolveChatContext(query)
	}
	if (!hasAuthToken()) {
		return {
			orderId: query.orderId || '',
			sessionId: '',
			role: query.role === 'shop' ? 'shop' : 'user',
			name: fallbackName,
			peerAvatar: '',
			selfAvatar: '',
			messages: []
		}
	}
	const key = chatContextKey(query)
	if (force) {
		delete _chatMessagesCache[`ctx:${key}`]
	}
	const ctx = await loadChatContextFromApi(query, { force })
	if (ctx) {
		return {
			...ctx,
			name: ctx.name || fallbackName,
			selfAvatar: ctx.selfAvatar || readStoredUserAvatar()
		}
	}
	return {
		orderId: query.orderId || '',
		sessionId: '',
		role: query.role === 'shop' ? 'shop' : 'user',
		staffId: query.staffId || '',
		name: fallbackName,
		peerAvatar: '',
		selfAvatar: readStoredUserAvatar(),
		online: false,
		timeDivider: formatChatClock(),
		appointmentCard: { ...chatAppointmentCard },
		messages: []
	}
}

/** 仅刷新消息列表（进入后轮询 / 回到前台） */
export async function reloadChatMessages(sessionId) {
	if (!sessionId || USE_MOCK || !hasAuthToken()) return []
	return getChatMessages(sessionId, 1, 100)
}

/** POST /reviews */
export async function submitReview(payload = {}) {
	return withMockFallback(
		() => postJson('/reviews', {
			orderId: payload.orderNo || payload.orderId,
			score: payload.score,
			content: payload.content,
			images: payload.images || []
		}).then(res => {
			const vo = unwrapSoulmate(res, '评价提交失败') || {}
			return mapReviewVo(vo)
		}),
		() => mapReviewVo({
			id: `local_${Date.now()}`,
			userName: '我',
			rating: payload.score,
			content: payload.content,
			orderId: payload.orderNo,
			time: payload.submittedAt
		})
	)
}

/** GET /reviews — force=true 时绕过缓存重新拉取 */
export async function getReviews(role = 'user', filter = 'all', page = 1, limit = DEFAULT_PAGE_SIZE, { force = false } = {}) {
	const cacheKey = `${role}:${filter}`
	if (force) {
		delete _reviewListCache[cacheKey]
		delete _reviewListCache[role]
		_reviewListLoading[cacheKey] = null
	}
	return withMockFallback(
		() => get('/reviews', {
			role,
			filter,
			page,
			limit
		}).then(res => {
			const pageVo = unwrapSoulmate(res, '评价列表加载失败') || {}
			const list = (pageVo.list || []).map(mapReviewVo)
			_reviewListCache[cacheKey] = list
			_reviewListCache[role] = list
			return list
		}),
		() => createEvaluationReviewListMock(role)
	)
}

function createEvaluationReviewListMock(role = 'user') {
	const list = evaluationReviewCatalog.map(r => ({ ...r }))
	try {
		const stored = uni.getStorageSync(EVAL_SUBMIT_KEY)
		if (Array.isArray(stored)) {
			stored.forEach((item, idx) => {
				list.unshift({
					id: `draft_${idx}_${item.orderNo}`,
					userName: '我',
					avatar: LOGO,
					rating: Number(item.score) || 5,
					level: (Number(item.score) || 5) >= 4 ? 'good' : 'medium',
					content: item.content || `已完成对 ${item.staffName} 的评价`,
					tags: [item.serviceType || '服务评价'],
					time: item.submittedAt,
					orderId: item.orderNo,
					serviceType: item.serviceType,
					merchantReply: '感谢您的反馈，我们会继续优化服务体验。'
				})
			})
		}
	} catch {
		/* ignore */
	}
	const replyMap = getEvaluationReplyMap()
	return list.map(item => ({
		...item,
		merchantReply: replyMap[item.id] || item.merchantReply || ''
	}))
}

function ensureReviewListLoaded(role = 'user', filter = 'all') {
	if (USE_MOCK || !hasAuthToken()) return Promise.resolve(createEvaluationReviewListMock(role))
	const cacheKey = `${role}:${filter}`
	if (_reviewListCache[cacheKey] || _reviewListCache[role]) {
		return Promise.resolve(_reviewListCache[cacheKey] || _reviewListCache[role])
	}
	if (_reviewListLoading[cacheKey]) return _reviewListLoading[cacheKey]
	_reviewListLoading[cacheKey] = getReviews(role, filter)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] reviews:', e?.message || e)
			return createEvaluationReviewListMock(role)
		})
		.finally(() => {
			_reviewListLoading[cacheKey] = null
		})
	return _reviewListLoading[cacheKey]
}

/** GET /reviews/summary */
export async function getReviewSummary(role = 'user', { force = false } = {}) {
	if (force) {
		delete _reviewSummaryCache[role]
		_reviewSummaryLoading[role] = null
	}
	return withMockFallback(
		() => get('/reviews/summary', {
			role
		}).then(res => {
			const data = unwrapSoulmate(res, '评价摘要加载失败') || {}
			const mapped = mapReviewSummaryVo(data)
			_reviewSummaryCache[role] = mapped
			return mapped
		}),
		() => getEvaluationSummaryMock(role)
	)
}

/** GET /staffs/{staffId}/reviews — 店员主页公开评价 */
export async function getStaffPublicReviews(staffId, page = 1, limit = 10, filter = 'all') {
	const result = await fetchStaffPublicReviewsPage({ staffId, page, limit, filter })
	return result.list
}

/** GET /staffs/{staffId}/reviews — 分页 */
export async function fetchStaffPublicReviewsPage({
	staffId,
	page = 1,
	limit = DEFAULT_PAGE_SIZE,
	filter = 'all',
	reset = false
} = {}) {
	const curPage = reset ? 1 : page
	if (!staffId) {
		return parsePageResult({ list: [], total: 0, page: curPage, limit }, curPage, limit)
	}
	return withMockFallback(
		() => get(`/staffs/${encodeURIComponent(staffId)}/reviews`, {
			page: curPage,
			limit,
			filter
		}).then(res => {
			const pageVo = unwrapSoulmate(res, '店员评价加载失败') || {}
			return parsePageResult({
				list: (pageVo.list || []).map(mapReviewVo),
				total: pageVo.total,
				page: pageVo.page ?? curPage,
				limit: pageVo.limit ?? limit
			}, curPage, limit)
		}),
		() => {
			const all = createEvaluationReviewListMock('shop')
			const start = (curPage - 1) * limit
			return parsePageResult({
				list: all.slice(start, start + limit),
				total: all.length,
				page: curPage,
				limit
			}, curPage, limit)
		}
	)
}

/** GET /staffs/{staffId}/reviews/summary — 店员主页公开评价摘要 */
export async function getStaffPublicReviewSummary(staffId) {
	if (!staffId) {
		return mapReviewSummaryVo({ score: '0.0', scoreRounded: 0, total: 0, goodCount: 0, mediumCount: 0 })
	}
	return withMockFallback(
		() => get(`/staffs/${encodeURIComponent(staffId)}/reviews/summary`).then(res => {
			const data = unwrapSoulmate(res, '店员评价摘要加载失败') || {}
			return mapReviewSummaryVo(data)
		}),
		() => getEvaluationSummaryMock('shop')
	)
}

function getEvaluationSummaryMock(role = 'user') {
	const list = createEvaluationReviewListMock(role)
	const goodCount = list.filter(item => item.rating >= 4).length
	const mediumCount = list.filter(item => item.rating === 3).length
	const score = list.length ? (list.reduce((sum, item) => sum + Number(item.rating || 0), 0) / list.length).toFixed(1) : '5.0'
	return {
		...evaluationSummary,
		score,
		scoreRounded: Math.round(Number(score) || 0),
		total: list.length,
		goodCount,
		mediumCount
	}
}

function ensureReviewSummaryLoaded(role = 'user') {
	if (USE_MOCK || !hasAuthToken()) return Promise.resolve(getEvaluationSummaryMock(role))
	if (_reviewSummaryCache[role]) return Promise.resolve(_reviewSummaryCache[role])
	if (_reviewSummaryLoading[role]) return _reviewSummaryLoading[role]
	_reviewSummaryLoading[role] = getReviewSummary(role)
		.catch((e) => {
			console.warn('[soulmate-api-adapter] review summary:', e?.message || e)
			return getEvaluationSummaryMock(role)
		})
		.finally(() => {
			_reviewSummaryLoading[role] = null
		})
	return _reviewSummaryLoading[role]
}

/** POST /reviews/{reviewId}/reply */
export async function replyReview(reviewId, reply) {
	return withMockFallback(
		() => postJson(`/reviews/${encodeURIComponent(reviewId)}/reply`, {
			reply
		}).then(res => {
			const vo = unwrapSoulmate(res, '回复评价失败') || {}
			const mapped = mapReviewVo(vo)
			Object.keys(_reviewListCache).forEach((key) => {
				const list = _reviewListCache[key]
				if (!Array.isArray(list)) return
				const idx = list.findIndex(item => item.id === reviewId)
				if (idx >= 0) list[idx] = { ...list[idx], ...mapped }
			})
			return mapped
		}),
		() => {
			saveEvaluationReplyMock(reviewId, reply)
			return { id: reviewId, merchantReply: reply }
		}
	)
}

function saveEvaluationReplyMock(reviewId, reply) {
	const next = getEvaluationReplyMap()
	next[reviewId] = reply
	uni.setStorageSync(EVAL_REPLY_KEY, next)
	return next
}

/** 评价中心 — 对齐 评价中心.png 综合评分与筛选计数 */
export const evaluationSummary = {
	score: '4.9',
	scoreRounded: 5,
	total: 1245,
	goodCount: 1200,
	mediumCount: 35
}

/** 评价中心列表 — 字段对齐设计图（头像 logo 占位） */
export const evaluationReviewCatalog = [{
		id: 'ev1',
		userName: 'xx_1234',
		time: '2026-06-09 15:30',
		rating: 5,
		content: '沐沐的声音真的太治愈了，聊了一个小时感觉心情好多了，以后还会再来的！',
		orderInfo: '语音聊天 1小时',
		orderId: 'SD20260607001',
		level: 'good',
		merchantReply: ''
	},
	{
		id: 'ev2',
		userName: '阿星',
		time: '2026-06-09 13:45',
		rating: 5,
		content: '非常准时，服务态度很好，很有耐心。',
		orderInfo: '文字聊天 30分钟',
		orderId: 'SD20260609001',
		level: 'good',
		merchantReply: '谢谢支持，欢迎下次光临~'
	},
	{
		id: 'ev3',
		userName: '小月亮',
		time: '2026-06-08 20:12',
		rating: 3,
		content: '整体还可以，就是回复稍微慢了一点，希望下次能更快一些。',
		orderInfo: '游戏陪玩 1小时',
		orderId: 'SD20260605002',
		level: 'medium',
		merchantReply: ''
	},
	{
		id: 'ev4',
		userName: '晴天',
		time: '2026-06-07 18:20',
		rating: 5,
		content: '温柔耐心，聊完心情好了很多，下次还来找沐沐。',
		orderInfo: '文语连麦 30分钟',
		orderId: 'SM202310248892',
		level: 'good',
		merchantReply: '感谢晴天的信任，随时欢迎~'
	}
]

export function createEvaluationReviewList() {
	const role = detectPageRole('user')
	if (!USE_MOCK && hasAuthToken()) {
		ensureReviewListLoaded(role)
		if (Array.isArray(_reviewListCache[role])) {
			return _reviewListCache[role].map(item => ({ ...item }))
		}
		return []
	}
	if (!USE_MOCK) return []
	return createEvaluationReviewListMock(role)
}

export function getEvaluationSummary() {
	const role = detectPageRole('user')
	if (!USE_MOCK && hasAuthToken()) {
		ensureReviewSummaryLoaded(role)
		if (_reviewSummaryCache[role]) {
			return { ..._reviewSummaryCache[role] }
		}
		return { avgScore: 0, total: 0, goodRate: 0, scoreDist: [] }
	}
	if (!USE_MOCK) return { avgScore: 0, total: 0, goodRate: 0, scoreDist: [] }
	return getEvaluationSummaryMock(role)
}

export const EVAL_REPLY_KEY = 'evalReplyDraft'

export function getEvaluationReplyMap() {
	try {
		const raw = uni.getStorageSync(EVAL_REPLY_KEY)
		if (raw && typeof raw === 'object') return { ...raw }
	} catch (e) {
		/* ignore */
	}
	return {}
}

export function saveEvaluationReply(reviewId, reply) {
	if (!USE_MOCK && hasAuthToken()) {
		return replyReview(reviewId, reply)
	}
	return Promise.resolve(saveEvaluationReplyMock(reviewId, reply))
}

/** 聊天详情 — 对齐 聊天详情.png SoulMate 会话 */
export const DEFAULT_CHAT_ORDER_ID = 'SM202310248892'

export const soulMateChatMessages = [{
		id: 1,
		type: 'text',
		self: false,
		text: '你好，我想咨询一下关于"SoulMate"的情感咨询服务，目前还有空档位吗？',
		time: '14:31'
	},
	{
		id: 2,
		type: 'text',
		self: true,
		text: '你好！很高兴为您服务。目前我们的资深导师在下午16:00还有一个预约名额。',
		time: '14:32',
		read: true
	},
	{
		id: 3,
		type: 'text',
		self: false,
		text: '好的，没问题。请帮我预留那个位置。',
		time: '14:33'
	},
	{
		id: 4,
		type: 'card',
		self: true,
		time: '14:34',
		read: true
	}
]

export const chatAppointmentCard = {
	title: 'SoulMate 情感咨询',
	time: '今日 16:00',
	mentor: '资深情感导师 · 已预留',
	cover: LOGO
}

/** 根据入口参数解析聊天上下文（订单/对方昵称/角色） */
export function resolveChatContext(query = {}) {
	const key = chatContextKey(query)
	if (!USE_MOCK && hasAuthToken()) {
		const cached = _chatMessagesCache[`ctx:${key}`]
		if (cached) {
			return {
				...cached,
				messages: (cached.messages || []).map(m => ({ ...m }))
			}
		}
		// 异步拉取；同步先返回空消息，避免展示旧 mock 会话
		loadChatContextFromApi(query, { force: true }).catch(() => null)
		const orderId = query.orderId || ''
		const role = query.role === 'user' ? 'user' : 'shop'
		let name = '对方'
		if (query.name) {
			try {
				name = decodeURIComponent(query.name)
			} catch {
				name = query.name
			}
		}
		return {
			orderId,
			sessionId: '',
			role,
			staffId: query.staffId || '',
			name,
			online: false,
			timeDivider: formatChatClock(),
			appointmentCard: { ...chatAppointmentCard },
			messages: []
		}
	}

	const orderId = query.orderId || DEFAULT_CHAT_ORDER_ID
	const role = query.role === 'user' ? 'user' : 'shop'
	const order = role === 'user' ? getUserOrderById(orderId) : getShopOrderById(orderId)
	let name = '_1234'
	if (query.name) {
		try {
			name = decodeURIComponent(query.name)
		} catch {
			name = query.name
		}
	} else if (role === 'user') {
		name = shopWorkbenchProfile.name || '沐沐'
	} else if (order?.customerName) {
		name = order.customerName
	}
	return {
		orderId,
		order,
		role,
		staffId: query.staffId || order?.staffId || 's2',
		name,
		online: true,
		timeDivider: '14:30',
		appointmentCard: {
			...chatAppointmentCard
		},
		messages: soulMateChatMessages.map(m => ({
			...m
		}))
	}
}

/** 消息中心 · 四色分类入口 — 对齐 消息中心.png */
export const messageCategories = [{
		type: 'chat',
		label: '私聊消息',
		icon: 'account-fill',
		iconColor: '#7A59FF',
		bgColor: '#F0EBFF'
	},
	{
		type: 'system',
		label: '系统通知',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		bgColor: '#E8F8F5'
	},
	{
		type: 'tip',
		label: '打赏通知',
		icon: 'heart-fill',
		iconColor: '#FF6B9D',
		bgColor: '#FFF0F5'
	},
	{
		type: 'eval',
		label: '评价通知',
		icon: 'star-fill',
		iconColor: '#FFB800',
		bgColor: '#FFF8E6'
	}
]

/** 消息中心 · 全量假数据（category 按 type 过滤，每类 ≥3 条） */
export const messageCenterAll = [{
		id: '1',
		type: 'chat',
		title: '🐰🐰_1234',
		preview: '你好，请问现在可以接单吗？',
		time: '14:30',
		unread: true,
		orderId: 'SM8291039',
		staffId: 's2'
	},
	{
		id: '2',
		type: 'chat',
		title: '阿星',
		preview: '谢谢你的陪伴，今天很开心。',
		time: '12:00',
		unread: false,
		orderId: 'SM8291038',
		staffId: 's2'
	},
	{
		id: '3',
		type: 'chat',
		title: '小雨',
		preview: '明天还能约吗？',
		time: '10:15',
		unread: false,
		orderId: 'SM8291040',
		staffId: 's3'
	},
	{
		id: '4',
		type: 'system',
		title: '系统通知',
		preview: '您的充值订单已到账，可前往钱包明细查看记录',
		time: '昨天',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		iconBg: '#E8F8F5',
		linkRoute: '/pages/wallet/transactions'
	},
	{
		id: '5',
		type: 'system',
		title: '系统通知',
		preview: '平台将于今晚进行系统维护',
		time: '前天',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		iconBg: '#E8F8F5',
		linkRoute: '/pages/agreement/index'
	},
	{
		id: '6',
		type: 'system',
		title: '系统通知',
		preview: '平台新增设置页，您可统一管理协议与账号安全',
		time: '3天前',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		iconBg: '#E8F8F5',
		linkRoute: '/pages/settings/index'
	},
	{
		id: '7',
		type: 'tip',
		title: '打赏提醒',
		preview: '您已成功送出一个"星辰麦"，感谢您的支持',
		time: '昨天',
		icon: 'gift-fill',
		iconColor: '#FF6B9D',
		iconBg: '#FFF0F5',
		linkRoute: '/pages/wallet/transactions'
	},
	{
		id: '8',
		type: 'tip',
		title: '打赏提醒',
		preview: '您已成功送出一个"暖心茶"，可在钱包明细查看扣费',
		time: '2天前',
		icon: 'gift-fill',
		iconColor: '#FF6B9D',
		iconBg: '#FFF0F5',
		linkRoute: '/pages/wallet/transactions'
	},
	{
		id: '9',
		type: 'tip',
		title: '打赏提醒',
		preview: '您已成功送出一个"小星星"，感谢您的支持',
		time: '3天前',
		icon: 'gift-fill',
		iconColor: '#FF6B9D',
		iconBg: '#FFF0F5',
		linkRoute: '/pages/wallet/transactions'
	},
	{
		id: '10',
		type: 'eval',
		title: '评价通知',
		preview: '用户"阿星"给您五星好评',
		time: '昨天',
		icon: 'star-fill',
		iconColor: '#FFB800',
		iconBg: '#FFF8E6',
		linkRoute: '/pages/evaluation/center'
	},
	{
		id: '11',
		type: 'eval',
		title: '评价通知',
		preview: '用户"小雨"给您四星评价',
		time: '2天前',
		icon: 'star-fill',
		iconColor: '#FFB800',
		iconBg: '#FFF8E6',
		linkRoute: '/pages/evaluation/center'
	},
	{
		id: '12',
		type: 'eval',
		title: '评价通知',
		preview: '用户"晴天"给您五星好评',
		time: '4天前',
		icon: 'star-fill',
		iconColor: '#FFB800',
		iconBg: '#FFF8E6',
		linkRoute: '/pages/evaluation/center'
	}
]

export const shopMessageCenterAll = [{
		id: 'smsg1',
		type: 'chat',
		title: '晴天',
		preview: '你好，现在可以开始连麦吗？',
		time: '14:30',
		unread: true,
		orderId: 'shop1',
		staffId: 's2'
	},
	{
		id: 'smsg2',
		type: 'chat',
		title: '月光',
		preview: '谢谢你，今晚真的被治愈到了。',
		time: '12:10',
		unread: false,
		orderId: 'shop2',
		staffId: 's2'
	},
	{
		id: 'smsg3',
		type: 'chat',
		title: '小宇',
		preview: '下次还能继续约你吗？',
		time: '09:26',
		unread: false,
		orderId: 'shop3',
		staffId: 's2'
	},
	{
		id: 'smsg4',
		type: 'system',
		title: '系统通知',
		preview: '您的提现申请已通过审核，请注意查收。',
		time: '昨天',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		iconBg: '#E8F8F5',
		linkRoute: '/pages/shop/withdraw'
	},
	{
		id: 'smsg5',
		type: 'system',
		title: '系统通知',
		preview: '资料设置已更新，新的服务价目将在审核后生效。',
		time: '前天',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		iconBg: '#E8F8F5',
		linkRoute: '/pages/shop/profile-settings'
	},
	{
		id: 'smsg6',
		type: 'system',
		title: '系统通知',
		preview: '您有新的收益入账，请前往我的收益查看。',
		time: '3天前',
		icon: 'bell-fill',
		iconColor: '#26A69A',
		iconBg: '#E8F8F5',
		linkRoute: '/pages/shop/earnings'
	},
	{
		id: 'smsg7',
		type: 'tip',
		title: '打赏提醒',
		preview: '用户“晴天”打赏了您一个“星辰麦”。',
		time: '昨天',
		icon: 'gift-fill',
		iconColor: '#FF6B9D',
		iconBg: '#FFF0F5',
		linkRoute: '/pages/shop/earnings'
	},
	{
		id: 'smsg8',
		type: 'tip',
		title: '打赏提醒',
		preview: '用户“月光”打赏了您一个“暖心茶”。',
		time: '2天前',
		icon: 'gift-fill',
		iconColor: '#FF6B9D',
		iconBg: '#FFF0F5',
		linkRoute: '/pages/shop/earnings'
	},
	{
		id: 'smsg9',
		type: 'tip',
		title: '打赏提醒',
		preview: '用户“星辰”打赏了您一个“小星星”。',
		time: '3天前',
		icon: 'gift-fill',
		iconColor: '#FF6B9D',
		iconBg: '#FFF0F5',
		linkRoute: '/pages/shop/earnings'
	},
	{
		id: 'smsg10',
		type: 'eval',
		title: '评价通知',
		preview: '用户“阿星”给您五星好评。',
		time: '昨天',
		icon: 'star-fill',
		iconColor: '#FFB800',
		iconBg: '#FFF8E6',
		linkRoute: '/pages/evaluation/center?role=shop'
	},
	{
		id: 'smsg11',
		type: 'eval',
		title: '评价通知',
		preview: '用户“小雨”给您四星评价。',
		time: '2天前',
		icon: 'star-fill',
		iconColor: '#FFB800',
		iconBg: '#FFF8E6',
		linkRoute: '/pages/evaluation/center?role=shop'
	},
	{
		id: 'smsg12',
		type: 'eval',
		title: '评价通知',
		preview: '用户“晴天”给您五星好评。',
		time: '4天前',
		icon: 'star-fill',
		iconColor: '#FFB800',
		iconBg: '#FFF8E6',
		linkRoute: '/pages/evaluation/center?role=shop'
	}
]

/** 消息中心首页展示 */
const messageCenterPreviewIds = ['1', '2', '4', '7']
const shopMessageCenterPreviewIds = ['smsg1', 'smsg4', 'smsg7', 'smsg10']

export function createMessageCenterPreview(role = 'user') {
	if (!USE_MOCK && hasAuthToken()) {
		ensureMessageCenterLoaded(role)
		if (Array.isArray(_messageCenterCache[role])) {
			return _messageCenterCache[role].map(m => ({ ...m }))
		}
		return []
	}
	if (!USE_MOCK) return []
	return createMessageCenterPreviewMock(role)
}

export async function loadMessageCenterPreview(role = 'user', { force = true } = {}) {
	if (!USE_MOCK && hasAuthToken()) await ensureMessageCenterLoaded(role, { force })
	return createMessageCenterPreview(role)
}

export async function loadMessageCenter(role = 'user', { force = true } = {}) {
	if (!USE_MOCK && hasAuthToken()) {
		const data = await getMessageCenter(role, { force })
		applyProfileTabBarMessageBadge(data.unreadTotal || 0)
		emitMessageUnreadUpdated({
			unreadTotal: data.unreadTotal || 0,
			categories: data.categories || mergeMessageCategories([])
		})
		return data
	}
	return {
		categories: mergeMessageCategories([]),
		previewList: createMessageCenterPreview(role),
		unreadTotal: 0
	}
}

export function createMessageListByType(type, role = 'user') {
	if (!USE_MOCK && hasAuthToken()) {
		ensureMessageCategoryLoaded(type, 'user')
		const cacheKey = `user:${type}`
		if (Array.isArray(_messageCategoryCache[cacheKey])) {
			return _messageCategoryCache[cacheKey].map(m => ({ ...m }))
		}
		return []
	}
	if (!USE_MOCK) return []
	return createMessageListByTypeMock(type, 'user')
}

export async function loadMessageListByType(type, role = 'user', { force = true, page = 1, limit = 15 } = {}) {
	if (!USE_MOCK && hasAuthToken()) {
		const pageVo = await getMessageCategory('user', type, page, limit, { force: force && page <= 1 })
		return pageVo
	}
	const list = createMessageListByTypeMock(type, 'user')
	return {
		list,
		total: list.length,
		page: 1,
		limit,
		hasMore: false
	}
}

/** 消息分类页 · 卡片点击跳转路由（闭环下一步） */
export function resolveMessageItemRoute(item, role = 'user') {
	if (item?.unread) {
		markMessageItemReadAsync(item, 'user')
	}
	if (item.type === 'chat') {
		const chatRole = item.chatRole === 'shop' ? 'shop' : 'user'
		const query = [`name=${encodeURIComponent(item.title)}`, `role=${chatRole}`]
		if (item.orderId) query.push(`orderId=${encodeURIComponent(item.orderId)}`)
		if (item.staffId) query.push(`staffId=${encodeURIComponent(item.staffId)}`)
		return `/pages/chat/detail?${query.join('&')}`
	}
	if (item.linkRoute) return item.linkRoute
	if (item.type === 'eval') return '/pages/evaluation/center'
	return null
}

/** 用户端订单详情默认 — 对齐 订单详情.png */
export const userOrderDefault = {
	id: 'o-default',
	orderNo: 'SD202606090001',
	status: 'pending',
	statusText: '待接单',
	evaluated: false,
	title: '心动盲盒 - 待接单',
	staffId: 's2',
	staffName: '沐沐',
	staffBadge: '金牌店员',
	staffSkills: '聊天、治愈、哄睡',
	staffOnline: true,
	serviceType: '语音聊天',
	duration: '30分钟',
	orderTime: '2026-06-09 13:45',
	amount: '39.9',
	remark: '希望温柔一点',
	notice: '如果店员在15分钟内未接单，系统将为您自动退款至钱包。'
}

/** 用户端订单详情目录 — ≥4 条多态，供列表/聊天跳转 */
export const userOrderDetailCatalog = [
	userOrderDefault,
	{
		id: 'o1',
		orderNo: 'DD20260609001',
		status: 'pending',
		statusText: '待接单',
		evaluated: false,
		title: '文语连麦 - 待接单',
		staffId: 's2',
		staffName: '沐沐',
		staffBadge: '金牌店员',
		staffSkills: '文语连麦、深度聊天、游戏陪玩',
		staffOnline: true,
		serviceType: '文语连麦',
		duration: '1小时',
		orderTime: '2026-06-09 10:20',
		amount: '68.0',
		notice: '如果店员在15分钟内未接单，系统将为您自动退款至钱包。'
	},
	{
		id: 'o2',
		orderNo: 'DD20260608002',
		status: 'in_progress',
		statusText: '进行中',
		evaluated: false,
		title: '电台哄睡 - 进行中',
		staffId: 's1',
		staffName: '小呆萌',
		staffBadge: '金牌',
		staffSkills: '电台哄睡、王者荣耀、温柔女大',
		staffOnline: true,
		serviceType: '电台哄睡',
		duration: '2小时',
		orderTime: '2026-06-08 20:00',
		amount: '88.0',
		notice: '服务进行中，如有问题可随时联系对方。'
	},
	{
		id: 'o3',
		orderNo: 'DD20260607003',
		status: 'completed',
		statusText: '已完成',
		evaluated: false,
		title: '王者荣耀 - 已完成',
		staffId: 's3',
		staffName: '阿星',
		staffBadge: '资深',
		staffSkills: '王者荣耀、连麦开黑、上分陪玩',
		staffOnline: false,
		serviceType: '王者荣耀',
		duration: '1小时',
		orderTime: '2026-06-07 18:30',
		amount: '58.0',
		notice: '服务已完成，欢迎为本次体验留下评价。'
	},
	{
		id: 'o4',
		orderNo: 'DD20260606004',
		status: 'cancelled',
		statusText: '已取消',
		evaluated: false,
		title: '视频通话 - 已取消',
		staffId: 's4',
		staffName: '小棠',
		staffBadge: '镇店',
		staffSkills: '视频通话、心动体验、治愈聊天',
		staffOnline: true,
		serviceType: '视频通话',
		duration: '30分钟',
		orderTime: '2026-06-06 15:10',
		amount: '128.0',
		notice: '订单已取消，如需服务可再次下单。'
	}
]

export function getUserOrderById(id) {
	if (!USE_MOCK && id) {
		const key = String(id)
		ensureOrdersLoaded()
		if (_orderDetailCache[key]) {
			return {
				..._orderDetailCache[key]
			}
		}
		fetchOrderDetailFromApi(key).catch(() => null)
	}

	if (!id) return {
		...getAllUserOrderDetails()[0]
	}
	const key = String(id)
	const found = getAllUserOrderDetails().find(o => o.id === key || o.orderNo === key)
	const listHit = userOrderListSeed.find(o => o.id === key || o.orderNo === key)
	return found ? {
		...found
	} : listHit ? {
		...buildOrderDetailFromListItem(listHit)
	} : {
		...userOrderDetailCatalog[0],
		orderNo: key
	}
}

/** 提交评价草稿 — 提交后写入 storage 供闭环验收 */
export const EVAL_SUBMIT_KEY = 'evalSubmitDraft'

/** 提交评价页 · 关联订单上下文 — ≥3 条，对齐我的订单已完成态 */
export const evaluationSubmitCatalog = [{
		orderNo: 'SM8291038',
		orderId: 'o3',
		staffId: 's2',
		staffName: 'Sarah Zhang',
		serviceType: '深度聊天',
		serviceLabel: '深度聊天 | 1小时服务',
		amount: '120.00',
		completeTime: '10月24日, 14:30'
	},
	{
		orderNo: 'DD20260607003',
		orderId: 'o3',
		staffId: 's3',
		staffName: '阿星',
		serviceType: '王者荣耀',
		serviceLabel: '王者荣耀 | 1小时',
		amount: '58.0',
		completeTime: '2026-06-07 18:30'
	},
	{
		orderNo: 'SM8291040',
		orderId: 'o2',
		staffId: 's3',
		staffName: 'Alex Chen',
		serviceType: '游戏开黑',
		serviceLabel: '游戏开黑 | 2小时服务',
		amount: '258.00',
		completeTime: '2026-06-08 22:15'
	}
]

function decodeQueryParam(value) {
	if (!value) return ''
	try {
		return decodeURIComponent(value)
	} catch {
		return value
	}
}

/** 解析提交评价页订单上下文 — 优先 catalog，其次订单详情目录 */
export function getEvaluationSubmitContext(query = {}) {
	const orderKey = query.orderId || query.id || ''
	const catalogHit = evaluationSubmitCatalog.find(
		o => o.orderNo === orderKey || o.orderId === orderKey
	)
	if (catalogHit) {
		const staffName = decodeQueryParam(query.staffName) || catalogHit.staffName
		const serviceRaw = decodeQueryParam(query.service) || catalogHit.serviceLabel || catalogHit.serviceType
		return {
			...catalogHit,
			staffName,
			serviceType: serviceRaw.includes('|') ? serviceRaw.split('|')[0].trim() : serviceRaw,
			serviceLabel: serviceRaw
		}
	}
	const detail = getUserOrderById(orderKey)
	const staffName = decodeQueryParam(query.staffName) || detail.staffName
	const serviceRaw = decodeQueryParam(query.service) || detail.serviceType
	return {
		orderNo: detail.orderNo || orderKey || evaluationSubmitCatalog[0].orderNo,
		orderId: detail.id || orderKey,
		staffId: detail.staffId,
		staffName: staffName || evaluationSubmitCatalog[0].staffName,
		staffAvatar: detail.staffAvatar || '',
		serviceType: serviceRaw.includes('|') ? serviceRaw.split('|')[0].trim() : serviceRaw,
		serviceLabel: serviceRaw,
		amount: detail.amount || evaluationSubmitCatalog[0].amount,
		completeTime: detail.orderTime || ''
	}
}

export function buildEvaluationSubmitPayload(form) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	return {
		orderNo: form.orderNo,
		orderId: form.orderId,
		staffId: form.staffId,
		staffName: form.staffName,
		serviceType: form.serviceType,
		serviceLabel: form.serviceLabel,
		score: form.score,
		content: (form.content || '').trim(),
		submittedAt: `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
	}
}

export function saveEvaluationSubmitDraft(payload) {
	if (!USE_MOCK && hasAuthToken()) {
		return submitReview(payload)
			.then((vo) => {
				markUserOrderEvaluated(payload.orderNo || payload.orderId)
				delete _reviewListCache.user
				delete _reviewListCache['user:all']
				delete _reviewSummaryCache.user
				return vo
			})
	}
	let list = []
	try {
		const raw = uni.getStorageSync(EVAL_SUBMIT_KEY)
		if (Array.isArray(raw)) list = raw
	} catch (e) {
		/* ignore */
	}
	list = [payload, ...list.filter(item => item.orderNo !== payload.orderNo)]
	uni.setStorageSync(EVAL_SUBMIT_KEY, list)
	return Promise.resolve(list)
}

/** 盲盒下单草稿 — 确认下单 → 订单详情闭环（本地 mock 号；API 以服务端 SM 单号为准） */
export function buildBlindboxOrderDraft(form) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	const orderNo =
		`SM${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}${String(now.getTime()).slice(-4)}`
	const serviceLabel = form.serviceLabel || form.service || ''
	return {
		id: orderNo,
		orderNo,
		type: 'blindbox',
		gender: form.gender,
		genderLabel: form.genderLabel,
		service: serviceLabel,
		serviceKey: form.serviceKey || '',
		serviceLabel,
		level: form.level,
		duration: form.duration,
		wechat: form.wechat,
		remark: form.remark,
		excludeStaff: form.excludeStaff,
		payType: form.payType,
		client: form.client || '',
		total: form.total,
		staffDisplayName: '待匹配',
		orderTime: `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
	}
}

/** 申请入驻 · 入驻须知 3 条 — 对齐 申请入驻.png */
export const staffApplyNoticeItems = [
	'申请人须年满18周岁；',
	'提供真实有效的身份信息；',
	'严格遵守平台各项管理规定，严禁违规行为。'
]

/** 申请入驻 · 性别选项 */
export const staffApplyGenderOptions = ['小姐姐', '小哥哥']

/** 申请入驻 · 照片墙默认 mock（设计图第 2 格已上传态） */
export const staffApplyDemoPhotos = [{
	id: 1,
	url: '/static/logo.png'
}]

/** 申请入驻草稿暂存 key（提交 → 店员工作台闭环） */
export const STAFF_APPLY_DRAFT_KEY = 'staffApplyDraftPending'
export const DEFAULT_APPROVED_STAFF_PHONE = '13800138000'

/** 申请入驻草稿 — 提交后控制台输出并暂存；API 模式 POST /staff-applications */
export function buildStaffApplyDraft(form) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	const applyNo =
		`SA${now.getFullYear()}${pad(now.getMonth() + 1)}${pad(now.getDate())}${String(now.getTime()).slice(-4)}`
	const draft = {
		applyNo,
		type: 'staffApply',
		nickname: form.nickname,
		gender: form.gender,
		age: form.age,
		signature: form.signature,
		realName: form.realName,
		phone: form.phone,
		verifySent: !!form.verifySent,
		mainPhoto: form.mainPhoto,
		extraPhotos: form.extraPhotos,
		status: 'pending',
		statusText: '审核中',
		submitTime: `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
	}
	return draft
}

/** POST /staff-applications — 店员入驻申请（含验码；图片须已上传为远程 URL） */
export async function submitStaffApplication(form) {
	if (USE_MOCK) {
		const draft = buildStaffApplyDraft(form)
		uni.setStorageSync(STAFF_APPLY_DRAFT_KEY, draft)
		uni.setStorageSync(STAFF_APPLICATION_CACHE_KEY, mapStaffApplicationVo(draft))
		_staffApplicationCache = mapStaffApplicationVo(draft)
		return _staffApplicationCache
	}
	if (!hasAuthToken()) {
		throw new Error('请先登录')
	}
	const vo = await submitStaffApplicationApi(form)
	_staffApplicationCache = vo
	uni.setStorageSync(STAFF_APPLICATION_CACHE_KEY, vo)
	uni.setStorageSync(STAFF_APPLY_DRAFT_KEY, {
		type: 'staffApply',
		...vo
	})
	fetchCurrentUser().catch(() => null)
	return vo
}

/** 将下单草稿合并为订单详情展示字段 */
export function mergeOrderDraftToDetail(draft, base = userOrderDefault) {
	const isBlindbox = draft.type === 'blindbox'
	return {
		...base,
		id: draft.id || draft.orderNo || base.id,
		orderNo: draft.orderNo || base.orderNo,
		status: 'pending',
		statusText: '待接单',
		evaluated: false,
		title: isBlindbox ? '心动盲盒 - 待接单' : `${draft.service || draft.serviceLabel || '指定服务'} - 待接单`,
		staffId: draft.staffId || base.staffId,
		staffName: draft.staffDisplayName || draft.staffName || base.staffName,
		serviceType: draft.serviceLabel || draft.service || base.serviceType,
		duration: draft.duration || base.duration,
		orderTime: draft.orderTime || base.orderTime,
		amount: String(draft.total ?? base.amount),
		notice: base.notice
	}
}

export function getStaffApplyDraft() {
	if (!USE_MOCK) {
		if (hasAuthToken()) {
			prefetchStaffApplicationCurrent().catch(() => {})
		}
		const cached = readStaffApplicationCache()
		if (cached && (cached.status || cached.statusText || cached.applyNo)) {
			return {
				type: 'staffApply',
				...mapStaffApplicationVo(cached)
			}
		}
		const raw = readAuthStorageRaw()
		const statusText = raw?.userProfile?.staffApplicationStatus
		if (statusText) {
			return {
				type: 'staffApply',
				status: 'pending',
				statusText,
				phone: raw.phone || ''
			}
		}
		return null
	}
	try {
		const raw = uni.getStorageSync(STAFF_APPLY_DRAFT_KEY)
		if (raw && typeof raw === 'object' && raw.type === 'staffApply') {
			return raw
		}
	} catch (e) {
		/* ignore */
	}
	return null
}

export function hasApprovedStaffAccess(phone = '') {
	if (!USE_MOCK) {
		const raw = readAuthStorageRaw()
		if (raw?.loggedIn) {
			return !!raw.shopAccess
		}
	}
	const normalizedPhone = String(phone || '').trim()
	if (normalizedPhone && normalizedPhone === DEFAULT_APPROVED_STAFF_PHONE) {
		return true
	}
	const draft = getStaffApplyDraft()
	if (!draft || draft.status !== 'approved') return false
	if (!normalizedPhone) return true
	return draft.phone === normalizedPhone
}

export function getApprovedStaffProfile(phone = '') {
	if (!USE_MOCK) {
		const raw = readAuthStorageRaw()
		if (raw?.shopAccess && raw.shopProfile) {
			return {
				...raw.shopProfile,
				phone: raw.phone || phone
			}
		}
		return null
	}
	const normalizedPhone = String(phone || '').trim()
	const draft = getStaffApplyDraft()
	if (draft && draft.status === 'approved' && (!normalizedPhone || draft.phone === normalizedPhone)) {
		return {
			...shopWorkbenchProfile,
			avatar: draft.mainPhoto || LOGO,
			name: draft.nickname || shopWorkbenchProfile.name,
			phone: draft.phone || normalizedPhone || DEFAULT_APPROVED_STAFF_PHONE,
			signature: draft.signature || shopWorkbenchProfile.signature
		}
	}
	if (normalizedPhone && normalizedPhone === DEFAULT_APPROVED_STAFF_PHONE) {
		return {
			...shopWorkbenchProfile,
			avatar: LOGO,
			phone: normalizedPhone
		}
	}
	return null
}

export const USER_ORDER_DETAIL_KEY = 'userOrderDetailsDraft'

function cloneOrderDetail(item) {
	return {
		...item
	}
}

function buildOrderListItemFromDetail(detail) {
	return {
		id: detail.id || detail.orderNo,
		orderNo: detail.orderNo,
		staff: detail.staffName,
		service: detail.serviceType,
		duration: detail.duration,
		serviceLabel: `${detail.serviceType} | ${detail.duration}`,
		status: detail.status,
		statusText: detail.statusText,
		evaluated: !!detail.evaluated,
		price: String(detail.amount),
		staffId: detail.staffId,
		completeTime: detail.status === 'completed' ? detail.orderTime : undefined
	}
}

function buildOrderDetailFromListItem(item) {
	return {
		...userOrderDefault,
		id: item.id || item.orderNo,
		orderNo: item.orderNo,
		status: item.status,
		statusText: item.statusText,
		evaluated: !!item.evaluated,
		title: `${item.service || '服务订单'} - ${item.statusText}`,
		staffId: item.staffId || userOrderDefault.staffId,
		staffName: item.staff || userOrderDefault.staffName,
		serviceType: item.service || userOrderDefault.serviceType,
		duration: item.duration || userOrderDefault.duration,
		orderTime: item.completeTime || userOrderDefault.orderTime,
		amount: String(item.price || userOrderDefault.amount),
		notice: item.status === 'completed'
			? '服务已完成，欢迎为本次体验留下评价。'
			: item.status === 'cancelled'
				? '订单已取消，如需服务可再次下单。'
				: item.status === 'in_progress'
					? '服务进行中，如有问题可随时联系对方。'
					: userOrderDefault.notice
	}
}

const userOrderListSeed = []

function getStoredUserOrderDetails() {
	try {
		const raw = uni.getStorageSync(USER_ORDER_DETAIL_KEY)
		if (Array.isArray(raw)) {
			return raw.map(cloneOrderDetail)
		}
	} catch (e) {
		/* ignore */
	}
	return []
}

function saveStoredUserOrderDetails(list) {
	const next = Array.isArray(list) ? list.map(cloneOrderDetail) : []
	uni.setStorageSync(USER_ORDER_DETAIL_KEY, next)
	return next
}

export function getAllUserOrderDetails() {
	const stored = getStoredUserOrderDetails()
	const merged = [...stored]
	for (const seed of userOrderDetailCatalog) {
		if (!merged.some(item => item.orderNo === seed.orderNo || item.id === seed.id)) {
			merged.push(cloneOrderDetail(seed))
		}
	}
	return merged
}

export function upsertUserOrderDetail(detail) {
	const list = getStoredUserOrderDetails()
	const idx = list.findIndex(item => item.orderNo === detail.orderNo || item.id === detail.id)
	if (idx >= 0) {
		list[idx] = {
			...list[idx],
			...cloneOrderDetail(detail)
		}
	} else {
		list.unshift(cloneOrderDetail(detail))
	}
	saveStoredUserOrderDetails(list)
	return detail
}

/** 提交下单：API 模式必须 await，用服务端订单号跳转详情 */
export async function saveCommittedOrderDraft(draft) {
	const detail = mergeOrderDraftToDetail(draft)
	if (!USE_MOCK && hasAuthToken()) {
		try {
			const body = buildCreateOrderBody(draft)
			const res = await postJson('/orders', body)
			const orderVo = unwrapSoulmate(res, '下单失败')
			const apiDetail = mergeOrderVoToDetail(orderVo, draft, detail)
			upsertUserOrderDetail(apiDetail)
			const key = apiDetail.orderNo || apiDetail.id
			if (key) {
				_orderDetailCache[key] = apiDetail
			}
			_orderListCache = null
			ensureOrdersLoaded()
			fetchCurrentUser().catch(() => null)
			ensureWalletLoaded()
			ensureWalletTransactionsLoaded()
			uni.setStorageSync(ORDER_DRAFT_KEY, apiDetail)
			return apiDetail
		} catch (e) {
			uni.showToast({
				title: e?.message || '下单失败',
				icon: 'none'
			})
			throw e
		}
	}
	upsertUserOrderDetail(detail)
	uni.setStorageSync(ORDER_DRAFT_KEY, detail)
	return detail
}

/** 取消现金支付草稿/未支付单（取消微信支付宝时调用，避免残留未支付订单） */
export async function abandonCashOrder(orderKey) {
	const key = String(orderKey || '').trim()
	if (!key) return
	if (!USE_MOCK && hasAuthToken()) {
		try {
			await postJson(`/orders/${encodeURIComponent(key)}/cancel`, {})
		} catch (e) {
			console.warn('[abandonCashOrder]', e?.message || e)
		}
	}
	_orderListCache = null
	if (_orderDetailCache[key]) delete _orderDetailCache[key]
}

/** 支付成功后轮询订单是否已落库（现金支付成功回调后才真正建单） */
export async function waitForOrderReady(orderKey, { tries = 8, intervalMs = 500 } = {}) {
	const key = String(orderKey || '').trim()
	if (!key || USE_MOCK || !hasAuthToken()) return true
	for (let i = 0; i < tries; i++) {
		try {
			const res = await get(`/orders/${encodeURIComponent(key)}`, {})
			const vo = unwrapSoulmate(res, '')
			if (vo && (vo.orderNo || vo.id) && vo.status && vo.status !== 'unpaid') {
				return true
			}
		} catch (e) {
			// 草稿阶段订单尚不存在，继续等
		}
		await new Promise(r => setTimeout(r, intervalMs))
	}
	return false
}

export function updateUserOrderStatus(orderKey, status, statusText) {
	if (!USE_MOCK && hasAuthToken() && status === 'cancelled') {
		postJson(`/orders/${encodeURIComponent(orderKey)}/cancel`, {}).then(res => {
			const orderVo = unwrapSoulmate(res, '取消订单失败')
			const detail = getUserOrderById(orderKey)
			const next = {
				...detail,
				status: orderVo.status || status,
				statusText: orderVo.statusText || statusText
			}
			upsertUserOrderDetail(next)
			_orderDetailCache[orderKey] = next
			_orderListCache = null
			ensureWalletLoaded()
			ensureWalletTransactionsLoaded()
		}).catch((e) => {
			uni.showToast({
				title: e?.message || '取消订单失败',
				icon: 'none'
			})
		})
	}
	const detail = getUserOrderById(orderKey)
	const next = {
		...detail,
		status,
		statusText
	}
	upsertUserOrderDetail(next)
	return next
}

/** 用户确认完成订单 */
export function completeUserOrder(orderKey) {
	if (!orderKey) return Promise.reject(new Error('订单号无效'))
	if (USE_MOCK) {
		const next = updateUserOrderStatus(orderKey, 'completed', '已完成')
		next.notice = next.evaluated
			? '服务已完成，感谢您的评价。'
			: '服务已完成，欢迎为本次体验留下评价。'
		upsertUserOrderDetail(next)
		return Promise.resolve(next)
	}
	if (!hasAuthToken()) return Promise.reject(new Error('未登录'))
	return postJson(`/orders/${encodeURIComponent(orderKey)}/complete`, {})
		.then(async () => {
			_orderListCache = null
			const fresh = await fetchOrderDetailFromApi(orderKey)
			if (fresh) {
				upsertUserOrderDetail(fresh)
				_orderDetailCache[orderKey] = fresh
			}
			return fresh || getUserOrderById(orderKey)
		})
}

export function markUserOrderEvaluated(orderKey) {
	const detail = getUserOrderById(orderKey)
	const next = {
		...detail,
		evaluated: true
	}
	upsertUserOrderDetail(next)
	return next
}

/** 我的订单 · 列表（API 模式无假数据） */
export function createUserOrderList() {
	if (!USE_MOCK && hasAuthToken()) {
		ensureOrdersLoaded()
		if (Array.isArray(_orderListCache)) {
			return _orderListCache.map(item => ({
				...item
			}))
		}
		return []
	}
	if (!USE_MOCK) return []

	const list = userOrderListSeed.map(item => ({ ...item }))
	for (const detail of getStoredUserOrderDetails()) {
		const next = buildOrderListItemFromDetail(detail)
		const idx = list.findIndex(item => item.orderNo === next.orderNo || item.id === next.id)
		if (idx >= 0) {
			list[idx] = {
				...list[idx],
				...next
			}
		} else {
			list.unshift(next)
		}
	}
	return list
}

export async function loadUserOrderList() {
	if (!USE_MOCK && hasAuthToken()) await ensureOrdersLoaded()
	return createUserOrderList()
}

/** @deprecated 使用 createUserOrderList */
export const orderList = createUserOrderList()

/** 个人中心 · 游客默认（不含演示假资料） */
export const userProfileMock = {
	nickname: '游客',
	userId: '--',
	avatar: LOGO,
	coinBalance: 0,
	level: 0,
	exp: 0,
	expMax: 500,
	cacheSizeMB: 0
}

/** 金币余额千分位展示 */
export function formatCoinBalance(n) {
	return Number(n || 0).toLocaleString('en-US')
}

/** 等级进度百分比 */
export function calcLevelPercent(exp, expMax) {
	if (!expMax) return 0
	return Math.min(100, Math.round((exp / expMax) * 100))
}

/** 我的钱包 · 余额暂存 key（充值后持久化，明细页联动） */
export const WALLET_BALANCE_KEY = 'walletCoinBalance'
export const WALLET_TX_KEY = 'walletTransactions'

/** 我的钱包 · 初始余额 */
export const walletInitialBalance = 0

/** 我的钱包 · 6 档充值选项 3×2 grid */
export const walletRechargeOptions = [{
		coins: 10,
		price: 10
	},
	{
		coins: 20,
		price: 20
	},
	{
		coins: 100,
		price: 100
	},
	{
		coins: 200,
		price: 200
	},
	{
		coins: 500,
		price: 500
	},
	{
		coins: 1000,
		price: 1000
	}
]

/** 收支明细 · 初始流水 mock（≥4 条：充值/消费/打赏，字段对齐 earnings 流水列表） */
export const walletTransactionsSeed = []

export function getWalletBalance() {
	if (!USE_MOCK) {
		if (_walletOverviewCache?.coinBalance != null) {
			return Number(_walletOverviewCache.coinBalance)
		}
		ensureWalletLoaded()
		const raw = readAuthStorageRaw()
		if (raw?.loggedIn && raw.userProfile?.coinBalance != null) {
			return Number(raw.userProfile.coinBalance)
		}
		return 0
	}
	try {
		const stored = uni.getStorageSync(WALLET_BALANCE_KEY)
		if (stored !== '' && stored !== undefined && stored !== null) {
			return Number(stored)
		}
	} catch (e) {
		/* ignore */
	}
	return walletInitialBalance
}

export function setWalletBalance(n) {
	uni.setStorageSync(WALLET_BALANCE_KEY, Number(n))
}

export function getWalletTransactions() {
	if (!USE_MOCK) {
		ensureWalletTransactionsLoaded()
		if (Array.isArray(_walletTxCache)) {
			return _walletTxCache.map(t => ({
				...t
			}))
		}
		return []
	}
	try {
		const stored = uni.getStorageSync(WALLET_TX_KEY)
		if (stored && Array.isArray(stored) && stored.length) {
			return stored
		}
	} catch (e) {
		/* ignore */
	}
	return walletTransactionsSeed.map(t => ({
		...t
	}))
}

export async function loadWalletTransactions() {
	if (!USE_MOCK) await ensureWalletTransactionsLoaded()
	return getWalletTransactions()
}

export function prependWalletTransaction(record) {
	const list = getWalletTransactions()
	list.unshift(record)
	uni.setStorageSync(WALLET_TX_KEY, list)
	return list
}

/**
 * 钱包真实充值下单，返回完整 VO（含 payParams）
 * @param {{ payType: string, client: string, payClassifyId?: number|null, coins?: number, price?: number }} payload
 */
export async function submitWalletRecharge(payload = {}) {
	const body = {
		payType: payload.payType || 'wechat',
		client: payload.client || 'mp'
	}
	if (payload.payClassifyId != null && payload.payClassifyId !== '') {
		body.payClassifyId = Number(payload.payClassifyId)
	} else {
		body.coins = Number(payload.coins) || 0
		body.price = Number(payload.price) || body.coins
	}
	if (USE_MOCK) {
		return {
			orderId: Date.now(),
			orderNo: `MOCK${Date.now()}`,
			coins: body.coins || 0,
			price: body.price || 0,
			payType: body.payType,
			client: body.client,
			payParams: {
				mock: true,
				client: body.client,
				channelMode: 'mock'
			}
		}
	}
	if (!hasAuthToken()) throw new Error('未登录')
	const res = await postJson('/wallet/recharge', body)
	return unwrapSoulmate(res, '充值下单失败')
}

export function buildRechargeRecord(coins, payType = 'wechat') {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	const desc =
		`${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`
	const titleMap = {
		wechat: '微信充值',
		alipay: '支付宝充值'
	}
	return {
		id: `wtx${Date.now()}`,
		type: 'recharge',
		title: titleMap[payType] || '充值',
		desc,
		amount: `+${coins}`,
		coins,
		link: 'recharge',
		sub: ''
	}
}

/** 用户协议 · 同意状态暂存 key（同意 ↔ 钱包充值勾选闭环） */
export const AGREEMENT_ACCEPTED_KEY = 'agreementAccepted'

/** 用户协议正文 — 对齐 用户协议.png */
export const agreementDocument = {
	title: '星尘树洞平台服务协议',
	intro: '欢迎您使用星尘树洞平台服务。在您注册或使用本平台之前，请务必仔细阅读并充分理解本协议各项条款。',
	serviceDesc: '星尘树洞是一款提供情感陪伴、盲盒匹配、表白墙互动的社交平台。用户可以通过平台选择心仪的店员进行文字、语音或视频形式的情感交流。',
	conductRules: [
		'遵守国家法律法规，不发布违法违规、色情低俗内容。',
		'禁止私下交易，所有消费必须通过平台完成。',
		'尊重他人隐私，不得恶意骚扰或泄露他人信息。'
	],
	rechargeCards: [{
			id: 'rc1',
			title: '站内限制',
			desc: '充值金币仅用于平台内消费，不支持提现或转赠他人。'
		},
		{
			id: 'rc2',
			title: '理性消费',
			desc: '请根据自身经济能力理性消费，未成年人请在监护人指导下使用。'
		}
	],
	privacyText: '平台将严格保护用户的个人隐私信息，非法律要求或用户授权，不会向第三方泄露。',
	updateDate: '2024年05月20日',
	pdfFileName: '星尘树洞平台服务协议.pdf',
	version: 'v2.1'
}

export function getAgreementDocument(type = 'user') {
	const normalized = normalizeAgreementType(type)
	if (!USE_MOCK) {
		try {
			const cached = uni.getStorageSync(agreementCacheKey(normalized))
			if (cached && typeof cached === 'object') {
				return {
					...cached,
					conductRules: Array.isArray(cached.conductRules) ? cached.conductRules.map(r => r) : [],
					rechargeCards: Array.isArray(cached.rechargeCards) ? cached.rechargeCards.map(c => ({
						...c
					})) : []
				}
			}
		} catch {
			/* ignore */
		}
		prefetchAgreementDocument(normalized).catch(() => {})
	}
	return defaultAgreementByType(normalized)
}

export function isAgreementAccepted() {
	try {
		const raw = uni.getStorageSync(AGREEMENT_ACCEPTED_KEY)
		return !!(raw && raw.accepted)
	} catch (e) {
		return false
	}
}

export function setAgreementAccepted(accepted = true) {
	const payload = {
		accepted: !!accepted,
		acceptedAt: Date.now(),
		version: agreementDocument.version,
		updateDate: agreementDocument.updateDate
	}
	uni.setStorageSync(AGREEMENT_ACCEPTED_KEY, payload)
	return payload
}

/** 投诉建议草稿暂存 key（提交页 → 本地闭环） */
export const FEEDBACK_DRAFT_KEY = 'feedbackDraftPending'
export const FEEDBACK_LIST_KEY = 'feedbackHistory'

/** 投诉建议 · 类型选项 — 对齐 投诉建议.png 2x2 */
export const feedbackTypeOptions = [{
		key: 'feature',
		label: '功能建议',
		icon: 'star-fill'
	},
	{
		key: 'staff',
		label: '店员投诉',
		icon: 'account-fill'
	},
	{
		key: 'payment',
		label: '支付问题',
		icon: 'rmb-circle-fill'
	},
	{
		key: 'other',
		label: '其他',
		icon: 'more-dot-fill'
	}
]

/** 解析投诉建议页上下文 — 按入口预填类型与示例文案 */
export function getFeedbackContext(query = {}) {
	const from = query.from || ''
	let defaultType = 'feature'
	let defaultDetail = ''
	let defaultContact = ''

	if (from === 'wallet') {
		defaultType = 'payment'
		defaultDetail = '充值后金币未及时到账，订单号 SM8291042，请协助核实处理。'
		defaultContact = '13800138000'
	} else if (from === 'chat') {
		defaultType = 'staff'
		defaultDetail = '希望反馈本次服务体验，沟通中存在误解，请协助跟进。'
	} else if (from === 'settings') {
		defaultType = 'feature'
		defaultDetail = '希望进一步优化用户端体验，现反馈如下：'
	} else if (from === 'agreement') {
		defaultType = 'other'
		defaultDetail = '对平台协议条款有疑问，希望进一步说明。'
	} else if (from === 'cancel-account') {
		defaultType = 'other'
		defaultDetail = '申请注销当前账号，请协助核验并处理注销流程。'
	}

	return {
		defaultType,
		defaultDetail,
		defaultContact,
		from
	}
}

export function buildFeedbackPayload(form) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	const typeItem = feedbackTypeOptions.find(t => t.key === form.type)
	const feedbackType = form.from === 'cancel-account' ? 'account_cancel' : form.type
	const typeLabel = form.from === 'cancel-account' ?
		'注销申请' :
		(typeItem ? typeItem.label : form.type)
	return {
		id: `fb${Date.now()}`,
		type: feedbackType,
		typeLabel,
		detail: (form.detail || '').trim(),
		contact: (form.contact || '').trim(),
		images: form.images || [],
		from: form.from || '',
		submittedAt: `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`,
		status: 'pending',
		statusText: form.from === 'cancel-account' ? '注销申请审核中' : '待处理'
	}
}

export function saveFeedbackDraft(payload) {
	let list = []
	try {
		const raw = uni.getStorageSync(FEEDBACK_LIST_KEY)
		if (Array.isArray(raw)) list = raw
	} catch (e) {
		/* ignore */
	}
	const next = [payload, ...list]
	uni.setStorageSync(FEEDBACK_DRAFT_KEY, payload)
	uni.setStorageSync(FEEDBACK_LIST_KEY, next)

	if (!USE_MOCK && hasAuthToken()) {
		postJson('/feedbacks', {
			type: payload.type,
			detail: payload.detail,
			contact: payload.contact,
			images: payload.images || [],
			from: payload.from || ''
		}).then(res => {
			const data = unwrapSoulmate(res, '反馈提交失败')
			if (!data) return
			const cache = readFeedbackCache()
			const key = payload.from || '_all'
			cache[key] = {
				...data
			}
			cache._all = {
				...data
			}
			uni.setStorageSync(FEEDBACK_CACHE_KEY, cache)
		}).catch((e) => {
			uni.showToast({
				title: e?.message || '反馈提交失败',
				icon: 'none'
			})
		})
	}
	return next
}

/** POST /feedbacks — 提交投诉/注销（saveFeedbackDraft 别名） */
export function submitFeedback(form) {
	const payload = typeof form === 'object' && form.detail !== undefined ?
		form :
		buildFeedbackPayload(form || {})
	return saveFeedbackDraft(payload)
}

export function getFeedbackList() {
	try {
		const raw = uni.getStorageSync(FEEDBACK_LIST_KEY)
		if (Array.isArray(raw)) return raw.map(item => ({ ...item }))
	} catch (e) {
		/* ignore */
	}
	return []
}

export function getLatestFeedback(from = '') {
	if (!USE_MOCK) {
		const token = uni.getStorageSync('token')
		if (token) {
			prefetchLatestFeedback(from).catch(() => {})
		}
		const cache = readFeedbackCache()
		if (from) {
			if (cache[from]) return {
				...cache[from]
			}
		} else if (cache._all) {
			return {
				...cache._all
			}
		}
	}
	const list = getFeedbackList()
	if (!from) return list[0] || null
	return list.find(item => item.from === from) || null
}

export function buildConsumeRecord({ title, coins, link = 'order', orderId = '', sub = '', staffId = '', staffName = '' }) {
	const now = new Date()
	const pad = (n) => String(n).padStart(2, '0')
	return {
		id: `wtx${Date.now()}`,
		type: link === 'tip' ? 'tip' : 'consume',
		title,
		desc: `${now.getFullYear()}-${pad(now.getMonth() + 1)}-${pad(now.getDate())} ${pad(now.getHours())}:${pad(now.getMinutes())}`,
		amount: `-${coins}`,
		coins: -Math.abs(coins),
		link,
		orderId,
		staffId,
		staffName,
		sub
	}
}

export function consumeWalletCoins(payload) {
	if (!USE_MOCK && hasAuthToken()) {
		if (payload?.link === 'tip') {
			const coins = Math.abs(Number(payload.coins) || 0)
			const payType = payload.payType || 'coin'
			const body = buildCreateOrderBody({
				type: 'tip',
				staffId: payload.staffId,
				staffName: payload.staffName,
				amount: coins,
				payType,
				client: payload.client || '',
				tipType: payload.giftId ? 'gift' : 'amount',
				giftId: payload.giftId,
				giftName: payload.giftName || payload.sub,
				message: payload.message || _pendingTipMeta?.message,
				anonymous: payload.anonymous ?? _pendingTipMeta?.anonymous
			})
			return postJson('/orders', body).then(res => {
				const data = unwrapSoulmate(res, '打赏失败')
				_pendingTipMeta = null
				if (payType === 'coin') {
					return Promise.all([
						fetchCurrentUser().catch(() => null),
						fetchWalletFromApi().catch(() => null),
						fetchWalletTransactionsFromApi().catch(() => null)
					]).then(() => data)
				}
				return data
			}).catch((e) => {
				uni.showToast({
					title: e?.message || '打赏失败',
					icon: 'none'
				})
				throw e
			})
		}
		// 指定/盲盒 coin 支付由 POST /orders 服务端扣款，避免重复扣减
		if (payload?.link === 'order') {
			return getWalletTransactions()
		}
		// 表白 coin 支付由 POST /confessions 服务端扣款
		if (payload?.link === 'confession') {
			return getWalletTransactions()
		}
	}

	const cost = Math.abs(Number(payload.coins) || 0)
	const nextBalance = Math.max(0, getWalletBalance() - cost)
	setWalletBalance(nextBalance)
	return prependWalletTransaction(buildConsumeRecord({
		...payload,
		coins: cost
	}))
}

export function walletCanAfford(coins) {
	if (!USE_MOCK && hasAuthToken()) {
		ensureWalletLoaded()
	}
	return getWalletBalance() >= Math.abs(Number(coins) || 0)
}

/** GET /staff-applications/current — 店员申请状态（getStaffApplyDraft 别名） */
export function getStaffApplicationStatus() {
	return getStaffApplyDraft()
}

/** @deprecated 请使用 submitStaffApplication */
export function buildStaffApplyDraftAlias(form) {
	return buildStaffApplyDraft(form)
}

/** 记住邀请码（分享落地 → 登录注册绑定上下级） */
export function rememberInviterCode(code) {
	const value = String(code || '').trim()
	if (!value) return
	uni.setStorageSync('pendingInviterCode', value)
}

/** 从启动参数 / 页面 query / H5 hash 提取并缓存邀请码 */
export function captureInviterFromOptions(options = {}) {
	const q = options?.query || options || {}
	const invite = q.inviterCode || q.invite || q.invitationCode || q.scene
	if (invite) {
		try {
			rememberInviterCode(decodeURIComponent(String(invite)))
		} catch (e) {
			rememberInviterCode(String(invite))
		}
		return
	}
	// #ifdef H5
	try {
		const hash = typeof window !== 'undefined' ? (window.location.hash || '') : ''
		const qIndex = hash.indexOf('?')
		if (qIndex >= 0) {
			const search = hash.slice(qIndex + 1)
			const params = new URLSearchParams(search)
			const fromHash = params.get('inviterCode') || params.get('invite') || params.get('invitationCode') || params.get('scene')
			if (fromHash) rememberInviterCode(fromHash)
		}
	} catch (e) { /* ignore */ }
	// #endif
}

/** GET /help/list */
export async function fetchHelpList() {
	if (USE_MOCK) {
		return [{
			classifyId: 1,
			classifyName: '常见问题',
			articles: [{ id: 1, title: '如何充值？', classifyId: 1 }]
		}]
	}
	const res = await get('/help/list', {})
	return unwrapSoulmate(res, '帮助列表加载失败') || []
}

/** GET /help/:id */
export async function fetchHelpDetail(id) {
	if (!id) throw new Error('缺少帮助文档ID')
	if (USE_MOCK) {
		return { id, title: '帮助详情', content: '<p>这是帮助内容</p>' }
	}
	const res = await get(`/help/${id}`, {})
	return unwrapSoulmate(res, '帮助详情加载失败')
}

/** GET /share/meta */
export async function fetchShareMeta() {
	if (USE_MOCK) {
		return {
			posterBgUrl: '',
			nickname: '星尘用户',
			avatar: LOGO,
			invitationCode: '666666',
			inviteCount: 0,
			h5ShareUrl: 'https://example.com/#/pages/confession/index?inviterCode=666666',
			mpQrUrl: '',
			h5QrUrl: '',
			shareTitle: '星尘树洞',
			shareText: '一起来星尘树洞，遇见懂你的人～'
		}
	}
	const res = await get('/share/meta', {})
	return unwrapSoulmate(res, '分享信息加载失败')
}

/** GET /share/customer-service */
export async function fetchCustomerService() {
	if (USE_MOCK) {
		return { mode: '2', wechatId: 'kefu_demo', corpLink: '', corpAppId: '' }
	}
	const res = await get('/share/customer-service', {})
	return unwrapSoulmate(res, '客服配置加载失败')
}

/** 打开联系客服（618：1企业微信链接 / 2微信号） */
export async function openCustomerService() {
	const cfg = await fetchCustomerService()
	const mode = String(cfg?.mode || '2').trim()
	if (mode === '1') {
		const link = cfg.corpLink || ''
		if (!link) {
			uni.showToast({ title: '企业微信客服未配置', icon: 'none' })
			return
		}
		// #ifdef H5
		window.location.href = link
		return
		// #endif
		// #ifdef APP-PLUS
		plus.runtime.openURL(link)
		return
		// #endif
		// #ifdef MP-WEIXIN
		if (cfg.corpAppId) {
			uni.openCustomerServiceChat({
				extInfo: { url: link },
				corpId: cfg.corpAppId,
				fail: () => {
					uni.setClipboardData({
						data: link,
						success: () => uni.showToast({ title: '客服链接已复制', icon: 'none' })
					})
				}
			})
			return
		}
		uni.setClipboardData({
			data: link,
			success: () => uni.showToast({ title: '客服链接已复制', icon: 'none' })
		})
		return
		// #endif
	}
	const wechatId = cfg.wechatId || ''
	if (!wechatId) {
		uni.showToast({ title: '客服微信号未配置', icon: 'none' })
		return
	}
	uni.setClipboardData({
		data: wechatId,
		success: () => {
			uni.showModal({
				title: '联系客服',
				content: `客服微信号：${wechatId}\n已复制，请前往微信添加`,
				showCancel: false
			})
		}
	})
}
