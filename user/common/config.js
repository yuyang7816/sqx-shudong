// 本地开发（默认）。真机调试时把 127.0.0.1 换成电脑局域网 IP。
const ROOTPATH = 'http://127.0.0.1:8416/sqx_fast'
const ROOTPATH3 = 'ws://127.0.0.1:8416/sqx_fast/chatSocket/' // 聊天

// 线上示例（部署时取消注释并改成你的域名）
// const ROOTPATH = 'https://your-domain.example/sqx_fast'
// const ROOTPATH3 = 'wss://your-domain.example/wss/chatSocket/' // 聊天

const config = {
	APIHOST: ROOTPATH,
	UPLOADHOST: ROOTPATH,
	WSHOST1: ROOTPATH3
}

export default config
