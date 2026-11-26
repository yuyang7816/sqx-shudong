/**
 * 钱包充值 · 多端支付调起
 * client: mp | app | h5_wechat | h5
 */

import { get, postJson } from './httpRequest.js'

const WXMP_OAUTH_STATE = 'soulmate_wxmp'

/** 识别当前支付客户端通道 */
export function detectPayClient() {
	// #ifdef MP-WEIXIN
	return 'mp'
	// #endif
	// #ifdef APP-PLUS
	return 'app'
	// #endif
	// #ifdef H5
	if (typeof window !== 'undefined' && /micromessenger/i.test(window.navigator.userAgent || '')) {
		return 'h5_wechat'
	}
	return 'h5'
	// #endif
	return 'h5'
}

/**
 * 微信内 H5 JSAPI：确保已绑定公众号 wxOpenId（下单前调用）
 * 未绑定则跳转 snsapi_base 授权，回跳后自动绑定
 */
export async function ensureWechatJsapiReady() {
	// #ifndef H5
	return { ok: true, skipped: true }
	// #endif
	// #ifdef H5
	if (detectPayClient() !== 'h5_wechat') {
		return { ok: true, skipped: true }
	}
	await consumeWechatMpOAuthCodeIfPresent()
	const info = await fetchWechatMpInfo()
	if (info.bound) {
		return { ok: true, bound: true }
	}
	if (!info.appId) {
		throw new Error('公众号支付未配置，请联系客服')
	}
	redirectWechatMpOAuth(info.appId)
	// 页面即将离开，挂起 Promise 避免继续下单
	return new Promise(() => {})
	// #endif
}

/** App 启动/回前台时消化 OAuth 回跳 code（不强制跳转授权） */
export async function consumeWechatMpOAuthOnLaunch() {
	// #ifdef H5
	if (detectPayClient() !== 'h5_wechat') return false
	try {
		return await consumeWechatMpOAuthCodeIfPresent()
	} catch (e) {
		console.warn('[wechat-mp] oauth bind failed', e)
		return false
	}
	// #endif
	return false
}

async function fetchWechatMpInfo() {
	const res = await get('/auth/wechat-mp', {})
	if (!res || Number(res.code) !== 0) {
		throw new Error((res && res.msg) || '获取微信授权信息失败')
	}
	const data = res.data || {}
	return {
		appId: String(data.appId || ''),
		bound: !!data.bound
	}
}

async function consumeWechatMpOAuthCodeIfPresent() {
	if (typeof window === 'undefined') return false
	const url = new URL(window.location.href)
	const code = url.searchParams.get('code')
	const state = url.searchParams.get('state')
	if (!code || state !== WXMP_OAUTH_STATE) return false

	url.searchParams.delete('code')
	url.searchParams.delete('state')
	const cleaned = url.pathname + (url.search || '') + (url.hash || '')
	window.history.replaceState({}, document.title, cleaned)

	const res = await postJson('/auth/wechat-mp/bind', { code })
	if (!res || Number(res.code) !== 0) {
		throw new Error((res && res.msg) || '微信授权失败，请重试')
	}
	return true
}

function redirectWechatMpOAuth(appId) {
	if (typeof window === 'undefined') return
	const url = new URL(window.location.href)
	url.searchParams.delete('code')
	url.searchParams.delete('state')
	const redirectUri = encodeURIComponent(url.origin + url.pathname + (url.search || ''))
	const oauth =
		`https://open.weixin.qq.com/connect/oauth2/authorize?appid=${encodeURIComponent(appId)}` +
		`&redirect_uri=${redirectUri}&response_type=code&scope=snsapi_base` +
		`&state=${WXMP_OAUTH_STATE}#wechat_redirect`
	window.location.href = oauth
}

/**
 * 调起钱包充值支付
 * @param {{ payType: string, client?: string, payParams?: Record<string, any> }} options
 * @returns {Promise<{ ok: boolean, skipped?: boolean, message?: string }>}
 */
export function invokeWalletPay({ payType, client, payParams } = {}) {
	const channel = client || detectPayClient()
	const params = payParams || {}
	const type = String(payType || '').toLowerCase()

	if (type === 'wechat') {
		if (channel === 'mp') return invokeWxMiniProgram(params)
		if (channel === 'app') return invokeWxApp(params)
		if (channel === 'h5_wechat') return invokeWxJsapiH5(params)
		if (params.mweb_url) {
			// #ifdef H5
			window.location.href = params.mweb_url
			return Promise.resolve({ ok: true, skipped: true, message: '已跳转微信 H5 支付' })
			// #endif
		}
		return Promise.reject(new Error('当前环境不支持微信支付'))
	}

	if (type === 'alipay') {
		if (channel === 'app') return invokeAliApp(params)
		return invokeAliH5(params)
	}

	return Promise.reject(new Error('不支持的支付方式'))
}

function pick(obj, ...keys) {
	for (const key of keys) {
		const val = obj?.[key]
		if (val != null && val !== '') return String(val)
	}
	return ''
}

function invokeWxMiniProgram(params) {
	return new Promise((resolve, reject) => {
		const timeStamp = pick(params, 'timeStamp', 'timestamp')
		const nonceStr = pick(params, 'nonceStr', 'noncestr')
		const pkg = pick(params, 'package')
		const signType = pick(params, 'signType') || 'MD5'
		const paySign = pick(params, 'paySign', 'sign')
		if (!timeStamp || !nonceStr || !pkg || !paySign) {
			reject(new Error('微信小程序支付参数不完整'))
			return
		}
		uni.requestPayment({
			provider: 'wxpay',
			timeStamp,
			nonceStr,
			package: pkg,
			signType,
			paySign,
			success: () => resolve({ ok: true }),
			fail: (err) => {
				const msg = err?.errMsg || err?.message || '支付已取消'
				if (/cancel|取消/i.test(msg)) {
					reject(new Error('已取消支付'))
					return
				}
				reject(new Error(msg))
			}
		})
	})
}

function invokeWxApp(params) {
	return new Promise((resolve, reject) => {
		const orderInfo = {
			appid: pick(params, 'appid', 'appId'),
			partnerid: pick(params, 'partnerid', 'partnerId'),
			prepayid: pick(params, 'prepayid', 'prepayId'),
			package: pick(params, 'package') || 'Sign=WXPay',
			noncestr: pick(params, 'noncestr', 'nonceStr'),
			timestamp: pick(params, 'timestamp', 'timeStamp'),
			sign: pick(params, 'sign', 'paySign')
		}
		if (!orderInfo.appid || !orderInfo.partnerid || !orderInfo.prepayid || !orderInfo.sign) {
			reject(new Error('微信 App 支付参数不完整'))
			return
		}
		uni.requestPayment({
			provider: 'wxpay',
			orderInfo,
			success: () => resolve({ ok: true }),
			fail: (err) => {
				const msg = err?.errMsg || err?.message || '支付已取消'
				if (/cancel|取消/i.test(msg)) {
					reject(new Error('已取消支付'))
					return
				}
				reject(new Error(msg))
			}
		})
	})
}

function invokeWxJsapiH5(params) {
	return new Promise((resolve, reject) => {
		// #ifndef H5
		reject(new Error('仅 H5 支持公众号支付'))
		// #endif
		// #ifdef H5
		const payRequest = {
			appId: pick(params, 'appId', 'appid'),
			timeStamp: pick(params, 'timeStamp', 'timestamp'),
			nonceStr: pick(params, 'nonceStr', 'noncestr'),
			package: pick(params, 'package'),
			signType: pick(params, 'signType') || 'MD5',
			paySign: pick(params, 'paySign', 'sign')
		}
		if (!payRequest.appId || !payRequest.timeStamp || !payRequest.nonceStr || !payRequest.package || !payRequest.paySign) {
			reject(new Error('微信公众号支付参数不完整'))
			return
		}

		let settled = false
		const finish = (fn, arg) => {
			if (settled) return
			settled = true
			fn(arg)
		}

		const doInvoke = () => {
			if (typeof window.WeixinJSBridge === 'undefined') {
				finish(reject, new Error('请在微信内打开并完成支付'))
				return
			}
			window.WeixinJSBridge.invoke('getBrandWCPayRequest', payRequest, (res) => {
				const msg = res?.err_msg || res?.errMsg || ''
				if (msg === 'get_brand_wcpay_request:ok') {
					finish(resolve, { ok: true })
					return
				}
				if (/cancel/i.test(msg)) {
					finish(reject, new Error('已取消支付'))
					return
				}
				finish(reject, new Error(msg || '微信支付失败'))
			})
		}

		if (typeof window.WeixinJSBridge === 'undefined') {
			document.addEventListener('WeixinJSBridgeReady', doInvoke, false)
			setTimeout(() => {
				if (typeof window.WeixinJSBridge === 'undefined') {
					finish(reject, new Error('微信 JSBridge 未就绪'))
				}
			}, 3000)
		} else {
			doInvoke()
		}
		// #endif
	})
}

function invokeAliApp(params) {
	return new Promise((resolve, reject) => {
		const orderInfo = pick(params, 'orderString', 'orderInfo', 'body') || ''
		if (!orderInfo) {
			reject(new Error('支付宝 App 支付参数不完整'))
			return
		}
		uni.requestPayment({
			provider: 'alipay',
			orderInfo,
			success: () => resolve({ ok: true }),
			fail: (err) => {
				const msg = err?.errMsg || err?.message || '支付已取消'
				if (/cancel|取消/i.test(msg)) {
					reject(new Error('已取消支付'))
					return
				}
				reject(new Error(msg))
			}
		})
	})
}

function invokeAliH5(params) {
	return new Promise((resolve, reject) => {
		// #ifndef H5
		reject(new Error('仅 H5 支持支付宝网页支付'))
		// #endif
		// #ifdef H5
		const formHtml = pick(params, 'orderString', 'form', 'body', 'html') || ''
		if (!formHtml) {
			reject(new Error('支付宝 H5 支付表单为空'))
			return
		}
		try {
			const wrap = document.createElement('div')
			wrap.style.display = 'none'
			wrap.innerHTML = formHtml
			document.body.appendChild(wrap)
			const form = wrap.querySelector('form')
			if (form) {
				form.submit()
				resolve({ ok: true, skipped: true, message: '已跳转支付宝' })
				return
			}
			// 少数情况下返回的是整页脚本，直接写 document
			document.open()
			document.write(formHtml)
			document.close()
			resolve({ ok: true, skipped: true, message: '已跳转支付宝' })
		} catch (e) {
			reject(new Error(e?.message || '支付宝跳转失败'))
		}
		// #endif
	})
}
