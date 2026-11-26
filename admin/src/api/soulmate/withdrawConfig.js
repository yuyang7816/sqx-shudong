/**
 * 提现配置（common_info type 152 手续费率 / 903 每日次数）
 */
import http from '@/utils/httpRequest'
import { legacyGet } from './request'

export const WITHDRAW_FEE_TYPE = 152
export const WITHDRAW_DAILY_LIMIT_TYPE = 903

export function fetchWithdrawFeeConfig () {
  return legacyGet('common/type/' + WITHDRAW_FEE_TYPE)
}

export function fetchWithdrawDailyLimitConfig () {
  return legacyGet('common/type/' + WITHDRAW_DAILY_LIMIT_TYPE)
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
