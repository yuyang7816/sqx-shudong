/**
 * Soulmate 店员管理 API（/admin/staffs）
 */
import { soulmateGet, soulmatePost } from './request'
import { normalizeSoulmatePage } from './confession'

export const STAFF_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'active', label: '启用' },
  { value: 'inactive', label: '已取消' }
]

export const STAFF_GENDER_OPTIONS = [
  { value: '女', label: '女' },
  { value: '男', label: '男' }
]

/**
 * 店员分页列表 GET /admin/staffs
 */
export function fetchAdminStaffs (params) {
  return soulmateGet('admin/staffs', params).then(normalizeSoulmatePage)
}

/**
 * 店员详情 GET /admin/staffs/{staffNo}
 */
export function fetchAdminStaffDetail (staffNo) {
  return soulmateGet('admin/staffs/' + encodeURIComponent(staffNo))
}

/**
 * 更新店员资料 POST /admin/staffs/{staffNo}
 */
export function updateAdminStaff (staffNo, payload) {
  return soulmatePost('admin/staffs/' + encodeURIComponent(staffNo), payload)
}

/**
 * 取消店员 POST /admin/staffs/{staffNo}/revoke
 */
export function revokeAdminStaff (staffNo) {
  return soulmatePost('admin/staffs/' + encodeURIComponent(staffNo) + '/revoke', {})
}
