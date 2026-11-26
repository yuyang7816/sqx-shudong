<template>
  <nav class="site-navbar site-navbar--nf" :class="'site-navbar--' + navbarLayoutType">
    <div class="site-navbar__header">
      <h1 class="site-navbar__brand">
        <img src="~@/assets/img/avatar.png" class="site-navbar__brand-logo site-navbar__brand-lg" alt="logo">
        <img src="~@/assets/img/avatar.png" class="site-navbar__brand-logo site-navbar__brand-mini" alt="logo">
        <a class="site-navbar__brand-lg" href="javascript:;">{{ entryName }}</a>
        <a class="site-navbar__brand-mini" href="javascript:;">{{ entryName }}</a>
      </h1>
    </div>
    <div class="site-navbar__body clearfix">
      <el-menu class="site-navbar__menu" mode="horizontal">
        <el-menu-item class="site-navbar__switch" index="0" @click="sidebarFold = !sidebarFold">
          <icon-svg name="zhedie"></icon-svg>
        </el-menu-item>
      </el-menu>
      <div class="site-navbar__center">
        <span class="nf-page-badge">当前页面</span>
        <span class="site-navbar__page-title">{{ currentPageTitle }}</span>
      </div>
      <el-menu class="site-navbar__menu site-navbar__menu--right" mode="horizontal">
        <el-menu-item index="1" style="position: relative;" @click="$router.push({ name: 'vueMchat' })">
          <template slot="title">
            <span class="left-number" v-if="chatNum">{{ chatNum }}</span>
            <icon-svg name="tixing" class="el-icon-setting" style="font-size: 28px;"></icon-svg>
            <audio id="audio" controls preload="auto" hidden="hidden" v-if="chatNum>0">
              <!-- 如需消息提示音，请换成自有静态资源地址 -->
              <source src="" type="audio/mpeg">
            </audio>
          </template>
        </el-menu-item>
        <el-menu-item class="site-navbar__avatar" index="3">
          <el-dropdown :show-timeout="0" placement="bottom">
            <span class="el-dropdown-link user-pill">
              <img class="user-pill__avatar" src="~@/assets/img/avatar.png" :alt="userName">
              <span class="user-pill__info">
                <span class="user-pill__name">{{ username || userName || '管理员' }}</span>
                <span class="user-pill__sub">欢迎您登录</span>
              </span>
              <i class="el-icon-arrow-down user-pill__arrow"></i>
            </span>
            <el-dropdown-menu slot="dropdown">
              <el-dropdown-item @click.native="logoutHandle()">退出</el-dropdown-item>
            </el-dropdown-menu>
          </el-dropdown>
        </el-menu-item>
      </el-menu>
    </div>

    <update-password v-if="updatePassowrdVisible" ref="updatePassowrd"></update-password>
  </nav>
</template>

<script>
  import UpdatePassword from './main-navbar-update-password'
  import {
    clearLoginInfo
  } from '@/utils'
  import { entryName } from '@/utils/httpRequest'
  export default {
    data () {
      return {
        updatePassowrdVisible: false,
        username: '',
        intervalId: 0,
        storeId: 0,
        isshow: false,
        chatNum: 0,
        errCount: 0,
        code: 0,
        entryName: ''
      }
    },
    components: {
      UpdatePassword
    },
    computed: {
      navbarLayoutType: {
        get () {
          return this.$store.state.common.navbarLayoutType
        }
      },
      sidebarFold: {
        get () {
          return this.$store.state.common.sidebarFold
        },
        set (val) {
          this.$store.commit('common/updateSidebarFold', val)
        }
      },
      mainTabs: {
        get () {
          return this.$store.state.common.mainTabs
        },
        set (val) {
          this.$store.commit('common/updateMainTabs', val)
        }
      },
      userName: {
        get () {
          return this.$store.state.user.name
        }
      },
      currentPageTitle () {
        return (this.$route.meta && this.$route.meta.title) || '数据中心'
      }
    },
    methods: {
      updatePasswordHandle () {
        this.updatePassowrdVisible = true
        this.$nextTick(() => {
          this.$refs.updatePassowrd.init()
        })
      },
      logoutHandle () {
        this.$confirm(`确定进行[退出]操作?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$cookie.set('token', '')
          this.$cookie.set('userId', '')
          clearInterval(this.chatNum2)
          clearInterval(this.chatNum)
          this.$router.push({
            name: 'login'
          })
        }).catch(() => {})
      },
      userSelect () {
        let userId = this.$cookie.get('userId')
        this.$http({
          url: this.$http.adornUrl(`sys/user/info`),
          method: 'get',
          params: this.$http.adornParams({})
        }).then(({
          data
        }) => {
          let returnData = data.user
          this.username = returnData.username
        })
      },
      chatSelect () {
        this.$http({
          url: this.$http.adornUrl('chats/count'),
          method: 'get',
          params: this.$http.adornParams({
            'storeId': this.storeId
          })
        }).then(({
          data
        }) => {
          this.code = data.code
          console.log('this.chatNum', data.data)
          if (data.data > 0) {
            if (this.errCount != data.data) {
              this.$notify.info({
                title: '消息',
                dangerouslyUseHTMLString: true,
                message: '您有' + data.data + '条未读消息。',
                offset: 80,
                duration: 2500,
                type: 'warning'
              })
              this.chatNum = data.data
              this.errCount = data.data
            }
          } else {
            this.chatNum = 0
            this.errCount = 0
          }
          if (this.chatNum == 0) {
            this.isshow = false
          } else {
            this.isshow = true
          }
        })
      },
      notification () {
        let that = this
        if (!('Notification' in window)) {
          console.log('浏览器不支持消息通知')
          return
        }
        Notification.requestPermission(function (permission) {})
      },
      chatSelect2 () {
        this.$http({
          url: this.$http.adornUrl('chats/count'),
          method: 'get',
          params: this.$http.adornParams({
            'storeId': this.storeId
          })
        }).then(({
          data
        }) => {
          let returnData = data.data
          if (data.data > 0) {
            this.$notify.info({
              title: '消息',
              dangerouslyUseHTMLString: true,
              message: '您有' + data.data + '条未读消息。',
              offset: 80,
              duration: 2500,
              type: 'warning'
            })
          }
        })
      },
      aplayAudio () {
        console.log('语音提示')
        var el = document.getElementById('audio')
        if (!el || typeof el.play !== 'function') return
        var p = el.play()
        if (p && typeof p.catch === 'function') p.catch(function () {})
      }
    },
    mounted () {
      this.entryName = entryName
      this.userSelect()
      this.chatSelect()
      this.chatSelect2()
      this.notification()
      var raw = sessionStorage.getItem('menuList')
      var menuList = []
      try {
        menuList = JSON.parse(raw || '[]')
      } catch (e) {
        menuList = []
      }
      if (!Array.isArray(menuList)) menuList = []
    },
    created () {
      this.chatNum = setInterval(() => {
        var token = this.$cookie.get('token')
        if (token !== '') {
          this.chatSelect()
        } else {
          clearInterval(this.chatNum)
        }
      }, 6000)
    },
    beforeDestroy () {
      clearInterval(this.chatNum)
    },
    watch: {
      'chatNum': function () {
        if (this.chatNum > 0) {
          this.aplayAudio()
        }
      }
    }
  }
</script>
<style scoped="scoped">
  .site-navbar__brand-logo.site-navbar__brand-mini {
    display: none;
    width: 30px;
    height: 30px;
    border-radius: 50%;
  }

  .site-sidebar--fold .site-navbar__brand-logo.site-navbar__brand-lg {
    display: none;
  }

  .site-sidebar--fold .site-navbar__brand-logo.site-navbar__brand-mini {
    display: inline-block;
  }

  .left-number {
    position: absolute;
    top: 8px;
    right: 12px;
    width: 18px;
    height: 18px;
    line-height: 18px;
    border-radius: 50%;
    background: #ff4949;
    color: #ffffff;
    text-align: center;
    font-size: 10px;
    font-family: PingFang SC, PingFang SC-Regular;
    font-weight: 400;
  }
</style>
