/**
 * Soulmate 店员资料选项（标签 / 地区 / 星座）管理端 API
 */
import { soulmateGet, soulmatePost, unwrapSoulmateResponse } from './request'
import http from '@/utils/httpRequest'

export const OPTION_TYPE_TABS = [
  { type: 'shop_tag', label: '个人标签' },
  { type: 'shop_region', label: '地区' },
  { type: 'shop_horoscope', label: '星座' }
]

/** 列表 GET /admin/shop-profile-options?type= */
export function fetchShopProfileOptions (type) {
  return soulmateGet('admin/shop-profile-options', { type })
}

/** 新增 POST /admin/shop-profile-options */
export function saveShopProfileOption (payload) {
  return soulmatePost('admin/shop-profile-options', payload)
}

/** 删除 DELETE /admin/shop-profile-options/{id} */
export function deleteShopProfileOption (id) {
  return http({
    url: http.adornUrl('admin/shop-profile-options/' + encodeURIComponent(id)),
    method: 'delete'
  }).then(unwrapSoulmateResponse)
}
