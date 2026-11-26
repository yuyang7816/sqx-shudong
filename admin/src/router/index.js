/**
 * 全站路由配置
 *
 * 建议:
 * 1. 代码中路由统一使用name属性跳转(不使用path属性)
 */
import Vue from 'vue'
import Router from 'vue-router'
import http from '@/utils/httpRequest'
import {isURL} from '@/utils/validate'
import {clearLoginInfo} from '@/utils'

Vue.use(Router)

// 开发环境不使用懒加载, 因为懒加载页面太多的话会造成webpack热更新太慢, 所以只有生产环境使用懒加载
const _import = require('./import-' + process.env.NODE_ENV)

// 全局路由(无需嵌套上左右整体布局)
const globalRoutes = [
  {path: '/404', component: _import('common/404'), name: '404', meta: {title: '404未找到'}},
  {path: '/login', component: _import('common/login'), name: 'login', meta: {title: '登录'}}
]

// 主入口路由(需嵌套上左右整体布局)
const mainRoutes = {
  path: '/',
  component: _import('main'),
  name: 'main',
  redirect: {name: 'home'},
  meta: {title: '主入口整体布局'},
  children: [
    // 通过meta对象设置路由展示方式
    // 1. isTab: 是否通过tab展示内容, true: 是, false: 否
    // 2. iframeUrl: 是否通过iframe嵌套展示内容, '以http[s]://开头': 是, '': 否
    // 提示: 如需要通过iframe嵌套展示内容, 但不通过tab打开, 请自行创建组件使用iframe处理!
    {path: '/home', component: _import('common/home'), name: 'home', meta: {title: '首页'}},
    {path: '/userList', component: _import('user/userList'), name: 'userList', meta: {title: '用户列表', isTab: true}},
    {path: '/allocationList', component: _import('allocation/allocationList'), name: 'allocationList', meta: {title: '配置列表', isTab: true}},
    {path: '/financeList', component: _import('finance/financeList'), name: 'financeList', meta: {title: '财务中心', isTab: true}},
    {path: '/message', component: _import('message/message'), name: 'message', meta: {title: '反馈中心', isTab: true}},
    {path: '/bannerList', component: _import('banner/bannerList'), name: 'bannerList', meta: {title: '首页装修', isTab: true}},
    {path: '/materialsList', component: _import('materials/materialsList'), name: 'materialsList', meta: {title: '帮助中心', isTab: true}},
    {path: '/userDetail', component: _import('user/userDetail'), name: 'userDetail', meta: {title: '用户详情', isTab: false}},
    {path: '/fitmentList', component: _import('fitment/fitmentList'), name: 'fitmentList', meta: {title: '首页装修', isTab: false}},
    {path: '/orderCenter', component: _import('orderCenter/orderCenter'), name: 'orderCenter', meta: {title: '订单中心', isTab: true}},
    {path: '/vueMchat', component: _import('vueMchat/vueMchat'), name: 'vueMchat', meta: {title: '在线客服', isTab: true}},
    {path: '/app', component: _import('app/app'), name: 'app', meta: { title: '升级配置', isTab: true } },
    { path: '/chatRecord', component: _import('chatRecord/chatRecord'), name: 'chatRecord', meta: {title: '聊天记录', isTab: true}},
    {path: '/IntegralGoods', component: _import('integral/IntegralGoods'), name: 'IntegralGoods', meta: {title: '充值配置', isTab: true}},
    {path: '/exchangeList', component: _import('integral/exchangeList'), name: 'exchangeList', meta: {title: '充值记录', isTab: true}},
    {path: '/rewardList', component: _import('reward/rewardList'), name: 'rewardList', meta: {title: '打赏记录', isTab: true}},
    {path: '/rewardGift', component: _import('reward/rewardGift'), name: 'rewardGift', meta: {title: '礼物管理', isTab: true}},
    {path: '/rewardTipAmount', component: _import('reward/rewardTipAmount'), name: 'rewardTipAmount', meta: {title: '金额打赏配置', isTab: true}},
    {path: '/matching', component: _import('matching/matching'), name: 'matching', meta: {title: '盲盒订单', isTab: true}},
    { path: '/comment', component: _import('comment/comment'), name: 'comment', meta: { title: '评价管理', isTab: true} },
    { path: '/top', component: _import('top/top'), name: 'top', meta: { title: '店员排行', isTab: true} },
    {path: '/welcome', component: _import('common/welcome'), name: 'welcome', meta: {title: '欢迎回家', isTab: false}},
    // Soulmate 业务审核
    {path: '/confessionList', component: _import('confession/confessionList'), name: 'confessionList', meta: {title: '表白墙管理', isTab: true}},
    {path: '/staffApplicationList', component: _import('staffApplication/staffApplicationList'), name: 'staffApplicationList', meta: {title: '店员申请审核', isTab: true}},
    {path: '/shopProfileOptions', component: _import('modules/shopProfileOptions'), name: 'shopProfileOptions', meta: {title: '店员资料选项', isTab: true}},
    {path: '/staffManageList', component: _import('staffManage/staffList'), name: 'staffManageList', meta: {title: '店员管理', isTab: true}},
    {path: '/serviceCatalogList', component: _import('serviceCatalog/serviceCatalogList'), name: 'serviceCatalogList', meta: {title: '服务管理', isTab: true}},
    {path: '/staffLevelList', component: _import('staffLevel/staffLevelList'), name: 'staffLevelList', meta: {title: '店员等级', isTab: true}},
    {path: '/withdrawConfig', component: _import('withdrawConfig/withdrawConfig'), name: 'withdrawConfig', meta: {title: '提现配置', isTab: true}},
    {path: '/orderReceiveConfig', component: _import('orderReceiveConfig/orderReceiveConfig'), name: 'orderReceiveConfig', meta: {title: '接单配置', isTab: true}},
    {path: '/staffEarningsRank', component: _import('staffEarningsRank/staffEarningsRank'), name: 'staffEarningsRank', meta: {title: '店员收益排行', isTab: true}},
    // 系统管理常用页：静态注册，避免动态路由 tab 匹配失败白屏
    {path: '/sys-menu', component: _import('modules/sys/menu'), name: 'sys-menu', meta: {title: '菜单管理', isTab: true}},
    {path: '/sys-user', component: _import('modules/sys/user'), name: 'sys-user', meta: {title: '管理员列表', isTab: true}},
    {path: '/sys-role', component: _import('modules/sys/role'), name: 'sys-role', meta: {title: '角色管理', isTab: true}},
    {path: '/sys-config', component: _import('modules/sys/config'), name: 'sys-config', meta: {title: '参数管理', isTab: true}},
    {path: '/sys-log', component: _import('modules/sys/log'), name: 'sys-log', meta: {title: '系统日志', isTab: true}}
  ],
  beforeEnter (to, from, next) {
    let token = Vue.cookie.get('token')
    if (!token || !/\S/.test(token)) {
      clearLoginInfo()
      next({name: 'login'})
    }
    next()
  }
}

const router = new Router({
  mode: 'history', //  hash
  scrollBehavior: () => ({y: 0}),
  isAddDynamicMenuRoutes: false, // 是否已经添加动态(菜单)路由
  routes: globalRoutes.concat(mainRoutes)
})

/** 静态子路由快照：动态菜单注册时不可冲掉 home/welcome 等，否则停在 / 白屏 */
const staticMainChildren = (mainRoutes.children || []).slice()

/** 丢弃已下线的 locality / 合作开店等菜单 */
function pruneDeprecatedMenus (menuList = []) {
  if (!Array.isArray(menuList)) return []
  return menuList
    .filter(item => {
      const url = String(item.url || '').replace(/^\//, '')
      const name = String(item.name || '')
      if (url === 'locality' || name === '店员服务' || name === '技能管理') return false
      if (url === 'partnerApplicationList' || name === '合作开店审核') return false
      return true
    })
    .map(item => {
      if (item.list && item.list.length) {
        return Object.assign({}, item, { list: pruneDeprecatedMenus(item.list) })
      }
      return item
    })
}

function resolveMenuComponent (url) {
  try {
    return _import('modules/' + url)
  } catch (e1) {
    try {
      return _import(url)
    } catch (e2) {
      return null
    }
  }
}

router.beforeEach((to, from, next) => {
  let userId = Vue.cookie.get('userId')
  // 添加动态(菜单)路由
  // 1. 已经添加 or 全局路由, 直接访问
  // 2. 获取菜单列表, 添加并保存本地存储
  if (userId === '' || userId === null || userId === undefined || router.options.isAddDynamicMenuRoutes || fnCurrentRouteType(to, globalRoutes) === 'global') {
    next()
  } else {
    http({
      url: http.adornUrl('/sys/menu/nav'),
      method: 'get',
      params: http.adornParams()
    }).then(({data}) => {
      if (data && data.code === 0) {
        const menuList = pruneDeprecatedMenus(data.menuList || [])
        fnAddDynamicMenuRoutes(menuList)
        router.options.isAddDynamicMenuRoutes = true
        sessionStorage.setItem('menuList', JSON.stringify(menuList))
        sessionStorage.setItem('permissions', JSON.stringify(data.permissions || []))
        next({ ...to, replace: true })
      } else {
        sessionStorage.setItem('menuList', '[]')
        sessionStorage.setItem('permissions', '[]')
        next()
      }
    }).catch((e) => {
      console.log(`%c${e} 请求菜单列表和权限失败，跳转至登录页！！`, 'color:blue')
      router.push({ name: 'login' })
    })
  }
})

/**
 * 判断当前路由类型, global: 全局路由, main: 主入口路由
 * @param {*} route 当前路由
 */
function fnCurrentRouteType (route, globalRoutes = []) {
  var temp = []
  for (var i = 0; i < globalRoutes.length; i++) {
    if (route.path === globalRoutes[i].path) {
      return 'global'
    } else if (globalRoutes[i].children && globalRoutes[i].children.length >= 1) {
      temp = temp.concat(globalRoutes[i].children)
    }
  }
  return temp.length >= 1 ? fnCurrentRouteType(route, temp) : 'main'
}

/**
 * 添加动态(菜单)路由
 * @param {*} menuList 菜单列表
 * @param {*} routes 递归创建的动态(菜单)路由
 */
function fnAddDynamicMenuRoutes (menuList = [], routes = []) {
  var temp = []
  for (var i = 0; i < menuList.length; i++) {
    if (menuList[i].list && menuList[i].list.length >= 1) {
      temp = temp.concat(menuList[i].list)
    } else if (menuList[i].url && /\S/.test(menuList[i].url)) {
      menuList[i].url = menuList[i].url.replace(/^\//, '')
      var routeName = menuList[i].url.replace(/\//g, '-')
      var route = {
        path: routeName,
        component: null,
        name: routeName,
        meta: {
          menuId: menuList[i].menuId,
          title: menuList[i].name,
          isDynamic: true,
          isTab: true,
          iframeUrl: ''
        }
      }
      // url以http[s]://开头, 通过iframe展示
      if (isURL(menuList[i].url)) {
        route.path = 'i-' + menuList[i].menuId
        route.name = 'i-' + menuList[i].menuId
        route.meta.iframeUrl = menuList[i].url
        route.component = null
      } else {
        route.component = resolveMenuComponent(menuList[i].url)
      }
      // 无组件的动态路由不注册，避免点开白屏
      if (route.meta.iframeUrl || route.component) {
        routes.push(route)
      } else {
        console.warn('[router] 菜单组件缺失，已跳过:', menuList[i].url)
      }
    }
  }
  if (temp.length >= 1) {
    fnAddDynamicMenuRoutes(temp, routes)
  } else {
    var staticNames = {}
    staticMainChildren.forEach(function (r) {
      if (r && r.name) staticNames[r.name] = true
    })
    var dynamicOnly = routes.filter(function (r) {
      return r && r.name && !staticNames[r.name]
    })
    // 保留静态路由（home/welcome/业务页），再追加仅存在于菜单的动态页（如 sys-menu）
    mainRoutes.name = 'main-dynamic'
    mainRoutes.children = staticMainChildren.concat(dynamicOnly)
    router.addRoutes([
      mainRoutes,
      { path: '*', redirect: { name: '404' } }
    ])
    // 侧栏匹配用：带 menuId 的动态项 + 静态项（无 menuId 时靠 url 兜底）
    sessionStorage.setItem('dynamicMenuRoutes', JSON.stringify(routes.map(function (r) {
      return { name: r.name, path: r.path, meta: r.meta }
    })))
    console.log('\n')
    console.log('%c!<-------------------- 动态(菜单)路由 s -------------------->', 'color:blue')
    console.log(mainRoutes.children.map(function (r) { return r.name }))
    console.log('%c!<-------------------- 动态(菜单)路由 e -------------------->', 'color:blue')
  }
}

export default router
