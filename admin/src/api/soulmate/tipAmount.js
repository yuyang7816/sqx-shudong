/**
 * Soulmate 金额打赏档位配置
 */
import { soulmateGet, soulmatePost } from './request'
import { normalizeSoulmatePage } from './confession'

/**
 * 分页列表 GET /admin/tip-amounts
 */
export function fetchTipAmountPage (params) {
  return soulmateGet('admin/tip-amounts', {
    page: params.page,
    limit: params.limit,
    status: params.status
  }).then(normalizeSoulmatePage)
}

/**
 * 新增 POST /admin/tip-amounts
 */
export function createTipAmount (payload) {
  return soulmatePost('admin/tip-amounts', payload)
}

/**
 * 更新 POST /admin/tip-amounts/{id}
 */
export function updateTipAmount (id, payload) {
  return soulmatePost('admin/tip-amounts/' + encodeURIComponent(id), payload)
}

/**
 * 删除 POST /admin/tip-amounts/{id}/delete
 */
export function deleteTipAmount (id) {
  return soulmatePost('admin/tip-amounts/' + encodeURIComponent(id) + '/delete', {})
}
