<template>
  <div class="site-wrapper site-page--not-found nf-not-found">
    <div class="nf-not-found__bg">
      <span class="nf-not-found__orb nf-not-found__orb--1"></span>
      <span class="nf-not-found__orb nf-not-found__orb--2"></span>
      <span class="nf-not-found__sparkle nf-not-found__sparkle--1"></span>
      <span class="nf-not-found__sparkle nf-not-found__sparkle--2"></span>
      <span class="nf-not-found__sparkle nf-not-found__sparkle--3"></span>
    </div>
    <div class="site-content__wrapper">
      <div class="site-content nf-fade-up">
        <div class="nf-not-found__card nf-card-hover">
          <div class="nf-not-found__accent"></div>
          <span class="nf-not-found__badge">页面走丢了</span>
          <div class="nf-not-found__code-wrap">
            <h2 class="not-found-title">404</h2>
            <span class="nf-not-found__heart el-icon-star-on"></span>
          </div>
          <p class="not-found-desc">
            抱歉！您访问的页面<em>失联</em>啦 ...
          </p>
          <p class="nf-not-found__hint">也许它去送惊喜了，先回到熟悉的地方吧</p>
          <div class="nf-not-found__actions">
            <el-button class="nf-not-found__btn-back" @click="$router.go(-1)">
              <i class="el-icon-back"></i>
              返回上一页
            </el-button>
            <el-button
              type="primary"
              class="not-found-btn-gohome nf-not-found__btn-home"
              @click="$router.push({ name: 'home' })"
            >
              <i class="el-icon-s-home"></i>
              进入首页
            </el-button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  export default {
  }
</script>

<style lang="scss">
  @keyframes nf-not-found-sparkle {
    0%,
    100% {
      opacity: 0.25;
      transform: scale(1);
    }
    50% {
      opacity: 0.65;
      transform: scale(1.25);
    }
  }

  @keyframes nf-not-found-float {
    0%,
    100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-8px);
    }
  }

  @keyframes nf-not-found-heart {
    0%,
    100% {
      transform: scale(1) rotate(-12deg);
      opacity: 0.85;
    }
    50% {
      transform: scale(1.12) rotate(-8deg);
      opacity: 1;
    }
  }

  .site-wrapper.site-page--not-found.nf-not-found {
    position: absolute;
    top: 0;
    right: 0;
    bottom: 0;
    left: 0;
    overflow: hidden;
    background: linear-gradient(135deg, #efebff 0%, #f4f6fa 45%, #ffffff 100%);

    .nf-not-found__bg {
      position: absolute;
      inset: 0;
      pointer-events: none;
      overflow: hidden;
    }

    .nf-not-found__orb {
      position: absolute;
      border-radius: 50%;
      background: radial-gradient(circle, rgba(122, 89, 255, 0.14) 0%, rgba(122, 89, 255, 0) 70%);
      animation: nf-float-soft 8s ease-in-out infinite;
    }

    .nf-not-found__orb--1 {
      width: 280px;
      height: 280px;
      top: -60px;
      right: -40px;
    }

    .nf-not-found__orb--2 {
      width: 220px;
      height: 220px;
      bottom: 8%;
      left: 6%;
      animation-delay: -4s;
      opacity: 0.75;
    }

    .nf-not-found__sparkle {
      position: absolute;
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: #7a59ff;
      opacity: 0.35;
      animation: nf-not-found-sparkle 3s ease-in-out infinite;
    }

    .nf-not-found__sparkle--1 {
      top: 22%;
      left: 18%;
    }

    .nf-not-found__sparkle--2 {
      top: 58%;
      right: 20%;
      width: 4px;
      height: 4px;
      animation-delay: -1.4s;
    }

    .nf-not-found__sparkle--3 {
      bottom: 18%;
      right: 32%;
      width: 5px;
      height: 5px;
      animation-delay: -0.8s;
    }

    .site-content__wrapper {
      position: relative;
      z-index: 1;
      display: flex;
      align-items: center;
      justify-content: center;
      min-height: 100%;
      padding: 24px 16px;
      margin: 0;
      background: transparent;
    }

    .site-content {
      position: static;
      width: 100%;
      max-width: 480px;
      padding: 0;
      text-align: center;
      transform: none;
    }

    .nf-not-found__card {
      position: relative;
      padding: 36px 32px 32px;
      border-radius: 16px;
      background: #fff;
      border: 1px solid #e8eaed;
      box-shadow: 0 8px 32px rgba(26, 36, 51, 0.08);
      overflow: hidden;
    }

    .nf-not-found__accent {
      position: absolute;
      top: 0;
      left: 0;
      right: 0;
      height: 3px;
      background: linear-gradient(90deg, #7a59ff 0%, #5126ff 50%, #ab96ff 100%);
    }

    .nf-not-found__badge {
      display: inline-block;
      margin-bottom: 16px;
      padding: 4px 12px;
      font-size: 12px;
      line-height: 1.5;
      color: #7a59ff;
      background: rgba(122, 89, 255, 0.08);
      border: 1px solid rgba(122, 89, 255, 0.15);
      border-radius: 20px;
    }

    .nf-not-found__code-wrap {
      position: relative;
      display: inline-block;
      margin-bottom: 8px;
    }

    .not-found-title {
      margin: 0;
      font-size: 96px;
      font-weight: 700;
      line-height: 1;
      letter-spacing: -0.04em;
      background: linear-gradient(135deg, #7a59ff 0%, #5126ff 100%);
      -webkit-background-clip: text;
      background-clip: text;
      color: transparent;
      animation: nf-number-pop 500ms ease-out both;
    }

    .nf-not-found__heart {
      position: absolute;
      top: 8px;
      right: -28px;
      font-size: 22px;
      color: #7a59ff;
      animation: nf-not-found-heart 2.4s ease-in-out infinite;
    }

    .not-found-desc {
      margin: 0 0 8px;
      font-size: 20px;
      font-weight: 500;
      line-height: 1.5;
      color: #1a2433;
      text-transform: none;

      > em {
        font-style: normal;
        color: #7a59ff;
        font-weight: 600;
      }
    }

    .nf-not-found__hint {
      margin: 0 0 28px;
      font-size: 13px;
      line-height: 1.6;
      color: #909399;
    }

    .nf-not-found__actions {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      justify-content: center;
      gap: 12px;
    }

    .nf-not-found__btn-back,
    .not-found-btn-gohome {
      min-width: 140px;
      height: 40px;
      padding: 0 20px;
      border-radius: 8px;
      font-size: 14px;
      font-weight: 500;
      transition: transform 180ms ease, box-shadow 180ms ease, border-color 180ms ease;
    }

    .nf-not-found__btn-back {
      color: #606266;
      border-color: #e8eaed;
      background: #fff;

      i {
        margin-right: 4px;
      }

      &:hover {
        color: #7a59ff;
        border-color: rgba(122, 89, 255, 0.35);
        background: rgba(122, 89, 255, 0.04);
        transform: translateY(-1px);
      }
    }

    .not-found-btn-gohome {
      margin-left: 0;
      background-color: #7a59ff;
      border-color: #7a59ff;
      color: #fff;

      i {
        margin-right: 4px;
      }

      &:hover,
      &:focus {
        background-color: #5126ff;
        border-color: #5126ff;
        color: #fff;
        transform: translateY(-1px);
        box-shadow: 0 6px 20px rgba(122, 89, 255, 0.25);
      }
    }

    @media (max-width: 480px) {
      .nf-not-found__card {
        padding: 28px 20px 24px;
      }

      .not-found-title {
        font-size: 72px;
      }

      .nf-not-found__heart {
        right: -20px;
        font-size: 18px;
      }

      .not-found-desc {
        font-size: 18px;
      }

      .nf-not-found__actions {
        flex-direction: column;
        width: 100%;
      }

      .nf-not-found__btn-back,
      .not-found-btn-gohome {
        width: 100%;
        min-width: 0;
      }
    }

    @media (prefers-reduced-motion: reduce) {
      .nf-not-found__sparkle,
      .nf-not-found__heart,
      .nf-not-found__orb {
        animation: none !important;
      }

      .nf-not-found__btn-back:hover,
      .not-found-btn-gohome:hover {
        transform: none;
      }
    }
  }
</style>
