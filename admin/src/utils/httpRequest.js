import Vue from 'vue'
import axios from 'axios'
import router from '@/router'
import qs from 'qs'
import merge from 'lodash/merge'
import { clearLoginInfo } from '@/utils'
export const entryName = 'Soulmate管理系统'
const http = axios.create({
  timeout: 1000 * 30,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json; charset=utf-8'
  }
})

function siteConfig () {
  return (typeof window !== 'undefined' && window.SITE_CONFIG) || {}
}

function joinUrl (base, path) {
  const b = String(base || '').replace(/\/$/, '')
  const p = String(path || '').replace(/^\//, '')
  return b + (p ? '/' + p : '')
}

/**
 * 请求拦截
 */
http.interceptors.request.use(config => {
  config.headers['token'] = Vue.cookie.get('token') // 请求头带上token
  return config
}, error => {
  return Promise.reject(error)
})

/**
 * 响应拦截
 */
http.interceptors.response.use(response => {
  if (response.data && response.data.code === 401) { // 401, token失效
    clearLoginInfo()
    router.push({ name: 'login' })
  }
  return response
}, error => {
  return Promise.reject(error)
})

/**
 * 请求地址：读 static/config/index.js 的 baseUrl
 */
http.adornUrl = (actionName) => {
  const name = String(actionName || '').replace(/^\//, '')
  if (name.indexOf('alioss/') === 0) {
    return http.adornUploadUrl(name)
  }
  return joinUrl(siteConfig().baseUrl, name)
}

/**
 * 文件上传：读 static/config/index.js 的 uploadUrl
 */
http.adornUploadUrl = (actionName = 'alioss/upload') => {
  const cfg = siteConfig()
  return joinUrl(cfg.uploadUrl || cfg.baseUrl, actionName)
}

http.adornUrlIcon = (actionName) => {
  const cfg = siteConfig()
  const iconBase = cfg.iconUrl || String(cfg.baseUrl || '').replace(/\/sqx_fast\/?$/, '/icon')
  return joinUrl(iconBase, actionName)
}

/**
 * WebSocket：读 static/config/index.js 的 wssUrl
 */
http.adornWss = (actionName) => {
  return joinUrl(siteConfig().wssUrl, actionName)
}

/**
 * get请求参数处理
 * @param {*} params 参数对象
 * @param {*} openDefultParams 是否开启默认参数?
 */
http.adornParams = (params = {}, openDefultParams = false) => {
  var defaults = {
    't': new Date().getTime()
  }
  return openDefultParams ? merge(defaults, params) : params
}

/**
 * post请求数据处理
 * @param {*} data 数据对象
 * @param {*} openDefultdata 是否开启默认数据?
 * @param {*} contentType 数据格式
 *  json: 'application/json; charset=utf-8'
 *  form: 'application/x-www-form-urlencoded; charset=utf-8'
 */
http.adornData = (data = {}, openDefultdata = false, contentType = 'json') => {
  var defaults = {
    't': new Date().getTime()
  }
  data = openDefultdata ? merge(defaults, data) : data
  return contentType === 'json' ? JSON.stringify(data) : qs.stringify(data)
}

export default http
