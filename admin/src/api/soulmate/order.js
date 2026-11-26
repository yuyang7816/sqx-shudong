import { formatPayType } from '@/utils/payType'
/**
 * Soulmate 订单管理端 API（/admin/orders）
 */
import { soulmateGet, soulmatePost } from './request'

/** Soulmate 订单中心类型：仅指定服务 / 盲盒（打赏→打赏记录，表白→表白墙） */
export const SOULMATE_ORDER_TYPES = [
  { value: '', label: '全部' },
  { value: 'designated', label: '指定服务' },
  { value: 'blindbox', label: '盲盒匹配' }
]

/** 「全部」时查询的服务单类型 */
export const SOULMATE_SERVICE_ORDER_TYPES = 'designated,blindbox'

/** Soulmate 订单状态选项 */
export const SOULMATE_ORDER_STATUSES = [
  { value: '', label: '全部' },
  { value: 'pending', label: '待接单' },
  { value: 'in_progress', label: '进行中' },
  { value: 'completed', label: '已完成' },
  { value: 'refunded', label: '已退款' },
  { value: 'cancelled', label: '已取消' },
  { value: 'rejected', label: '已拒单' }
]

/**
 * 管理端订单分页列表
 */
export function fetchAdminOrders (params) {
  return soulmateGet('admin/orders', params)
}

/**
 * 管理端取消订单（仅 pending）
 */
export function cancelAdminOrder (orderNo) {
  return soulmatePost(`admin/orders/${encodeURIComponent(orderNo)}/cancel`, {})
}

/**
 * 管理端退款（已支付订单）
 */
export function refundAdminOrder (orderNo) {
  return soulmatePost(`admin/orders/${encodeURIComponent(orderNo)}/refund`, {})
}

/**
 * 将 Soulmate 分页结构转为 Element 表格使用的 { list, totalCount }
 */
export function normalizeOrderPage (pageVo) {
  if (!pageVo) {
    return { list: [], totalCount: 0 }
  }
  return {
    list: pageVo.list || [],
    totalCount: pageVo.total != null ? pageVo.total : 0
  }
}

/**
 * 盲盒订单行映射到 matching 页 legacy 列
 */
export function mapBlindboxToMatchingRow (order) {
  return {
    fastOrderId: order.orderNo,
    orderNo: order.orderNo,
    userName: order.customerName,
    userId: order.userId,
    ordersUserName: order.staffName || '待匹配',
    ordersUserId: order.staffId,
    sex: 0,
    phone: '',
    gameName: order.serviceType || '盲盒匹配',
    money: order.amount,
    fastMoney: order.amount,
    myLevel: order.duration || '-',
    mySystem: order.orderTypeText || '盲盒',
    myArea: '-',
    num: 1,
    orderTakingTime: order.orderTime,
    content: order.serviceType || '',
    voice: '',
    remark: order.payType ? ('支付:' + formatPayType(order.payType)) : '',
    createTime: order.orderTime,
    status: order.status,
    statusText: order.statusText || ''
  }
}

/** 盲盒订单是否可退款（与订单中心一致） */
export function canRefundSoulmateOrder (row) {
  if (!row || !row.status) return false
  return ['pending', 'in_progress', 'completed', 'after_sales'].indexOf(row.status) >= 0
}
