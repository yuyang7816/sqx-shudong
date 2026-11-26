import { reactive } from 'vue'

const noop = () => {}

export const dialogState = reactive({
	visible: false,
	mode: 'modal',
	title: '',
	content: '',
	placeholderText: '',
	editable: false,
	showCancel: true,
	confirmText: '确定',
	cancelText: '取消',
	itemList: [],
	inputValue: '',
	maxlength: 300,
	multiline: false,
	inputHeight: 108,
	inputType: 'text'
})

let currentResolver = null
let currentOptions = null
let dialogBridgeInstalled = false

function resetDialogState() {
	dialogState.visible = false
	dialogState.mode = 'modal'
	dialogState.title = ''
	dialogState.content = ''
	dialogState.placeholderText = ''
	dialogState.editable = false
	dialogState.showCancel = true
	dialogState.confirmText = '确定'
	dialogState.cancelText = '取消'
	dialogState.itemList = []
	dialogState.inputValue = ''
	dialogState.maxlength = 300
	dialogState.multiline = false
	dialogState.inputHeight = 108
	dialogState.inputType = 'text'
	currentResolver = null
	currentOptions = null
}

function settle(kind, payload) {
	const options = currentOptions || {}
	const resolver = currentResolver || noop
	resetDialogState()
	if (kind === 'success') {
		options.success?.(payload)
		options.complete?.(payload)
		resolver(payload)
		return
	}
	options.fail?.(payload)
	options.complete?.(payload)
	resolver(payload)
}

function openDialog(mode, options = {}) {
	if (dialogState.visible && currentResolver) {
		settle('fail', { errMsg: `${dialogState.mode}:fail replaced by new dialog` })
	}
	currentOptions = options
	dialogState.visible = true
	dialogState.mode = mode
	dialogState.title = options.title || ''
	dialogState.content = options.content || ''
	dialogState.placeholderText = options.placeholderText || ''
	dialogState.editable = !!options.editable
	dialogState.showCancel = options.showCancel !== false
	dialogState.confirmText = options.confirmText || '确定'
	dialogState.cancelText = options.cancelText || '取消'
	dialogState.itemList = Array.isArray(options.itemList) ? [...options.itemList] : []
	dialogState.inputValue = options.content || ''
	dialogState.maxlength = Number.isFinite(options.maxlength) ? options.maxlength : 300
	dialogState.multiline = options.multiline === true
	dialogState.inputHeight = Number.isFinite(options.inputHeight) ? options.inputHeight : 108
	dialogState.inputType = options.inputType || 'text'
	return new Promise((resolve) => {
		currentResolver = resolve
	})
}

export function showAppModal(options = {}) {
	return openDialog('modal', options)
}

/**
 * 支付二次确认，防止误触。
 * @returns {Promise<boolean>} 用户是否确认
 */
export function confirmPayAction(options = {}) {
	const title = options.title || '确认支付'
	const content = options.content || '确认进行本次支付？'
	return showAppModal({
		title,
		content,
		confirmText: options.confirmText || '确认支付',
		cancelText: options.cancelText || '取消'
	}).then((r) => !!(r && r.confirm))
}

export function showAppActionSheet(options = {}) {
	return openDialog('action-sheet', options)
}

export function closeAppDialogByCancel() {
	if (!dialogState.visible) return
	if (dialogState.mode === 'action-sheet') {
		settle('fail', { errMsg: 'showActionSheet:fail cancel' })
		return
	}
	settle('success', {
		confirm: false,
		cancel: true,
		content: dialogState.editable ? dialogState.inputValue : undefined
	})
}

export function confirmAppDialog() {
	if (!dialogState.visible) return
	settle('success', {
		confirm: true,
		cancel: false,
		content: dialogState.editable ? dialogState.inputValue : undefined
	})
}

export function chooseAppAction(index) {
	if (!dialogState.visible || dialogState.mode !== 'action-sheet') return
	settle('success', { tapIndex: index })
}

export function installAppDialogBridge() {
	if (dialogBridgeInstalled) return
	uni.showModal = (options = {}) => showAppModal(options)
	uni.showActionSheet = (options = {}) => showAppActionSheet(options)
	dialogBridgeInstalled = true
}
