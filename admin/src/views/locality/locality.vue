<template>
  <div style="padding: 48px; text-align: center; color: #909399;">
    <p>「店员服务」已下线，请使用「服务管理」。</p>
    <el-button type="primary" size="mini" @click="goService">前往服务管理</el-button>
  </div>
</template>

<script>
/** 遗留占位：仅防 webpack ENOENT，不再自动跳转以免白屏 */
export default {
  name: 'locality-legacy',
  methods: {
    goService () {
      this.$router.push({ name: 'serviceCatalogList' })
    }
  }
}
</script>
