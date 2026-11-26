<template>
  <div class="nf-welcome-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">Soulmate</span>
      <h2 class="nf-welcome-page__title">欢迎回家</h2>
      <p class="nf-welcome-page__desc">表白 · 礼物 · 浪漫社交 · 管理后台</p>
    </div>

    <div class="nf-table-card nf-welcome-page__card nf-fade-up nf-fade-up--delay">
      <div class="nf-welcome-page__bg">
        <span class="nf-welcome-page__orb nf-welcome-page__orb--1"></span>
        <span class="nf-welcome-page__orb nf-welcome-page__orb--2"></span>
        <span class="nf-welcome-page__sparkle nf-welcome-page__sparkle--1"></span>
        <span class="nf-welcome-page__sparkle nf-welcome-page__sparkle--2"></span>
        <span class="nf-welcome-page__sparkle nf-welcome-page__sparkle--3"></span>
      </div>
      <div class="nf-welcome-page__body">
        <div class="nf-welcome-page__img-wrap nf-card-hover">
          <img
            class="nf-welcome-page__img"
            src="~@/assets/img/welvome.png"
            alt="欢迎回家"
          />
          <span class="nf-welcome-page__heart el-icon-star-on"></span>
        </div>
        <h3 class="nf-welcome-page__greeting">欢迎回家···</h3>
        <p class="nf-welcome-page__hint">每一次登录，都是为浪漫社交添一份用心</p>
        <div class="nf-welcome-page__tags">
          <span class="nf-welcome-page__tag"><i class="el-icon-present"></i> 礼物</span>
          <span class="nf-welcome-page__tag"><i class="el-icon-chat-dot-round"></i> 表白</span>
          <span class="nf-welcome-page__tag"><i class="el-icon-star-on"></i> Soulmate</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script>
  export default {
    computed: {

    }
  }
</script>

<style lang="scss">
  @keyframes nf-welcome-sparkle {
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

  @keyframes nf-welcome-float {
    0%,
    100% {
      transform: translateY(0);
    }
    50% {
      transform: translateY(-8px);
    }
  }

  @keyframes nf-welcome-heart {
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

  .nf-welcome-page {
    padding: 0;
    overflow-x: hidden;

    &__title {
      margin: 8px 0 4px;
      font-size: 20px;
      font-weight: 600;
      line-height: 1.4;
      color: #1a2433;
    }

    &__desc {
      margin: 0;
      font-size: 13px;
      line-height: 1.6;
      color: #909399;
    }

    &__card {
      position: relative;
      overflow: hidden;
      margin-bottom: 0;
      text-align: center;
    }

    &__bg {
      position: absolute;
      inset: 0;
      pointer-events: none;
      overflow: hidden;
    }

    &__orb {
      position: absolute;
      border-radius: 50%;
      background: radial-gradient(circle, rgba(122, 89, 255, 0.12) 0%, rgba(122, 89, 255, 0) 70%);
      animation: nf-float-soft 8s ease-in-out infinite;
    }

    &__orb--1 {
      width: 200px;
      height: 200px;
      top: -40px;
      right: -30px;
    }

    &__orb--2 {
      width: 160px;
      height: 160px;
      bottom: 10%;
      left: 4%;
      animation-delay: -4s;
      opacity: 0.75;
    }

    &__sparkle {
      position: absolute;
      width: 6px;
      height: 6px;
      border-radius: 50%;
      background: #7a59ff;
      opacity: 0.35;
      animation: nf-welcome-sparkle 3s ease-in-out infinite;
    }

    &__sparkle--1 {
      top: 18%;
      left: 14%;
    }

    &__sparkle--2 {
      top: 55%;
      right: 16%;
      width: 4px;
      height: 4px;
      animation-delay: -1.4s;
    }

    &__sparkle--3 {
      bottom: 22%;
      right: 28%;
      width: 5px;
      height: 5px;
      animation-delay: -0.8s;
    }

    &__body {
      position: relative;
      z-index: 1;
      padding: 24px 16px 32px;
    }

    &__img-wrap {
      position: relative;
      display: inline-block;
      margin-bottom: 20px;
      animation: nf-welcome-float 4s ease-in-out infinite;
    }

    &__img {
      display: block;
      max-width: 100%;
      height: auto;
      max-height: 280px;
      margin: 0 auto;
    }

    &__heart {
      position: absolute;
      top: -4px;
      right: -20px;
      font-size: 20px;
      color: #7a59ff;
      animation: nf-welcome-heart 2.4s ease-in-out infinite;
    }

    &__greeting {
      margin: 0 0 8px;
      font-size: 34px;
      font-weight: 600;
      line-height: 1.3;
      background: linear-gradient(135deg, #7a59ff 0%, #5126ff 100%);
      -webkit-background-clip: text;
      background-clip: text;
      color: transparent;
      animation: nf-number-pop 500ms ease-out both;
    }

    &__hint {
      margin: 0 0 20px;
      font-size: 14px;
      line-height: 1.6;
      color: #909399;
    }

    &__tags {
      display: flex;
      flex-wrap: wrap;
      align-items: center;
      justify-content: center;
      gap: 10px;
    }

    &__tag {
      display: inline-flex;
      align-items: center;
      gap: 4px;
      padding: 6px 14px;
      font-size: 13px;
      line-height: 1.4;
      color: #7a59ff;
      background: rgba(122, 89, 255, 0.08);
      border: 1px solid rgba(122, 89, 255, 0.15);
      border-radius: 20px;
      transition: transform 180ms ease, box-shadow 180ms ease;

      i {
        font-size: 14px;
      }

      &:hover {
        transform: translateY(-1px);
        box-shadow: 0 4px 12px rgba(122, 89, 255, 0.1);
      }
    }
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-welcome-page__sparkle,
    .nf-welcome-page__heart,
    .nf-welcome-page__orb,
    .nf-welcome-page__img-wrap {
      animation: none !important;
    }

    .nf-welcome-page__tag:hover {
      transform: none;
    }
  }
</style>
