<template>
  <div class="nf-data-center" v-loading="loading">
    <!-- hero + 筛选 -->
    <div class="nf-data-center__top nf-fade-up">
      <div class="nf-page-hero nf-data-center__hero">
        <span class="nf-page-badge">数据中心</span>
        <h2 class="nf-data-center__title">运营数据概览</h2>
        <p class="nf-data-center__desc">实时掌握用户、订单与待办概况 · 表白 · 礼物 · 浪漫社交</p>
      </div>
      <div class="nf-filter-card nf-data-center__filter">
        <div class="nf-filter-card__head">
          <i class="el-icon-date"></i>
          <span>统计区间</span>
        </div>
        <div class="nf-filter-card__body nf-data-center__filter-body">
          <el-radio-group v-model="rangeType" size="small" @change="loadDashboard">
            <el-radio-button label="1">今日</el-radio-button>
            <el-radio-button label="7">近7天</el-radio-button>
            <el-radio-button label="30">近30天</el-radio-button>
            <el-radio-button label="month">本月</el-radio-button>
            <el-radio-button label="all">全部</el-radio-button>
          </el-radio-group>
          <span class="nf-data-center__range-text" v-if="startDate">{{ startDate }} ~ {{ endDate }}</span>
          <el-button size="small" icon="el-icon-refresh" @click="loadDashboard">刷新</el-button>
        </div>
      </div>
    </div>

    <!-- KPI 四列 -->
    <div class="nf-data-center__kpi nf-fade-up nf-fade-up--delay">
      <el-row :gutter="12">
        <el-col :span="6" v-for="(item, idx) in overviewCards.slice(0, 4)" :key="'kpi-' + item.label">
          <div class="nf-kpi-card nf-card-hover">
            <div class="nf-kpi-card__icon">
              <i :class="['el-icon-user', 'el-icon-plus', 'el-icon-s-custom', 'el-icon-success'][idx]"></i>
            </div>
            <div class="nf-kpi-card__body">
              <div class="nf-kpi-card__label">{{ item.label }}</div>
              <div class="nf-kpi-card__value nf-number-pop">
                <span>{{ item.value }}</span><em>{{ item.unit }}</em>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 双列明细 -->
    <div class="nf-data-center__dual nf-fade-up nf-fade-up--delay-2">
      <div class="nf-detail-card">
        <div class="nf-detail-card__head">
          <i class="el-icon-bell"></i>
          <span>待办事项</span>
          <span class="nf-detail-card__sub">共 {{ overview.todoTotal || 0 }} 项</span>
        </div>
        <div class="nf-stat-grid">
          <div
            class="nf-stat-tile nf-stat-tile--todo nf-card-hover"
            v-for="item in todos"
            :key="item.name"
            @click="goTodo(item.route)"
          >
            <div class="nf-stat-tile__label">{{ item.name }}</div>
            <div class="nf-stat-tile__value nf-stat-tile__value--warn nf-number-pop">
              <span>{{ item.count || 0 }}</span><em>件</em>
            </div>
          </div>
        </div>
      </div>
      <div class="nf-detail-card">
        <div class="nf-detail-card__head">
          <i class="el-icon-data-line"></i>
          <span>业务概览</span>
        </div>
        <div class="nf-stat-grid">
          <div
            class="nf-stat-tile nf-card-hover"
            v-for="item in overviewCards.slice(4, 12)"
            :key="'biz-' + item.label"
          >
            <div class="nf-stat-tile__label">{{ item.label }}</div>
            <div class="nf-stat-tile__value nf-number-pop">
              <span>{{ item.value }}</span><em>{{ item.unit }}</em>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- tabs 明细 -->
    <el-tabs v-model="activeName" class="nf-list-tabs nf-data-center__tabs">
      <el-tab-pane label="用户与充值" name="users">
        <div class="nf-table-card nf-data-center__tab-body">
          <div class="nf-section-title">用户</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in userCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">充值</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in rechargeCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">提现</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in cashOutCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <el-tab-pane label="订单统计" name="orders">
        <div class="nf-table-card nf-data-center__tab-body">
          <div class="nf-section-title">订单概览（区间）</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderOverviewCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">订单状态 · 全部</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderStatusAllCards" :key="'all-'+item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>单</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">订单状态 · 今日</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderStatusTodayCards" :key="'today-'+item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>单</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">订单状态 · 区间</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderStatusRangeCards" :key="'range-'+item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>单</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">订单类型 · 全部</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderTypeAllCards" :key="'type-all-'+item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>单</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">订单类型 · 今日</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderTypeTodayCards" :key="'type-today-'+item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>单</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">订单类型 · 区间</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in orderTypeRangeCards" :key="'type-range-'+item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>单</em>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>

      <el-tab-pane label="店员与运营" name="staff">
        <div class="nf-table-card nf-data-center__tab-body">
          <div class="nf-section-title">店员</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in staffCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">表白墙</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in confessionCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
          <div class="nf-section-title">互动</div>
          <el-row :gutter="12">
            <el-col :span="6" v-for="item in engagementCards" :key="item.label">
              <div class="nf-stat-tile nf-card-hover">
                <div class="nf-stat-tile__label">{{ item.label }}</div>
                <div class="nf-stat-tile__value">
                  <span>{{ item.value }}</span><em>{{ item.unit }}</em>
                </div>
              </div>
            </el-col>
          </el-row>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
  const ORDER_STATUS_LABEL = {
    pending: '待接单',
    in_progress: '进行中',
    completed: '已完成',
    cancelled: '已取消',
    rejected: '已拒单',
    refunded: '已退款',
    after_sales: '售后中'
  }
  const ORDER_TYPE_LABEL = {
    designated: '指定服务',
    blindbox: '盲盒',
    tip: '打赏',
    confessionGift: '表白礼物'
  }

  export default {
    data () {
      return {
        loading: false,
        rangeType: '7',
        startDate: '',
        endDate: '',
        activeName: 'orders',
        overview: {},
        users: {},
        recharge: {},
        staff: {},
        orders: {},
        confession: {},
        engagement: {},
        cashOut: {},
        todos: []
      }
    },
    computed: {
      overviewCards () {
        const o = this.overview || {}
        return [
          { label: '总用户数', value: o.totalUsers || 0, unit: '人' },
          { label: '今日新增用户', value: o.todayNewUsers || 0, unit: '人' },
          { label: '总店员数', value: o.totalStaff || 0, unit: '人' },
          { label: '在职店员', value: o.activeStaff || 0, unit: '人' },
          { label: '总订单数', value: o.totalOrders || 0, unit: '单' },
          { label: '今日订单', value: o.todayOrders || 0, unit: '单' },
          { label: '区间订单', value: o.rangeOrders || 0, unit: '单' },
          { label: '待办合计', value: o.todoTotal || 0, unit: '件' },
          { label: '总充值', value: o.totalRecharge || 0, unit: '元' },
          { label: '今日充值', value: o.todayRecharge || 0, unit: '元' },
          { label: '本月充值', value: o.monthRecharge || 0, unit: '元' },
          { label: '本年充值', value: o.yearRecharge || 0, unit: '元' }
        ]
      },
      userCards () {
        const u = this.users || {}
        return [
          { label: '总用户', value: u.total || 0, unit: '人' },
          { label: '今日新增', value: u.today || 0, unit: '人' },
          { label: '本月新增', value: u.month || 0, unit: '人' },
          { label: '本年新增', value: u.year || 0, unit: '人' },
          { label: '已绑手机号', value: u.phoneBound || 0, unit: '人' },
          { label: '未绑手机号', value: u.phoneUnbound || 0, unit: '人' }
        ]
      },
      rechargeCards () {
        const r = this.recharge || {}
        return [
          { label: '充值总金额', value: r.totalAmount || 0, unit: '元' },
          { label: '今日充值金额', value: r.todayAmount || 0, unit: '元' },
          { label: '本月充值金额', value: r.monthAmount || 0, unit: '元' },
          { label: '本年充值金额', value: r.yearAmount || 0, unit: '元' },
          { label: '区间充值金额', value: r.rangeAmount || 0, unit: '元' },
          { label: '充值总笔数', value: r.totalCount || 0, unit: '笔' },
          { label: '今日充值笔数', value: r.todayCount || 0, unit: '笔' },
          { label: '区间充值笔数', value: r.rangeCount || 0, unit: '笔' }
        ]
      },
      cashOutCards () {
        const c = this.cashOut || {}
        return [
          { label: '提现待审核', value: c.pendingCount || 0, unit: '笔' },
          { label: '提现待审金额', value: c.pendingAmount || 0, unit: '元' },
          { label: '提现已通过', value: c.doneCount || 0, unit: '笔' },
          { label: '提现已通过金额', value: c.doneAmount || 0, unit: '元' },
          { label: '提现已驳回', value: c.rejectedCount || 0, unit: '笔' }
        ]
      },
      orderOverviewCards () {
        const o = this.orders || {}
        return [
          { label: '全部订单', value: o.total || 0, unit: '单' },
          { label: '今日订单', value: o.today || 0, unit: '单' },
          { label: '本月订单', value: o.month || 0, unit: '单' },
          { label: '区间订单', value: o.range || 0, unit: '单' },
          { label: '累计成交额', value: o.totalAmountYuan || 0, unit: '元' },
          { label: '今日成交额', value: o.todayAmountYuan || 0, unit: '元' },
          { label: '区间成交额', value: o.rangeAmountYuan || 0, unit: '元' },
          { label: '累计金币消耗', value: o.totalCoins || 0, unit: '币' },
          { label: '今日金币消耗', value: o.todayCoins || 0, unit: '币' },
          { label: '区间金币消耗', value: o.rangeCoins || 0, unit: '币' }
        ]
      },
      orderStatusAllCards () {
        return this.mapStatusCards(this.orders.statusAll)
      },
      orderStatusTodayCards () {
        return this.mapStatusCards(this.orders.statusToday)
      },
      orderStatusRangeCards () {
        return this.mapStatusCards(this.orders.statusRange)
      },
      orderTypeAllCards () {
        return this.mapTypeCards(this.orders.typeAll)
      },
      orderTypeTodayCards () {
        return this.mapTypeCards(this.orders.typeToday)
      },
      orderTypeRangeCards () {
        return this.mapTypeCards(this.orders.typeRange)
      },
      staffCards () {
        const s = this.staff || {}
        return [
          { label: '店员总数', value: s.total || 0, unit: '人' },
          { label: '在职', value: s.active || 0, unit: '人' },
          { label: '停用', value: s.inactive || 0, unit: '人' },
          { label: '在线', value: s.online || 0, unit: '人' },
          { label: '接单中', value: s.accepting || 0, unit: '人' },
          { label: '今日新增店员', value: s.todayNew || 0, unit: '人' },
          { label: '区间新增店员', value: s.rangeNew || 0, unit: '人' }
        ]
      },
      confessionCards () {
        const c = this.confession || {}
        return [
          { label: '表白总数', value: c.total || 0, unit: '条' },
          { label: '今日表白', value: c.today || 0, unit: '条' },
          { label: '区间表白', value: c.range || 0, unit: '条' },
          { label: '表白累计金币', value: c.totalCoins || 0, unit: '币' },
          { label: '今日表白金币', value: c.todayCoins || 0, unit: '币' }
        ]
      },
      engagementCards () {
        const e = this.engagement || {}
        return [
          { label: '收藏数', value: e.favorites || 0, unit: '次' },
          { label: '评价数', value: e.reviews || 0, unit: '条' },
          { label: '好评数', value: e.goodReviews || 0, unit: '条' },
          { label: '好评率', value: e.goodRate || '0%', unit: '' },
          { label: '聊天会话', value: e.chatSessions || 0, unit: '个' },
          { label: '访客记录', value: e.visitors || 0, unit: '次' }
        ]
      }
    },
    mounted () {
      this.loadDashboard()
    },
    methods: {
      mapStatusCards (map) {
        const src = map || {}
        return Object.keys(ORDER_STATUS_LABEL).map(key => ({
          label: ORDER_STATUS_LABEL[key],
          value: src[key] || 0
        }))
      },
      mapTypeCards (map) {
        const src = map || {}
        return Object.keys(ORDER_TYPE_LABEL).map(key => ({
          label: ORDER_TYPE_LABEL[key],
          value: src[key] || 0
        }))
      },
      goTodo (route) {
        if (!route) return
        this.$router.push({ name: route }).catch(() => {
          this.$router.push({ path: '/' + route }).catch(() => {})
        })
      },
      loadDashboard () {
        this.loading = true
        this.$http({
          url: this.$http.adornUrl('dataCenter/dashboard'),
          method: 'get',
          params: this.$http.adornParams({
            rangeType: this.rangeType
          })
        }).then(({ data }) => {
          this.loading = false
          if (data.code !== 0) {
            this.$message.error(data.msg || '加载统计失败')
            return
          }
          const d = data.data || {}
          this.startDate = d.startDate || ''
          this.endDate = d.endDate || ''
          this.overview = d.overview || {}
          this.users = d.users || {}
          this.recharge = d.recharge || {}
          this.staff = d.staff || {}
          this.orders = d.orders || {}
          this.confession = d.confession || {}
          this.engagement = d.engagement || {}
          this.cashOut = d.cashOut || {}
          this.todos = Array.isArray(d.todos) ? d.todos : []
        }).catch(() => {
          this.loading = false
          this.$message.error('加载统计失败')
        })
      }
    }
  }
</script>

<style scoped>
  .nf-data-center {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  /* 标题整行，筛选单独一行 */
  .nf-data-center__top {
    display: flex;
    flex-direction: column;
    gap: 12px;
    margin-bottom: 12px;
  }

  .nf-data-center__hero {
    width: 100%;
    margin-bottom: 0;
    padding-bottom: 20px;
  }

  .nf-data-center__hero .nf-page-badge {
    margin-bottom: 10px;
  }

  .nf-data-center__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-data-center__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-data-center__filter {
    width: 100%;
    margin-bottom: 0;
  }

  .nf-data-center__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
  }

  .nf-data-center__filter-body .el-button {
    margin-left: auto;
  }

  .nf-data-center__range-text {
    font-size: 12px;
    color: #909399;
  }

  /* KPI 四列 */
  .nf-data-center__kpi {
    margin-bottom: 12px;
  }

  .nf-kpi-card {
    display: flex;
    align-items: center;
    gap: 14px;
    padding: 16px;
    background: #fff;
    border: 1px solid #e8eaed;
    border-radius: 8px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
    min-height: 88px;
    box-sizing: border-box;
  }

  .nf-kpi-card__icon {
    flex-shrink: 0;
    width: 44px;
    height: 44px;
    display: flex;
    align-items: center;
    justify-content: center;
    background: #efebff;
    border-radius: 10px;
    color: #7a59ff;
    font-size: 20px;
  }

  .nf-kpi-card__label {
    font-size: 13px;
    color: #909399;
    margin-bottom: 6px;
    line-height: 1.3;
  }

  .nf-kpi-card__value {
    color: #7a59ff;
    line-height: 1.2;
  }

  .nf-kpi-card__value span {
    font-size: 24px;
    font-weight: 600;
    margin-right: 2px;
  }

  .nf-kpi-card__value em {
    font-style: normal;
    font-size: 13px;
    font-weight: 400;
  }

  /* 双列明细 */
  .nf-data-center__dual {
    display: grid;
    grid-template-columns: 1fr 1fr;
    gap: 12px;
    margin-bottom: 12px;
  }

  .nf-detail-card {
    background: #fff;
    border: 1px solid #e8eaed;
    border-radius: 8px;
    padding: 16px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-detail-card__head {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;
    font-size: 15px;
    font-weight: 600;
    color: #1a2433;
  }

  .nf-detail-card__head i {
    color: #7a59ff;
    font-size: 16px;
  }

  .nf-detail-card__sub {
    font-size: 12px;
    font-weight: 400;
    color: #909399;
    margin-left: auto;
  }

  .nf-stat-grid {
    display: grid;
    grid-template-columns: repeat(2, 1fr);
    gap: 10px;
  }

  .nf-stat-tile {
    padding: 14px 12px;
    background: #f7f8fa;
    border: 1px solid #e8eaed;
    border-radius: 8px;
    box-sizing: border-box;
    transition: border-color 180ms ease;
  }

  .nf-stat-tile--todo {
    cursor: pointer;
  }

  .nf-stat-tile--todo:hover {
    border-color: #7a59ff;
  }

  .nf-stat-tile__label {
    font-size: 13px;
    color: #303133;
    margin-bottom: 8px;
    line-height: 1.3;
  }

  .nf-stat-tile__value {
    color: #7a59ff;
    line-height: 1.2;
  }

  .nf-stat-tile__value span {
    font-size: 20px;
    font-weight: 600;
    margin-right: 2px;
  }

  .nf-stat-tile__value em {
    font-style: normal;
    font-size: 12px;
    font-weight: 400;
  }

  .nf-stat-tile__value--warn {
    color: #e6a23c;
  }

  /* tabs 区 */
  .nf-data-center__tabs {
    margin-bottom: 0 !important;
  }

  .nf-data-center__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
  }

  .nf-section-title {
    margin: 16px 0 10px;
    font-size: 14px;
    font-weight: 600;
    color: #303133;
  }

  .nf-section-title:first-child {
    margin-top: 0;
  }

  .nf-data-center__tab-body .el-row {
    margin-bottom: 4px;
  }

  .nf-data-center__tab-body .el-col {
    margin-bottom: 10px;
  }

  /* 入场动效 */
  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 1200px) {
    .nf-data-center__dual {
      grid-template-columns: 1fr;
    }
  }

  @media (max-width: 768px) {
    .nf-data-center {
      padding: 12px;
    }

    .nf-data-center__filter-body .el-button {
      margin-left: 0;
    }

    .nf-stat-grid {
      grid-template-columns: 1fr;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-card-hover,
    .nf-number-pop {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
