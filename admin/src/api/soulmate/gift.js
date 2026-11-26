/**
 * Soulmate 礼物配置与消费记录（表白/打赏共用 gift 表）
 */
import http from '@/utils/httpRequest'
import { legacyGet, unwrapLegacyResponse } from './request'
import { fetchAdminOrders, normalizeOrderPage } from './order'

/** 打赏记录筛选项：仅打赏礼物 / 打赏金额 */
export const GIFT_ORDER_TYPE_OPTIONS = [
  { value: '', label: '全部' },
  { value: 'gift', label: '打赏礼物' },
  { value: 'amount', label: '打赏金额' }
]

/**
 * 礼物配置分页
 */
export function fetchGiftPage (params) {
  return legacyGet('gift/selectGiftPage', {
    page: params.page,
    limit: params.limit,
    status: params.status,
    giftName: params.giftName
  }).then(normalizeLegacyGiftPage)
}

/**
 * 新增/修改礼物
 */
export function saveGift (payload, isUpdate) {
  const url = isUpdate ? 'gift/updateGift' : 'gift/insertGift'
  return http({
    url: http.adornUrl(url),
    method: 'post',
    data: http.adornData(payload)
  }).then(unwrapLegacyResponse)
}

/**
 * 删除礼物
 */
export function deleteGift (giftId) {
  return http({
    url: http.adornUrl('gift/deleteGift'),
    method: 'post',
    params: http.adornParams({ giftId: giftId })
  }).then(unwrapLegacyResponse)
}

/**
 * legacy 礼物赠送记录 GET gift/selectGiftUser
 */
export function fetchGiftConsumptionRecords (params) {
  return legacyGet('gift/selectGiftUser', params).then(normalizeLegacyGiftPage)
}

/**
 * Soulmate 打赏记录 GET /admin/orders?orderType=tip
 * tipMode: gift|amount 前端筛选
 */
export function fetchSoulmateGiftOrders (params) {
  return fetchAdminOrders({
    page: params.page,
    limit: params.limit,
    orderType: 'tip',
    orderNo: params.orderNo || undefined,
    customerName: params.sendUserName || undefined
  }).then(function (pageVo) {
    const page = normalizeOrderPage(pageVo)
    let list = page.list.map(mapSoulmateGiftOrderRow)
    if (params.tipMode) {
      const mode = String(params.tipMode).toLowerCase()
      list = list.filter(function (row) {
        return (row.tipMode || 'amount') === mode
      })
    }
    if (params.staffName) {
      const kw = params.staffName.trim()
      list = list.filter(function (row) {
        return (row.userName || '').indexOf(kw) >= 0
      })
    }
    if (params.giftName) {
      const kw = params.giftName.trim()
      list = list.filter(function (row) {
        return (row.giftName || '').indexOf(kw) >= 0
      })
    }
    const filtered = !!(params.tipMode || params.staffName || params.giftName)
    return {
      list: list,
      totalCount: filtered ? list.length : page.totalCount
    }
  })
}

function normalizeLegacyGiftPage (pageData) {
  if (!pageData) {
    return { list: [], totalCount: 0 }
  }
  const list = pageData.list || []
  return {
    list: list,
    totalCount: pageData.totalCount != null ? pageData.totalCount : list.length
  }
}

function tipModeText (tipMode) {
  return tipMode === 'gift' ? '打赏礼物' : '打赏金额'
}

/** Soulmate 打赏订单行 → rewardList 表格字段 */
export function mapSoulmateGiftOrderRow (order) {
  if (!order) return order
  const tipMode = (order.tipMode || 'amount').toLowerCase()
  const orderTypeText = tipModeText(tipMode)
  return {
    giftId: order.orderNo,
    orderNo: order.orderNo,
    orderType: order.orderType,
    tipMode: tipMode,
    orderTypeText: orderTypeText,
    sendUserName: order.customerName,
    sendUserId: order.userId,
    userName: order.staffName,
    userId: order.staffId,
    giftName: order.giftName || order.serviceType || orderTypeText,
    giftMoney: order.amount,
    message: order.message || '',
    createTime: order.orderTime,
    payType: order.payType,
    status: order.status,
    statusText: order.statusText
  }
}
