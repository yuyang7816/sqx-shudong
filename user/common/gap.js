/** 缺口入口 toast 提示（非闭环路由） */
export function gapToast(label) {
	uni.showToast({ title: `${label}（开发中）`, icon: 'none' })
}
