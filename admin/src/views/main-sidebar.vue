<template>
  <aside class="site-sidebar site-sidebar--nf" :class="'site-sidebar--' + sidebarLayoutSkin">
    <div class="site-sidebar__head">
      <span class="nf-sidebar-badge">导航</span>
    </div>
    <div class="site-sidebar__inner">
      <el-menu
        :default-active="menuActiveName || 'home'"
        :collapse="sidebarFold"
        :collapseTransition="false"
        class="site-sidebar__menu">
        <sub-menu
          v-for="menu in menuList"
          :key="menu.menuId"
          :menu="menu"
          :dynamicMenuRoutes="dynamicMenuRoutes">
        </sub-menu>
      </el-menu>
    </div>
    <div class="site-sidebar__foot">
      <span class="site-sidebar__foot-dot"></span>
      <span class="site-sidebar__foot-text">管理系统</span>
    </div>
  </aside>
</template>

<script>
  import SubMenu from './main-sidebar-sub-menu'
  import { isURL } from '@/utils/validate'
  export default {
    data () {
      return {
        dynamicMenuRoutes: []
      }
    },
    components: {
      SubMenu
    },
    computed: {
      sidebarLayoutSkin: {
        get () { return this.$store.state.common.sidebarLayoutSkin }
      },
      sidebarFold: {
        get () { return this.$store.state.common.sidebarFold }
      },
      menuList: {
        get () { return this.$store.state.common.menuList },
        set (val) { this.$store.commit('common/updateMenuList', val) }
      },
      menuActiveName: {
        get () { return this.$store.state.common.menuActiveName },
        set (val) { this.$store.commit('common/updateMenuActiveName', val) }
      },
      mainTabs: {
        get () { return this.$store.state.common.mainTabs },
        set (val) { this.$store.commit('common/updateMainTabs', val) }
      },
      mainTabsActiveName: {
        get () { return this.$store.state.common.mainTabsActiveName },
        set (val) { this.$store.commit('common/updateMainTabsActiveName', val) }
      }
    },
    watch: {
      $route: 'routeHandle'
    },
    created () {
      var rawList = []
      try {
        rawList = JSON.parse(sessionStorage.getItem('menuList') || '[]')
      } catch (e) {
        rawList = []
      }
      if (!Array.isArray(rawList)) rawList = []
      this.menuList = rawList.filter(function prune (item) {
        var url = String(item.url || '').replace(/^\//, '')
        var name = String(item.name || '')
        if (url === 'locality' || name === '店员服务' || name === '技能管理') return false
        if (url === 'partnerApplicationList' || name === '合作开店审核') return false
        if (item.list && item.list.length) {
          item.list = item.list.filter(prune)
        }
        return true
      })
      sessionStorage.setItem('menuList', JSON.stringify(this.menuList))
      this.dynamicMenuRoutes = JSON.parse(sessionStorage.getItem('dynamicMenuRoutes') || '[]')
      this.routeHandle(this.$route)
    },
    methods: {
      routeHandle (route) {
        if (!route || !route.meta || !route.meta.isTab) return
        var current = route
        var tab = this.mainTabs.filter(item => item.name === current.name)[0]
        if (!tab) {
          if (current.meta.isDynamic) {
            var dyn = this.dynamicMenuRoutes.filter(item => item.name === current.name)[0]
            if (dyn) current = dyn
          }
          tab = {
            menuId: (current.meta && current.meta.menuId) || current.name,
            name: current.name,
            title: (current.meta && current.meta.title) || current.name,
            type: isURL(current.meta && current.meta.iframeUrl) ? 'iframe' : 'module',
            iframeUrl: (current.meta && current.meta.iframeUrl) || '',
            params: current.params || {},
            query: current.query || {}
          }
          this.mainTabs = this.mainTabs.concat(tab)
        }
        this.menuActiveName = tab.menuId + ''
        this.mainTabsActiveName = tab.name
      }
    }
  }
</script>
