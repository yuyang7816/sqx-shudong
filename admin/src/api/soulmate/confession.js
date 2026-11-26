/**
 * Soulmate 表白墙管理端 API（/admin/confessions）
 */
import { soulmateGet, soulmatePost } from './request'

/** 表白状态筛选项（发布即上墙，无审核） */
export const CONFESSION_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'approved', label: '已上墙' },
  { value: 'refunded', label: '已退款' },
  { value: 'rejected', label: '已驳回' }
]

/**
 * 管理端表白分页列表 GET /admin/confessions
 */
export function fetchAdminConfessions (params) {
  return soulmateGet('admin/confessions', params).then(normalizeSoulmatePage)
}

/**
 * 表白审核 POST /admin/confessions/{confessionNo}/audit
 */
export function auditAdminConfession (confessionNo, payload) {
  return soulmatePost('admin/confessions/' + encodeURIComponent(confessionNo) + '/audit', payload)
}

/**
 * 表白退款 POST /admin/confessions/{confessionNo}/refund
 */
export function refundAdminConfession (confessionNo) {
  return soulmatePost('admin/confessions/' + encodeURIComponent(confessionNo) + '/refund', {})
}

/**
 * Soulmate 分页 → Element 表格 { list, totalCount }
 */
export function normalizeSoulmatePage (pageVo) {
  if (!pageVo) {
    return { list: [], totalCount: 0 }
  }
  return {
    list: pageVo.list || [],
    totalCount: pageVo.total != null ? pageVo.total : 0
  }
}
