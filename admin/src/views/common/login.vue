<template>
  <div class="site-wrapper site-page--login login-page">
    <div class="login-page__bg">
      <span class="login-page__orb login-page__orb--1"></span>
      <span class="login-page__orb login-page__orb--2"></span>
      <span class="login-page__orb login-page__orb--3"></span>
      <span class="login-page__sparkle login-page__sparkle--1"></span>
      <span class="login-page__sparkle login-page__sparkle--2"></span>
      <span class="login-page__sparkle login-page__sparkle--3"></span>
      <span class="login-page__sparkle login-page__sparkle--4"></span>
    </div>
    <div class="login-page__layout">
      <section class="login-page__brand nf-fade-up">
        <div class="login-page__brand-inner">
          <div class="login-page__logo-wrap">
            <img src="~@/assets/img/avatar.png" class="login-page__logo" alt="logo">
          </div>
          <h1 class="login-page__title">{{ entryName }}</h1>
          <p class="login-page__slogan">用心连接每一份真挚情感</p>
          <p class="login-page__desc">表白 · 礼物 · 浪漫社交管理后台</p>
          <ul class="login-page__tags">
            <li class="login-page__tag">表白墙</li>
            <li class="login-page__tag">礼物库</li>
            <li class="login-page__tag">浪漫运营</li>
          </ul>
        </div>
      </section>
      <section class="login-page__form-wrap nf-fade-up nf-fade-up--delay">
        <div class="login-main nf-card-hover">
          <div class="login-main__accent"></div>
          <h3 class="login-title">欢迎登录</h3>
          <p class="login-subtitle">请输入您的账号信息</p>

          <el-form :model="dataForm" :rules="dataRule" ref="dataForm" @keyup.enter.native="dataFormSubmit()" status-icon>
            <el-form-item prop="userName">
              <el-input v-model="dataForm.userName" placeholder="帐号" prefix-icon="el-icon-user"></el-input>
            </el-form-item>
            <el-form-item prop="password">
              <el-input v-model="dataForm.password" type="password" placeholder="密码" prefix-icon="el-icon-lock"></el-input>
            </el-form-item>
            <el-form-item prop="captcha">
              <el-row :gutter="20">
                <el-col :span="14">
                  <el-input v-model="dataForm.captcha" placeholder="验证码" prefix-icon="el-icon-key"></el-input>
                </el-col>
                <el-col :span="10" class="login-captcha">
                  <img :src="captchaPath" @click="getCaptcha()" alt="">
                </el-col>
              </el-row>
            </el-form-item>
            <el-form-item>
              <el-button class="login-btn-submit nf-brand-pulse" type="primary" @click="dataFormSubmit()">登录</el-button>
            </el-form-item>
          </el-form>
        </div>
      </section>
    </div>
  </div>
</template>

<script>
  import { getUUID } from '@/utils'
  import { entryName } from '@/utils/httpRequest'
  export default {
    data () {
      return {
        entryName: '',
        dataForm: {
          userName: '',
          password: '',
          uuid: '',
          captcha: ''
        },
        dataRule: {
          userName: [
            { required: true, message: '帐号不能为空', trigger: 'blur' }
          ],
          password: [
            { required: true, message: '密码不能为空', trigger: 'blur' }
          ],
          captcha: [
            { required: true, message: '验证码不能为空', trigger: 'blur' }
          ]
        },
        captchaPath: ''
      }
    },
    created () {
      this.entryName = entryName
      this.getCaptcha()
    },
    methods: {
      dataFormSubmit () {
        this.$refs['dataForm'].validate((valid) => {
          if (valid) {
            this.$http({
              url: this.$http.adornUrl('sys/login'),
              method: 'post',
              data: this.$http.adornData({
                'username': this.dataForm.userName,
                'password': this.dataForm.password,
                'uuid': this.dataForm.uuid,
                'captcha': this.dataForm.captcha
              })
            }).then(({data}) => {
              if (data && data.code === 0) {
                this.$cookie.set('token', data.token)
                this.getRouter()
              } else {
                this.getCaptcha()
                this.$message.error(data.msg)
              }
            })
          }
        })
      },
      getCaptcha () {
        this.dataForm.uuid = getUUID()
        this.captchaPath = this.$http.adornUrl(`captcha.jpg?uuid=${this.dataForm.uuid}`)
      },
      getRouter (userId) {
        this.$http({
          url: this.$http.adornUrl(`sys/menu/nav`),
          method: 'get',
          params: this.$http.adornData()
        }).then(({
          data
        }) => {
          if (data && data.code === 0) {
            sessionStorage.setItem('menuList', JSON.stringify(data.menuList || '[]'))
            sessionStorage.setItem('permissions', JSON.stringify(data.permissions || '[]'))
            this.$router.replace({
              name: 'home'
            })
          } else {
            sessionStorage.setItem('menuList', '[]')
            sessionStorage.setItem('permissions', '[]')
          }
        })
      }
    }
  }
</script>

<style lang="scss">
  @keyframes nf-sparkle-twinkle {
    0%,
    100% {
      opacity: 0.2;
      transform: scale(1);
    }
    50% {
      opacity: 0.7;
      transform: scale(1.3);
    }
  }

  @keyframes nf-logo-glow {
    0%,
    100% {
      box-shadow: 0 8px 24px rgba(122, 89, 255, 0.2);
    }
    50% {
      box-shadow: 0 8px 32px rgba(122, 89, 255, 0.35);
    }
  }

  .site-wrapper.site-page--login.login-page {
    position: fixed;
    inset: 0;
    overflow: hidden;
    background: linear-gradient(135deg, #efebff 0%, #f4f6fa 45%, #ffffff 100%);

    .login-page__bg {
      position: absolute;
      inset: 0;
      pointer-events: none;
      overflow: hidden;
    }

    .login-page__orb {
      position: absolute;
      border-radius: 50%;
      background: radial-gradient(circle, rgba(122, 89, 255, 0.15) 0%, rgba(122, 89, 255, 0) 70%);
      animation: nf-float-soft 8s ease-in-out infinite;
    }

    .login-page__orb--1 {
      width: 320px;
      height: 320px;
      top: -80px;
      left: -60px;
    }

    .login-page__orb--2 {
      width: 240px;
      height: 240px;
      bottom: 10%;
      right: 15%;
      animation-delay: -3s;
    }

    .login-page__orb--3 {
      width: 180px;
      height: 180px;
      top: 40%;
      left: 35%;
      animation-delay: -5s;
      opacity: 0.6;
    }

    .login-page__sparkle {
      position: absolute;
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: #7a59ff;
      opacity: 0.35;
      animation: nf-sparkle-twinkle 3s ease-in-out infinite;
    }

    .login-page__sparkle--1 {
      top: 18%;
      left: 12%;
      animation-delay: 0s;
    }

    .login-page__sparkle--2 {
      top: 62%;
      left: 28%;
      width: 4px;
      height: 4px;
      animation-delay: -1.2s;
    }

    .login-page__sparkle--3 {
      top: 30%;
      right: 22%;
      animation-delay: -2s;
    }

    .login-page__sparkle--4 {
      bottom: 22%;
      right: 38%;
      width: 5px;
      height: 5px;
      animation-delay: -0.6s;
    }

    .login-page__layout {
      position: relative;
      z-index: 1;
      display: flex;
      min-height: 100vh;
      max-width: 960px;
      margin: 0 auto;
      padding: 40px 24px;
      align-items: center;
      gap: 48px;
    }

    .nf-fade-up--delay {
      animation-delay: 120ms;
    }

    .login-page__brand {
      flex: 1;
      min-width: 0;
    }

    .login-page__brand-inner {
      position: relative;
      padding: 24px 0;

      &::before {
        content: '';
        position: absolute;
        top: -20px;
        left: -40px;
        right: -20px;
        bottom: -20px;
        background:
          radial-gradient(circle at 20% 30%, rgba(122, 89, 255, 0.06) 0%, transparent 50%),
          radial-gradient(circle at 80% 70%, rgba(81, 38, 255, 0.04) 0%, transparent 45%);
        pointer-events: none;
        border-radius: 24px;
      }
    }

    .login-page__logo-wrap {
      position: relative;
      display: inline-block;
      margin-bottom: 20px;
    }

    .login-page__logo {
      width: 64px;
      height: 64px;
      border-radius: 16px;
      object-fit: cover;
      animation: nf-logo-glow 4s ease-in-out infinite;
    }

    .login-page__title {
      margin: 0 0 12px;
      font-size: 32px;
      font-weight: 700;
      color: #1a2433;
      letter-spacing: 0.02em;
    }

    .login-page__slogan {
      margin: 0 0 8px;
      font-size: 18px;
      color: #7a59ff;
      font-weight: 500;
    }

    .login-page__desc {
      margin: 0 0 16px;
      font-size: 14px;
      color: #909399;
      line-height: 1.6;
    }

    .login-page__tags {
      display: flex;
      flex-wrap: wrap;
      gap: 8px;
      margin: 0;
      padding: 0;
      list-style: none;
    }

    .login-page__tag {
      padding: 4px 12px;
      font-size: 12px;
      color: #7a59ff;
      background: rgba(122, 89, 255, 0.08);
      border: 1px solid rgba(122, 89, 255, 0.15);
      border-radius: 20px;
      line-height: 1.5;
    }

    .login-page__form-wrap {
      flex: 0 0 400px;
      max-width: 100%;
    }

    .login-main {
      position: relative;
      padding: 32px 36px;
      border-radius: 16px;
      background: #fff;
      box-shadow: 0 8px 32px rgba(26, 36, 51, 0.08);
      border: 1px solid #e8eaed;
      overflow: hidden;
    }

    .login-main__accent {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: linear-gradient(90deg, #7a59ff 0%, #5126ff 50%, #ab96ff 100%);
    }

    .login-title {
      margin: 0 0 4px;
      font-size: 22px;
      font-weight: 600;
      color: #1a2433;
      text-align: left;
    }

    .login-subtitle {
      margin: 0 0 24px;
      font-size: 13px;
      color: #909399;
      text-align: left;
    }

    .login-main .el-input__inner {
      height: 42px;
      border-radius: 8px;
      border-color: #e8eaed;
      transition: border-color 180ms ease, box-shadow 180ms ease;
    }

    .login-main .el-input__inner:focus {
      border-color: #7a59ff;
      box-shadow: 0 0 0 3px rgba(122, 89, 255, 0.12);
    }

    .login-main .el-input__prefix {
      color: #909399;
      transition: color 180ms ease;
    }

    .login-main .el-input:focus-within .el-input__prefix {
      color: #7a59ff;
    }

    .login-captcha {
      overflow: hidden;

      > img {
        width: 100%;
        height: 42px;
        object-fit: cover;
        border-radius: 8px;
        cursor: pointer;
        border: 1px solid #e8eaed;
        transition: border-color 180ms ease, transform 180ms ease, box-shadow 180ms ease;
      }

      > img:hover {
        border-color: #7a59ff;
        transform: scale(1.02);
        box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
      }
    }

    .login-btn-submit {
      width: 100%;
      margin-top: 8px;
      height: 44px;
      border-radius: 8px;
      font-size: 15px;
      font-weight: 600;
      letter-spacing: 0.08em;
      transition: transform 180ms ease, box-shadow 180ms ease;
    }

    .login-btn-submit:hover {
      transform: translateY(-1px);
      box-shadow: 0 6px 20px rgba(122, 89, 255, 0.25);
    }

    .login-btn-submit:active {
      transform: translateY(0);
    }

    @media (max-width: 768px) {
      .login-page__layout {
        flex-direction: column;
        padding: 24px 16px;
        gap: 24px;
      }

      .login-page__brand {
        text-align: center;
      }

      .login-page__brand-inner {
        display: flex;
        flex-direction: column;
        align-items: center;
      }

      .login-page__tags {
        justify-content: center;
      }

      .login-page__form-wrap {
        flex: 1;
        width: 100%;
      }

      .login-main {
        padding: 24px 20px;
      }
    }

    @media (prefers-reduced-motion: reduce) {
      .login-page__sparkle,
      .login-page__logo {
        animation: none !important;
      }

      .login-btn-submit:hover {
        transform: none;
      }
    }
  }

  .texts {
    color: #999;
    font-size: 13px;
    line-height: 20px;
  }

  .texts a {
    font-size: 12px;
    color: #7a59ff;
  }
</style>
