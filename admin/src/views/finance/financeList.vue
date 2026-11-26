<template>
  <div class="nf-finance-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">财务中心</span>
      <h2 class="nf-finance-page__title">财务中心</h2>
      <p class="nf-finance-page__desc">管理提现审核、充值记录与财务统计 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <!-- 提现管理筛选 -->
    <div v-show="activeName === 'first'" class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-finance-page__filter-body">
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">支付宝号</span>
          <div class="nf-finance-page__search-wrap">
            <el-input class="nf-finance-page__filter-input nf-finance-page__filter-input--md"
              @keydown.enter.native="phoneSelect" placeholder="请输入支付宝号查询"
              v-model="zhifubao"></el-input>
            <span class="nf-finance-page__search-icon" @click="phoneSelect">
              <icon-svg name="shousuo" class="site-sidebar__menu-icon"></icon-svg>
            </span>
          </div>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">支付宝名称</span>
          <div class="nf-finance-page__search-wrap">
            <el-input class="nf-finance-page__filter-input nf-finance-page__filter-input--md"
              @keydown.enter.native="phoneSelect" placeholder="请输入支付宝号名称"
              v-model="zhifubaoName"></el-input>
            <span class="nf-finance-page__search-icon" @click="phoneSelect">
              <icon-svg name="shousuo" class="site-sidebar__menu-icon"></icon-svg>
            </span>
          </div>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">提现方式</span>
          <el-select v-model="classify" placeholder="请选择提现方式"
            class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @change="phoneSelect(classify)">
            <el-option v-for="item in classifyList" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">提现来源</span>
          <el-select v-model="withdrawSource" placeholder="请选择来源"
            class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @change="phoneSelect">
            <el-option v-for="item in withdrawSourceList" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">Soulmate店员编号</span>
          <el-input class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @keydown.enter.native="phoneSelect" clearable placeholder="如 S20001" v-model="staffNo"></el-input>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">状态</span>
          <el-select v-model="state1" placeholder="请选择状态"
            class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @change="phoneSelect(state)">
            <el-option v-for="item in states1" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">开始时间</span>
          <el-date-picker class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            v-model="startTime" align="right" type="datetime" format="yyyy-MM-dd"
            value-format="yyyy-MM-dd" placeholder="选择开始时间">
          </el-date-picker>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">截止时间</span>
          <el-date-picker class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            v-model="endTime" align="right" type="datetime" format="yyyy-MM-dd"
            value-format="yyyy-MM-dd" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div class="nf-finance-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="phoneSelect">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans2">重置</el-button>
          <el-button size="mini" type="warning" icon="document" @click="exportBtn">导出Excel</el-button>
          <el-button size="mini" type="primary" icon="document" @click="transferClcik()"
            :disabled="checkBoxData.length <= 0 || !isAuth('financeList:transfer')">批量转账</el-button>
          <el-button size="mini" type="primary" icon="document" @click="transferClcikXx()"
            :disabled="checkBoxData.length <= 0 || !isAuth('financeList:transfer')">批量线下转账</el-button>
        </div>
      </div>
    </div>

    <!-- 提现统计筛选 -->
    <div v-show="activeName === 'third'" class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-s-data"></i>
        <span>统计筛选</span>
      </div>
      <div class="nf-filter-card__body nf-finance-page__filter-body nf-finance-page__filter-body--compact">
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">查询维度</span>
          <el-select v-model="flag" class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @change="animeDat2">
            <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">日期</span>
          <el-date-picker class="nf-finance-page__filter-input nf-finance-page__filter-input--md"
            v-model="info1.stockDate1" align="right" type="date" format="yyyy-MM-dd"
            value-format="yyyy-MM-dd" placeholder="选择开始时间" @change="animeSelect2">
          </el-date-picker>
        </div>
      </div>
    </div>

    <!-- 充值统计筛选 -->
    <div v-show="activeName === 'sixth'" class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-s-data"></i>
        <span>统计筛选</span>
      </div>
      <div class="nf-filter-card__body nf-finance-page__filter-body nf-finance-page__filter-body--compact">
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">查询维度</span>
          <el-select v-model="flag" class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @change="animeDat3">
            <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">日期</span>
          <el-date-picker class="nf-finance-page__filter-input nf-finance-page__filter-input--md"
            v-model="info1.stockDate1" align="right" type="date" format="yyyy-MM-dd"
            value-format="yyyy-MM-dd" placeholder="选择开始时间" @change="animeSelect3">
          </el-date-picker>
        </div>
      </div>
    </div>

    <!-- 充值记录筛选 -->
    <div v-show="activeName === 'fourth'" class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-finance-page__filter-body nf-finance-page__filter-body--compact">
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">状态</span>
          <el-select v-model="state" placeholder="请选择状态"
            class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            @change="selectTrigger(state)">
            <el-option v-for="item in states" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">开始时间</span>
          <el-date-picker class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            v-model="startTime" align="right" type="date" format="yyyy-MM-dd"
            value-format="yyyy-MM-dd" placeholder="选择开始时间">
          </el-date-picker>
        </div>
        <div class="nf-finance-page__filter-field">
          <span class="nf-finance-page__filter-label">截止时间</span>
          <el-date-picker class="nf-finance-page__filter-input nf-finance-page__filter-input--sm"
            v-model="endTime" align="right" type="date" format="yyyy-MM-dd"
            value-format="yyyy-MM-dd" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div class="nf-finance-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="timeDate">查询</el-button>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-list-tabs nf-finance-page__tabs">
      <el-tab-pane label="提现管理" name="first">
        <div class="nf-table-card nf-finance-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <div class="nf-finance-page__hints">
            <p class="nf-finance-page__hint is-danger">* 线下转账提示：支付宝线下转账成功 核对状态后点击线下转账 请一定注意如果线下转账了 不要再点击转账 否则造成损失自己承担</p>
            <p class="nf-finance-page__hint is-warning">* 转账金额以「实际到账」为准（提现金额 − 手续费）。请勿按钱包扣除金额打款。</p>
          </div>
          <el-table @selection-change="changeFun" v-loading="tableDataLoading" :data="tableData"
            class="nf-finance-table">
            <el-table-column type="selection">
            </el-table-column>
            <el-table-column fixed prop="id" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="zhifubao" label="支付宝账号" width="150">
              <template slot-scope="scope">
                <span class="nf-finance-page__link"
                  @click="updates(scope.row)">{{scope.row.zhifubao ? scope.row.zhifubao : '暂无'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="zhifubaoName" label="支付宝名称" width="100">
              <template slot-scope="scope">
                <span>{{scope.row.zhifubaoName ? scope.row.zhifubaoName : '暂无'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="cardFront" label="收款二维码" width="150">
              <template slot-scope="scope">
                <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                  暂无图片
                </div>
                <div v-if="scope.row.wxImg" class="nf-finance-page__img-list">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img class="nf-finance-page__thumb" :src="scope.row.wxImg" alt="" slot="reference">
                    <img class="nf-finance-page__thumb-preview" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="withdrawSourceText" label="提现来源" width="120">
            </el-table-column>
            <el-table-column prop="classify" label="提现方式" width="100">
              <template slot-scope="scope">
                <span v-if="scope.row.classify == 1">支付宝</span>
                <span v-else-if="scope.row.classify == 2">微信小程序</span>
                <span v-else-if="scope.row.classify == 3">微信公众号</span>
                <span v-else>暂无</span>
              </template>
            </el-table-column>
            <el-table-column label="钱包扣除" width="100">
              <template slot-scope="scope">
                <span>{{ formatWithdrawDeduct(scope.row) }}</span>
              </template>
            </el-table-column>
            <el-table-column label="手续费" width="90">
              <template slot-scope="scope">
                <span>{{ formatWithdrawFee(scope.row) }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="money" label="实际到账" width="100">
            </el-table-column>
            <el-table-column prop="state" label="状态" width="100">
              <template slot-scope="scope">
                <span class="nf-finance-page__link" v-if="scope.row.state == 0">待转账</span>
                <span v-if="scope.row.state == 1">已转账</span>
                <span v-if="scope.row.state == -1">已拒绝</span>
              </template>
            </el-table-column>
            <el-table-column prop="refund" label="拒绝原因" width="220">
            </el-table-column>
            <el-table-column prop="createAt" label="申请时间" width="170">
            </el-table-column>
            <el-table-column prop="outAt" label="转账/拒绝时间" width="180">
            </el-table-column>
            <el-table-column prop="orderNumber" label="转账订单号" width="150">
            </el-table-column>
            <el-table-column fixed="right" label="操作" width="150">
              <template slot-scope="scope">
                <el-button size="mini" type="primary"
                  :disabled="!isAuth('financeList:transfer') || scope.row.state != 0"
                  @click="batch(scope.row)">转账
                </el-button>
                <el-button size="mini" type="primary"
                  :disabled="!isAuth('financeList:refund') || scope.row.state != 0"
                  @click="refund(scope.row)">拒绝
                </el-button>
                <el-button size="mini" type="primary"
                  :disabled="!isAuth('financeList:transfer') || scope.row.state != 0"
                  @click="batchXx(scope.row)" class="nf-finance-page__action-btn">线下转账
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-finance-page__pagination">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
              layout="total,sizes, prev, pager, next,jumper" :total="totalnum">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="提现统计" name="third">
        <div class="nf-table-card nf-finance-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <div class="nf-stat-grid nf-finance-page__stat-grid">
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">累计提现金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{withdrawData.sumMoney}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">提现次数</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{withdrawData.countMoney}}</span><em>笔</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">待转账次数</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{withdrawData.stayMoney}}</span><em>笔</em>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="充值统计" name="sixth">
        <div class="nf-table-card nf-finance-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <div class="nf-stat-grid nf-finance-page__stat-grid">
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">充值总金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.sumMoney ? rechgeData.sumMoney : 0}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">小程序充值金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.weiXinXCXMoney ? rechgeData.weiXinXCXMoney : 0}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">APP充值金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.appMoney ? rechgeData.appMoney : 0}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">微信充值金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.weiXinMoney ? rechgeData.weiXinMoney : 0}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">支付宝充值金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.zhiFuBaoMoney ? rechgeData.zhiFuBaoMoney : 0}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">系统充值</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.xiTongMoney ? rechgeData.xiTongMoney : 0}}</span><em>元</em>
              </div>
            </div>
            <div class="nf-stat-tile nf-card-hover">
              <div class="nf-stat-tile__label">退款金额</div>
              <div class="nf-stat-tile__value nf-number-pop">
                <span>{{rechgeData.refundMoney ? rechgeData.refundMoney : 0}}</span><em>元</em>
              </div>
            </div>
          </div>
        </div>
      </el-tab-pane>
      <el-tab-pane label="充值记录" name="fourth">
        <div class="nf-table-card nf-finance-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <el-table v-loading="tableDataLoading" :data="rechargeData.list" class="nf-finance-table">
            <el-table-column fixed prop="id" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="userName" label="用户名称">
              <template slot-scope="scope">
                <span class="nf-finance-page__link"
                  @click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : 'null'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="orderId" label="充值订单号" width="250">
            </el-table-column>
            <el-table-column prop="money" label="充值金额(元)" width="110">
            </el-table-column>
            <el-table-column prop="coins" label="到账金币" width="100">
            </el-table-column>
            <el-table-column label="支付方式" width="120">
              <template slot-scope="scope">
                <span class="nf-finance-page__link" v-if="scope.row.classify == 1">app微信</span>
                <span class="nf-finance-page__link" v-else-if="scope.row.classify == 2">微信公众号</span>
                <span class="nf-finance-page__link" v-else-if="scope.row.classify == 3">微信小程序</span>
                <span class="nf-finance-page__link" v-else-if="scope.row.classify == 4">支付宝</span>
                <span class="nf-finance-page__link" v-else>暂无</span>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="120">
              <template slot-scope="scope">
                <span class="nf-finance-page__link" v-if="scope.row.state == 0">待充值</span>
                <span class="nf-finance-page__link" v-if="scope.row.state == 1">充值成功</span>
                <span class="nf-finance-page__link" v-if="scope.row.state == 2">充值失败</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="170">
            </el-table-column>
            <el-table-column prop="payTime" label="支付时间" width="170">
            </el-table-column>
          </el-table>
          <div class="nf-finance-page__pagination">
            <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
              :page-sizes="[5, 10, 15]" :page-size="limit" :current-page="page"
              layout="total,sizes, prev, pager, next,jumper" :total="rechargeData.totalCount">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 拒绝弹框 -->
    <el-dialog title="拒绝" :visible.sync="dialogFormVisible" center class="nf-finance-dialog">
      <el-form :model="form">
        <el-form-item label="拒绝原因：" :label-width="formLabelWidth">
          <el-input v-model="form.content" type="textarea" rows="4" placeholder="请输入拒绝原因"
            style="width:65%;"></el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="refundNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    fetchAdminRechargeRecords,
    RECHARGE_STATE_OPTIONS,
    WITHDRAW_SOURCE_OPTIONS,
    resolveWithdrawCashType,
    formatWithdrawSource,
    formatWithdrawDeduct,
    formatWithdrawFee
  } from '@/api/soulmate/wallet'
  import { fetchUserList } from '@/api/soulmate/user'

  export default {
    data () {
      return {
        page: 1,
        limit: 10,
        balance: -1,
        zhifubao: '',
        tkstatus: -1,
        state: -1,
        states: RECHARGE_STATE_OPTIONS,
        withdrawSource: '',
        withdrawSourceList: WITHDRAW_SOURCE_OPTIONS,
        staffNo: '',
        staffUserId: '',
        staffUserIds: {},
        cashType: null,
        state1: '',
        states1: [
          {
            label: '全部',
            value: ''
          },

          {
            label: '待提现',
            value: 0
          },
          {
            label: '提现成功',
            value: 1
          },
          {
            label: '拒绝提现',
            value: -1
          }
        ],
        classify: '',
        classifyList: [
          {
            label: '全部',
            value: ''
          },
          {
            label: '支付宝',
            value: 1
          },
          {
            label: '微信',
            value: 2
          }
        ],
        zhifubaoName: '',
        content: '',
        startTime: '',
        endTime: '',
        cashId: '',
        type: -1,
        totalnum: 0,
        totalnum2: 0,
        sqxTotal: '',
        userTotal: '',
        taunTotal: '',
        relationId: '',
        sumMoneyByTime: '',
        money: '',
        activeName: 'first',
        formLabelWidth: '200px',
        dialogFormVisible: false,
        dialogFormVisible1: false,
        dialogFormVisible2: false,
        tableDataLoading: false,
        tableData: [],
        rechargeData: {},
        rechgeData: {},
        withdrawData: {},
        depositData: [],
        MoneyData: {},
        checkBoxData: [], // 多选框选择的值
        flag: 1,
        form: {
          cashId: '',
          content: ''
        },
        form2: {
          id: '',
          money: '',
          createTime: ''
        },
        info: {
          stockDate: this.getNowTime() // 日期
        },
        info1: {
          stockDate1: this.getNowTime1() // 日期
        },
        info2: {
          stockDate2: this.getNowTime2() // 日期
        },
        flags: [{
          value: 1,
          label: '按天查询'
        }, {
          value: 2,
          label: '按月查询'
        }, {
          value: 3,
          label: '按年查询'
        }]
      }
    },
    methods: {
      formatWithdrawDeduct,
      formatWithdrawFee,
      // 会员详情跳转
      updates (row) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: row.userId
          }
        })
      },
      // 批量转账
      transferClcik (id) {
        var ids = id ? [id] : this.checkBoxData.map(item => {
          return item.id
        })
        for (var i in ids) {
          this.$http({
            url: this.$http.adornUrl(`cash/alipay/${ids[i]}`),
            method: 'post',
            data: this.$http.adornData({})
          }).then(({
          data
        }) => {
            if (data.code == 0) {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: data.msg,
                type: 'warning'
              })
              return
            }
            if (data.code == 9999) {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: data.msg,
                type: 'error'
              })
            }
          })
        }
      },
      // 批量线下转账
      transferClcikXx (id) {
        var ids = id ? [id] : this.checkBoxData.map(item => {
          return item.id
        })
        console.log('ids', ids)
        this.$confirm(`确定批量线下转账?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('cash/outCash'),
            method: 'post',
            params: this.$http.adornParams({
              'cashOutIds': ids.toString()
            })
          }).then(({
          data
        }) => {
            if (data.code == 0) {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: '操作成功',
                type: 'warning'
              })
              this.dataSelect()
            } else {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: data.msg,
                type: 'error'
              })
            }
          })
        })
      },
      // 多选
      changeFun (val) {
        this.checkBoxData = val
      },
      // 转账
      batch (row) {
        if (row.state == 1) {
          this.$message({
            message: '已转账，请勿重复操作！',
            type: 'error',
            duration: 1500
          })
          return
        }
        this.$confirm(`确认转账实际到账金额 ¥${row.money}？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`cash/alipay/${row.id}`),
            method: 'post',
            data: this.$http.adornData({})
          }).then(({
          data
        }) => {
            if (data.code == 0) {
              this.$message({
                message: data.msg,
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
              return
            }
            if (data.code == 9999) {
              this.$message({
                message: data.msg,
                type: 'error',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
              return
            }
            if (data.code == 500) {
              this.$message({
                message: data.msg,
                type: 'error',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            }
          })
        })
      },
      // 拒绝
      refund (row) {
        if (row.state == -1) {
          this.$message({
            message: '已拒绝，请勿重复操作！',
            type: 'error',
            duration: 1500
          })
        } else {
          this.dialogFormVisible = true
          this.form.cashId = row.id
        }
      },
      // 拒绝操作
      refundNoticeTo () {
        if (this.form.content == '') {
          this.$message({
            message: '请输入拒绝原因',
            type: 'error',
            duration: 1500
          })
          return
        }
        this.$http({
          url: this.$http.adornUrl(`cash/refund/${this.form.cashId}/${this.form.content}`),
          method: 'post',
          data: this.$http.adornData({})
        }).then(({
        data
      }) => {
          if (data.code == 0) {
            this.dialogFormVisible = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.form.content = ''
                this.dataSelect()
              }
            })
            return
          }
          if (data.code == 500) {
            this.dialogFormVisible = false
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {
                this.form.content = ''
                this.dataSelect()
              }
            })
            return
          }
          if (data.code == -100) {
            this.dialogFormVisible = false
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {
                this.form.content = ''
                this.dataSelect()
              }
            })
          }
        })
      },
      timeDate () {
        this.rechargeSelect()
      },
      // 日期选择
      animeDat (value) {
        let vanumber = value
        if (vanumber === 1) {
          this.flag = 1
          this.incomeSelect()
        }
        if (vanumber === 2) {
          this.flag = 2
          this.incomeSelect()
        }
        if (vanumber === 3) {
          this.flag = 3
          this.incomeSelect()
        }
      },
      // 日期选择2
      animeDat2 (value) {
        let vanumber = value
        if (vanumber === 1) {
          this.flag = 1
          this.withdrawSelect()
        }
        if (vanumber === 2) {
          this.flag = 2
          this.withdrawSelect()
        }
        if (vanumber === 3) {
          this.flag = 3
          this.withdrawSelect()
        }
      },
      // 日期选择3
      animeDat3 (value) {
        let vanumber = value
        if (vanumber === 1) {
          this.flag = 1
          this.rechSelect()
        }
        if (vanumber === 2) {
          this.flag = 2
          this.rechSelect()
        }
        if (vanumber === 3) {
          this.flag = 3
          this.rechSelect()
        }
      },
      animeSelect () {
        this.incomeSelect()
      },
      animeSelect2 () {
        this.withdrawSelect()
      },
      animeSelect3 () {
        this.rechSelect()
      },
      // 处理默认选中当前日期
      getNowTime1 () {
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
      getNowTime2 () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() // 得到月份
        var date = now.getDate() // 得到日期
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      // 处理默认选中当前日期
      getNowTime () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() - now.getMonth() // 得到月份
        var date = now.getDate() - now.getDate() + 1 // 得到日期
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      handleSizeChange (val) {
        this.limit = val
        this.dataSelect()
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      handleSizeChange1 (val) {
        this.limit = val
        this.rechargeSelect()
      },
      handleCurrentChange1 (val) {
        this.page = val
        this.rechargeSelect()
      },
      handleClick (tab, event) {
        if (tab._props.label == '提现管理') {
          this.page = 1
          this.limit = 10
          this.dataSelect()
        }
        if (tab._props.label == '收入统计') {
          this.flag = 1
          this.incomeSelect()
        }
        if (tab._props.label == '充值统计') {
          this.flag = 1
          this.rechSelect()
        }
        if (tab._props.label == '提现统计') {
          this.flag = 1
          this.withdrawSelect()
        }
        if (tab._props.label == '充值记录') {
          this.page = 1
          this.limit = 10
          this.rechargeSelect()
        }
      },
      // 查询
      phoneSelect () {
        this.page = 1
        this.dataSelect()
      },
      // 重置
      cleans2 () {
        this.zhifubao = ''
        this.zhifubaoName = ''
        this.state1 = ''
        this.classify = ''
        this.withdrawSource = ''
        this.staffNo = ''
        this.staffUserId = ''
        this.page = 1
        this.dataSelect()
      },
      loadStaffUserIds () {
        if (Object.keys(this.staffUserIds).length > 0) {
          return Promise.resolve(this.staffUserIds)
        }
        return fetchUserList({ page: 1, limit: 500 }).then((data) => {
          var map = {}
          ;(data.list || []).forEach(function (row) {
            if (row.staffNo) {
              map[String(row.userId)] = row.staffNo
            }
          })
          this.staffUserIds = map
          return map
        }).catch(() => {
          this.staffUserIds = {}
          return {}
        })
      },
      isStaffWithdrawRow (row) {
        if (this.staffUserId && String(row.userId) === String(this.staffUserId)) {
          return true
        }
        return !!this.staffUserIds[String(row.userId)]
      },
      resolveStaffUserId () {
        if (!this.staffNo) {
          this.staffUserId = ''
          return Promise.resolve('')
        }
        return fetchUserList({ page: 1, limit: 20, phone: this.staffNo }).then((data) => {
          var list = (data && data.list) ? data.list : []
          var matched = list.find(function (row) {
            return row.staffNo === this.staffNo
          }.bind(this))
          this.staffUserId = matched ? String(matched.userId) : ''
          if (!this.staffUserId) {
            this.$message.warning('未找到该 Soulmate 店员编号')
          }
          return this.staffUserId
        }).catch(() => {
          this.staffUserId = ''
          return ''
        })
      },
      markWithdrawRows (list) {
        var self = this
        return (list || []).map(function (row) {
          var isStaff = self.isStaffWithdrawRow(row)
          return Object.assign({}, row, {
            withdrawSourceText: formatWithdrawSource(row.cashType, isStaff)
          })
        })
      },
      dataSelect () {
        var self = this
        this.tableDataLoading = true
        this.cashType = resolveWithdrawCashType(this.withdrawSource)
        var endTime = this.endTime
        if (this.endTime != '') {
          endTime = this.endTime + ' 23:59:59'
        }
        this.resolveStaffUserId().then(function () {
          var loaders = [Promise.resolve()]
          if (self.withdrawSource === 'shop' || self.staffNo) {
            loaders.push(self.loadStaffUserIds())
          }
          return Promise.all(loaders)
        }).then(function () {
          return self.$http({
            url: self.$http.adornUrl('cash/selectPayDetails'),
            method: 'get',
            params: self.$http.adornParams({
              page: self.page,
              limit: self.limit,
              zhifubaoName: self.zhifubaoName,
              zhifubao: self.zhifubao,
              userId: self.staffUserId || undefined,
              classify: self.classify,
              state: self.state1,
              cashType: self.cashType,
              startTime: self.startTime,
              endTime: endTime
            })
          })
        }).then(function (res) {
          var returnData = res.data.data || {}
          var list = self.markWithdrawRows(returnData.list || [])
          if (self.withdrawSource === 'shop') {
            list = list.filter(function (row) {
              return self.isStaffWithdrawRow(row)
            })
          } else if (self.withdrawSource === 'user') {
            list = list.filter(function (row) {
              return !self.isStaffWithdrawRow(row)
            })
          }
          self.tableData = list
          self.totalnum = returnData.totalCount || list.length
        }).catch(function (err) {
          self.$message.error((err && err.message) || '加载提现列表失败')
          self.tableData = []
          self.totalnum = 0
        }).finally(function () {
          self.tableDataLoading = false
        })
      },
      // 收入统计
      incomeSelect () {
        this.$http({
          url: this.$http.adornUrl('statistical/statisticsIncomeMoney'),
          method: 'get',
          params: this.$http.adornParams({
            'time': this.info1.stockDate1,
            'flag': this.flag
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            let returnData = data.data
            this.MoneyData = returnData
          }
        })
      },
      // 充值统计
      rechSelect () {
        this.$http({
          url: this.$http.adornUrl('cash/payMoney'),
          method: 'get',
          params: this.$http.adornParams({
            'time': this.info1.stockDate1,
            'flag': this.flag
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            let returnData = data.data
            this.rechgeData = returnData
          }
        })
      },
      // 提现统计
      withdrawSelect () {
        this.$http({
          url: this.$http.adornUrl('cash/statisticsCashMoney'),
          method: 'get',
          params: this.$http.adornParams({
            'time': this.info1.stockDate1,
            'flag': this.flag
          })
        }).then(({
          data
        }) => {
          let returnData = data.data
          this.withdrawData = returnData
        })
      },
      selectTrigger () {
        this.rechargeSelect()
      },
      // 获取 wallet 充值记录
      rechargeSelect () {
        if (this.endTime == '') {
          this.endTime = this.info2.stockDate2
        }
        if (this.startTime == '') {
          this.startTime = this.info.stockDate
        }
        this.tableDataLoading = true
        fetchAdminRechargeRecords({
          page: this.page,
          limit: this.limit,
          state: this.state,
          startTime: this.startTime,
          endTime: this.endTime
        }).then((data) => {
          this.rechargeData = data || { list: [], totalCount: 0 }
          this.totalnum2 = this.rechargeData.totalCount
        }).catch((err) => {
          this.$message.error(err.message || '加载充值记录失败')
          this.rechargeData = { list: [], totalCount: 0 }
          this.totalnum2 = 0
        }).finally(() => {
          this.tableDataLoading = false
        })
      },
      // 线下转账
      batchXx (row) {
        if (row.state == 1) {
          this.$message({
            message: '已转账，请勿重复操作！',
            type: 'error',
            duration: 1500
          })
          return
        }
        this.$confirm(`确认线下转账实际到账金额 ¥${row.money}？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('cash/outCash'),
            method: 'post',
            params: this.$http.adornParams({
              'cashOutIds': row.id
            })
          }).then(({
          data
        }) => {
            if (data.code == 0) {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: '操作成功',
                type: 'warning'
              })
              this.dataSelect()
            } else {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: data.msg,
                type: 'error'
              })
            }
          })
        })
      },
      // 导出
      exportBtn () {
        var endTime = this.endTime
        if (this.endTime != '') {
          endTime = this.endTime + ' 23:59:59'
        }
        this.$http({
          url: this.$http.adornUrl('cash/excelPayDetails'),
          method: 'get',
          responseType: 'blob',
          params: this.$http.adornParams({
            'zhifubaoName': this.zhifubaoName,
            'zhifubao': this.zhifubao,
            'classify': this.classify,
            'state': this.state1,
            'cashType': this.cashType,
            'startTime': this.startTime,
            'endTime': endTime
          })
        }).then(({
          data
        }) => {
          let blob = new Blob([data], {
            type: 'application/vnd.ms-excel,application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
          })
          if (window.navigator.msSaveOrOpenBlob) {
            navigator.msSaveBlob(blob)
          } else {
            let url = window.URL.createObjectURL(blob)
            let elink = document.createElement('a')
            elink.download = '财务列表.xlsx'
            elink.style.display = 'none'
            elink.href = url
            document.body.appendChild(elink)
            elink.click()
            document.body.removeChild(elink)
          }
        })
      }
    },
    mounted () {
      this.dataSelect()
    }
  }
</script>

<style scoped>
  .nf-finance-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-finance-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-finance-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-finance-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-finance-page__filter-body--compact {
    gap: 12px;
  }

  .nf-finance-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-finance-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-finance-page__filter-input {
    width: 150px;
  }

  .nf-finance-page__filter-input--sm {
    width: 130px;
  }

  .nf-finance-page__filter-input--md {
    width: 180px;
  }

  .nf-finance-page__search-wrap {
    position: relative;
    display: inline-flex;
    align-items: center;
  }

  .nf-finance-page__search-wrap .el-input {
    width: 100%;
  }

  .nf-finance-page__search-icon {
    position: absolute;
    right: 10px;
    top: 50%;
    transform: translateY(-50%);
    cursor: pointer;
    display: flex;
    align-items: center;
    color: #909399;
    transition: color 180ms ease;
  }

  .nf-finance-page__search-icon:hover {
    color: #7a59ff;
  }

  .nf-finance-page__filter-actions {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 8px;
  }

  .nf-finance-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-finance-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-finance-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-finance-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-finance-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-finance-page__tabs >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-finance-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-finance-page__hints {
    margin-bottom: 12px;
  }

  .nf-finance-page__hint {
    margin: 0 0 6px;
    font-size: 12px;
    line-height: 1.5;
  }

  .nf-finance-page__hint:last-child {
    margin-bottom: 0;
  }

  .nf-finance-page__hint.is-danger {
    color: #f56c6c;
  }

  .nf-finance-page__hint.is-warning {
    color: #e6a23c;
  }

  .nf-finance-table {
    width: 100%;
  }

  .nf-finance-table::before {
    display: none;
  }

  .nf-finance-page__tab-body .el-table td,
  .nf-finance-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-finance-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-finance-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-finance-page__link {
    color: #7a59ff;
    cursor: pointer;
    transition: color 180ms ease;
  }

  .nf-finance-page__link:hover {
    color: #5126ff;
  }

  .nf-finance-page__img-list {
    display: flex;
    flex-wrap: wrap;
  }

  .nf-finance-page__thumb {
    width: 50px;
    height: 50px;
    border-radius: 6px;
    object-fit: cover;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-finance-page__thumb-preview {
    width: 200px;
    height: 200px;
    border-radius: 8px;
    object-fit: cover;
  }

  .nf-finance-page__tab-body .el-table tr:hover .nf-finance-page__thumb {
    transform: scale(1.04);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.15);
  }

  .nf-finance-page__tab-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-finance-page__tab-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-finance-page__action-btn {
    margin: 5px 0 0;
  }

  .nf-finance-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-finance-page__stat-grid {
    display: grid;
    grid-template-columns: repeat(4, 1fr);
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

  .nf-finance-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-finance-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-finance-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-finance-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 1200px) {
    .nf-finance-page__stat-grid {
      grid-template-columns: repeat(2, 1fr);
    }
  }

  @media (max-width: 768px) {
    .nf-finance-page {
      padding: 12px;
    }

    .nf-finance-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-finance-page__filter-input,
    .nf-finance-page__filter-input--sm,
    .nf-finance-page__filter-input--md {
      width: 100%;
    }

    .nf-finance-page__stat-grid {
      grid-template-columns: 1fr;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-finance-page__filter-actions .el-button--mini,
    .nf-finance-page__thumb,
    .nf-finance-page__tab-body .el-button--mini,
    .nf-finance-page__link,
    .nf-finance-page__search-icon {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
