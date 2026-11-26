<template>
  <div class="nf-shopprofile-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">店员资料</span>
      <h2 class="nf-shopprofile-page__title">店员资料选项</h2>
      <p class="nf-shopprofile-page__desc">维护 Soulmate 店员个人标签、地区与星座选项 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-edit-outline"></i>
        <span>选项管理</span>
      </div>
      <div class="nf-filter-card__body nf-shopprofile-page__filter-body">
        <div class="nf-shopprofile-page__filter-actions">
          <el-button
            size="mini"
            type="primary"
            icon="el-icon-plus"
            :disabled="!isAuth('shopProfileOptions:add')"
            @click="openAdd"
          >新增选项</el-button>
          <el-button size="mini" type="primary" icon="el-icon-refresh" @click="loadList">刷新</el-button>
        </div>
      </div>
    </div>

    <div class="nf-shopprofile-page__tabs-wrap">
      <el-tabs v-model="activeType" @tab-click="loadList" class="nf-list-tabs nf-shopprofile-page__tabs">
        <el-tab-pane
          v-for="tab in tabs"
          :key="tab.type"
          :label="tab.label"
          :name="tab.type"
        />
      </el-tabs>

      <div class="nf-table-card nf-shopprofile-page__tab-body nf-fade-up nf-fade-up--delay-2">
        <el-table v-loading="loading" :data="list" class="nf-shopprofile-table">
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="value" label="展示文案" min-width="160" />
          <el-table-column prop="orderNum" label="排序" width="100" />
          <el-table-column label="操作" width="120" fixed="right">
            <template slot-scope="scope">
              <el-button
                size="mini"
                type="danger"
                :disabled="!isAuth('shopProfileOptions:delete')"
                @click="onDelete(scope.row)"
              >删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>

    <el-dialog :title="'新增' + currentTabLabel" :visible.sync="dialogVisible" width="420px" center class="nf-shopprofile-dialog">
      <div class="nf-shopprofile-page__dialog-row">
        <span class="nf-shopprofile-page__dialog-label">文案：</span>
        <el-input v-model="form.value" class="nf-shopprofile-page__dialog-input" maxlength="20" placeholder="如：治愈音 / 上海" />
      </div>
      <div class="nf-shopprofile-page__dialog-row">
        <span class="nf-shopprofile-page__dialog-label">排序：</span>
        <el-input v-model="form.orderNum" class="nf-shopprofile-page__dialog-input" placeholder="数字越小越靠前（可空）" />
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="onSave">确定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  OPTION_TYPE_TABS,
  fetchShopProfileOptions,
  saveShopProfileOption,
  deleteShopProfileOption
} from '@/api/soulmate/shopProfileOptions'

export default {
  data () {
    return {
      tabs: OPTION_TYPE_TABS,
      activeType: 'shop_tag',
      list: [],
      loading: false,
      dialogVisible: false,
      saving: false,
      form: {
        value: '',
        orderNum: ''
      }
    }
  },
  computed: {
    currentTabLabel () {
      const hit = this.tabs.find(t => t.type === this.activeType)
      return hit ? hit.label : ''
    }
  },
  created () {
    this.loadList()
  },
  methods: {
    loadList () {
      if (!this.isAuth('shopProfileOptions:list')) {
        this.$message.error('无查看权限')
        return
      }
      this.loading = true
      fetchShopProfileOptions(this.activeType)
        .then(data => {
          this.list = data || []
        })
        .catch(err => {
          this.$message.error((err && err.message) || '加载失败')
        })
        .finally(() => {
          this.loading = false
        })
    },
    openAdd () {
      this.form = { value: '', orderNum: '' }
      this.dialogVisible = true
    },
    onSave () {
      const value = (this.form.value || '').trim()
      if (!value) {
        this.$message.warning('请输入文案')
        return
      }
      const payload = {
        type: this.activeType,
        value
      }
      if (this.form.orderNum !== '' && this.form.orderNum != null) {
        const n = parseInt(this.form.orderNum, 10)
        if (!isNaN(n)) payload.orderNum = n
      }
      this.saving = true
      saveShopProfileOption(payload)
        .then(() => {
          this.$message.success('已添加')
          this.dialogVisible = false
          this.loadList()
        })
        .catch(err => {
          this.$message.error((err && err.message) || '保存失败')
        })
        .finally(() => {
          this.saving = false
        })
    },
    onDelete (row) {
      this.$confirm('确定删除「' + row.value + '」？', '提示', { type: 'warning' })
        .then(() => deleteShopProfileOption(row.id))
        .then(() => {
          this.$message.success('已删除')
          this.loadList()
        })
        .catch(err => {
          if (err === 'cancel' || err === 'close') return
          this.$message.error((err && err.message) || '删除失败')
        })
    }
  }
}
</script>

<style scoped>
  .nf-shopprofile-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-shopprofile-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-shopprofile-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-shopprofile-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-shopprofile-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-shopprofile-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-shopprofile-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-shopprofile-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-shopprofile-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-shopprofile-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-shopprofile-page__tabs >>> .el-tabs__item.is-active {
    color: #7a59ff;
  }

  .nf-shopprofile-page__tabs >>> .el-tabs__active-bar {
    background-color: #7a59ff;
  }

  .nf-shopprofile-page__tabs >>> .el-tabs__content {
    display: none;
  }

  .nf-shopprofile-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-shopprofile-table {
    width: 100%;
  }

  .nf-shopprofile-table::before {
    display: none;
  }

  .nf-shopprofile-page__tab-body .el-table td,
  .nf-shopprofile-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-shopprofile-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-shopprofile-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-shopprofile-page__tab-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-shopprofile-page__tab-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-shopprofile-page__dialog-row {
    display: flex;
    align-items: center;
    margin-bottom: 12px;
  }

  .nf-shopprofile-page__dialog-label {
    flex-shrink: 0;
    width: 80px;
    text-align: right;
    font-size: 13px;
    color: #606266;
  }

  .nf-shopprofile-page__dialog-input {
    flex: 1;
    max-width: 260px;
  }

  .nf-shopprofile-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-shopprofile-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-shopprofile-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-shopprofile-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-shopprofile-page {
      padding: 12px;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-shopprofile-page__filter-actions .el-button--mini,
    .nf-shopprofile-page__tab-body .el-button--mini {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
