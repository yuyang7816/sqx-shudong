<template>
  <div class="nf-staff-level-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">等级体系</span>
      <h2 class="nf-staff-level-page__title">店员等级管理</h2>
      <p class="nf-staff-level-page__desc">配置 Soulmate 店员收益等级 · 分成比例 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-staff-level-page__filter-body">
        <div class="nf-staff-level-page__filter-field">
          <span class="nf-staff-level-page__filter-label">名称</span>
          <el-input class="nf-staff-level-page__filter-input" v-model="name" clearable placeholder="等级名称"
            @keydown.enter.native="select"></el-input>
        </div>
        <div class="nf-staff-level-page__filter-field">
          <span class="nf-staff-level-page__filter-label">状态</span>
          <el-select v-model="statusFilter" class="nf-staff-level-page__filter-input nf-staff-level-page__filter-input--sm"
            @change="select">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value"></el-option>
          </el-select>
        </div>
        <div class="nf-staff-level-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
          <el-button size="mini" type="primary" icon="document" :disabled="!isAuth('staffLevelList:add')"
            @click="openEdit()">新增等级</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-staff-level-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="loading" :data="tableData.list" class="nf-staff-level-table">
        <el-table-column prop="id" label="ID" width="70"></el-table-column>
        <el-table-column prop="name" label="等级名称" min-width="120"></el-table-column>
        <el-table-column label="店员收益比例" min-width="120">
          <template slot-scope="scope">{{ formatRate(scope.row.shareRate) }}%</template>
        </el-table-column>
        <el-table-column label="平台分成" min-width="100">
          <template slot-scope="scope">{{ formatPlatform(scope.row.shareRate) }}%</template>
        </el-table-column>
        <el-table-column prop="sort" label="排序" width="80"></el-table-column>
        <el-table-column label="状态" width="90">
          <template slot-scope="scope">
            <span v-if="scope.row.status === 'active'"
              class="nf-staff-level-page__status-tag is-active">启用</span>
            <span v-else class="nf-staff-level-page__status-tag is-inactive">停用</span>
          </template>
        </el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" min-width="170"></el-table-column>
        <el-table-column label="操作" width="180">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" :disabled="!isAuth('staffLevelList:update')"
              @click="openEdit(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger" :disabled="!isAuth('staffLevelList:delete')"
              @click="onDelete(scope.row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-staff-level-page__pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[10, 20, 50]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>

    <el-dialog :title="form && form.id ? '编辑店员等级' : '新增店员等级'" :visible.sync="editVisible" width="480px" center
      class="nf-staff-level-dialog">
      <el-form v-if="form" label-width="120px" size="small">
        <el-form-item label="等级名称">
          <el-input v-model="form.name" maxlength="20" placeholder="如金牌、钻石"></el-input>
        </el-form-item>
        <el-form-item label="店员收益比例">
          <el-input-number v-model="form.shareRate" :min="0" :max="100" :precision="2" :step="1"></el-input-number>
          <span class="nf-staff-level-page__form-hint">%</span>
        </el-form-item>
        <div class="nf-staff-level-page__form-tip">
          盲盒、指定订单、打赏礼物等全部收益统一按此比例结算
        </div>
        <el-form-item label="排序">
          <el-input-number v-model="form.sort" :min="0" :step="1"></el-input-number>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="active">启用</el-radio>
            <el-radio label="inactive">停用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="editVisible = false">取 消</el-button>
        <el-button type="primary" :loading="saving" @click="confirmSave">保 存</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  fetchStaffLevelPage,
  createStaffLevel,
  updateStaffLevel,
  deleteStaffLevel,
  STAFF_LEVEL_STATUS_OPTIONS
} from '@/api/soulmate/staffLevel'

export default {
  data () {
    return {
      page: 1,
      limit: 10,
      name: '',
      statusFilter: '',
      statusOptions: STAFF_LEVEL_STATUS_OPTIONS,
      loading: false,
      saving: false,
      editVisible: false,
      tableData: { list: [], totalCount: 0 },
      form: null
    }
  },
  methods: {
    formatRate (rate) {
      if (rate == null || rate === '') return '0'
      return Number(rate)
    },
    formatPlatform (rate) {
      const staff = Number(rate || 0)
      const platform = Math.round((100 - staff) * 100) / 100
      return platform < 0 ? 0 : platform
    },
    dataSelect () {
      this.loading = true
      fetchStaffLevelPage({
        page: this.page,
        limit: this.limit,
        name: this.name || undefined,
        status: this.statusFilter || undefined
      }).then((data) => {
        this.tableData = data || { list: [], totalCount: 0 }
      }).catch((err) => {
        this.$message.error(err.message || '加载店员等级失败')
        this.tableData = { list: [], totalCount: 0 }
      }).finally(() => {
        this.loading = false
      })
    },
    select () {
      this.page = 1
      this.dataSelect()
    },
    cleans () {
      this.name = ''
      this.statusFilter = ''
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
    },
    openEdit (row) {
      if (row) {
        this.form = {
          id: row.id,
          name: row.name,
          shareRate: Number(row.shareRate != null ? row.shareRate : 70),
          sort: row.sort != null ? row.sort : 0,
          status: row.status || 'active'
        }
      } else {
        this.form = {
          id: null,
          name: '',
          shareRate: 70,
          sort: 0,
          status: 'active'
        }
      }
      this.editVisible = true
    },
    confirmSave () {
      if (!this.form.name || !String(this.form.name).trim()) {
        this.$message.warning('请输入等级名称')
        return
      }
      if (this.form.shareRate == null || this.form.shareRate < 0 || this.form.shareRate > 100) {
        this.$message.warning('收益比例需在 0～100 之间')
        return
      }
      const payload = {
        name: String(this.form.name).trim(),
        shareRate: this.form.shareRate,
        sort: this.form.sort != null ? this.form.sort : 0,
        status: this.form.status || 'active'
      }
      this.saving = true
      const req = this.form.id
        ? updateStaffLevel(this.form.id, payload)
        : createStaffLevel(payload)
      req.then(() => {
        this.editVisible = false
        this.$message.success('保存成功')
        this.dataSelect()
      }).catch((err) => {
        this.$message.error(err.message || '保存失败')
      }).finally(() => {
        this.saving = false
      })
    },
    onDelete (row) {
      this.$confirm('确定删除等级「' + row.name + '」？若仍有店员使用将无法删除。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        return deleteStaffLevel(row.id)
      }).then(() => {
        this.$message.success('删除成功')
        this.dataSelect()
      }).catch((err) => {
        if (err !== 'cancel' && err !== 'close') {
          this.$message.error((err && err.message) || '删除失败')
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
.nf-staff-level-page {
  padding: 12px 16px 16px;
  overflow-x: hidden;
}

.nf-staff-level-page__title {
  margin: 0 0 6px;
  font-size: 20px;
  font-weight: 600;
  color: #1a2433;
  line-height: 1.3;
}

.nf-staff-level-page__desc {
  margin: 0;
  font-size: 13px;
  color: #909399;
  line-height: 1.5;
}

.nf-staff-level-page__filter-body {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px 16px;
}

.nf-staff-level-page__filter-field {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nf-staff-level-page__filter-label {
  flex-shrink: 0;
  font-size: 13px;
  color: #606266;
  white-space: nowrap;
}

.nf-staff-level-page__filter-input {
  width: 160px;
}

.nf-staff-level-page__filter-input--sm {
  width: 120px;
}

.nf-staff-level-page__filter-actions {
  display: flex;
  align-items: center;
  gap: 8px;
}

.nf-staff-level-page__filter-actions .el-button--mini {
  transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
}

.nf-staff-level-page__filter-actions .el-button--mini:not(.is-disabled):hover {
  transform: translateY(-1px);
}

.nf-staff-level-page__table-body {
  margin-bottom: 0;
  padding: 12px 16px 16px;
}

.nf-staff-level-table {
  width: 100%;
}

.nf-staff-level-table::before {
  display: none;
}

.nf-staff-level-page__table-body .el-table td,
.nf-staff-level-page__table-body .el-table th {
  background: transparent;
}

.nf-staff-level-page__table-body .el-table th {
  background: #f7f8fa !important;
}

.nf-staff-level-page__table-body .el-table tr:hover > td {
  background: #fafbff !important;
}

.nf-staff-level-page__status-tag {
  display: inline-block;
  padding: 2px 8px;
  font-size: 12px;
  line-height: 1.5;
  border-radius: 4px;
  transition: transform 180ms ease;
}

.nf-staff-level-page__status-tag.is-active {
  color: #009900;
  background: #f0f9eb;
}

.nf-staff-level-page__status-tag.is-inactive {
  color: #f56c6c;
  background: #fef0f0;
}

.nf-staff-level-page__table-body .el-table tr:hover .nf-staff-level-page__status-tag {
  transform: scale(1.02);
}

.nf-staff-level-page__table-body .el-button--mini {
  margin: 2px;
  transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
}

.nf-staff-level-page__table-body .el-button--mini:not(.is-disabled):hover {
  transform: translateY(-1px);
}

.nf-staff-level-page__pagination {
  display: flex;
  justify-content: center;
  margin-top: 12px;
  padding-top: 4px;
}

.nf-staff-level-page__form-hint {
  margin-left: 8px;
  color: #999;
}

.nf-staff-level-page__form-tip {
  margin: -6px 0 14px 120px;
  color: #909399;
  font-size: 12px;
  line-height: 1.5;
}

.nf-staff-level-dialog >>> .el-dialog {
  border-radius: 10px;
  overflow: hidden;
}

.nf-staff-level-dialog >>> .el-dialog__header {
  border-bottom: 1px solid #e8eaed;
  padding: 16px 20px;
}

.nf-staff-level-dialog >>> .el-dialog__title {
  font-weight: 600;
  color: #1a2433;
}

.nf-staff-level-dialog >>> .el-dialog__body {
  padding: 20px;
}

.nf-fade-up--delay {
  animation-delay: 80ms;
}

.nf-fade-up--delay-2 {
  animation-delay: 160ms;
}

@media (max-width: 768px) {
  .nf-staff-level-page {
    padding: 12px;
  }

  .nf-staff-level-page__filter-body {
    flex-direction: column;
    align-items: stretch;
  }

  .nf-staff-level-page__filter-input,
  .nf-staff-level-page__filter-input--sm {
    width: 100%;
  }
}

@media (prefers-reduced-motion: reduce) {
  .nf-fade-up,
  .nf-fade-up--delay,
  .nf-fade-up--delay-2,
  .nf-staff-level-page__filter-actions .el-button--mini,
  .nf-staff-level-page__table-body .el-button--mini,
  .nf-staff-level-page__status-tag {
    animation: none !important;
    transition: none !important;
  }
}
</style>
