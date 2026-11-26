<template>
  <div class="nf-sys-log-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">系统审计</span>
      <h2 class="nf-sys-log-page__title">系统日志</h2>
      <p class="nf-sys-log-page__desc">追溯管理员操作与接口调用记录 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-sys-log-page__filter-body">
        <div class="nf-sys-log-page__filter-field">
          <span class="nf-sys-log-page__filter-label">关键词</span>
          <el-input
            v-model="dataForm.key"
            class="nf-sys-log-page__filter-input"
            placeholder="用户名／用户操作"
            clearable
            @keyup.enter.native="getDataList()">
          </el-input>
        </div>
        <div class="nf-sys-log-page__filter-actions">
          <el-button size="mini" @click="getDataList()">查询</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-sys-log-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table
        :data="dataList"
        border
        v-loading="dataListLoading"
        class="nf-sys-log-table"
        style="width: 100%;">
        <el-table-column
          prop="id"
          header-align="center"
          align="center"
          width="80"
          label="ID">
        </el-table-column>
        <el-table-column
          prop="username"
          header-align="center"
          align="center"
          label="用户名">
        </el-table-column>
        <el-table-column
          prop="operation"
          header-align="center"
          align="center"
          label="用户操作">
        </el-table-column>
        <el-table-column
          prop="method"
          header-align="center"
          align="center"
          width="150"
          :show-overflow-tooltip="true"
          label="请求方法">
        </el-table-column>
        <el-table-column
          prop="params"
          header-align="center"
          align="center"
          width="150"
          :show-overflow-tooltip="true"
          label="请求参数">
        </el-table-column>
        <el-table-column
          prop="time"
          header-align="center"
          align="center"
          label="执行时长(毫秒)">
        </el-table-column>
        <el-table-column
          prop="ip"
          header-align="center"
          align="center"
          width="150"
          label="IP地址">
        </el-table-column>
        <el-table-column
          prop="createDate"
          header-align="center"
          align="center"
          width="180"
          label="创建时间">
        </el-table-column>
      </el-table>
      <div class="nf-sys-log-page__pagination">
        <el-pagination
          @size-change="sizeChangeHandle"
          @current-change="currentChangeHandle"
          :current-page="pageIndex"
          :page-sizes="[10, 20, 30, 50, 100]"
          :page-size="pageSize"
          :total="totalPage"
          layout="total, sizes, prev, pager, next, jumper">
        </el-pagination>
      </div>
    </div>
  </div>
</template>

<script>
  export default {
    data () {
      return {
        dataForm: {
          key: ''
        },
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        selectionDataList: []
      }
    },
    created () {
      this.getDataList()
    },
    methods: {
      // 获取数据列表
      getDataList () {
        this.dataListLoading = true
        this.$http({
          url: this.$http.adornUrl('/sys/log/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.pageIndex,
            'limit': this.pageSize,
            'key': this.dataForm.key
          })
        }).then(({data}) => {
          if (data && data.code === 0) {
            this.dataList = data.page.list
            this.totalPage = data.page.totalCount
          } else {
            this.dataList = []
            this.totalPage = 0
          }
          this.dataListLoading = false
        })
      },
      // 每页数
      sizeChangeHandle (val) {
        this.pageSize = val
        this.pageIndex = 1
        this.getDataList()
      },
      // 当前页
      currentChangeHandle (val) {
        this.pageIndex = val
        this.getDataList()
      }
    }
  }
</script>

<style scoped>
  .nf-sys-log-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-sys-log-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-sys-log-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-sys-log-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-sys-log-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-log-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-sys-log-page__filter-input {
    width: 220px;
  }

  .nf-sys-log-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-log-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-sys-log-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-sys-log-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-sys-log-table {
    width: 100%;
  }

  .nf-sys-log-table::before {
    display: none;
  }

  .nf-sys-log-page__table-body .el-table td,
  .nf-sys-log-page__table-body .el-table th {
    background: transparent;
  }

  .nf-sys-log-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-sys-log-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-sys-log-page__pagination {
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
    .nf-sys-log-page {
      padding: 12px;
    }

    .nf-sys-log-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-sys-log-page__filter-input {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-sys-log-page__filter-actions .el-button--mini {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
