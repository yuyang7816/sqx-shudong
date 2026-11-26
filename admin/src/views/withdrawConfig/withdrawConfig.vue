<template>
  <div class="nf-withdraw-config-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">提现配置</span>
      <h2 class="nf-withdraw-config-page__title">提现配置</h2>
      <p class="nf-withdraw-config-page__desc">维护提现手续费与每日次数上限 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-info"></i>
        <span>配置说明</span>
      </div>
      <div class="nf-filter-card__body nf-withdraw-config-page__filter-body">
        <p class="nf-withdraw-config-page__filter-hint">
          手续费按百分比扣除，实际到账 = 提现金额 − 手续费；每日次数限制每位用户（含店员）可提交的提现申请次数。
        </p>
        <div class="nf-withdraw-config-page__filter-actions">
          <el-button size="mini" @click="loadData">刷新</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-withdraw-config-page__form-body nf-fade-up nf-fade-up--delay-2" v-loading="loading">
      <el-form label-width="140px" size="small" class="nf-withdraw-config-page__form">
        <el-form-item label="提现手续费率">
          <div class="nf-withdraw-config-page__field-row">
            <el-input-number
              v-model="feePercent"
              :min="0"
              :max="100"
              :precision="2"
              :step="0.1"
              class="nf-withdraw-config-page__input-number"
            ></el-input-number>
            <span class="nf-withdraw-config-page__unit">%</span>
          </div>
          <div class="nf-withdraw-config-page__field-hint">
            例如填写 1 表示扣除 1%；填写 10 表示扣除 10%。实际到账 = 提现金额 − 手续费。
          </div>
        </el-form-item>
        <el-form-item label="每日提现次数">
          <div class="nf-withdraw-config-page__field-row">
            <el-input-number
              v-model="dailyLimit"
              :min="1"
              :max="99"
              :step="1"
              class="nf-withdraw-config-page__input-number"
            ></el-input-number>
            <span class="nf-withdraw-config-page__unit">次 / 天</span>
          </div>
          <div class="nf-withdraw-config-page__field-hint">
            每位用户（含店员）每日最多可提交的提现申请次数。
          </div>
        </el-form-item>
        <el-form-item>
          <el-button
            type="primary"
            :loading="saving"
            :disabled="!isAuth('withdrawConfig:update')"
            @click="onSave"
          >保存</el-button>
          <el-button @click="loadData">刷新</el-button>
        </el-form-item>
      </el-form>
    </div>
  </div>
</template>

<script>
import {
  fetchWithdrawFeeConfig,
  fetchWithdrawDailyLimitConfig,
  updateCommonInfo
} from '@/api/soulmate/withdrawConfig'

export default {
  data () {
    return {
      loading: false,
      saving: false,
      feeRow: null,
      dailyRow: null,
      feePercent: 1,
      dailyLimit: 1
    }
  },
  created () {
    this.loadData()
  },
  methods: {
    loadData () {
      this.loading = true
      Promise.all([
        fetchWithdrawFeeConfig().catch(() => null),
        fetchWithdrawDailyLimitConfig().catch(() => null)
      ]).then(([fee, daily]) => {
        this.feeRow = fee || null
        this.dailyRow = daily || null
        const rate = fee && fee.value != null ? Number(fee.value) : 0.01
        this.feePercent = Number.isFinite(rate) ? Number((rate * 100).toFixed(2)) : 1
        const limit = daily && daily.value != null ? parseInt(daily.value, 10) : 1
        this.dailyLimit = Number.isFinite(limit) && limit > 0 ? limit : 1
      }).catch(err => {
        this.$message.error((err && err.message) || '加载提现配置失败')
      }).finally(() => {
        this.loading = false
      })
    },
    onSave () {
      if (!this.feeRow || !this.feeRow.id) {
        this.$message.error('手续费配置不存在，请先在配置列表初始化 type=152')
        return
      }
      if (!this.dailyRow || !this.dailyRow.id) {
        this.$message.error('每日次数配置不存在，请先执行 soulmate_027 迁移')
        return
      }
      const feeValue = (Number(this.feePercent) / 100).toFixed(4).replace(/0+$/, '').replace(/\.$/, '')
      const dailyValue = String(Math.max(1, parseInt(this.dailyLimit, 10) || 1))
      this.saving = true
      Promise.all([
        updateCommonInfo({
          id: this.feeRow.id,
          type: this.feeRow.type,
          value: feeValue || '0',
          min: this.feeRow.min,
          max: this.feeRow.max,
          conditionFrom: this.feeRow.conditionFrom,
          createAt: this.feeRow.createAt
        }),
        updateCommonInfo({
          id: this.dailyRow.id,
          type: this.dailyRow.type,
          value: dailyValue,
          min: this.dailyRow.min,
          max: this.dailyRow.max,
          conditionFrom: this.dailyRow.conditionFrom,
          createAt: this.dailyRow.createAt
        })
      ]).then(() => {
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
  .nf-withdraw-config-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
    max-width: 720px;
  }

  .nf-withdraw-config-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-withdraw-config-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-withdraw-config-page__filter-body {
    display: flex;
    align-items: center;
    justify-content: space-between;
    gap: 12px;
    flex-wrap: wrap;
  }

  .nf-withdraw-config-page__filter-hint {
    margin: 0;
    flex: 1;
    min-width: 200px;
    font-size: 13px;
    color: #606266;
    line-height: 1.6;
  }

  .nf-withdraw-config-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
    flex-shrink: 0;
  }

  .nf-withdraw-config-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-withdraw-config-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-withdraw-config-page__form-body {
    margin-bottom: 0;
    padding: 16px 20px 20px;
  }

  .nf-withdraw-config-page__form {
    max-width: 560px;
  }

  .nf-withdraw-config-page__field-row {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-withdraw-config-page__input-number {
    width: 160px;
  }

  .nf-withdraw-config-page__unit {
    font-size: 13px;
    color: #909399;
    flex-shrink: 0;
  }

  .nf-withdraw-config-page__field-hint {
    margin-top: 6px;
    font-size: 12px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-withdraw-config-page__form-body .el-form-item__label {
    color: #606266;
    font-weight: 500;
  }

  .nf-withdraw-config-page__form-body .el-input-number .el-input__inner {
    transition: border-color 180ms ease, box-shadow 180ms ease;
  }

  .nf-withdraw-config-page__form-body .el-input-number .el-input__inner:focus {
    border-color: #7a59ff;
    box-shadow: 0 0 0 2px rgba(122, 89, 255, 0.12);
  }

  .nf-withdraw-config-page__form-body .el-button--primary {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-withdraw-config-page__form-body .el-button--primary:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-withdraw-config-page__form-body .el-button:not(.el-button--primary) {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-withdraw-config-page__form-body .el-button:not(.el-button--primary):not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-withdraw-config-page {
      padding: 12px;
    }

    .nf-withdraw-config-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-withdraw-config-page__filter-actions {
      justify-content: flex-end;
    }

    .nf-withdraw-config-page__form {
      max-width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-withdraw-config-page__filter-actions .el-button--mini,
    .nf-withdraw-config-page__form-body .el-button {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
