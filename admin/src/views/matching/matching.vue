<template>
  <div class="nf-matching-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">盲盒订单</span>
      <h2 class="nf-matching-page__title">盲盒订单管理</h2>
      <p class="nf-matching-page__desc">查看 Soulmate 盲盒匹配订单 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-present"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-matching-page__filter-body">
        <div class="nf-matching-page__filter-field">
          <span class="nf-matching-page__filter-label">状态</span>
          <el-select v-model="status" class="nf-matching-page__filter-input nf-matching-page__filter-input--sm"
            @change="animeDat2(status)">
            <el-option v-for="item in homeData1" :key="item.value" :label="item.name" :value="item.id">
            </el-option>
          </el-select>
        </div>
        <div class="nf-matching-page__filter-field">
          <span class="nf-matching-page__filter-label">用户昵称</span>
          <el-input class="nf-matching-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入用户昵称" v-model="minMoney">
          </el-input>
        </div>
        <div class="nf-matching-page__filter-field">
          <span class="nf-matching-page__filter-label">手机号</span>
          <el-input class="nf-matching-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入手机号" v-model="maxMoney">
          </el-input>
        </div>
        <div class="nf-matching-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-matching-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-matching-table">
        <el-table-column prop="fastOrderId" label="编号" width="80" fixed="left">
        </el-table-column>
        <el-table-column prop="userName" label="发布用户">
          <template slot-scope="scope">
            <span class="nf-matching-page__link" @click="updatesvideo(scope.row.userId)">
              {{scope.row.userName?scope.row.userName:'未绑定'}}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="接单店员">
          <template slot-scope="scope">
            <span class="nf-matching-page__link" @click="updatesvideo(scope.row.ordersUserId)">
              {{scope.row.ordersUserName?scope.row.ordersUserName:'待匹配'}}
            </span>
          </template>
        </el-table-column>
        <el-table-column prop="gameName" label="服务类型" width="150">
        </el-table-column>
        <el-table-column prop="fastMoney" label="金额" width="100">
        </el-table-column>
        <el-table-column prop="myLevel" label="时长" width="100">
        </el-table-column>
        <el-table-column prop="mySystem" label="订单类型" width="100">
        </el-table-column>
        <el-table-column prop="orderTakingTime" label="下单时间" width="200">
        </el-table-column>
        <el-table-column prop="content" label="服务说明" width="150">
        </el-table-column>
        <el-table-column prop="remark" label="备注" width="250">
        </el-table-column>
        <el-table-column prop="createTime" label="创建时间" width="180">
        </el-table-column>
        <el-table-column prop="status" label="状态" fixed="right" width="100">
          <template slot-scope="scope">
            <span v-if="scope.row.status==='pending'"
              class="nf-matching-page__status-tag is-pending">待接单</span>
            <span v-else-if="scope.row.status==='in_progress'"
              class="nf-matching-page__status-tag is-success">进行中</span>
            <span v-else-if="scope.row.status==='completed'"
              class="nf-matching-page__status-tag is-success">已完成</span>
            <span v-else-if="scope.row.status==='refunded'"
              class="nf-matching-page__status-tag is-cancelled">已退款</span>
            <span v-else-if="scope.row.status==='cancelled' || scope.row.status==='rejected'"
              class="nf-matching-page__status-tag is-cancelled">已取消</span>
            <span v-else>{{ scope.row.statusText || scope.row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column fixed="right" label="操作" width="160">
          <template slot-scope="scope">
            <el-button size="mini" style="margin: 2px;" type="warning"
              v-if="scope.row.status==='pending'"
              :disabled="!isAuth('matching:quxiao')"
              @click="cancelOrder(scope.row)">取消</el-button>
            <el-button size="mini" style="margin: 2px;" type="danger"
              v-if="canRefund(scope.row)"
              @click="refundOrder(scope.row)">退款</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-matching-page__pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>

    <!-- 任务拒绝弹框 -->
    <el-dialog title="任务拒绝" :visible.sync="dialogFormVisible" center class="nf-matching-dialog">
      <div class="nf-matching-page__dialog-row">
        <span class="nf-matching-page__dialog-label">拒绝理由：</span>
        <el-input class="nf-matching-page__dialog-input" v-model="content" type="textarea" :rows="4"
          placeholder="请输入拒绝理由">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="refuseto()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    fetchAdminOrders,
    cancelAdminOrder,
    refundAdminOrder,
    normalizeOrderPage,
    mapBlindboxToMatchingRow,
    canRefundSoulmateOrder,
    SOULMATE_ORDER_STATUSES
  } from '@/api/soulmate/order'

  export default {
    data () {
      return {
        limit: 10,
        page: 1,
        content: '',
        status: '',
        statesnum: [{
          value: '',
          label: '全部'
        },
        {
          value: 0,
          label: '待审核'
        }, {
          value: 1,
          label: '审核成功'
        }, {
          value: 2,
          label: '拒绝'
        }
        ],
        userName: '',
        activeName: 'first',
        tableDataLoading: false,
        dialogFormVisible: false,
        tableData: {},
        checkBoxData: [], // 多选框选择的值
        couponName: '',
        homeData1: [{
          id: '',
          name: '全部'
        }].concat(SOULMATE_ORDER_STATUSES.filter(function (item) { return item.value !== '' }).map(function (item) {
          return { id: item.value, name: item.label }
        })),
        status: '',
        maxMoney: '',
        minMoney: '',
        times: '',
        sex: 0, // 1男 2女 不限0
        sexList: [{
          value: 0,
          label: '不限'
        },
        {
          value: 1,
          label: '男'
        }, {
          value: 2,
          label: '女'
        }
        ],
        info: {
          stockDate: this.getNowTime() // 日期
        }
      }
    },
    methods: {
      // 详情跳转
      updatesvideo (userId) {
        if (userId) {
          this.$router.push({
            path: '/userDetail',
            query: {
              userId: userId
            }
          })
        }
      },
      // 处理默认选中当前日期
      getNowTime () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() // 得到月份
        var date = now.getDate() // 得到日期
        var hh = now.getHours() < 10 ? '0' + now.getHours() : now.getHours()
        var mm = now.getMinutes() < 10 ? '0' + now.getMinutes() : now.getMinutes()
        var ss = now.getSeconds() < 10 ? '0' + now.getSeconds() : now.getSeconds()
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      // 多选
      changeFun (val) {
        this.checkBoxData = val
      },
      // 详情跳转
      updates (row) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: row.userId
          }
        })
      },
      handleSizeChange (val) {
        this.limit = val
        this.dataSelect()
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      // 任务通过
      passClick (id) {
        this.status = 1
        this.content = '同意'
        var ids = id ? [id] : this.checkBoxData.map(item => {
          return item.id
        })
        this.$http({
          url: this.$http.adornUrl(
            `student/auditStudentAuthentication/${ids}/${this.status}/${this.content}`),
          method: 'post',
          data: this.$http.adornData({})
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.content = ''
                this.status = ''
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {
                this.content = ''
                this.status = ''
                this.dataSelect()
              }
            })
          }
        })
      },
      // 单条任务通过
      passClicks (row) {
        this.status = 1
        this.content = '同意'
        this.$http({
          url: this.$http.adornUrl(`userCertification/auditorUserCertification`),
          method: 'post',
          params: this.$http.adornParams({
            'status': this.status,
            'userId': row.userId,
            'remek': ''
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.content = ''
                this.status = ''
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {
                this.content = ''
                this.status = ''
                this.dataSelect()
              }
            })
          }
        })
      },
      // 任务拒绝
      refuseClick (rows) {
        this.status = 2
        this.helpTakeId = rows.userId
        this.content = ''
        this.dialogFormVisible = true
      },
      refuseto () {
        if (this.content == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入拒绝理由',
            type: 'warning'
          })
          return
        }
        this.$http({
          url: this.$http.adornUrl(`userCertification/auditorUserCertification`),
          method: 'post',
          params: this.$http.adornParams({
            'status': this.status,
            'userId': this.helpTakeId,
            'remek': this.content
          })
        }).then(({
          data
        }) => {
          this.dialogFormVisible = false
          this.$message({
            message: '操作成功',
            type: 'success',
            duration: 1500,
            onClose: () => {
              this.content = ''
              this.status = ''
              this.dataSelect()
            }
          })
        })
      },
      // 查询
      select () {
        this.page = 1
        this.limit = 10
        this.dataSelect()
      },
      // 重置
      cleans () {
        this.status = ''
        this.couponName = ''
        this.userName = ''
        this.maxMoney = ''
        this.minMoney = ''
        this.dataSelect()
      },
      // 获取盲盒订单列表（Soulmate blindbox 子集）
      dataSelect () {
        this.tableDataLoading = true
        fetchAdminOrders({
          page: this.page,
          limit: this.limit,
          orderType: 'blindbox',
          status: this.status || undefined,
          customerName: this.minMoney || undefined
        }).then((pageVo) => {
          this.tableDataLoading = false
          const normalized = normalizeOrderPage(pageVo)
          let list = (normalized.list || []).map(mapBlindboxToMatchingRow)
          if (this.maxMoney) {
            list = list.filter(function (row) {
              return (row.phone || '').indexOf(this.maxMoney) >= 0
            }.bind(this))
          }
          this.tableData = {
            list: list,
            totalCount: normalized.totalCount
          }
        }).catch((err) => {
          this.tableDataLoading = false
          this.$message.error(err.message || '加载盲盒订单失败')
        })
      },
      // 获取游戏分类启用列表
      homeSelect () {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl(`game/queryGame`),
          method: 'get',
          params: this.$http.adornParams({})
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.homeData1 = [{
            id: '',
            gameName: '全部'
          }]
          if (data.data) {
            for (var i in data.data) {
              this.homeData1.push(data.data[i])
              data.data[i].state = Number(data.data[i].state)
            }
          }
          this.homeData = data.data
        })
      },
      // 筛选信息
      animeDat2 (state) {
        this.dataSelect()
      },
      // 订单分析选择日期
      animeOrder () {
        this.dataSelect()
      },
      cancelOrder (row) {
        this.$confirm('确定取消此盲盒订单？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          const orderNo = row.orderNo || row.fastOrderId
          cancelAdminOrder(orderNo).then(() => {
            this.$message.success('操作成功')
            this.dataSelect()
          }).catch((err) => {
            this.$message.error(err.message || '取消失败')
          })
        })
      },
      canRefund (row) {
        return canRefundSoulmateOrder(row)
      },
      refundOrder (row) {
        this.$confirm('确定退款该盲盒订单？金币将退回用户钱包。', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          const orderNo = row.orderNo || row.fastOrderId
          refundAdminOrder(orderNo).then(() => {
            this.$message.success('退款成功')
            this.dataSelect()
          }).catch((err) => {
            this.$message.error(err.message || '退款失败')
          })
        })
      }
    },
    mounted () {
      this.dataSelect()
      // this.homeSelect()
    }
  }
</script>

<style scoped>
  .nf-matching-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-matching-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-matching-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-matching-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-matching-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-matching-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-matching-page__filter-input {
    width: 160px;
  }

  .nf-matching-page__filter-input--sm {
    width: 120px;
  }

  .nf-matching-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-matching-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-matching-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-matching-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-matching-table {
    width: 100%;
  }

  .nf-matching-table::before {
    display: none;
  }

  .nf-matching-page__table-body .el-table td,
  .nf-matching-page__table-body .el-table th {
    background: transparent;
  }

  .nf-matching-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-matching-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-matching-page__link {
    color: #7a59ff;
    cursor: pointer;
    transition: color 180ms ease;
  }

  .nf-matching-page__link:hover {
    color: #5126ff;
  }

  .nf-matching-page__status-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-matching-page__status-tag.is-pending {
    color: #e87d0d;
    background: #fdf6ec;
  }

  .nf-matching-page__status-tag.is-success {
    color: #009900;
    background: #f0f9eb;
  }

  .nf-matching-page__status-tag.is-cancelled {
    color: #999;
    background: #f4f6fa;
  }

  .nf-matching-page__table-body .el-table tr:hover .nf-matching-page__status-tag {
    transform: scale(1.02);
  }

  .nf-matching-page__table-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-matching-page__table-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-matching-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-matching-page__dialog-row {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    margin-bottom: 10px;
  }

  .nf-matching-page__dialog-label {
    flex-shrink: 0;
    width: 80px;
    text-align: right;
    font-size: 13px;
    color: #606266;
    line-height: 32px;
  }

  .nf-matching-page__dialog-input {
    flex: 1;
    max-width: 420px;
  }

  .nf-matching-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-matching-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-matching-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-matching-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-matching-page {
      padding: 12px;
    }

    .nf-matching-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-matching-page__filter-input,
    .nf-matching-page__filter-input--sm {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-matching-page__filter-actions .el-button--mini,
    .nf-matching-page__table-body .el-button--mini,
    .nf-matching-page__link,
    .nf-matching-page__status-tag {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
