/**
 * 生产构建 gulp 会合并此文件；内容与 index.js 保持一致。
 * 日常只改 static/config/index.js。
 */
;(function () {
  window.SITE_CONFIG = {};

  // 本地（默认）
  window.SITE_CONFIG['baseUrl'] = 'http://127.0.0.1:8416/sqx_fast';
  window.SITE_CONFIG['uploadUrl'] = 'http://127.0.0.1:8416/sqx_fast';
  window.SITE_CONFIG['wssUrl'] = 'ws://127.0.0.1:8416/sqx_fast/';

  // 线上示例（部署时取消注释并改成你的域名）
  // window.SITE_CONFIG['baseUrl'] = 'https://your-admin-domain.example/sqx_fast';
  // window.SITE_CONFIG['uploadUrl'] = 'https://your-api-domain.example/sqx_fast';
  // window.SITE_CONFIG['wssUrl'] = 'wss://your-admin-domain.example/wss/';

  // cdn地址 = 域名 + 版本号
  window.SITE_CONFIG['domain'] = './';
  window.SITE_CONFIG['version'] = '';
  window.SITE_CONFIG['cdnUrl'] = window.SITE_CONFIG.domain + window.SITE_CONFIG.version;
})();
