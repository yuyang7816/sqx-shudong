<template>
  <div class="nf-sys-user-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">系统管理</span>
      <h2 class="nf-sys-user-page__title">管理员列表</h2>
      <p class="nf-sys-user-page__desc">管理后台管理员账号与权限 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-sys-user-page__filter-body">
        <div class="nf-sys-user-page__filter-field">
          <span class="nf-sys-user-page__filter-label">用户名</span>
          <el-input
            v-model="dataForm.userName"
            class="nf-sys-user-page__filter-input"
            placeholder="用户名"
            clearable
            @keyup.enter.native="getDataList()">
          </el-input>
        </div>
        <div class="nf-sys-user-page__filter-actions">
          <el-button size="mini" @click="getDataList()">查询</el-button>
          <el-button
            v-if="isAuth('sys:user:save')"
            size="mini"
            type="primary"
            @click="addOrUpdateHandle()">新增</el-button>
          <el-button
            v-if="isAuth('sys:user:delete')"
            size="mini"
            type="danger"
            @click="deleteHandle()"
            :disabled="dataListSelections.length <= 0">批量删除</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-sys-user-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table
        :data="dataList"
        border
        v-loading="dataListLoading"
        @selection-change="selectionChangeHandle"
        class="nf-sys-user-table"
        style="width: 100%;">
        <el-table-column
          type="selection"
          header-align="center"
          align="center"
          width="50">
        </el-table-column>
        <el-table-column
          prop="userId"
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
          prop="email"
          header-align="center"
          align="center"
          label="邮箱">
        </el-table-column>
        <el-table-column
          prop="mobile"
          header-align="center"
          align="center"
          label="手机号">
        </el-table-column>
        <el-table-column
          prop="status"
          header-align="center"
          align="center"
          label="状态">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.status === 0" size="small" type="danger" class="nf-sys-user-page__status-tag">禁用</el-tag>
            <el-tag v-else size="small" class="nf-sys-user-page__status-tag is-normal">正常</el-tag>
          </template>
        </el-table-column>
        <el-table-column
          prop="createTime"
          header-align="center"
          align="center"
          width="180"
          label="创建时间">
        </el-table-column>
        <el-table-column
          fixed="right"
          header-align="center"
          align="center"
          width="150"
          label="操作">
          <template slot-scope="scope">
            <el-button
              :disabled="!isAuth('sys:user:update')"
              type="text"
              size="small"
              class="nf-sys-user-page__link-btn"
              @click="addOrUpdateHandle(scope.row.userId)">修改</el-button>
            <el-button
              :disabled="!isAuth('sys:user:delete')"
              type="text"
              size="small"
              class="nf-sys-user-page__link-btn is-danger"
              @click="deleteHandle(scope.row.userId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-sys-user-page__pagination">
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
    <!-- 弹窗, 新增 / 修改 -->
    <add-or-update v-if="addOrUpdateVisible" ref="addOrUpdate" @refreshDataList="getDataList"></add-or-update>
  </div>
</template>

<script>
  import AddOrUpdate from './user-add-or-update'
  export default {
    data () {
      return {
        dataForm: {
          userName: ''
        },
        dataList: [],
        pageIndex: 1,
        pageSize: 10,
        totalPage: 0,
        dataListLoading: false,
        dataListSelections: [],
        addOrUpdateVisible: false
      }
    },
    components: {
      AddOrUpdate
    },
    activated () {
      this.getDataList()
    },
    methods: {
      // 获取数据列表
      getDataList () {
        this.dataListLoading = true
        this.$http({
          url: this.$http.adornUrl('sys/user/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.pageIndex,
            'limit': this.pageSize,
            'username': this.dataForm.userName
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
      },
      // 多选
      selectionChangeHandle (val) {
        this.dataListSelections = val
      },
      // 新增 / 修改
      addOrUpdateHandle (id) {
        this.addOrUpdateVisible = true
        this.$nextTick(() => {
          this.$refs.addOrUpdate.init(id)
        })
      },
      // 删除
      deleteHandle (id) {
        var userIds = id ? [id] : this.dataListSelections.map(item => {
          return item.userId
        })
        this.$confirm(`确定对[id=${userIds.join(',')}]进行[${id ? '删除' : '批量删除'}]操作?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('/sys/user/delete'),
            method: 'post',
            data: this.$http.adornData(userIds, false)
          }).then(({data}) => {
            if (data && data.code === 0) {
              this.$message({
                message: '操作成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.getDataList()
                }
              })
            } else {
              this.$message.error(data.msg)
            }
          })
        }).catch(() => {})
      }
    }
  }
</script>

<style scoped>
  .nf-sys-user-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-sys-user-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-sys-user-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-sys-user-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-sys-user-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-user-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-sys-user-page__filter-input {
    width: 200px;
  }

  .nf-sys-user-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-user-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-sys-user-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-sys-user-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-sys-user-table {
    width: 100%;
  }

  .nf-sys-user-table::before {
    display: none;
  }

  .nf-sys-user-page__table-body .el-table td,
  .nf-sys-user-page__table-body .el-table th {
    background: transparent;
  }

  .nf-sys-user-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-sys-user-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-sys-user-page__status-tag {
    transition: transform 180ms ease;
  }

  .nf-sys-user-page__status-tag.is-normal {
    color: #009900;
    background: #f0f9eb;
    border-color: #e1f3d8;
  }

  .nf-sys-user-page__table-body .el-table tr:hover .nf-sys-user-page__status-tag {
    transform: scale(1.02);
  }

  .nf-sys-user-page__link-btn {
    color: #7a59ff;
    transition: color 180ms ease, transform 180ms ease;
  }

  .nf-sys-user-page__link-btn:hover:not(.is-disabled) {
    color: #5126ff;
    transform: translateY(-1px);
  }

  .nf-sys-user-page__link-btn.is-danger {
    color: #f56c6c;
  }

  .nf-sys-user-page__link-btn.is-danger:hover:not(.is-disabled) {
    color: #f78989;
  }

  .nf-sys-user-page__pagination {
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
    .nf-sys-user-page {
      padding: 12px;
    }

    .nf-sys-user-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-sys-user-page__filter-input {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-sys-user-page__filter-actions .el-button--mini,
    .nf-sys-user-page__link-btn,
    .nf-sys-user-page__status-tag {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
