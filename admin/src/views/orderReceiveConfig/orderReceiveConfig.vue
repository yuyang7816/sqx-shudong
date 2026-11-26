<template>
  <div class="nf-order-receive-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">接单配置</span>
      <h2 class="nf-order-receive-page__title">接单配置</h2>
      <p class="nf-order-receive-page__desc">维护店员可选的日接单上限 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-setting"></i>
        <span>操作说明</span>
      </div>
      <div class="nf-filter-card__body nf-order-receive-page__filter-body">
        <p class="nf-order-receive-page__filter-hint">
          店员在「接单设置」里可选的日接单上限；接单时段由店员自行设置，无需在此配置。
        </p>
        <div class="nf-order-receive-page__filter-actions">
          <el-button
            size="mini"
            type="primary"
            icon="el-icon-plus"
            :disabled="!isAuth('orderReceiveConfig:update')"
            @click="onAdd"
          >添加上限</el-button>
          <el-button size="mini" @click="loadData">刷新</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-order-receive-page__table-body nf-fade-up nf-fade-up--delay-2" v-loading="loading">
      <el-table :data="limitRows" size="small" class="nf-order-receive-table">
        <el-table-column type="index" label="#" width="60" />
        <el-table-column label="日接单上限（单）" min-width="180">
          <template slot-scope="scope">
            <span class="nf-order-receive-page__limit-tag">{{ scope.row.limit }} 单/日</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="120" align="center">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="danger"
              :disabled="!isAuth('orderReceiveConfig:update')"
              @click="onRemove(scope.$index)"
            >删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-order-receive-page__footer">
        <el-button
          type="primary"
          :loading="saving"
          :disabled="!isAuth('orderReceiveConfig:update')"
          @click="onSave"
        >保存</el-button>
      </div>
    </div>

    <el-dialog title="添加接单上限" :visible.sync="dialogVisible" width="360px" center class="nf-order-receive-dialog">
      <div class="nf-order-receive-page__dialog-row">
        <span class="nf-order-receive-page__dialog-label">上限数量：</span>
        <el-input-number v-model="draftLimit" :min="1" :max="999" :step="1" />
        <span class="nf-order-receive-page__dialog-unit">单/日</span>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmAdd">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  fetchOrderLimitOptionsConfig,
  updateCommonInfo
} from '@/api/soulmate/orderReceiveConfig'

export default {
  data () {
    return {
      loading: false,
      saving: false,
      limitRow: null,
      limitRows: [],
      dialogVisible: false,
      draftLimit: 5
    }
  },
  created () {
    this.loadData()
  },
  methods: {
    parseLimitValue (text) {
      const nums = String(text || '')
        .split(/[,，\s]+/)
        .map(s => parseInt(s, 10))
        .filter(n => Number.isFinite(n) && n > 0)
      return Array.from(new Set(nums))
        .sort((a, b) => a - b)
        .map(limit => ({ limit }))
    },
    loadData () {
      this.loading = true
      fetchOrderLimitOptionsConfig().catch(() => null).then(limit => {
        this.limitRow = limit || null
        const value = limit && limit.value ? String(limit.value) : '3,5,8,10,15,20'
        this.limitRows = this.parseLimitValue(value)
      }).catch(err => {
        this.$message.error((err && err.message) || '加载接单配置失败')
      }).finally(() => {
        this.loading = false
      })
    },
    onAdd () {
      this.draftLimit = 5
      this.dialogVisible = true
    },
    confirmAdd () {
      const n = parseInt(this.draftLimit, 10)
      if (!Number.isFinite(n) || n < 1) {
        this.$message.error('请输入有效的正整数')
        return
      }
      if (this.limitRows.some(row => row.limit === n)) {
        this.$message.warning('该上限已存在')
        return
      }
      this.limitRows.push({ limit: n })
      this.limitRows.sort((a, b) => a.limit - b.limit)
      this.dialogVisible = false
    },
    onRemove (index) {
      this.limitRows.splice(index, 1)
    },
    onSave () {
      if (!this.limitRow || !this.limitRow.id) {
        this.$message.error('接单上限配置不存在，请先执行 soulmate_032 迁移')
        return
      }
      if (!this.limitRows.length) {
        this.$message.error('请至少配置一个接单数量上限')
        return
      }
      const limitValue = this.limitRows.map(row => row.limit).join(',')
      this.saving = true
      updateCommonInfo({ ...this.limitRow, value: limitValue }).then(() => {
        this.$message.success('保存成功')
        this.loadData()
      }).catch(err => {
        this.$message.error((err && err.message) || '保存失败')
      }).finally(() => {
        this.saving = false
      })
    }
  }
}
</script>

<style scoped>
  .nf-order-receive-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
    max-width: 720px;
  }

  .nf-order-receive-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-order-receive-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-order-receive-page__filter-body {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    flex-wrap: wrap;
  }

  .nf-order-receive-page__filter-hint {
    margin: 0;
    flex: 1;
    min-width: 200px;
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }

  .nf-order-receive-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;
  }

  .nf-order-receive-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-order-receive-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-order-receive-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-order-receive-table {
    width: 100%;
  }

  .nf-order-receive-table::before {
    display: none;
  }

  .nf-order-receive-page__table-body .el-table td,
  .nf-order-receive-page__table-body .el-table th {
    background: transparent;
  }

  .nf-order-receive-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-order-receive-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-order-receive-page__limit-tag {
    display: inline-block;
    padding: 2px 10px;
    font-size: 13px;
    line-height: 1.5;
    color: #7a59ff;
    background: #efebff;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-order-receive-page__table-body .el-table tr:hover .nf-order-receive-page__limit-tag {
    transform: scale(1.02);
  }

  .nf-order-receive-page__table-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-order-receive-page__table-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-order-receive-page__footer {
    margin-top: 16px;
    padding-top: 4px;
  }

  .nf-order-receive-page__footer .el-button--primary {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-order-receive-page__footer .el-button--primary:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-order-receive-page__dialog-row {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-order-receive-page__dialog-label {
    flex-shrink: 0;
    width: 100px;
    text-align: right;
    font-size: 13px;
    color: #606266;
  }

  .nf-order-receive-page__dialog-unit {
    margin-left: 4px;
    font-size: 13px;
    color: #909399;
  }

  .nf-order-receive-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-order-receive-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-order-receive-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-order-receive-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-order-receive-page {
      padding: 12px;
    }

    .nf-order-receive-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-order-receive-page__filter-actions {
      justify-content: flex-end;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-order-receive-page__filter-actions .el-button--mini,
    .nf-order-receive-page__table-body .el-button--mini,
    .nf-order-receive-page__footer .el-button--primary,
    .nf-order-receive-page__limit-tag {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
