/** 壳层导航 — 业务闭环路由 */
import { getRouteAccessRedirect, getRoutePath, openResolvedRoute } from './auth.js'

const TAB_BAR_PAGES = new Set(['/pages/confession/index', '/pages/blindbox/index', '/pages/staff/index', '/pages/profile/index'])
const DEFAULT_HOME = '/pages/confession/index'

function openHome(homeUrl = DEFAULT_HOME) {
	const target = homeUrl || DEFAULT_HOME
	const loginRedirect = getRouteAccessRedirect(target)
	if (loginRedirect) {
		openResolvedRoute(loginRedirect, 'reLaunch')
		return
	}
	const path = getRoutePath(target)
	if (TAB_BAR_PAGES.has(path)) {
		uni.switchTab({ url: path })
		return
	}
	uni.reLaunch({ url: target })
}

/**
 * 统一返回：有上一页则返回上一页，否则回首页（或指定兜底页）。
 * 导航栏、表单提交成功后的离开，都应走此方法，避免硬跳无关页面。
 */
export function goBackOrHome(homeUrl = DEFAULT_HOME) {
	const pages = getCurrentPages()
	if (pages && pages.length > 1) {
		uni.navigateBack({
			delta: 1,
			fail: () => openHome(homeUrl)
		})
		return
	}
	openHome(homeUrl)
}

export function goPage(url, type = 'navigateTo') {
	const loginRedirect = getRouteAccessRedirect(url)
	if (loginRedirect) {
		openResolvedRoute(loginRedirect, 'navigateTo')
		return
	}
	openResolvedRoute(url, type)
}
