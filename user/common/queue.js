export const getWxAppid = () => {
	// 填入你自己的微信小程序 AppId；也可与 manifest.json → mp-weixin.appid 保持一致
	return '';
};
export const getInvitation = () => {
	return uni.getStorageSync('publicRelation');
};
export const getAppDownUrl = () => {
	return uni.getStorageSync('appurl');
};
export const publicYuMing = () => {
	// H5 / 分享等用到的站点根地址，部署时改成你的域名
	return 'http://127.0.0.1:8416';
};
