<template>
  <div class="nf-top-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">店员排行</span>
      <h2 class="nf-top-page__title">Soulmate 店员排行榜</h2>
      <p class="nf-top-page__desc">查看 Soulmate 店员人气榜单 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-s-data"></i>
        <span>筛选查询</span>
      </div>
      <div v-show="activeName === 'soulmateRank'" class="nf-filter-card__body nf-top-page__filter-body">
        <div class="nf-top-page__filter-field">
          <span class="nf-top-page__filter-label">榜单类型</span>
          <el-select v-model="staffRankType" class="nf-top-page__filter-input nf-top-page__filter-input--sm"
            @change="loadStaffRank">
            <el-option v-for="item in staffRankTypeOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-top-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="loadStaffRank">刷新</el-button>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-list-tabs nf-top-page__tabs">
      <el-tab-pane label="Soulmate店员排行榜" name="soulmateRank">
        <div class="nf-table-card nf-top-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <el-table v-loading="staffRankLoading" :data="staffRankData" class="nf-top-table">
            <el-table-column prop="rank" label="名次" width="80">
              <template slot-scope="scope">
                <span :class="['nf-top-page__rank', { 'is-top': scope.row.rank <= 3 }]">
                  {{ scope.row.rank }}
                </span>
              </template>
            </el-table-column>
            <el-table-column prop="id" label="店员编号" width="120"></el-table-column>
            <el-table-column prop="name" label="展示名" min-width="140"></el-table-column>
            <el-table-column prop="avatar" label="头像" width="100">
              <template slot-scope="scope">
                <div v-if="scope.row.avatar" class="nf-top-page__avatar-wrap">
                  <img :src="scope.row.avatar" class="nf-top-page__avatar" />
                </div>
                <span v-else class="nf-top-page__avatar-empty">-</span>
              </template>
            </el-table-column>
          </el-table>
          <p v-if="!staffRankLoading && staffRankData.length === 0" class="nf-top-page__empty">
            暂无排行数据，请确认已有审核通过的店员。
          </p>
        </div>
      </el-tab-pane>
      
      <el-tab-pane v-if="false" label="团长收益排行榜" name="first">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="团长昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="总收益">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="会长收益排行榜" name="huizhang">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="会长昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="总收益">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="陪玩收益排行榜" name="peiwan">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="总收益">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="打赏排行版" name="dashang">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="打赏金币">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="消费排行榜" name="xiafei">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="消费金币">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="充值排行榜" name="chongzhi">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="充值金币">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="钱包排行榜" name="qianbao">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="钱包金币">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="订单排行榜" name="dingdan">
        <div style="display: inline-block;" v-if="type != 8">
          <div style="display: inline-block;">
            <span>时间类型：</span>
            <el-select v-model="flag" style="width:150px;margin-left: 10px;" @change="orderfenxi">
              <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
              </el-option>
            </el-select>&nbsp;&nbsp;&nbsp;
            <el-date-picker style="width: 300px;margin-left: 10px;" v-model="info.stockDate" align="right"
              type="date" format="yyyy-MM-dd" value-format="yyyy-MM-dd" placeholder="选择开始时间"
              @change="animeOrder">
            </el-date-picker>
          </div>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style='margin-left:15px;' size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="订单量">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="老板排行榜" name="laoban">
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="订单金币">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="被打赏排行榜" name="beidashang">
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="被打赏金币">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="接单排行榜" name="jeidan">
        <el-table v-loading="tableDataLoading" :data="homeData.list">
          <el-table-column fixed prop="userId" label="编号" width="80">
          </el-table-column>
          <el-table-column prop="userName" label="昵称">
            <template slot-scope="scope">
              <div style="color: #7a59ff;cursor: pointer;" @click="updatesvideo(scope.row)">
                {{scope.row.userName?scope.row.userName:'未绑定'}}
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="ordersCount" label="接单量">
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
            :page-sizes="[10, 20, 30, 40]" :page-size="size" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="homeData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
    </el-tabs>
  </div>
</template>

<script>
  import {
    fetchStaffRank,
    STAFF_RANK_TYPE_OPTIONS
  } from '@/api/soulmate/staff'

  export default {
    data () {
      return {
        staffRankType: 'female',
        staffRankTypeOptions: STAFF_RANK_TYPE_OPTIONS,
        staffRankLoading: false,
        staffRankData: [],
        size: 10,
        page: 1,
        state: '',
        limit: 10,
        title: '',
        type: 1,
        activeName: 'soulmateRank',
        tableDataLoading: true,
        homeData: {},
        flag: 1,
        info: {
          stockDate: this.getNowTime() // 日期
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
      loadStaffRank () {
        this.staffRankLoading = true
        fetchStaffRank(this.staffRankType).then((list) => {
          this.staffRankLoading = false
          this.staffRankData = list || []
        }).catch((err) => {
          this.staffRankLoading = false
          this.staffRankData = []
          this.$message.error(err.message || '加载 Soulmate 店员排行榜失败')
        })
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
        var defaultDate = `${year}-${month}-${date}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      handleSizeChange1 (val) {
        this.limit = val
        this.homeSelect()
      },
      handleCurrentChange1 (val) {
        this.page = val
        this.homeSelect()
      },
      handleClick (tab, event) {
        this.page = 1
        if (tab.name === 'soulmateRank') {
          this.loadStaffRank()
          return
        }
        if (tab._props.label == '团长收益排行榜') {
          this.type = 1
          this.homeSelect()
        }
        if (tab._props.label == '会长收益排行榜') {
          this.type = 2
          this.homeSelect()
        }
        if (tab._props.label == '陪玩收益排行榜') {
          this.type = 3
          this.homeSelect()
        }
        if (tab._props.label == '打赏排行版') {
          this.type = 5
          this.homeSelect()
        }
        if (tab._props.label == '消费排行榜') {
          this.type = 6
          this.homeSelect()
        }
        if (tab._props.label == '充值排行榜') {
          this.type = 7
          this.homeSelect()
        }
        if (tab._props.label == '钱包排行榜') {
          this.type = 8
          this.flag = ''
          this.info.stockDate = this.getNowTime()
          this.homeSelect()
        }
        if (tab._props.label == '订单排行榜') {
          this.type = 9
          this.homeSelect()
        }
        if (tab._props.label == '老板排行榜') {
          this.type = 10
          this.homeSelect()
        }
        if (tab._props.label == '被打赏排行榜') {
          this.type = 11
          this.homeSelect()
        }
        if (tab._props.label == '接单排行榜') {
          this.type = 12
          this.homeSelect()
        }
      },
      // 信息数据
      homeSelect () {
        this.tableDataLoading = true
        if (this.type == 10) {
          this.$http({
            url: this.$http.adornUrl('orders/selectUserMoneyOrdersList'),
            method: 'get',
            params: this.$http.adornParams({
              'page': this.page,
              'limit': this.limit
              // 'time': this.info.stockDate,
              // 'flag': this.flag,
            })
          }).then(({
            data
          }) => {
            this.tableDataLoading = false
            let returnData = data.data
  
            console.log(data.data.state)
            this.homeData = data.data
          })
        } else if (this.type == 11) {
          this.$http({
            url: this.$http.adornUrl('orders/selectGiveRewardList'),
            method: 'get',
            params: this.$http.adornParams({
              'page': this.page,
              'limit': this.limit
              // 'time': this.info.stockDate,
              // 'flag': this.flag,
            })
          }).then(({
            data
          }) => {
            this.tableDataLoading = false
            let returnData = data.data
  
            console.log(data.data.state)
            this.homeData = data.data
          })
        } else if (this.type == 12) {
          this.$http({
            url: this.$http.adornUrl('user/selectUserByOrdersCount'),
            method: 'get',
            params: this.$http.adornParams({
              'page': this.page,
              'limit': this.limit
              // 'time': this.info.stockDate,
              // 'flag': this.flag,
            })
          }).then(({
            data
          }) => {
            this.tableDataLoading = false
            let returnData = data.data
  
            console.log(data.data.state)
            this.homeData = data.data
          })
        } else {
          this.$http({
            url: this.$http.adornUrl('cash/selectTopList'),
            method: 'get',
            params: this.$http.adornParams({
              'page': this.page,
              'limit': this.limit,
              'type': this.type,
              'time': this.info.stockDate,
              'flag': this.flag
            })
          }).then(({
            data
          }) => {
            this.tableDataLoading = false
            let returnData = data.data
  
            console.log(data.data.state)
            this.homeData = data.data
          })
        }
      },

      // 详情跳转
      updatesvideo (row) {
        if (row.userId) {
          this.$router.push({
            path: '/userDetail',
            query: {
              userId: row.userId
            }
          })
        } else {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '未绑定用户',
            type: 'warning'
          })
        }
      },
      // 查询
      select () {
        this.page = 1
        this.limit = 10
        this.homeSelect()
      },
      // 重置
      cleans () {
        this.address = ''
        this.flag = ''
        this.info.stockDate = this.getNowTime()
        this.homeSelect()
      },
      // 订单分析选择日期
      animeOrder () {
        console.log('info', this.info)
        this.homeSelect()
        // this.colonel()
      },
      // 订单分析年月日
      orderfenxi (value) {
        this.page = 1
        let vanumber = value
        this.flag = value
        this.homeSelect()
      }
    },
    mounted () {
      if (this.activeName === 'soulmateRank') {
        this.loadStaffRank()
      } else {
        this.homeSelect()
      }
    }
  }
</script>

<style scoped>
  .nf-top-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-top-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-top-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-top-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-top-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-top-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-top-page__filter-input {
    width: 160px;
  }

  .nf-top-page__filter-input--sm {
    width: 150px;
  }

  .nf-top-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-top-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-top-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-top-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-top-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-top-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-top-page__tabs >>> .el-tabs__item.is-active {
    color: #7a59ff;
  }

  .nf-top-page__tabs >>> .el-tabs__active-bar {
    background-color: #7a59ff;
  }

  .nf-top-page__tabs >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-top-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-top-table {
    width: 100%;
  }

  .nf-top-table::before {
    display: none;
  }

  .nf-top-page__tab-body .el-table td,
  .nf-top-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-top-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-top-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-top-page__rank {
    display: inline-flex;
    align-items: center;
    justify-content: center;
    min-width: 28px;
    height: 28px;
    padding: 0 6px;
    font-size: 13px;
    font-weight: 600;
    color: #606266;
    border-radius: 6px;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-top-page__rank.is-top {
    color: #7a59ff;
    background: #efebff;
    box-shadow: 0 1px 4px rgba(122, 89, 255, 0.12);
  }

  .nf-top-page__tab-body .el-table tr:hover .nf-top-page__rank.is-top {
    transform: scale(1.06);
  }

  .nf-top-page__avatar-wrap {
    display: inline-block;
    border-radius: 8px;
    overflow: hidden;
    border: 1px solid #e8eaed;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-top-page__avatar {
    display: block;
    width: 48px;
    height: 48px;
    object-fit: cover;
  }

  .nf-top-page__tab-body .el-table tr:hover .nf-top-page__avatar-wrap {
    transform: scale(1.05);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
  }

  .nf-top-page__avatar-empty {
    color: #909399;
    font-size: 12px;
  }

  .nf-top-page__empty {
    margin: 12px 0 0;
    font-size: 13px;
    color: #909399;
    text-align: center;
    line-height: 1.5;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-top-page {
      padding: 12px;
    }

    .nf-top-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-top-page__filter-input,
    .nf-top-page__filter-input--sm {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-top-page__filter-actions .el-button--mini,
    .nf-top-page__rank,
    .nf-top-page__avatar-wrap {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
