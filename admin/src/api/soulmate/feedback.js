/**
 * Soulmate 反馈/投诉/注销申请管理端 API（/admin/feedbacks）
 */
import http from '@/utils/httpRequest'
import { soulmateGet, soulmatePost, unwrapLegacyResponse } from './request'

/** 反馈类型筛选项（业务字段，非自增 ID） */
export const FEEDBACK_TYPE_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'feature', label: '功能建议' },
  { value: 'staff', label: '店员投诉' },
  { value: 'payment', label: '支付问题' },
  { value: 'complaint', label: '投诉' },
  { value: 'other', label: '其他' },
  { value: 'account_cancel', label: '注销账号' }
]

/** 反馈状态筛选项 */
export const FEEDBACK_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'pending', label: '待处理' },
  { value: 'done', label: '已处理' }
]

/** 注销申请类型标识 */
export const FEEDBACK_TYPE_ACCOUNT_CANCEL = 'account_cancel'

/**
 * 管理端反馈分页列表
 */
export function fetchAdminFeedbacks (params) {
  return soulmateGet('admin/feedbacks', params)
}

/**
 * 反馈审核（approve / reject）
 */
export function auditAdminFeedback (feedbackNo, payload) {
  return soulmatePost('admin/feedbacks/' + encodeURIComponent(feedbackNo) + '/audit', payload)
}

/**
 * 注销审核通过后冻结用户账号（status=2 禁用）
 */
export function freezeUserAccount (userId) {
  return http({
    url: http.adornUrl('user/updateUserByUserId'),
    method: 'post',
    data: http.adornData({
      userId: userId,
      status: 2
    })
  }).then(unwrapLegacyResponse)
}

/**
 * 将 Soulmate 分页结构转为 Element 表格使用的 { list, totalCount }
 */
export function normalizeFeedbackPage (pageVo) {
  if (!pageVo) {
    return { list: [], totalCount: 0 }
  }
  return {
    list: pageVo.list || [],
    totalCount: pageVo.total != null ? pageVo.total : 0
  }
}
