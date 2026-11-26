/**
 * Soulmate 全局服务目录管理 API
 */
import { soulmateGet, soulmatePost } from './request'
import { normalizeSoulmatePage } from './confession'

/** 常用时长快捷选项（可自定义，不限于此） */
export const SERVICE_DURATION_PRESETS = ['30分钟', '1小时', '2小时', '全天', '包周']

export const SERVICE_STATUS_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'active', label: '启用' },
  { value: 'inactive', label: '停用' }
]

export function fetchServiceCatalog (params) {
  return soulmateGet('admin/service-catalog', params).then(normalizeSoulmatePage)
}

export function createServiceCatalog (payload) {
  return soulmatePost('admin/service-catalog', payload)
}

export function updateServiceCatalog (id, payload) {
  return soulmatePost('admin/service-catalog/' + encodeURIComponent(id), payload)
}

export function deleteServiceCatalog (id) {
  return soulmatePost('admin/service-catalog/' + encodeURIComponent(id) + '/delete', {})
}
