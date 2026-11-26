/**
 * Soulmate 店员 / 服务项目（order_taking 管理镜像，对齐 uniapp shop/services）
 */
import http from '@/utils/httpRequest'
import { soulmateGet, legacyGet, unwrapLegacyResponse } from './request'

/** 排行榜类型（与 uniapp pages/staff/index 一致） */
export const STAFF_RANK_TYPE_OPTIONS = [
  { value: 'female', label: '女神榜' },
  { value: 'male', label: '男神榜' }
]

/** 服务项目审核状态筛选项 */
export const STAFF_SERVICE_STATUS_OPTIONS = [
  { id: '', title: '全部' },
  { id: 1, title: '待审核' },
  { id: 0, title: '已通过' },
  { id: 2, title: '已下架' },
  { id: 3, title: '已驳回' }
]

/**
 * 店员排行榜 podium GET /staffs/rank
 */
export function fetchStaffRank (rankType) {
  return soulmateGet('staffs/rank', { rankType: rankType || 'female' })
}

/**
 * 店员浏览列表 GET /staffs（审核通过后在此可见）
 */
export function fetchStaffList (params) {
  return soulmateGet('staffs', params)
}

/**
 * 管理端服务项目分页（legacy orderTaking，与 shop/services 同源 order_taking 表）
 */
export function fetchOrderTakingPage (params) {
  return legacyGet('orderTaking/queryAllOrderTaking', params).then(normalizeOrderTakingPage)
}

/**
 * 审核服务项目 GET orderTaking/auditorOrderTaking
 */
export function auditOrderTaking (params) {
  return http({
    url: http.adornUrl('orderTaking/auditorOrderTaking'),
    method: 'get',
    params: http.adornParams(params)
  }).then(unwrapLegacyResponse)
}

/**
 * 将 legacy 分页转为 Element 表格结构，并映射 shop/services 字段
 */
export function normalizeOrderTakingPage (pageData) {
  if (!pageData) {
    return { list: [], totalCount: 0 }
  }
  const list = (pageData.list || []).map(mapOrderTakingToShopService)
  return {
    list: list,
    totalCount: pageData.totalCount != null ? pageData.totalCount : 0
  }
}

/**
 * order_taking 行 → shop/services 展示字段（enabled / 服务名 / 价格 / 时长）
 */
export function mapOrderTakingToShopService (row) {
  if (!row) return row
  const homepageImgs = row.homepageImg ? String(row.homepageImg).split(',') : []
  return Object.assign({}, row, {
    serviceId: 'svc' + row.id,
    serviceName: row.label || row.details || row.gameName || '',
    servicePrice: row.money,
    serviceDuration: row.unit || '',
    serviceEnabled: row.enabled == null || row.enabled === 1,
    homepageImgs: homepageImgs
  })
}

/**
 * Soulmate 分页结构标准化
 */
export function normalizeStaffPage (pageVo) {
  if (!pageVo) {
    return { list: [], totalCount: 0 }
  }
  return {
    list: pageVo.list || [],
    totalCount: pageVo.total != null ? pageVo.total : 0
  }
}
