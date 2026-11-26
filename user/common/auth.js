import { LOGO } from './shell-theme.js'
import {
	USE_MOCK,
	getApprovedStaffProfile,
	hasApprovedStaffAccess,
	userProfileMock,
	smsLogin,
	wechatMiniLogin,
	logoutSession,
	refreshProfileCaches
} from './mock.js'

const AUTH_STORAGE_KEY = 'appAuthState'
const LOGIN_PAGE = '/pages/login/index'

/** 非 mock 模式下等待登录 API 完成后再跳转 */
let pendingLoginPromise = null

const TAB_BAR_PAGES = new Set([
	'/pages/confession/index',
	'/pages/blindbox/index',
	'/pages/staff/index',
	'/pages/profile/index'
])

const USER_PROTECTED_PREFIXES = [
	'/pages/order/',
	'/pages/wallet/',
	'/pages/favorite/',
	'/pages/settings/',
	'/pages/share/'
]

const USER_PROTECTED_PATHS = new Set([
	'/pages/confession/publish',
	'/pages/feedback/index',
	'/pages/evaluation/submit',
	'/pages/profile/detail'
])

const SHOP_PROTECTED_PREFIXES = ['/pages/shop/']

const SHARED_ROLE_PATHS = new Set([
	'/pages/message/center',
	'/pages/message/category',
	'/pages/chat/detail',
	'/pages/evaluation/center'
])

function parseQuery(url = '') {
	const [, search = ''] = String(url).split('?')
	if (!search) return {}
	return search.split('&').reduce((acc, pair) => {
		const [rawKey, rawVal = ''] = pair.split('=')
		if (!rawKey) return acc
		const key = decodeURIComponent(rawKey)
		const val = decodeURIComponent(rawVal)
		acc[key] = val
		return acc
	}, {})
}

export function getRoutePath(url = '') {
	return String(url).split('?')[0]
}

function defaultAuthState() {
	return {
		loggedIn: false,
		role: 'user',
		token: '',
		phone: '',
		shopAccess: false,
		userProfile: null,
		shopProfile: null,
		lastLoginAt: ''
	}
}

export function getAuthState() {
	try {
		const raw = uni.getStorageSync(AUTH_STORAGE_KEY)
		if (!raw) return defaultAuthState()
		return { ...defaultAuthState(), ...raw }
	} catch {
		return defaultAuthState()
	}
}

export function saveAuthState(state) {
	const next = { ...defaultAuthState(), ...state }
	uni.setStorageSync(AUTH_STORAGE_KEY, next)
	if (next.token) {
		uni.setStorageSync('token', next.token)
		uni.setStorageSync('phone', next.phone || '')
		uni.setStorageSync('userId', next.userProfile?.userId || '')
	} else {
		uni.removeStorageSync('token')
		uni.removeStorageSync('phone')
		uni.removeStorageSync('userId')
	}
	return next
}

export function isLoggedIn(role) {
	const state = getAuthState()
	if (!state.loggedIn || !state.token) return false
	if (role === 'shop') return !!state.shopAccess && !!state.shopProfile
	return true
}

export function hasShopAccess() {
	return isLoggedIn('shop')
}

function buildUserProfile(phone) {
	const last4 = String(phone).slice(-4)
	return {
		...userProfileMock,
		avatar: LOGO,
		nickname: `心动用户${last4}`,
		userId: `U${String(phone).slice(-6)}`,
		phone
	}
}

function buildShopProfile(phone) {
	return getApprovedStaffProfile(phone)
}

function loginWithPhoneMock({ phone }) {
	const now = new Date()
	const shopAccess = hasApprovedStaffAccess(phone)
	const payload = {
		loggedIn: true,
		role: 'user',
		token: `mock_user_${Date.now()}`,
		phone,
		shopAccess,
		userProfile: buildUserProfile(phone),
		shopProfile: shopAccess ? buildShopProfile(phone) : null,
		lastLoginAt: now.toISOString()
	}
	return saveAuthState(payload)
}

/**
 * 手机号 + 验证码登录。返回 Promise，登录页应 await 后再跳转。
 */
export function loginWithPhone({ phone, code }) {
	if (USE_MOCK) {
		return Promise.resolve(loginWithPhoneMock({ phone }))
	}
	if (!phone || !code) {
		const err = new Error('请输入手机号和验证码')
		uni.showToast({ title: err.message, icon: 'none' })
		return Promise.reject(err)
	}
	pendingLoginPromise = smsLogin({
		phone: String(phone).trim(),
		code: String(code).trim()
	}).then((authPayload) => {
		saveAuthState(authPayload)
		return refreshProfileCaches().then(() => authPayload)
	}).catch((err) => {
		uni.showToast({
			title: err?.message || '登录失败',
			icon: 'none'
		})
		throw err
	})
	return pendingLoginPromise
}

/**
 * 微信小程序授权登录（uni.login code + getPhoneNumber phoneCode）
 */
export function loginWithWechatMini(payload = {}) {
	if (USE_MOCK) {
		const phone = payload.phone || `138${String(Date.now()).slice(-8)}`
		return Promise.resolve(loginWithPhoneMock({ phone }))
	}
	pendingLoginPromise = wechatMiniLogin(payload).then((authPayload) => {
		saveAuthState(authPayload)
		if (authPayload.phone) {
			uni.setStorageSync('phone', authPayload.phone)
		}
		return refreshProfileCaches().then(() => authPayload)
	}).catch((err) => {
		uni.showToast({
			title: err?.message || '微信登录失败',
			icon: 'none'
		})
		throw err
	})
	return pendingLoginPromise
}

export function logout() {
	if (!USE_MOCK) {
		logoutSession().catch(() => {})
	}
	pendingLoginPromise = null
	return saveAuthState(defaultAuthState())
}

export function getCurrentUserProfile() {
	const state = getAuthState()
	return state.userProfile || null
}

export function getCurrentShopProfile() {
	const state = getAuthState()
	return state.shopProfile || null
}

export function getRequiredRoleByUrl(url = '') {
	const path = getRoutePath(url)
	if (path === LOGIN_PAGE) return null
	if (SHOP_PROTECTED_PREFIXES.some(prefix => path.startsWith(prefix))) return 'shop'
	if (SHARED_ROLE_PATHS.has(path)) {
		const query = parseQuery(url)
		return query.role === 'shop' ? 'shop' : 'user'
	}
	if (USER_PROTECTED_PATHS.has(path)) return 'user'
	if (USER_PROTECTED_PREFIXES.some(prefix => path.startsWith(prefix))) return 'user'
	if (path === '/pages/staff/apply') return 'user'
	return null
}

export function buildLoginUrl(targetUrl, role = 'user') {
	const query = []
	if (targetUrl) query.push(`redirect=${encodeURIComponent(targetUrl)}`)
	return query.length ? `${LOGIN_PAGE}?${query.join('&')}` : LOGIN_PAGE
}

export function getRouteAccessRedirect(url = '') {
	const requiredRole = getRequiredRoleByUrl(url)
	if (!requiredRole) return ''
	if (!isLoggedIn()) return buildLoginUrl(url, requiredRole)
	if (requiredRole === 'shop' && !hasShopAccess()) return '/pages/profile/index'
	return ''
}

export function ensurePageAccess(url = '', type = 'reLaunch') {
	const loginRedirect = getRouteAccessRedirect(url)
	if (!loginRedirect) return true
	openResolvedRoute(loginRedirect, type)
	return false
}

export function openResolvedRoute(url, type = 'navigateTo') {
	if (type === 'switchTab') {
		uni.switchTab({ url })
		return
	}
	if (type === 'redirectTo') {
		uni.redirectTo({ url })
		return
	}
	if (type === 'reLaunch') {
		uni.reLaunch({ url })
		return
	}
	uni.navigateTo({ url })
}

function doNavigateAfterLogin(redirectUrl) {
	const fallbackUrl = '/pages/profile/index'
	const requestedUrl = redirectUrl || fallbackUrl
	const targetUrl = getRouteAccessRedirect(requestedUrl) || requestedUrl
	const path = getRoutePath(targetUrl)
	if (TAB_BAR_PAGES.has(path)) {
		uni.switchTab({ url: path })
		return
	}
	if (redirectUrl && !getRouteAccessRedirect(requestedUrl)) {
		uni.redirectTo({ url: targetUrl })
		return
	}
	uni.reLaunch({ url: targetUrl })
}

export function navigateAfterLogin(redirectUrl) {
	const run = () => doNavigateAfterLogin(redirectUrl)
	if (pendingLoginPromise) {
		pendingLoginPromise.then(() => {
			pendingLoginPromise = null
			run()
		}).catch(() => {
			pendingLoginPromise = null
		})
		return
	}
	run()
}
