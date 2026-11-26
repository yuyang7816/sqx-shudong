/**
 * Soulmate 用户相关管理端 API
 */
import { legacyGet } from './request'

/**
 * 用户列表（复用 legacy selectUserList，响应含 coinBalance/hasShopAccess/staffNo 扩展字段）
 */
export function fetchUserList (params) {
  return legacyGet('user/selectUserList', params)
}

/**
 * 将列表行映射为 Soulmate 展示字段（兼容未扩展的后端）
 */
export function mapSoulmateUserRow (row) {
  if (!row) return row
  const coinBalance = row.coinBalance != null ? row.coinBalance : (row.money != null ? row.money : 0)
  const hasShopAccess = row.hasShopAccess === true || row.hasShopAccess === 1 || row.hasShopAccess === '1'
  const isStaff = !!(row.staffNo || row.isStaff === true || row.isStaff === 1)
  return Object.assign({}, row, {
    coinBalance,
    hasShopAccess,
    isStaff
  })
}

export function mapSoulmateUserList (pageData) {
  if (!pageData) {
    return { list: [], totalCount: 0 }
  }
  const list = (pageData.list || []).map(mapSoulmateUserRow)
  return Object.assign({}, pageData, { list })
}
