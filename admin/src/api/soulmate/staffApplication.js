/**
 * Soulmate 店员申请管理端 API（/admin/staff-applications）
 */
import { soulmateGet, soulmatePost } from './request'
import { normalizeSoulmatePage } from './confession'

/** 申请审核状态筛选项 */
export const APPLICATION_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'pending', label: '待审核' },
  { value: 'approved', label: '已通过' },
  { value: 'rejected', label: '已驳回' }
]

/**
 * 店员申请分页列表 GET /admin/staff-applications
 */
export function fetchAdminStaffApplications (params) {
  return soulmateGet('admin/staff-applications', params).then(normalizeSoulmatePage)
}

/**
 * 店员申请审核 POST /admin/staff-applications/{applyNo}/audit
 */
export function auditAdminStaffApplication (applyNo, payload) {
  return soulmatePost('admin/staff-applications/' + encodeURIComponent(applyNo) + '/audit', payload)
}
