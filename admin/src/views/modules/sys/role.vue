<template>
  <div class="nf-sys-role-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">权限角色</span>
      <h2 class="nf-sys-role-page__title">角色管理</h2>
      <p class="nf-sys-role-page__desc">配置管理端角色与权限分配 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-sys-role-page__filter-body">
        <div class="nf-sys-role-page__filter-field">
          <span class="nf-sys-role-page__filter-label">角色名称</span>
          <el-input
            v-model="dataForm.roleName"
            class="nf-sys-role-page__filter-input"
            placeholder="角色名称"
            clearable
            @keyup.enter.native="getDataList()">
          </el-input>
        </div>
        <div class="nf-sys-role-page__filter-actions">
          <el-button size="mini" @click="getDataList()">查询</el-button>
          <el-button
            v-if="isAuth('sys:role:save')"
            size="mini"
            type="primary"
            @click="addOrUpdateHandle()">新增</el-button>
          <el-button
            v-if="isAuth('sys:role:delete')"
            size="mini"
            type="danger"
            @click="deleteHandle()"
            :disabled="dataListSelections.length <= 0">批量删除</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-sys-role-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table
        :data="dataList"
        border
        v-loading="dataListLoading"
        @selection-change="selectionChangeHandle"
        class="nf-sys-role-table"
        style="width: 100%;">
        <el-table-column
          type="selection"
          header-align="center"
          align="center"
          width="50">
        </el-table-column>
        <el-table-column
          prop="roleId"
          header-align="center"
          align="center"
          width="80"
          label="ID">
        </el-table-column>
        <el-table-column
          prop="roleName"
          header-align="center"
          align="center"
          label="角色名称">
        </el-table-column>
        <el-table-column
          prop="remark"
          header-align="center"
          align="center"
          label="备注">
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
              :disabled="!isAuth('sys:role:update')"
              type="text"
              size="small"
              class="nf-sys-role-page__link-btn"
              @click="addOrUpdateHandle(scope.row.roleId)">修改</el-button>
            <el-button
              :disabled="!isAuth('sys:role:delete')"
              type="text"
              size="small"
              class="nf-sys-role-page__link-btn is-danger"
              @click="deleteHandle(scope.row.roleId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-sys-role-page__pagination">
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
  import AddOrUpdate from './role-add-or-update'
  export default {
    data () {
      return {
        dataForm: {
          roleName: ''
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
          url: this.$http.adornUrl('/sys/role/list'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.pageIndex,
            'limit': this.pageSize,
            'roleName': this.dataForm.roleName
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
        var ids = id ? [id] : this.dataListSelections.map(item => {
          return item.roleId
        })
        this.$confirm(`确定对[id=${ids.join(',')}]进行[${id ? '删除' : '批量删除'}]操作?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('/sys/role/delete'),
            method: 'post',
            data: this.$http.adornData(ids, false)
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
  .nf-sys-role-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-sys-role-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-sys-role-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-sys-role-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-sys-role-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-role-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-sys-role-page__filter-input {
    width: 200px;
  }

  .nf-sys-role-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-role-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-sys-role-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-sys-role-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-sys-role-table {
    width: 100%;
  }

  .nf-sys-role-table::before {
    display: none;
  }

  .nf-sys-role-page__table-body .el-table td,
  .nf-sys-role-page__table-body .el-table th {
    background: transparent;
  }

  .nf-sys-role-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-sys-role-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-sys-role-page__link-btn {
    color: #7a59ff;
    transition: color 180ms ease, transform 180ms ease;
  }

  .nf-sys-role-page__link-btn:hover:not(.is-disabled) {
    color: #5126ff;
    transform: translateY(-1px);
  }

  .nf-sys-role-page__link-btn.is-danger {
    color: #f56c6c;
  }

  .nf-sys-role-page__link-btn.is-danger:hover:not(.is-disabled) {
    color: #f78989;
  }

  .nf-sys-role-page__pagination {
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
    .nf-sys-role-page {
      padding: 12px;
    }

    .nf-sys-role-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-sys-role-page__filter-input {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-sys-role-page__filter-actions .el-button--mini,
    .nf-sys-role-page__link-btn {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
