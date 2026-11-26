<template>
  <div class="nf-staff-app-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">入驻审核</span>
      <h2 class="nf-staff-app-page__title">店员申请审核</h2>
      <p class="nf-staff-app-page__desc">审核 Soulmate 店员入驻申请 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-staff-app-page__filter-body">
        <div class="nf-staff-app-page__filter-field">
          <span class="nf-staff-app-page__filter-label">申请编号</span>
          <el-input class="nf-staff-app-page__filter-input" @keydown.enter.native="select" clearable
            placeholder="请输入申请编号" v-model="applyNo">
          </el-input>
        </div>
        <div class="nf-staff-app-page__filter-field">
          <span class="nf-staff-app-page__filter-label">店员昵称</span>
          <el-input class="nf-staff-app-page__filter-input nf-staff-app-page__filter-input--sm"
            @keydown.enter.native="select" clearable placeholder="圈名/昵称" v-model="nickname">
          </el-input>
        </div>
        <div class="nf-staff-app-page__filter-field">
          <span class="nf-staff-app-page__filter-label">手机号</span>
          <el-input class="nf-staff-app-page__filter-input nf-staff-app-page__filter-input--xs"
            @keydown.enter.native="select" clearable placeholder="手机号" v-model="phone">
          </el-input>
        </div>
        <div class="nf-staff-app-page__filter-field">
          <span class="nf-staff-app-page__filter-label">审核状态</span>
          <el-select v-model="statusFilter" class="nf-staff-app-page__filter-input nf-staff-app-page__filter-input--sm"
            @change="select">
            <el-option v-for="item in statusOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-staff-app-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-staff-app-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-staff-app-table">
        <el-table-column prop="applyNo" label="申请编号" width="170" fixed="left"></el-table-column>
        <el-table-column prop="nickname" label="圈名/昵称" width="110"></el-table-column>
        <el-table-column prop="gender" label="性别" width="80"></el-table-column>
        <el-table-column prop="age" label="年龄" width="70"></el-table-column>
        <el-table-column prop="realName" label="真实姓名" width="100"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="120"></el-table-column>
        <el-table-column label="照片" width="180">
          <template slot-scope="scope">
            <div class="nf-staff-app-page__photos">
              <img v-if="scope.row.mainPhoto" :src="scope.row.mainPhoto" class="nf-staff-app-page__photo" />
              <img
                v-for="(url, idx) in (scope.row.extraPhotos || []).slice(0, 3)"
                :key="idx"
                :src="url"
                class="nf-staff-app-page__photo"
              />
              <span v-if="!scope.row.mainPhoto && !(scope.row.extraPhotos && scope.row.extraPhotos.length)"
                class="nf-staff-app-page__photo-empty">无</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="submitTime" label="提交时间" width="150"></el-table-column>
        <el-table-column prop="statusText" label="状态" width="100" fixed="right">
          <template slot-scope="scope">
            <span v-if="scope.row.status === 'pending'"
              class="nf-staff-app-page__status-tag is-pending">{{ scope.row.statusText || '待审核' }}</span>
            <span v-else-if="scope.row.status === 'approved'"
              class="nf-staff-app-page__status-tag is-success">{{ scope.row.statusText || '已通过' }}</span>
            <span v-else-if="scope.row.status === 'rejected'"
              class="nf-staff-app-page__status-tag is-rejected">{{ scope.row.statusText || '已驳回' }}</span>
            <span v-else class="nf-staff-app-page__status-tag is-default">{{ scope.row.statusText || scope.row.status }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="auditRemark" label="审核备注" width="120"></el-table-column>
        <el-table-column prop="auditTime" label="审核时间" width="150"></el-table-column>
        <el-table-column label="操作" width="160" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary"
              :disabled="scope.row.status !== 'pending' || !isAuth('staffApplicationList:approve')"
              @click="approveClick(scope.row)">通过</el-button>
            <el-button size="mini" type="danger"
              :disabled="scope.row.status !== 'pending' || !isAuth('staffApplicationList:reject')"
              @click="rejectClick(scope.row)">驳回</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-staff-app-page__pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>

    <el-dialog title="驳回店员申请" :visible.sync="rejectDialogVisible" center class="nf-staff-app-dialog">
      <div class="nf-staff-app-page__dialog-row">
        <span class="nf-staff-app-page__dialog-label">驳回理由：</span>
        <el-input class="nf-staff-app-page__dialog-input" v-model="auditRemark" type="textarea" :rows="4"
          placeholder="请输入驳回理由">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="rejectDialogVisible = false">取 消</el-button>
        <el-button type="primary" @click="confirmReject">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  fetchAdminStaffApplications,
  auditAdminStaffApplication,
  APPLICATION_STATUS_OPTIONS
} from '@/api/soulmate/staffApplication'

export default {
  data () {
    return {
      page: 1,
      limit: 10,
      applyNo: '',
      nickname: '',
      phone: '',
      statusFilter: '',
      statusOptions: APPLICATION_STATUS_OPTIONS,
      tableDataLoading: false,
      tableData: { list: [], totalCount: 0 },
      rejectDialogVisible: false,
      auditRemark: '',
      currentRow: null
    }
  },
  methods: {
    dataSelect () {
      this.tableDataLoading = true
      fetchAdminStaffApplications({
        page: this.page,
        limit: this.limit,
        applyNo: this.applyNo || undefined,
        nickname: this.nickname || undefined,
        phone: this.phone || undefined,
        status: this.statusFilter || undefined
      }).then((returnData) => {
        this.tableDataLoading = false
        this.tableData = returnData
      }).catch((err) => {
        this.tableDataLoading = false
        this.$message.error(err.message || '加载店员申请失败')
      })
    },
    select () {
      this.page = 1
      this.dataSelect()
    },
    cleans () {
      this.applyNo = ''
      this.nickname = ''
      this.phone = ''
      this.statusFilter = ''
      this.page = 1
      this.dataSelect()
    },
    handleSizeChange (val) {
      this.limit = val
      this.dataSelect()
    },
    handleCurrentChange (val) {
      this.page = val
      this.dataSelect()
    },
    approveClick (row) {
      this.$confirm('确认通过该店员入驻申请？通过后将创建店员资料。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        auditAdminStaffApplication(row.applyNo, { action: 'approve', remark: '' }).then(() => {
          this.$message.success('审核通过')
          this.dataSelect()
        }).catch((err) => {
          this.$message.error(err.message || '审核失败')
        })
      }).catch(() => {})
    },
    rejectClick (row) {
      this.currentRow = row
      this.auditRemark = ''
      this.rejectDialogVisible = true
    },
    confirmReject () {
      if (!this.auditRemark || !this.auditRemark.trim()) {
        this.$message.warning('请输入驳回理由')
        return
      }
      auditAdminStaffApplication(this.currentRow.applyNo, {
        action: 'reject',
        remark: this.auditRemark.trim()
      }).then(() => {
        this.rejectDialogVisible = false
        this.$message.success('已驳回')
        this.dataSelect()
      }).catch((err) => {
        this.$message.error(err.message || '驳回失败')
      })
    }
  },
  mounted () {
    this.dataSelect()
  }
}
</script>

<style scoped>
  .nf-staff-app-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-staff-app-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-staff-app-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-staff-app-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-staff-app-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-staff-app-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-staff-app-page__filter-input {
    width: 160px;
  }

  .nf-staff-app-page__filter-input--sm {
    width: 120px;
  }

  .nf-staff-app-page__filter-input--xs {
    width: 130px;
  }

  .nf-staff-app-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-staff-app-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-staff-app-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-staff-app-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-staff-app-table {
    width: 100%;
  }

  .nf-staff-app-table::before {
    display: none;
  }

  .nf-staff-app-page__table-body .el-table td,
  .nf-staff-app-page__table-body .el-table th {
    background: transparent;
  }

  .nf-staff-app-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-staff-app-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-staff-app-page__photos {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-staff-app-page__photo {
    width: 48px;
    height: 48px;
    object-fit: cover;
    border-radius: 6px;
    border: 1px solid #e8eaed;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-staff-app-page__table-body tr:hover .nf-staff-app-page__photo {
    transform: scale(1.04);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
  }

  .nf-staff-app-page__photo-empty {
    color: #909399;
    font-size: 12px;
  }

  .nf-staff-app-page__status-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-staff-app-page__status-tag.is-pending {
    color: #e87d0d;
    background: #fdf6ec;
  }

  .nf-staff-app-page__status-tag.is-success {
    color: #009900;
    background: #f0f9eb;
  }

  .nf-staff-app-page__status-tag.is-rejected {
    color: #f56c6c;
    background: #fef0f0;
  }

  .nf-staff-app-page__status-tag.is-default {
    color: #606266;
    background: #f4f6fa;
  }

  .nf-staff-app-page__table-body .el-table tr:hover .nf-staff-app-page__status-tag {
    transform: scale(1.02);
  }

  .nf-staff-app-page__table-body .el-button--mini {
    margin: 2px;
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-staff-app-page__table-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-staff-app-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-staff-app-page__dialog-row {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    margin-bottom: 10px;
  }

  .nf-staff-app-page__dialog-label {
    flex-shrink: 0;
    width: 80px;
    text-align: right;
    font-size: 13px;
    color: #606266;
    line-height: 32px;
  }

  .nf-staff-app-page__dialog-input {
    flex: 1;
    max-width: 420px;
  }

  .nf-staff-app-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-staff-app-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-staff-app-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-staff-app-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-staff-app-page {
      padding: 12px;
    }

    .nf-staff-app-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-staff-app-page__filter-input,
    .nf-staff-app-page__filter-input--sm,
    .nf-staff-app-page__filter-input--xs {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-staff-app-page__filter-actions .el-button--mini,
    .nf-staff-app-page__table-body .el-button--mini,
    .nf-staff-app-page__status-tag,
    .nf-staff-app-page__photo {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
