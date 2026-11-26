/**
 * Soulmate 钱包管理端 API（充值配置 / 充值记录 / 流水）
 */
import http from '@/utils/httpRequest'
import { soulmateGet, soulmatePost, legacyGet, unwrapLegacyResponse } from './request'

/** 充值记录支付状态筛选项 */
export const RECHARGE_STATE_OPTIONS = [
  { label: '全部', value: -1 },
  { label: '待支付', value: 0 },
  { label: '支付成功', value: 1 },
  { label: '支付失败', value: 2 }
]

/** 提现来源筛选项（cash_out.cash_type：1 用户收益 2 店员收益） */
export const WITHDRAW_SOURCE_OPTIONS = [
  { label: '全部', value: '' },
  { label: '用户收益提现', value: 'user' },
  { label: '店员收益提现', value: 'shop' }
]

/**
 * 查询充值档位配置 GET /admin/wallet/recharge-config
 */
export function fetchRechargeConfig () {
  return soulmateGet('admin/wallet/recharge-config').then(function (data) {
    var list = (data && data.list) ? data.list : []
    return {
      list: list.map(mapRechargeConfigRow),
      totalCount: list.length
    }
  })
}

/**
 * 新增或更新充值档位 POST /admin/wallet/recharge-config
 */
export function saveRechargeConfig (config) {
  return soulmatePost('admin/wallet/recharge-config', {
    payClassifyId: config.payClassifyId || null,
    coins: Number(config.coins),
    price: Number(config.price),
    giveCoins: Number(config.giveCoins || 0),
    sort: config.sort != null ? Number(config.sort) : 0
  })
}

/**
 * 删除充值档位（legacy payClassify，管理端暂无 DELETE）
 */
export function deleteRechargeConfig (payClassifyId) {
  return http({
    url: http.adornUrl('payClassify/deletePayClassify/?payClassifyId=' + payClassifyId),
    method: 'post',
    params: http.adornParams({})
  }).then(unwrapLegacyResponse)
}

/**
 * 管理端充值记录（wallet 充值写入 pay_details，复用 legacy 列表）
 */
export function fetchAdminRechargeRecords (params) {
  return legacyGet('cash/selectUserRecharge', params).then(normalizeRechargePage)
}

/**
 * 管理端查询指定用户钱包流水
 */
export function fetchAdminWalletTransactions (params) {
  return soulmateGet('admin/wallet/transactions', params)
}

/** 充值档位行 → IntegralGoods 表格字段 */
export function mapRechargeConfigRow (row) {
  if (!row) return row
  return {
    payClassifyId: row.payClassifyId,
    price: row.price,
    money: row.coins,
    coins: row.coins,
    giveMoney: row.giveCoins != null ? row.giveCoins : 0,
    giveCoins: row.giveCoins != null ? row.giveCoins : 0,
    sort: row.sort != null ? row.sort : 0
  }
}

/** 充值记录分页 → Element 表格结构 */
export function normalizeRechargePage (pageData) {
  if (!pageData) {
    return { list: [], totalCount: 0 }
  }
  var list = (pageData.list || []).map(mapRechargeRecordRow)
  return {
    list: list,
    totalCount: pageData.totalCount != null ? pageData.totalCount : (pageData.total != null ? pageData.total : list.length)
  }
}

/** 充值记录行字段对齐（coins=price 1:1 展示） */
export function mapRechargeRecordRow (row) {
  if (!row) return row
  var amount = row.money != null ? row.money : 0
  return {
    id: row.id,
    userName: row.userName,
    userId: row.userId,
    orderId: row.orderId,
    money: amount,
    coins: amount,
    classify: row.classify,
    state: row.state,
    createTime: row.createTime,
    payTime: row.payTime,
    phone: row.phone
  }
}

/** 转为 userDetail 钱包 Tab 表格行 */
export function mapWalletTransactionRow (tx) {
  if (!tx) return tx
  var coins = tx.coins != null ? tx.coins : 0
  return {
    id: tx.id,
    title: tx.title,
    content: tx.sub || tx.desc || '',
    money: Math.abs(coins),
    type: coins >= 0 ? 1 : 2,
    createTime: tx.desc || ''
  }
}

export function mapWalletTransactionPage (pageVo) {
  if (!pageVo) {
    return { records: [], total: 0 }
  }
  return {
    records: (pageVo.list || []).map(mapWalletTransactionRow),
    total: pageVo.total != null ? pageVo.total : 0
  }
}

/** 提现来源 → cash_out.cash_type */
export function resolveWithdrawCashType (withdrawSource) {
  if (withdrawSource === 'user') return 1
  if (withdrawSource === 'shop') return 2
  return null
}

/** 提现来源展示文案 */
export function formatWithdrawSource (cashType, isStaff) {
  if (cashType === 2 || isStaff) return '店员收益提现'
  if (cashType === 1) return '用户收益提现'
  return '用户收益提现'
}

/** 钱包扣除（申请提现金额，拒绝时退回此金额） */
export function formatWithdrawDeduct (row) {
  if (!row) return '—'
  if (row.rate != null && row.rate !== '') return row.rate
  return row.money != null ? row.money : '—'
}

/** 实际到账（管理端转账金额） */
export function formatWithdrawActual (row) {
  if (!row || row.money == null || row.money === '') return '—'
  return row.money
}

/** 手续费 = 钱包扣除 − 实际到账 */
export function formatWithdrawFee (row) {
  if (!row) return '—'
  var rate = Number(row.rate)
  var money = Number(row.money)
  if (!Number.isFinite(rate) || !Number.isFinite(money) || rate < money) return '—'
  return (Math.round((rate - money) * 100) / 100).toFixed(2)
}
