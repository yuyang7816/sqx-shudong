/**
 * Soulmate API 响应处理（统一 code/data 结构，失败时 Element 提示由调用方处理）
 */
import http from '@/utils/httpRequest'

/**
 * 解析 Soulmate 统一响应 { code, msg, data }
 * @param {object} response axios 响应
 * @returns {*}
 */
export function unwrapSoulmateResponse (response) {
  const body = response && response.data
  if (!body || body.code !== 0) {
    const err = new Error((body && body.msg) || '请求失败')
    err.code = body && body.code
    return Promise.reject(err)
  }
  return body.data
}

/**
 * 解析 legacy Result { code, data }（selectUserList 等旧接口）
 */
export function unwrapLegacyResponse (response) {
  const body = response && response.data
  if (!body || body.code !== 0) {
    const err = new Error((body && body.msg) || '请求失败')
    err.code = body && body.code
    return Promise.reject(err)
  }
  return body.data
}

/**
 * GET 请求封装
 */
export function soulmateGet (path, params) {
  return http({
    url: http.adornUrl(path),
    method: 'get',
    params: http.adornParams(params || {})
  }).then(unwrapSoulmateResponse)
}

/**
 * POST 请求封装
 */
export function soulmatePost (path, data) {
  return http({
    url: http.adornUrl(path),
    method: 'post',
    data: http.adornData(data || {})
  }).then(unwrapSoulmateResponse)
}

/**
 * PUT 请求封装
 */
export function soulmatePut (path, data) {
  return http({
    url: http.adornUrl(path),
    method: 'put',
    data: http.adornData(data || {})
  }).then(unwrapSoulmateResponse)
}

/**
 * legacy GET
 */
export function legacyGet (path, params) {
  return http({
    url: http.adornUrl(path),
    method: 'get',
    params: http.adornParams(params || {})
  }).then(unwrapLegacyResponse)
}
