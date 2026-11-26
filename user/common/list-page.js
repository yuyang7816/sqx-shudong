/** 列表分页通用常量与工具 */

export const DEFAULT_PAGE_SIZE = 10

/** 解析 Soulmate PageVo → 统一分页结果 */
export function parsePageResult(pageVo = {}, page = 1, limit = DEFAULT_PAGE_SIZE) {
	const list = Array.isArray(pageVo?.list) ? pageVo.list : []
	const total = Number(pageVo?.total ?? 0)
	const curPage = Number(pageVo?.page ?? page) || page
	const curLimit = Number(pageVo?.limit ?? limit) || limit
	const hasMore = curPage * curLimit < total
	return {
		list,
		total,
		page: curPage,
		limit: curLimit,
		hasMore
	}
}

/** 创建页面侧分页状态 */
export function createListPager(limit = DEFAULT_PAGE_SIZE) {
	return {
		page: 1,
		limit,
		total: 0,
		hasMore: true,
		loading: false,
		refreshing: false
	}
}
