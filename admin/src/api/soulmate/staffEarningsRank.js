/**
 * Soulmate 店员收益排行 API
 */
import { soulmateGet } from './request'

/**
 * GET /admin/staff-earnings-rank
 * @param {{ periodType?: string, date?: string, limit?: number }} params
 */
export function fetchStaffEarningsRank (params = {}) {
  return soulmateGet('admin/staff-earnings-rank', {
    periodType: params.periodType || 'day',
    date: params.date || undefined,
    limit: params.limit || 100
  })
}

export const EARNINGS_RANK_PERIOD_OPTIONS = [
  { value: 'day', label: '日榜' },
  { value: 'month', label: '月榜' },
  { value: 'year', label: '年榜' }
]
