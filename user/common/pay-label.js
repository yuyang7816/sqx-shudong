/**
 * 支付方式展示文案（接口存 wechat/alipay/coin）
 * @param {string} payType
 * @returns {string} 微信支付 | 支付宝支付 | 金币支付
 */
export function formatPayTypeLabel(payType) {
	const key = String(payType || '').trim().toLowerCase()
	const map = {
		coin: '金币支付',
		wechat: '微信支付',
		wx: '微信支付',
		alipay: '支付宝支付',
		ali: '支付宝支付'
	}
	if (map[key]) return map[key]
	if (!payType) return ''
	if (/支付|微信|支付宝|金币/.test(String(payType))) return String(payType)
	return String(payType)
}
