<template>
  <div class="nf-earnings-rank-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">收益洞察</span>
      <h2 class="nf-earnings-rank-page__title">店员收益排行</h2>
      <p class="nf-earnings-rank-page__desc">按日 / 月 / 年查看店员净收益排行 · 表白 · 礼物 · 订单结算</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-s-data"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-earnings-rank-page__filter-body">
        <div class="nf-earnings-rank-page__filter-field">
          <span class="nf-earnings-rank-page__filter-label">周期</span>
          <el-radio-group v-model="periodType" size="small" @change="onPeriodChange">
            <el-radio-button
              v-for="item in periodOptions"
              :key="item.value"
              :label="item.value"
            >{{ item.label }}</el-radio-button>
          </el-radio-group>
        </div>
        <div class="nf-earnings-rank-page__filter-field">
          <span class="nf-earnings-rank-page__filter-label">日期</span>
          <el-date-picker
            v-if="periodType === 'day'"
            v-model="datePicker"
            type="date"
            value-format="yyyy-MM-dd"
            placeholder="选择日期"
            :picker-options="pickerOptions"
            @change="loadData"
          />
          <el-date-picker
            v-else-if="periodType === 'month'"
            v-model="datePicker"
            type="month"
            value-format="yyyy-MM"
            placeholder="选择月份"
            :picker-options="pickerOptions"
            @change="loadData"
          />
          <el-date-picker
            v-else
            v-model="datePicker"
            type="year"
            value-format="yyyy"
            placeholder="选择年份"
            :picker-options="pickerOptions"
            @change="loadData"
          />
        </div>
        <div class="nf-earnings-rank-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" :disabled="!isAuth('staffEarningsRank:list')" @click="loadData">查询</el-button>
          <el-button size="mini" @click="resetFilter">重置</el-button>
        </div>
      </div>
    </div>

    <div class="nf-earnings-rank-page__summary nf-fade-up nf-fade-up--delay" v-if="periodLabel">
      <div class="nf-earnings-rank-page__summary-item">
        <span class="nf-earnings-rank-page__summary-label">统计周期</span>
        <strong>{{ periodLabel }}</strong>
      </div>
      <div class="nf-earnings-rank-page__summary-item">
        <span class="nf-earnings-rank-page__summary-label">上榜人数</span>
        <strong>{{ total }}</strong>
      </div>
    </div>

    <div class="nf-table-card nf-earnings-rank-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="loading" :data="tableData" class="nf-earnings-rank-table">
        <el-table-column prop="rank" label="名次" width="90">
          <template slot-scope="scope">
            <span :class="['nf-earnings-rank-page__rank', { 'is-top': scope.row.rank <= 3 }]">
              {{ scope.row.rank }}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="staffNo" label="店员编号" min-width="120" />
        <el-table-column prop="avatar" label="头像" width="90">
          <template slot-scope="scope">
            <div v-if="scope.row.avatar" class="nf-earnings-rank-page__avatar-wrap">
              <img :src="scope.row.avatar" class="nf-earnings-rank-page__avatar" />
            </div>
            <span v-else class="nf-earnings-rank-page__avatar-empty">-</span>
          </template>
        </el-table-column>
        <el-table-column prop="name" label="展示名" min-width="140" />
        <el-table-column prop="badge" label="角标" min-width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.badge" class="nf-earnings-rank-page__badge">{{ scope.row.badge }}</span>
            <span v-else>-</span>
          </template>
        </el-table-column>
        <el-table-column prop="earnings" label="收益（元）" min-width="140">
          <template slot-scope="scope">
            <span class="nf-earnings-rank-page__money">¥ {{ scope.row.earnings }}</span>
          </template>
        </el-table-column>
      </el-table>
      <p v-if="!loading && tableData.length === 0" class="nf-earnings-rank-page__empty">
        本周期暂无收益排行数据
      </p>
    </div>
  </div>
</template>

<script>
import {
  fetchStaffEarningsRank,
  EARNINGS_RANK_PERIOD_OPTIONS
} from '@/api/soulmate/staffEarningsRank'

function todayStr () {
  const d = new Date()
  const m = `${d.getMonth() + 1}`.padStart(2, '0')
  const day = `${d.getDate()}`.padStart(2, '0')
  return `${d.getFullYear()}-${m}-${day}`
}

function monthStr () {
  const d = new Date()
  const m = `${d.getMonth() + 1}`.padStart(2, '0')
  return `${d.getFullYear()}-${m}`
}

function yearStr () {
  return `${new Date().getFullYear()}`
}

export default {
  data () {
    return {
      periodType: 'day',
      periodOptions: EARNINGS_RANK_PERIOD_OPTIONS,
      datePicker: todayStr(),
      periodLabel: '',
      total: 0,
      loading: false,
      tableData: [],
      pickerOptions: {
        disabledDate (time) {
          return time.getTime() > Date.now()
        }
      }
    }
  },
  methods: {
    defaultDateByPeriod (type) {
      if (type === 'month') return monthStr()
      if (type === 'year') return yearStr()
      return todayStr()
    },
    onPeriodChange () {
      this.datePicker = this.defaultDateByPeriod(this.periodType)
      this.loadData()
    },
    resetFilter () {
      this.periodType = 'day'
      this.datePicker = todayStr()
      this.loadData()
    },
    loadData () {
      this.loading = true
      fetchStaffEarningsRank({
        periodType: this.periodType,
        date: this.datePicker || undefined,
        limit: 100
      }).then((data) => {
        this.tableData = (data && data.list) || []
        this.total = data && data.total != null ? data.total : this.tableData.length
        this.periodLabel = (data && data.periodLabel) || this.datePicker || ''
        if (data && data.date) this.datePicker = data.date
      }).catch((err) => {
        this.$message.error((err && err.message) || '加载收益排行失败')
        this.tableData = []
        this.total = 0
        this.periodLabel = ''
      }).finally(() => {
        this.loading = false
      })
    }
  },
  mounted () {
    this.loadData()
  }
}
</script>

<style scoped>
.nf-earnings-rank-page {
  padding: 12px 16px 16px;
  overflow-x: hidden;
}

.nf-earnings-rank-page__title {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
  color: #1a2433;
  line-height: 1.3;
}

.nf-earnings-rank-page__desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.nf-earnings-rank-page__filter-body {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px 16px;
}

.nf-earnings-rank-page__filter-field {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nf-earnings-rank-page__filter-label {
  flex-shrink: 0;
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}

.nf-earnings-rank-page__filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nf-earnings-rank-page__summary {
  display: flex;
  gap: 16px;
  margin: 12px 0;
}

.nf-earnings-rank-page__summary-item {
  flex: 1;
  background: linear-gradient(135deg, #f7f5ff, #fff);
  border: 1px solid #ece8ff;
  border-radius: 12px;
  padding: 14px 16px;
}

.nf-earnings-rank-page__summary-label {
  display: block;
  font-size: 12px;
  color: #909399;
  margin-bottom: 6px;
}

.nf-earnings-rank-page__summary-item strong {
  font-size: 18px;
  color: #4a36a8;
}

.nf-earnings-rank-page__table-body {
  margin-top: 4px;
}

.nf-earnings-rank-page__rank {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  height: 28px;
  border-radius: 8px;
  background: #f2f3f5;
  color: #606266;
  font-weight: 700;
}

.nf-earnings-rank-page__rank.is-top {
  background: linear-gradient(135deg, #7a59ff, #4a36a8);
  color: #fff;
}

.nf-earnings-rank-page__avatar-wrap {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  overflow: hidden;
  background: #f5f5f5;
}

.nf-earnings-rank-page__avatar {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.nf-earnings-rank-page__avatar-empty {
  color: #c0c4cc;
}

.nf-earnings-rank-page__badge {
  display: inline-block;
  padding: 2px 8px;
  border-radius: 999px;
  background: #fff4e8;
  color: #a66e44;
  font-size: 12px;
}

.nf-earnings-rank-page__money {
  color: #7a59ff;
  font-weight: 700;
}

.nf-earnings-rank-page__empty {
  text-align: center;
  color: #909399;
  padding: 24px 0 8px;
  margin: 0;
}
</style>
