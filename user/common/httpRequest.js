import config from './config'

/** 401 时清本地会话（避免与 auth.js 循环依赖） */
function clearAuthSession() {
	try {
		uni.removeStorageSync('appAuthState')
	} catch {
		/* ignore */
	}
	uni.removeStorageSync('token')
	uni.removeStorageSync('phone')
	uni.removeStorageSync('userId')
	uni.removeStorageSync('openId')
}

/** 401 统一清会话并跳转登录 */
const handle401 = () => {
	clearAuthSession()
	uni.showToast({
		title: '用户信息失效，请重新登录！',
		icon: 'none'
	})
	setTimeout(() => {
		uni.reLaunch({ url: '/pages/login/index' })
	}, 300)
}

/** 读取本地 JWT，Soulmate 后端 header 名为 token */
function readAuthToken() {
	try {
		return uni.getStorageSync('token') || ''
	} catch {
		return ''
	}
}

/** 组装鉴权头：token（后端约定）+ Authorization（标准 Bearer） */
function buildAuthHeaders(hasToken) {
	if (!hasToken) return {}
	const token = readAuthToken()
	if (!token) return {}
	return {
		token,
		Authorization: `Bearer ${token}`
	}
}

/** 通用 HTTP 封装，返回 SoulmateResult 或旧版 Result 原始 JSON */
const sendRequest = (url, data, method, header, hasToken = true) => {
	return new Promise((succ, error) => {
		const token = hasToken ? readAuthToken() : ''
		uni.request({
			url,
			data,
			method,
			header: {
				'content-type': header,
				...buildAuthHeaders(hasToken)
			},
			success: (result) => {
				const body = result.data || {}
				const unauthorized = body.code === 401 || result.statusCode === 401
				if (unauthorized && token) {
					handle401()
				}
				succ(body)
			},
			fail: (e) => {
				error(e)
			}
		})
	})
}
// POST请求
export const post = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost = config.APIHOST;
	const fullUrl = apiHost + url;
	return sendRequest(fullUrl, data, "POST", header);
};

// POSTT请求
export const postT = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost1 = config.APIHOST;
	const fullUrl = apiHost1 + url;
	return sendRequest(fullUrl, data, "POST", header);
};

// POSTJson请求
export const postJson = (url, data, header = "application/json") => {
	const apiHost1 = config.APIHOST;
	const fullUrl = apiHost1 + url;
	return sendRequest(fullUrl, data, "POST", header);
};

// GETT请求
export const getT = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost1 = config.APIHOST;
	const fullUrl = apiHost1 + url;
	return sendRequest(fullUrl, data, "GET", header);
};

// GET请求
export const get = (url, data, header = "application/x-www-form-urlencoded") => {
	const apiHost = config.APIHOST;
	const fullUrl = apiHost + url;
	return sendRequest(fullUrl, data, "GET", header);
};

// PUT JSON 请求
export const putJson = (url, data, header = "application/json") => {
	const apiHost = config.APIHOST;
	const fullUrl = apiHost + url;
	return sendRequest(fullUrl, data, "PUT", header);
};

// DELETE 请求
export const del = (url, data, header = "application/json") => {
	const apiHost = config.APIHOST;
	const fullUrl = apiHost + url;
	return sendRequest(fullUrl, data, "DELETE", header);
};
