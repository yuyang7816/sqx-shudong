/**
 * 接单配置（common_info type 904 数量上限选项）
 */
import http from '@/utils/httpRequest'
import { legacyGet } from './request'

export const ORDER_LIMIT_OPTIONS_TYPE = 904

export function fetchOrderLimitOptionsConfig () {
  return legacyGet('common/type/' + ORDER_LIMIT_OPTIONS_TYPE)
}

export function updateCommonInfo (payload) {
  return http({
    url: http.adornUrl('common/update'),
    method: 'post',
    data: http.adornData(payload || {})
  }).then(res => {
    const body = res && res.data
    if (!body || body.code !== 0) {
      return Promise.reject(new Error((body && body.msg) || '保存失败'))
    }
    return body
  })
}
