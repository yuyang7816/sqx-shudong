/**
 * Soulmate 店员等级管理 API
 */
import { soulmateGet, soulmatePost } from './request'
import { normalizeSoulmatePage } from './confession'

export const STAFF_LEVEL_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'active', label: '启用' },
  { value: 'inactive', label: '停用' }
]

/**
 * 分页列表 GET /admin/staff-levels
 */
export function fetchStaffLevelPage (params) {
  return soulmateGet('admin/staff-levels', {
    page: params.page,
    limit: params.limit,
    name: params.name,
    status: params.status
  }).then(normalizeSoulmatePage)
}

/**
 * 启用选项 GET /admin/staff-levels/options
 */
export function fetchStaffLevelOptions () {
  return soulmateGet('admin/staff-levels/options')
}

/**
 * 新增 POST /admin/staff-levels
 */
export function createStaffLevel (payload) {
  return soulmatePost('admin/staff-levels', payload)
}

/**
 * 更新 POST /admin/staff-levels/{id}
 */
export function updateStaffLevel (id, payload) {
  return soulmatePost('admin/staff-levels/' + encodeURIComponent(id), payload)
}

/**
 * 删除 POST /admin/staff-levels/{id}/delete
 */
export function deleteStaffLevel (id) {
  return soulmatePost('admin/staff-levels/' + encodeURIComponent(id) + '/delete', {})
}
