<template>
  <div
    class="site-wrapper nf-main-shell"
    :class="{ 'site-sidebar--fold': sidebarFold, 'nf-main-shell--ready': !loading }"
    v-loading.fullscreen.lock="loading"
    element-loading-text="正在进入浪漫管理中心…"
    element-loading-background="rgba(244, 246, 250, 0.92)"
    element-loading-custom-class="nf-main-shell__loading">
    <div class="nf-main-shell__bg" aria-hidden="true" v-if="!loading">
      <span class="nf-main-shell__orb nf-main-shell__orb--1"></span>
      <span class="nf-main-shell__orb nf-main-shell__orb--2"></span>
      <span class="nf-main-shell__orb nf-main-shell__orb--3"></span>
      <span class="nf-main-shell__sparkle nf-main-shell__sparkle--1"></span>
      <span class="nf-main-shell__sparkle nf-main-shell__sparkle--2"></span>
      <span class="nf-main-shell__sparkle nf-main-shell__sparkle--3"></span>
    </div>
    <template v-if="!loading">
      <main-navbar />
      <main-sidebar />
      <div
        class="site-content__wrapper nf-main-shell__content"
        :style="{ 'min-height': documentClientHeight + 'px' }">
        <main-content v-if="!$store.state.common.contentIsNeedRefresh" />
      </div>
    </template>
  </div>
</template>

<script>
  import MainNavbar from './main-navbar'
  import MainSidebar from './main-sidebar'
  import MainContent from './main-content'
  export default {
    provide () {
      return {
        // 刷新
        refresh () {
          this.$store.commit('common/updateContentIsNeedRefresh', true)
          this.$nextTick(() => {
            this.$store.commit('common/updateContentIsNeedRefresh', false)
          })
        }
      }
    },
    data () {
      return {
        loading: true
      }
    },
    components: {
      MainNavbar,
      MainSidebar,
      MainContent
    },
    computed: {
      documentClientHeight: {
        get () { return this.$store.state.common.documentClientHeight },
        set (val) { this.$store.commit('common/updateDocumentClientHeight', val) }
      },
      sidebarFold: {
        get () { return this.$store.state.common.sidebarFold }
      },
      userId: {
        get () { return this.$store.state.user.id },
        set (val) { this.$store.commit('user/updateId', val) }
      },
      userName: {
        get () { return this.$store.state.user.name },
        set (val) { this.$store.commit('user/updateName', val) }
      }
    },
    created () {
      this.getUserInfo()
    },
    mounted () {
      this.resetDocumentClientHeight()
    },
    methods: {
      // 重置窗口可视高度
      resetDocumentClientHeight () {
        this.documentClientHeight = document.documentElement['clientHeight']
        window.onresize = () => {
          this.documentClientHeight = document.documentElement['clientHeight']
        }
      },
      // 获取当前管理员信息
      getUserInfo () {
        this.$http({
          url: this.$http.adornUrl('/sys/user/info'),
          method: 'get',
          params: this.$http.adornParams()
        }).then(({data}) => {
          if (data && data.code === 0) {
            this.userId = data.user.userId
            this.userName = data.user.username
          }
        }).catch(function () {}).then(() => {
          this.loading = false
        })
      }
    }
  }
</script>

<style lang="scss">
  @keyframes nf-main-sparkle-twinkle {
    0%,
    100% {
      opacity: 0.2;
      transform: scale(1);
    }
    50% {
      opacity: 0.55;
      transform: scale(1.3);
    }
  }

  .nf-main-shell {
    position: relative;
    background: linear-gradient(160deg, #efebff 0%, #f4f6fa 38%, #f4f6fa 100%);
  }

  .nf-main-shell__bg {
    position: fixed;
    inset: 0;
    pointer-events: none;
    z-index: 0;
    overflow: hidden;
  }

  .nf-main-shell__orb {
    position: absolute;
    border-radius: 50%;
    background: radial-gradient(circle, rgba(122, 89, 255, 0.12) 0%, rgba(122, 89, 255, 0) 72%);
    animation: nf-float-soft 10s ease-in-out infinite;
  }

  .nf-main-shell__orb--1 {
    width: 360px;
    height: 360px;
    top: -120px;
    right: 8%;
  }

  .nf-main-shell__orb--2 {
    width: 280px;
    height: 280px;
    bottom: -60px;
    left: 18%;
    animation-delay: -4s;
    opacity: 0.85;
  }

  .nf-main-shell__orb--3 {
    width: 200px;
    height: 200px;
    top: 42%;
    left: 42%;
    animation-delay: -7s;
    opacity: 0.5;
  }

  .nf-main-shell__sparkle {
    position: absolute;
    border-radius: 50%;
    background: #7a59ff;
    opacity: 0.28;
    animation: nf-main-sparkle-twinkle 3.2s ease-in-out infinite;
  }

  .nf-main-shell__sparkle--1 {
    width: 5px;
    height: 5px;
    top: 14%;
    left: 28%;
  }

  .nf-main-shell__sparkle--2 {
    width: 4px;
    height: 4px;
    top: 58%;
    right: 22%;
    animation-delay: -1.4s;
  }

  .nf-main-shell__sparkle--3 {
    width: 6px;
    height: 6px;
    bottom: 18%;
    left: 52%;
    animation-delay: -2.1s;
  }

  .nf-main-shell__content {
    position: relative;
    background: transparent !important;
    box-sizing: border-box;
  }

  /* 背景装饰 z-index:0；内容不要设 z-index，以免弹窗被压在遮罩下。顶栏/侧栏保持 fixed，切勿改成 relative */
  .nf-main-shell--ready .site-navbar {
    z-index: 1030;
  }

  .nf-main-shell--ready .site-sidebar {
    z-index: 1020;
  }

  .nf-main-shell__loading.el-loading-mask {
    background-color: rgba(244, 246, 250, 0.92) !important;
  }

  .nf-main-shell__loading .el-loading-spinner {
    margin-top: -28px;
  }

  .nf-main-shell__loading .el-loading-spinner .circular {
    width: 42px;
    height: 42px;
  }

  .nf-main-shell__loading .el-loading-spinner .path {
    stroke: #7a59ff;
  }

  .nf-main-shell__loading .el-loading-text {
    color: #5126ff;
    font-size: 14px;
    letter-spacing: 0.04em;
    margin-top: 12px;
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-main-shell__orb,
    .nf-main-shell__sparkle {
      animation: none !important;
    }
  }
</style>
