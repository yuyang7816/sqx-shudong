<template>
  <div class="nf-exchange-list">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">充值管理</span>
      <h2 class="nf-exchange-list__title">充值记录</h2>
      <p class="nf-exchange-list__desc">查看用户充值订单与到账金币 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-wallet"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-exchange-list__filter-body">
        <div class="nf-exchange-list__filter-field">
          <span class="nf-exchange-list__filter-label">充值订单号</span>
          <el-input class="nf-exchange-list__filter-input nf-exchange-list__filter-input--lg"
            @keydown.enter.native="phoneSelect" clearable placeholder="请输入充值订单号"
            v-model="orderId"></el-input>
        </div>
        <div class="nf-exchange-list__filter-field">
          <span class="nf-exchange-list__filter-label">用户名</span>
          <el-input class="nf-exchange-list__filter-input"
            @keydown.enter.native="phoneSelect" clearable placeholder="请输入用户名"
            v-model="userName"></el-input>
        </div>
        <div class="nf-exchange-list__filter-field">
          <span class="nf-exchange-list__filter-label">状态</span>
          <el-select v-model="state" placeholder="请选择状态"
            class="nf-exchange-list__filter-input" @change="phoneSelect">
            <el-option v-for="item in states" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-exchange-list__filter-field">
          <span class="nf-exchange-list__filter-label">开始时间</span>
          <el-date-picker class="nf-exchange-list__filter-input nf-exchange-list__filter-input--md"
            v-model="startTime" align="right" type="date"
            format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间">
          </el-date-picker>
        </div>
        <div class="nf-exchange-list__filter-field">
          <span class="nf-exchange-list__filter-label">截止时间</span>
          <el-date-picker class="nf-exchange-list__filter-input nf-exchange-list__filter-input--md"
            v-model="endTime" align="right" type="date"
            format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div class="nf-exchange-list__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="phoneSelect">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-exchange-list__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-exchange-table">
        <el-table-column prop="id" label="编号" width="50"></el-table-column>
        <el-table-column prop="userName" label="用户名">
          <template slot-scope="scope">
            <span class="nf-exchange-list__link"
              @click="updates(scope.row)">{{ scope.row.userName || '未绑定' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="orderId" label="充值订单号" width="200"></el-table-column>
        <el-table-column prop="money" label="充值金额(元)" width="110"></el-table-column>
        <el-table-column prop="coins" label="到账金币" width="100"></el-table-column>
        <el-table-column prop="userId" label="会员编号"></el-table-column>
        <el-table-column label="支付方式">
          <template slot-scope="scope">
            <span v-if="scope.row.classify == 1" class="nf-exchange-list__pay-tag">app微信</span>
            <span v-else-if="scope.row.classify == 2" class="nf-exchange-list__pay-tag">微信公众号</span>
            <span v-else-if="scope.row.classify == 3" class="nf-exchange-list__pay-tag">微信小程序</span>
            <span v-else-if="scope.row.classify == 4" class="nf-exchange-list__pay-tag is-alipay">支付宝</span>
            <span v-else class="nf-exchange-list__sub-text">暂无</span>
          </template>
        </el-table-column>
        <el-table-column label="状态">
          <template slot-scope="scope">
            <span v-if="scope.row.state == 0" class="nf-exchange-list__state-tag is-pending">待支付</span>
            <span v-else-if="scope.row.state == 1" class="nf-exchange-list__state-tag is-success">支付成功</span>
            <span v-else-if="scope.row.state == 2" class="nf-exchange-list__state-tag is-fail">支付失败</span>
            <span v-else class="nf-exchange-list__sub-text">未知</span>
          </template>
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="170">
        </el-table-column>
        <el-table-column prop="payTime" label="支付时间" width="170">
        </el-table-column>
      </el-table>
      <div class="nf-exchange-list__pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
  import {
    fetchAdminRechargeRecords,
    RECHARGE_STATE_OPTIONS
  } from '@/api/soulmate/wallet'

  export default {
    data () {
      return {
        page: 1,
        limit: 10,
        tableDataLoading: true,
        tableData: { list: [], totalCount: 0 },
        orderId: '',
        userName: '',
        state: -1,
        states: RECHARGE_STATE_OPTIONS,
        startTime: '',
        endTime: '',
        info: {
          stockDate: this.getNowTime()
        },
        info2: {
          stockDate2: this.getNowTime2()
        }
      }
    },
    methods: {
      getNowTime () {
        var now = new Date()
        var year = now.getFullYear()
        var month = (now.getMonth() + 1).toString().padStart(2, '0')
        var date = now.getDate().toString().padStart(2, '0')
        return year + '-' + month + '-' + date
      },
      getNowTime2 () {
        var now = new Date()
        var year = now.getFullYear()
        var month = '01'
        var date = '01'
        return year + '-' + month + '-' + date
      },
      updates (row) {
        this.$router.push({
          path: '/userDetail',
          query: { userId: row.userId }
        })
      },
      dataSelect () {
        this.tableDataLoading = true
        var endTime = this.endTime || this.info.stockDate
        var startTime = this.startTime || this.info2.stockDate2
        fetchAdminRechargeRecords({
          page: this.page,
          limit: this.limit,
          endTime: endTime,
          startTime: startTime,
          state: this.state
        }).then((data) => {
          var list = (data && data.list) ? data.list : []
          if (this.orderId) {
            list = list.filter(function (row) {
              return row.orderId && String(row.orderId).indexOf(this.orderId) !== -1
            }.bind(this))
          }
          if (this.userName) {
            list = list.filter(function (row) {
              return row.userName && row.userName.indexOf(this.userName) !== -1
            }.bind(this))
          }
          this.tableData = {
            list: list,
            totalCount: data.totalCount != null ? data.totalCount : list.length
          }
        }).catch((err) => {
          this.$message.error(err.message || '加载充值记录失败')
          this.tableData = { list: [], totalCount: 0 }
        }).finally(() => {
          this.tableDataLoading = false
        })
      },
      phoneSelect () {
        this.page = 1
        this.dataSelect()
      },
      cleans () {
        this.orderId = ''
        this.userName = ''
        this.state = -1
        this.startTime = ''
        this.endTime = ''
        this.page = 1
        this.dataSelect()
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      handleSizeChange (val) {
        this.limit = val
        this.page = 1
        this.dataSelect()
      }
    },
    mounted () {
      this.dataSelect()
    }
  }
</script>

<style scoped>
  .nf-exchange-list {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-exchange-list__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-exchange-list__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-exchange-list__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-exchange-list__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-exchange-list__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-exchange-list__filter-input {
    width: 150px;
  }

  .nf-exchange-list__filter-input--md {
    width: 160px;
  }

  .nf-exchange-list__filter-input--lg {
    width: 180px;
  }

  .nf-exchange-list__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-exchange-list__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-exchange-list__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-exchange-list__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-exchange-table {
    width: 100%;
  }

  .nf-exchange-table::before {
    display: none;
  }

  .nf-exchange-list__table-body .el-table td,
  .nf-exchange-list__table-body .el-table th {
    background: transparent;
  }

  .nf-exchange-list__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-exchange-list__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-exchange-list__link {
    color: #7a59ff;
    cursor: pointer;
    transition: color 180ms ease;
  }

  .nf-exchange-list__link:hover {
    color: #5126ff;
  }

  .nf-exchange-list__sub-text {
    color: #999;
  }

  .nf-exchange-list__state-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-exchange-list__state-tag.is-pending {
    color: #e6a23c;
    background: #fdf6ec;
  }

  .nf-exchange-list__state-tag.is-success {
    color: #7a59ff;
    background: #efebff;
  }

  .nf-exchange-list__state-tag.is-fail {
    color: #f56c6c;
    background: #fef0f0;
  }

  .nf-exchange-list__pay-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    color: #606266;
    background: #f4f6fa;
  }

  .nf-exchange-list__pay-tag.is-alipay {
    color: #1677ff;
    background: #e6f4ff;
  }

  .nf-exchange-list__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-exchange-list {
      padding: 12px;
    }

    .nf-exchange-list__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-exchange-list__filter-input,
    .nf-exchange-list__filter-input--md,
    .nf-exchange-list__filter-input--lg {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-exchange-list__filter-actions .el-button--mini,
    .nf-exchange-list__link,
    .nf-exchange-list__state-tag {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
