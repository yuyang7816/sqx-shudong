<script setup>
	import {
		getCurrentInstance
	} from 'vue';
	import { installAppDialogBridge } from '@/common/dialog.js'
	import { isLoggedIn } from '@/common/auth.js'
	import { consumeWechatMpOAuthOnLaunch } from '@/common/pay.js'
	import {
		refreshMessageUnreadBadge,
		applyProfileTabBarMessageBadge,
		captureInviterFromOptions
	} from '@/common/mock.js'
	const {
		proxy
	} = getCurrentInstance();
	import {
		onLaunch,
		onShow,
		onHide
	} from '@dcloudio/uni-app';

	/** 登录后轮询未读角标（秒） */
	const MESSAGE_UNREAD_POLL_MS = 30000
	let messageUnreadTimer = null
	let messageUnreadPolling = false

	function stopMessageUnreadPolling() {
		if (messageUnreadTimer) {
			clearInterval(messageUnreadTimer)
			messageUnreadTimer = null
		}
		messageUnreadPolling = false
	}

	async function pollMessageUnreadOnce() {
		if (!isLoggedIn('user')) {
			stopMessageUnreadPolling()
			applyProfileTabBarMessageBadge(0)
			return
		}
		try {
			await refreshMessageUnreadBadge('user')
		} catch (e) {
			/* 轮询失败忽略，下次再试 */
		}
	}

	function startMessageUnreadPolling() {
		if (!isLoggedIn('user')) {
			stopMessageUnreadPolling()
			applyProfileTabBarMessageBadge(0)
			return
		}
		if (messageUnreadPolling) {
			pollMessageUnreadOnce()
			return
		}
		messageUnreadPolling = true
		pollMessageUnreadOnce()
		messageUnreadTimer = setInterval(pollMessageUnreadOnce, MESSAGE_UNREAD_POLL_MS)
	}

	onLaunch((options) => {
		installAppDialogBridge()
		captureInviterFromOptions(options)
		consumeWechatMpOAuthOnLaunch()
	});
	onShow((options) => {
		captureInviterFromOptions(options)
		consumeWechatMpOAuthOnLaunch()
		startMessageUnreadPolling()
	});
	onHide(() => {
		stopMessageUnreadPolling()
	});
</script>

<style lang="scss">
	/*每个页面公共css */
	//uview-plus公共样式
	@import "@/uni_modules/uview-plus/index.scss";
	//自定义公共样式
	@import "@/static/css/main.css";
	@import "@/static/css/shell.css";

	page {
		background-color: #F7F8FF;
		color: #2f2a45;
	}

	/* #ifdef MP-WEIXIN */
	.shell-page--tab .u-navbar__content,
	.sub-page:not(.login-page):not(.staff-detail-page) .u-navbar__content {
		padding-right: 240rpx !important;
	}

	.shell-page--tab .u-navbar__content__right,
	.sub-page:not(.login-page):not(.staff-detail-page) .u-navbar__content__right {
		right: 206rpx !important;
		top: 0 !important;
	}
	/* #endif */

	/* #ifdef H5 */
	/* H5 无原生 tabBar，应付栏需抬到自定义 tabBar 上方 */
	.shell-page--tab .shell-fixed-bar {
		bottom: calc(100rpx + env(safe-area-inset-bottom)) !important;
	}
	/* #endif */
</style>
