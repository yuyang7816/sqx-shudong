/**
 * Soulmate 评价管理端 API（/admin/reviews）
 */
import { soulmateGet } from './request'

/** 评价等级筛选：好评 / 中评 */
export const REVIEW_FILTER_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'good', label: '好评' },
  { value: 'medium', label: '中评' }
]

/** 评价等级文案 */
export const REVIEW_LEVEL_LABELS = {
  good: '好评',
  medium: '中评'
}

/**
 * 管理端 Soulmate 订单评价分页列表
 */
export function fetchAdminReviews (params) {
  return soulmateGet('admin/reviews', params)
}

/**
 * 将 Soulmate 分页结构转为 Element 表格使用的 { list, totalCount }
 */
export function normalizeReviewPage (pageVo) {
  if (!pageVo) {
    return { list: [], totalCount: 0 }
  }
  return {
    list: pageVo.list || [],
    totalCount: pageVo.total != null ? pageVo.total : 0
  }
}
