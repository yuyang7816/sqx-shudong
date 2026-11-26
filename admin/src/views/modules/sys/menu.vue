<template>
  <div class="nf-sys-menu-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">权限导航</span>
      <h2 class="nf-sys-menu-page__title">菜单管理</h2>
      <p class="nf-sys-menu-page__desc">维护管理端侧栏菜单与按钮权限 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-menu"></i>
        <span>快捷操作</span>
      </div>
      <div class="nf-filter-card__body nf-sys-menu-page__filter-body">
        <div class="nf-sys-menu-page__filter-actions">
          <el-button
            v-if="isAuth('sys:menu:save')"
            type="primary"
            size="mini"
            @click="addOrUpdateHandle()">新增</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-sys-menu-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table
        :data="dataList"
        row-key="menuId"
        v-loading="dataListLoading"
        border
        class="nf-sys-menu-table"
        style="width: 100%;">
        <el-table-column prop="name" header-align="center" min-width="150" label="名称">
        </el-table-column>
        <el-table-column prop="parentName" header-align="center" align="center" width="120" label="上级菜单">
        </el-table-column>
        <el-table-column header-align="center" align="center" label="图标">
          <template slot-scope="scope">
            <icon-svg :name="scope.row.icon || ''"></icon-svg>
          </template>
        </el-table-column>
        <el-table-column prop="type" header-align="center" align="center" label="类型">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.type === 0" size="small">目录</el-tag>
            <el-tag v-else-if="scope.row.type === 1" size="small" type="success">菜单</el-tag>
            <el-tag v-else-if="scope.row.type === 2" size="small" type="info">按钮</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="orderNum" header-align="center" align="center" label="排序号">
        </el-table-column>
        <el-table-column prop="url" header-align="center" align="center" width="150" :show-overflow-tooltip="true"
          label="菜单URL">
        </el-table-column>
        <el-table-column prop="perms" header-align="center" align="center" width="150" :show-overflow-tooltip="true"
          label="授权标识">
        </el-table-column>
        <el-table-column fixed="right" header-align="center" align="center" width="150" label="操作">
          <template slot-scope="scope">
            <el-button
              :disabled="!isAuth('sys:menu:update')"
              type="text"
              size="small"
              class="nf-sys-menu-page__link-btn"
              @click="addOrUpdateHandle(scope.row.menuId)">修改</el-button>
            <el-button
              :disabled="!isAuth('sys:menu:delete')"
              type="text"
              size="small"
              class="nf-sys-menu-page__link-btn is-danger"
              @click="deleteHandle(scope.row.menuId)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>
    <!-- 弹窗, 新增 / 修改 -->
    <add-or-update v-if="addOrUpdateVisible" ref="addOrUpdate" @refreshDataList="getDataList"></add-or-update>
  </div>
</template>

<script>
  import AddOrUpdate from './menu-add-or-update'
  import {
    treeDataTranslate
  } from '@/utils'
  export default {
    data () {
      return {
        dataForm: {},
        dataList: [],
        dataListLoading: false,
        addOrUpdateVisible: false
      }
    },
    components: {
      AddOrUpdate
    },
    mounted () {
      this.getDataList()
    },
    activated () {
      this.getDataList()
    },
    methods: {
      // 获取数据列表
      getDataList () {
        this.dataListLoading = true
        this.$http({
          url: this.$http.adornUrl('/sys/menu/list'),
          method: 'get',
          params: this.$http.adornParams()
        }).then(({
          data
        }) => {
          const list = Array.isArray(data) ? data : (data && Array.isArray(data.list) ? data.list : [])
          this.dataList = treeDataTranslate(list, 'menuId')
          this.dataListLoading = false
        }).catch(() => {
          this.dataListLoading = false
        })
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
        this.$confirm(`确定对[id=${id}]进行[删除]操作?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`/sys/menu/delete/${id}`),
            method: 'post',
            data: this.$http.adornData()
          }).then(({
            data
          }) => {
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
  .nf-sys-menu-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-sys-menu-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-sys-menu-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-sys-menu-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-sys-menu-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-sys-menu-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-sys-menu-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-sys-menu-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-sys-menu-table {
    width: 100%;
  }

  .nf-sys-menu-table::before {
    display: none;
  }

  .nf-sys-menu-page__table-body .el-table td,
  .nf-sys-menu-page__table-body .el-table th {
    background: transparent;
  }

  .nf-sys-menu-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-sys-menu-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-sys-menu-page__link-btn {
    color: #7a59ff;
    transition: color 180ms ease, transform 180ms ease;
  }

  .nf-sys-menu-page__link-btn:hover:not(.is-disabled) {
    color: #5126ff;
    transform: translateY(-1px);
  }

  .nf-sys-menu-page__link-btn.is-danger {
    color: #f56c6c;
  }

  .nf-sys-menu-page__link-btn.is-danger:hover:not(.is-disabled) {
    color: #f78989;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-sys-menu-page {
      padding: 12px;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-sys-menu-page__filter-actions .el-button--mini,
    .nf-sys-menu-page__link-btn {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
