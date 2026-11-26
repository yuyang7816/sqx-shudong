<template>
  <div class="nf-staff-manage-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">Soulmate 店员</span>
      <h2 class="nf-staff-manage-page__title">店员管理</h2>
      <p class="nf-staff-manage-page__desc">管理 Soulmate 店员资料与状态 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-staff-manage-page__filter-body">
        <div class="nf-staff-manage-page__filter-field">
          <span class="nf-staff-manage-page__filter-label">店员编号</span>
          <el-input class="nf-staff-manage-page__filter-input nf-staff-manage-page__filter-input--sm"
            @keydown.enter.native="select" clearable placeholder="如 S20001" v-model="staffNo">
          </el-input>
        </div>
        <div class="nf-staff-manage-page__filter-field">
          <span class="nf-staff-manage-page__filter-label">昵称</span>
          <el-input class="nf-staff-manage-page__filter-input nf-staff-manage-page__filter-input--sm"
            @keydown.enter.native="select" clearable placeholder="展示昵称" v-model="displayName">
          </el-input>
        </div>
        <div class="nf-staff-manage-page__filter-field">
          <span class="nf-staff-manage-page__filter-label">手机号</span>
          <el-input class="nf-staff-manage-page__filter-input nf-staff-manage-page__filter-input--xs"
            @keydown.enter.native="select" clearable placeholder="手机号" v-model="phone">
          </el-input>
        </div>
        <div class="nf-staff-manage-page__filter-field">
          <span class="nf-staff-manage-page__filter-label">店员等级</span>
          <el-select v-model="badgeFilter"
            class="nf-staff-manage-page__filter-input nf-staff-manage-page__filter-input--sm" @change="select">
            <el-option v-for="item in badgeOptions" :key="'b-' + item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-staff-manage-page__filter-field">
          <span class="nf-staff-manage-page__filter-label">状态</span>
          <el-select v-model="statusFilter"
            class="nf-staff-manage-page__filter-input nf-staff-manage-page__filter-input--xs" @change="select">
            <el-option v-for="item in statusOptions" :key="'s-' + item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-staff-manage-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
    </div>

    <div class="nf-table-card nf-staff-manage-page__table-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-staff-manage-table">
        <el-table-column prop="staffNo" label="店员编号" width="120" fixed="left"></el-table-column>
        <el-table-column label="头像" width="70">
          <template slot-scope="scope">
            <img v-if="scope.row.avatar" :src="scope.row.avatar" class="nf-staff-manage-page__avatar" />
            <span v-else class="nf-staff-manage-page__empty-text">无</span>
          </template>
        </el-table-column>
        <el-table-column prop="displayName" label="昵称" width="110"></el-table-column>
        <el-table-column prop="phone" label="手机号" width="120"></el-table-column>
        <el-table-column prop="gender" label="性别" width="70">
          <template slot-scope="scope">
            <span>{{ scope.row.gender || '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="age" label="年龄" width="70">
          <template slot-scope="scope">
            <span>{{ scope.row.age != null ? scope.row.age : '—' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="badge" label="店员等级" width="110">
          <template slot-scope="scope">
            <el-tag size="mini" type="warning">{{ scope.row.badge || '金牌' }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="region" label="地区" width="90"></el-table-column>
        <el-table-column prop="horoscope" label="星座" width="90"></el-table-column>
        <el-table-column label="标签" min-width="140">
          <template slot-scope="scope">
            <span v-if="scope.row.tags && scope.row.tags.length">{{ scope.row.tags.join('、') }}</span>
            <span v-else class="nf-staff-manage-page__empty-text">—</span>
          </template>
        </el-table-column>
        <el-table-column label="素材" width="160">
          <template slot-scope="scope">
            <div class="nf-staff-manage-page__media-list">
              <img
                v-for="(url, idx) in (scope.row.media || []).slice(0, 3)"
                :key="idx"
                :src="url"
                class="nf-staff-manage-page__media-thumb"
              />
              <span v-if="!(scope.row.media && scope.row.media.length)" class="nf-staff-manage-page__empty-text">无</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="在线" width="70">
          <template slot-scope="scope">
            <span :class="scope.row.online ? 'nf-staff-manage-page__online-yes' : 'nf-staff-manage-page__empty-text'">
              {{ scope.row.online ? '在线' : '离线' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template slot-scope="scope">
            <span v-if="scope.row.status === 'active'" class="nf-staff-manage-page__status-tag is-active">启用</span>
            <span v-else class="nf-staff-manage-page__status-tag is-inactive">已取消</span>
          </template>
        </el-table-column>
        <el-table-column prop="rankScore" label="积分" width="80"></el-table-column>
        <el-table-column prop="updatedAt" label="更新时间" width="160"></el-table-column>
        <el-table-column label="操作" width="180" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary"
              :disabled="!isAuth('staffManageList:update')"
              @click="editClick(scope.row)">编辑</el-button>
            <el-button size="mini" type="danger"
              :disabled="scope.row.status !== 'active' || !isAuth('staffManageList:revoke')"
              @click="revokeClick(scope.row)">取消店员</el-button>
          </template>
        </el-table-column>
      </el-table>

      <div class="nf-staff-manage-page__pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </div>

    <el-dialog title="编辑店员资料" :visible.sync="editVisible" width="720px" center class="nf-staff-manage-dialog">
      <el-form v-if="form" label-width="100px" size="small">
        <el-form-item label="店员编号">
          <el-input :value="form.staffNo" disabled></el-input>
        </el-form-item>
        <el-form-item label="展示昵称">
          <el-input v-model="form.displayName" maxlength="20"></el-input>
        </el-form-item>
        <el-form-item label="头像">
          <div class="upload-box">
            <el-upload
              class="avatar-uploader"
              :action="$http.adornUrl('alioss/upload')"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="onAvatarSuccess"
            >
              <img v-if="form.avatar" :src="form.avatar" class="avatar-preview" />
              <i v-else class="el-icon-plus avatar-uploader-icon"></i>
            </el-upload>
          </div>
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender">
            <el-radio v-for="g in genderOptions" :key="g.value" :label="g.value">{{ g.label }}</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="年龄">
          <el-input-number v-model="form.age" :min="1" :max="100" :step="1"></el-input-number>
        </el-form-item>
        <el-form-item label="店员等级">
          <el-select v-model="form.badge" style="width:100%;">
            <el-option
              v-for="item in badgeEditOptions"
              :key="item.value"
              :label="item.label"
              :value="item.value">
            </el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="地区">
          <el-select v-model="form.region" filterable allow-create default-first-option style="width:100%;" placeholder="选择或输入地区">
            <el-option v-for="r in regionOptions" :key="r" :label="r" :value="r"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="星座">
          <el-select v-model="form.horoscope" filterable allow-create default-first-option style="width:100%;" placeholder="选择或输入星座">
            <el-option v-for="h in horoscopeOptions" :key="h" :label="h" :value="h"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="个人标签">
          <el-select v-model="form.tags" multiple filterable allow-create default-first-option style="width:100%;" placeholder="选择标签">
            <el-option v-for="t in tagOptions" :key="t" :label="t" :value="t"></el-option>
          </el-select>
        </el-form-item>
        <el-form-item label="个性签名">
          <el-input v-model="form.signature" type="textarea" :rows="2" maxlength="120"></el-input>
        </el-form-item>
        <el-form-item label="展示素材">
          <div class="media-list">
            <div v-for="(url, idx) in form.media" :key="url + '-' + idx" class="media-item">
              <img :src="url" class="media-img" />
              <span class="media-del" @click="removeMedia(idx)">×</span>
              <span v-if="idx === 0" class="media-main">主图</span>
            </div>
            <el-upload
              v-if="form.media.length < 6"
              class="media-uploader"
              :action="$http.adornUrl('alioss/upload')"
              :headers="uploadHeaders"
              :show-file-list="false"
              :on-success="onMediaSuccess"
            >
              <i class="el-icon-plus"></i>
            </el-upload>
          </div>
          <div class="nf-staff-manage-page__media-tip">最多 6 张，第一张为主图</div>
        </el-form-item>
        <el-form-item label="排行积分">
          <el-input-number v-model="form.rankScore" :min="0" :precision="2" :step="1"></el-input-number>
        </el-form-item>
        <el-form-item label="在线">
          <el-switch v-model="form.online" active-text="在线" inactive-text="离线"></el-switch>
        </el-form-item>
        <el-form-item label="接单">
          <el-switch v-model="form.acceptOrder" active-text="接单" inactive-text="暂停"></el-switch>
        </el-form-item>
        <el-form-item label="状态">
          <el-radio-group v-model="form.status">
            <el-radio label="active">启用</el-radio>
            <el-radio label="inactive">已取消</el-radio>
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
  fetchAdminStaffs,
  updateAdminStaff,
  revokeAdminStaff,
  STAFF_STATUS_OPTIONS,
  STAFF_GENDER_OPTIONS
} from '@/api/soulmate/staffManage'
import { fetchStaffLevelOptions } from '@/api/soulmate/staffLevel'
import { fetchShopProfileOptions } from '@/api/soulmate/shopProfileOptions'

export default {
  data () {
    return {
      page: 1,
      limit: 10,
      staffNo: '',
      displayName: '',
      phone: '',
      badgeFilter: '',
      statusFilter: '',
      badgeOptions: [{ value: '', label: '全部' }],
      statusOptions: STAFF_STATUS_OPTIONS,
      badgeEditOptions: [],
      genderOptions: STAFF_GENDER_OPTIONS,
      tagOptions: [],
      regionOptions: [],
      horoscopeOptions: [],
      tableDataLoading: false,
      tableData: { list: [], totalCount: 0 },
      editVisible: false,
      saving: false,
      form: null
    }
  },
  computed: {
    uploadHeaders () {
      const token = (this.$cookie && this.$cookie.get('token')) || ''
      return token ? { token } : {}
    }
  },
  methods: {
    loadOptions () {
      Promise.all([
        fetchShopProfileOptions('shop_tag').catch(() => []),
        fetchShopProfileOptions('shop_region').catch(() => []),
        fetchShopProfileOptions('shop_horoscope').catch(() => []),
        fetchStaffLevelOptions().catch(() => [])
      ]).then(([tags, regions, horoscopes, levels]) => {
        this.tagOptions = (tags || []).map(i => i.value).filter(Boolean)
        this.regionOptions = (regions || []).map(i => i.value).filter(Boolean)
        this.horoscopeOptions = (horoscopes || []).map(i => i.value).filter(Boolean)
        const levelOpts = (levels || []).map(i => ({
          value: i.name,
          label: i.shareRate != null ? (i.name + '（' + Number(i.shareRate) + '%）') : i.name
        })).filter(i => i.value)
        this.badgeEditOptions = levelOpts
        this.badgeOptions = [{ value: '', label: '全部' }].concat(levelOpts)
      })
    },
    dataSelect () {
      this.tableDataLoading = true
      fetchAdminStaffs({
        page: this.page,
        limit: this.limit,
        staffNo: this.staffNo || undefined,
        displayName: this.displayName || undefined,
        phone: this.phone || undefined,
        badge: this.badgeFilter || undefined,
        status: this.statusFilter || undefined
      }).then((returnData) => {
        this.tableDataLoading = false
        this.tableData = returnData
      }).catch((err) => {
        this.tableDataLoading = false
        this.$message.error(err.message || '加载店员列表失败')
      })
    },
    select () {
      this.page = 1
      this.dataSelect()
    },
    cleans () {
      this.staffNo = ''
      this.displayName = ''
      this.phone = ''
      this.badgeFilter = ''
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
    editClick (row) {
      this.form = {
        staffNo: row.staffNo,
        displayName: row.displayName || '',
        avatar: row.avatar || '',
        gender: row.gender || '女',
        age: row.age != null ? Number(row.age) : 20,
        badge: row.badge || '金牌',
        region: row.region || '',
        horoscope: row.horoscope || '',
        signature: row.signature || '',
        tags: Array.isArray(row.tags) ? [...row.tags] : [],
        media: Array.isArray(row.media) ? [...row.media] : [],
        rankScore: row.rankScore != null ? Number(row.rankScore) : 0,
        online: !!row.online,
        acceptOrder: row.acceptOrder !== false,
        status: row.status || 'active'
      }
      this.editVisible = true
    },
    onAvatarSuccess (res) {
      if (res && res.data) {
        this.form.avatar = res.data
      } else {
        this.$message.error('头像上传失败')
      }
    },
    onMediaSuccess (res) {
      if (!res || !res.data) {
        this.$message.error('图片上传失败')
        return
      }
      if (this.form.media.length >= 6) {
        this.$message.warning('最多 6 张展示图')
        return
      }
      this.form.media.push(res.data)
    },
    removeMedia (idx) {
      this.form.media.splice(idx, 1)
    },
    revokeClick (row) {
      this.$confirm('确认取消该店员身份？取消后将无法接单，也不会出现在选人列表。', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        revokeAdminStaff(row.staffNo).then(() => {
          this.$message.success('已取消店员')
          this.dataSelect()
        }).catch((err) => {
          this.$message.error(err.message || '操作失败')
        })
      }).catch(() => {})
    },
    confirmSave () {
      if (!this.form || !this.form.staffNo) return
      if (!this.form.displayName || !this.form.displayName.trim()) {
        this.$message.warning('请输入展示昵称')
        return
      }
      this.saving = true
      updateAdminStaff(this.form.staffNo, {
        displayName: this.form.displayName.trim(),
        avatar: this.form.avatar,
        gender: this.form.gender,
        age: this.form.age,
        badge: this.form.badge,
        region: this.form.region,
        horoscope: this.form.horoscope,
        signature: this.form.signature,
        tags: this.form.tags || [],
        media: this.form.media || [],
        rankScore: this.form.rankScore,
        online: this.form.online,
        acceptOrder: this.form.acceptOrder,
        status: this.form.status
      }).then(() => {
        this.saving = false
        this.editVisible = false
        this.$message.success('保存成功')
        this.dataSelect()
      }).catch((err) => {
        this.saving = false
        this.$message.error(err.message || '保存失败')
      })
    }
  },
  mounted () {
    this.loadOptions()
    this.dataSelect()
  }
}
</script>

<style scoped>
  .nf-staff-manage-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-staff-manage-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-staff-manage-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-staff-manage-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-staff-manage-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-staff-manage-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-staff-manage-page__filter-input {
    width: 160px;
  }

  .nf-staff-manage-page__filter-input--sm {
    width: 120px;
  }

  .nf-staff-manage-page__filter-input--xs {
    width: 130px;
  }

  .nf-staff-manage-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-staff-manage-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-staff-manage-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-staff-manage-page__table-body {
    margin-bottom: 0;
    padding: 12px 16px 16px;
  }

  .nf-staff-manage-table {
    width: 100%;
  }

  .nf-staff-manage-table::before {
    display: none;
  }

  .nf-staff-manage-page__table-body .el-table td,
  .nf-staff-manage-page__table-body .el-table th {
    background: transparent;
  }

  .nf-staff-manage-page__table-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-staff-manage-page__table-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-staff-manage-page__avatar {
    width: 40px;
    height: 40px;
    object-fit: cover;
    border-radius: 50%;
    border: 1px solid #e8eaed;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-staff-manage-page__table-body tr:hover .nf-staff-manage-page__avatar {
    transform: scale(1.06);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
  }

  .nf-staff-manage-page__media-list {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-staff-manage-page__media-thumb {
    width: 36px;
    height: 36px;
    object-fit: cover;
    border-radius: 4px;
    border: 1px solid #e8eaed;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-staff-manage-page__table-body tr:hover .nf-staff-manage-page__media-thumb {
    transform: scale(1.04);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
  }

  .nf-staff-manage-page__empty-text {
    color: #909399;
    font-size: 12px;
  }

  .nf-staff-manage-page__online-yes {
    color: #67c23a;
    font-size: 13px;
  }

  .nf-staff-manage-page__status-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-staff-manage-page__status-tag.is-active {
    color: #009900;
    background: #f0f9eb;
  }

  .nf-staff-manage-page__status-tag.is-inactive {
    color: #f56c6c;
    background: #fef0f0;
  }

  .nf-staff-manage-page__table-body tr:hover .nf-staff-manage-page__status-tag {
    transform: scale(1.02);
  }

  .nf-staff-manage-page__table-body .el-button--mini {
    margin: 2px;
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-staff-manage-page__table-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-staff-manage-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-staff-manage-page__media-tip {
    color: #909399;
    font-size: 12px;
    margin-top: 4px;
  }

  .nf-staff-manage-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-staff-manage-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-staff-manage-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-staff-manage-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .upload-box {
    display: inline-block;
  }

  .avatar-uploader {
    border: 1px dashed #c0ccda;
    border-radius: 6px;
    cursor: pointer;
    width: 100px;
    height: 100px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    overflow: hidden;
    background: #fafafa;
    transition: border-color 180ms ease;
  }

  .avatar-uploader:hover {
    border-color: #7a59ff;
  }

  .avatar-preview {
    width: 100px;
    height: 100px;
    object-fit: cover;
    display: block;
  }

  .avatar-uploader-icon {
    font-size: 28px;
    color: #8c939d;
  }

  .media-list {
    display: flex;
    flex-wrap: wrap;
    gap: 10px;
  }

  .media-item {
    position: relative;
    width: 88px;
    height: 88px;
    border-radius: 6px;
    overflow: hidden;
  }

  .media-img {
    width: 88px;
    height: 88px;
    object-fit: cover;
    display: block;
  }

  .media-del {
    position: absolute;
    top: 2px;
    right: 4px;
    width: 18px;
    height: 18px;
    line-height: 16px;
    text-align: center;
    border-radius: 50%;
    background: rgba(0, 0, 0, 0.55);
    color: #fff;
    cursor: pointer;
    font-size: 14px;
  }

  .media-main {
    position: absolute;
    left: 0;
    right: 0;
    bottom: 0;
    background: rgba(122, 89, 255, 0.8);
    color: #fff;
    font-size: 12px;
    text-align: center;
    line-height: 20px;
  }

  .media-uploader {
    width: 88px;
    height: 88px;
    border: 1px dashed #c0ccda;
    border-radius: 6px;
    display: inline-flex;
    align-items: center;
    justify-content: center;
    cursor: pointer;
    color: #8c939d;
    font-size: 24px;
    background: #fafafa;
    transition: border-color 180ms ease;
  }

  .media-uploader:hover {
    border-color: #7a59ff;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-staff-manage-page {
      padding: 12px;
    }

    .nf-staff-manage-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-staff-manage-page__filter-input,
    .nf-staff-manage-page__filter-input--sm,
    .nf-staff-manage-page__filter-input--xs {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-staff-manage-page__filter-actions .el-button--mini,
    .nf-staff-manage-page__table-body .el-button--mini,
    .nf-staff-manage-page__status-tag,
    .nf-staff-manage-page__avatar,
    .nf-staff-manage-page__media-thumb,
    .avatar-uploader,
    .media-uploader {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
