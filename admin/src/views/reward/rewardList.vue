<template>
  <div class="nf-rewardlist-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">打赏记录</span>
      <h2 class="nf-rewardlist-page__title">打赏记录</h2>
      <p class="nf-rewardlist-page__desc">查看店员打赏礼物与打赏金额流水</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-present"></i>
        <span>筛选查询</span>
      </div>
      <div v-show="activeName === 'soulmate'" class="nf-filter-card__body nf-rewardlist-page__filter-body">
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">打赏类型</span>
          <el-select v-model="soulmateTipMode"
            class="nf-rewardlist-page__filter-input nf-rewardlist-page__filter-input--sm"
            @change="soulmateSelect">
            <el-option v-for="item in giftOrderTypeOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">赠送用户</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="soulmateSelect" clearable
            placeholder="用户昵称" v-model="soulmateSendUserName"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">接收店员</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="soulmateSelect" clearable
            placeholder="店员名称" v-model="soulmateStaffName"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">礼物/金额</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="soulmateSelect" clearable
            placeholder="礼物名称" v-model="soulmateGiftName"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="soulmateSelect">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="soulmateClean">重置</el-button>
        </div>
      </div>
      <div v-show="activeName === 'legacy'" class="nf-filter-card__body nf-rewardlist-page__filter-body">
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">赠送用户</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入赠送用户" v-model="sendUserName"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">赠送用户手机号</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入赠送用户手机号" v-model="sendPhone"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">接收用户</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入接收用户" v-model="userName"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">接收用户手机号</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入接收用户手机号" v-model="phone"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-field">
          <span class="nf-rewardlist-page__filter-label">礼物名称</span>
          <el-input class="nf-rewardlist-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入礼物名称" v-model="giftName"></el-input>
        </div>
        <div class="nf-rewardlist-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleTabClick" class="nf-list-tabs nf-rewardlist-page__tabs">
      <el-tab-pane label="打赏流水" name="soulmate">
        <div class="nf-table-card nf-rewardlist-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <el-table v-loading="soulmateTableLoading" :data="soulmateTableData.list" class="nf-rewardlist-table">
            <el-table-column prop="orderNo" label="订单编号" width="160"></el-table-column>
            <el-table-column prop="orderTypeText" label="打赏类型" width="100"></el-table-column>
            <el-table-column prop="sendUserName" label="赠送用户" width="120">
              <template slot-scope="scope">
                <span class="nf-rewardlist-page__link" @click="updates(scope.row.sendUserId)">
                  {{ scope.row.sendUserName || '未绑定' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="userName" label="接收店员" width="120">
              <template slot-scope="scope">
                <span>{{ scope.row.userName || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="giftName" label="礼物/金额" min-width="120"></el-table-column>
            <el-table-column prop="message" label="留言" min-width="160" show-overflow-tooltip>
              <template slot-scope="scope">
                <span>{{ scope.row.message || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="giftMoney" label="金额(元)" width="100"></el-table-column>
            <el-table-column prop="payType" label="支付方式" width="110">
              <template slot-scope="scope">
                <span>{{ formatPayType(scope.row.payType) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="statusText" label="状态" width="90">
              <template slot-scope="scope">
                <span v-if="scope.row.status==='refunded'"
                  class="nf-rewardlist-page__status-tag is-refunded">{{ scope.row.statusText }}</span>
                <span v-else class="nf-rewardlist-page__status-tag is-success">{{ scope.row.statusText || scope.row.status || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="消费时间" width="160"></el-table-column>
            <el-table-column fixed="right" label="操作" width="100">
              <template slot-scope="scope">
                <el-button size="mini" type="danger"
                  v-if="soulmateCanRefund(scope.row)"
                  @click="soulmateRefundOrder(scope.row)">退款</el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-rewardlist-page__pagination">
            <el-pagination @size-change="soulmateSizeChange" @current-change="soulmatePageChange"
              :page-sizes="[10, 20, 30, 50]" :page-size="soulmateLimit" :current-page="soulmatePage"
              layout="total,sizes, prev, pager, next,jumper" :total="soulmateTableData.totalCount">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="历史打赏记录" name="legacy">
        <div class="nf-table-card nf-rewardlist-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-rewardlist-table">
            <el-table-column fixed prop="giftId" label="编号" width="50"></el-table-column>
            <el-table-column fixed prop="sendUserName" label="赠送用户">
              <template slot-scope="scope">
                <span class="nf-rewardlist-page__link" @click="updates(scope.row.sendUserId)">
                  {{ scope.row.sendUserName ? scope.row.sendUserName : '未绑定' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="sendPhone" label="赠送用户手机号"></el-table-column>
            <el-table-column fixed prop="userName" label="接收用户">
              <template slot-scope="scope">
                <span class="nf-rewardlist-page__link" @click="updates(scope.row.userId)">
                  {{ scope.row.userName ? scope.row.userName : '未绑定' }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="phone" label="接收用户手机号"></el-table-column>
            <el-table-column prop="giftImg" label="图片">
              <template slot-scope="scope">
                <div class="nf-rewardlist-page__gift-thumb">
                  <img :src="scope.row.giftImg" width="60" height="60" />
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="giftName" label="名称"></el-table-column>
            <el-table-column prop="giftMoney" label="礼物金额"></el-table-column>
            <el-table-column prop="userMoney" label="陪陪佣金">
              <template slot-scope="scope">
                <span>{{scope.row.userMoney?scope.row.userMoney:'0'}}</span>
              </template>
            </el-table-column>
            <el-table-column v-if="false" prop="consortiaRate" label="会长佣金">
              <template slot-scope="scope">
                <el-button size="mini" style="color: #DD0000;background: #fff;border: none;" type="primary" @click="updates(scope.row.consortiaUserId)">
                  {{scope.row.consortiaRate ? scope.row.consortiaRate : '0'}}
                </el-button>
              </template>
            </el-table-column>
            <el-table-column prop="pingMoney" label="平台金额">
              <template slot-scope="scope">
                <span>{{scope.row.pingMoney?scope.row.pingMoney:'0'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间"></el-table-column>
          </el-table>
          <div class="nf-rewardlist-page__pagination">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
              layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
  import {
    fetchGiftConsumptionRecords,
    fetchSoulmateGiftOrders,
    GIFT_ORDER_TYPE_OPTIONS
  } from '@/api/soulmate/gift'
  import {
    refundAdminOrder
  } from '@/api/soulmate/order'

  import { formatPayType } from '@/utils/payType'

export default {
    data () {
      return {
        activeName: 'soulmate',
        soulmatePage: 1,
        soulmateLimit: 10,
        soulmateTipMode: '',
        soulmateSendUserName: '',
        soulmateStaffName: '',
        soulmateGiftName: '',
        giftOrderTypeOptions: GIFT_ORDER_TYPE_OPTIONS,
        soulmateTableLoading: false,
        soulmateTableData: { list: [], totalCount: 0 },
        page: 1,
        limit: 10,
        tableDataLoading: true,
        tableData: { list: [], totalCount: 0 },
        userName: '',
        phone: '',
        sendUserName: '',
        sendPhone: '',
        giftName: ''
      }
    },
    methods: {
    formatPayType,
      handleTabClick (tab) {
        if (tab.name === 'soulmate') {
          this.soulmateDataSelect()
        } else {
          this.dataSelect()
        }
      },
      soulmateCanRefund (row) {
        if (!row || !row.status) return false
        return ['pending', 'in_progress', 'completed', 'after_sales'].indexOf(row.status) >= 0
      },
      soulmateRefundOrder (row) {
        this.$confirm('确定退款该打赏？金币将退回用户钱包，并扣回店员收益。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          refundAdminOrder(row.orderNo).then(() => {
            this.$message.success('退款成功')
            this.soulmateDataSelect()
          }).catch((err) => {
            this.$message.error(err.message || '退款失败')
          })
        })
      },
      soulmateDataSelect () {
        this.soulmateTableLoading = true
        fetchSoulmateGiftOrders({
          page: this.soulmatePage,
          limit: this.soulmateLimit,
          tipMode: this.soulmateTipMode || undefined,
          sendUserName: this.soulmateSendUserName || undefined,
          staffName: this.soulmateStaffName || undefined,
          giftName: this.soulmateGiftName || undefined
        }).then((returnData) => {
          this.soulmateTableLoading = false
          this.soulmateTableData = returnData
        }).catch((err) => {
          this.soulmateTableLoading = false
          this.$message.error(err.message || '加载打赏记录失败')
        })
      },
      soulmateSelect () {
        this.soulmatePage = 1
        this.soulmateDataSelect()
      },
      soulmateClean () {
        this.soulmateTipMode = ''
        this.soulmateSendUserName = ''
        this.soulmateStaffName = ''
        this.soulmateGiftName = ''
        this.soulmatePage = 1
        this.soulmateDataSelect()
      },
      soulmatePageChange (val) {
        this.soulmatePage = val
        this.soulmateDataSelect()
      },
      soulmateSizeChange (val) {
        this.soulmateLimit = val
        this.soulmateDataSelect()
      },
      dataSelect () {
        this.tableDataLoading = true
        fetchGiftConsumptionRecords({
          page: this.page,
          limit: this.limit,
          userName: this.userName,
          phone: this.phone,
          sendUserName: this.sendUserName,
          sendPhone: this.sendPhone,
          giftName: this.giftName
        }).then((returnData) => {
          this.tableDataLoading = false
          this.tableData = returnData
        }).catch((err) => {
          this.tableDataLoading = false
          this.$message.error(err.message || '加载历史打赏记录失败')
        })
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      handleSizeChange (val) {
        this.limit = val
        this.dataSelect()
      },
      select () {
        this.page = 1
        this.dataSelect()
      },
      cleans () {
        this.phone = ''
        this.userName = ''
        this.sendUserName = ''
        this.sendPhone = ''
        this.giftName = ''
        this.page = 1
        this.dataSelect()
      },
      updates (userId) {
        if (!userId) return
        this.$router.push({
          path: '/userDetail',
          query: { userId: userId }
        })
      }
    },
    mounted () {
      this.soulmateDataSelect()
    }
  }
</script>

<style scoped>
  .nf-rewardlist-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-rewardlist-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-rewardlist-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-rewardlist-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-rewardlist-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-rewardlist-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-rewardlist-page__filter-input {
    width: 160px;
  }

  .nf-rewardlist-page__filter-input--sm {
    width: 140px;
  }

  .nf-rewardlist-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-rewardlist-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-rewardlist-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-rewardlist-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-rewardlist-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-rewardlist-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-rewardlist-page__tabs >>> .el-tabs__item.is-active {
    color: #7a59ff;
  }

  .nf-rewardlist-page__tabs >>> .el-tabs__active-bar {
    background-color: #7a59ff;
  }

  .nf-rewardlist-page__tabs >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-rewardlist-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-rewardlist-table {
    width: 100%;
  }

  .nf-rewardlist-table::before {
    display: none;
  }

  .nf-rewardlist-page__tab-body .el-table td,
  .nf-rewardlist-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-rewardlist-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-rewardlist-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-rewardlist-page__link {
    color: #7a59ff;
    cursor: pointer;
    transition: color 180ms ease;
  }

  .nf-rewardlist-page__link:hover {
    color: #5126ff;
  }

  .nf-rewardlist-page__status-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-rewardlist-page__status-tag.is-refunded {
    color: #f56c6c;
    background: #fef0f0;
  }

  .nf-rewardlist-page__status-tag.is-success {
    color: #009900;
    background: #f0f9eb;
  }

  .nf-rewardlist-page__tab-body .el-table tr:hover .nf-rewardlist-page__status-tag {
    transform: scale(1.02);
  }

  .nf-rewardlist-page__gift-thumb {
    display: inline-block;
    border-radius: 8px;
    overflow: hidden;
    transition: transform 180ms ease;
  }

  .nf-rewardlist-page__tab-body .el-table tr:hover .nf-rewardlist-page__gift-thumb {
    transform: scale(1.05);
  }

  .nf-rewardlist-page__tab-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-rewardlist-page__tab-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-rewardlist-page__pagination {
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
    .nf-rewardlist-page {
      padding: 12px;
    }

    .nf-rewardlist-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-rewardlist-page__filter-input,
    .nf-rewardlist-page__filter-input--sm {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-rewardlist-page__filter-actions .el-button--mini,
    .nf-rewardlist-page__tab-body .el-button--mini,
    .nf-rewardlist-page__link,
    .nf-rewardlist-page__status-tag,
    .nf-rewardlist-page__gift-thumb {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
