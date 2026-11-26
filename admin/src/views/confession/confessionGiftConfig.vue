<template>
  <div>
    <div style="position: relative;display: inline-block;">
      <span>状态：</span>
      <el-select v-model="status1" style="width:150px;margin-left: 10px;" @change="phoneSelect()">
        <el-option v-for="item in statuss" :key="item.value" :label="item.title" :value="item.id">
        </el-option>
      </el-select>&nbsp;&nbsp;&nbsp;
    </div>
    <div style="position: relative;display: inline-block;">
      <span>名称：</span>
      <el-input style="width: 200px;" @keydown.enter.native="phoneSelect" placeholder="请输入礼物名称" v-model="search">
      </el-input>&nbsp;&nbsp;
    </div>
    <div style="margin-right:2%;display: inline-block;">
      <el-button style="margin:10px;" size="mini" type="primary" icon="document" @click="phoneSelect">查询
      </el-button>
      <el-button style="margin:10px;" size="mini" type="primary" icon="document" @click="cleans2">重置
      </el-button>&nbsp;&nbsp;
      <el-button style='margin: 10px 0;' :disabled="!isAuth('confessionGiftConfig:add')" size="mini" type="primary"
        icon="document" @click="addNotice">添加表白礼物</el-button>
    </div>
    <el-table v-loading="tableDataLoading" :data="tableData.list">
      <el-table-column fixed prop="giftId" label="编号" width="80">
      </el-table-column>
      <el-table-column prop="giftImg" label="礼物图片" width="100">
        <template slot-scope="scope">
          <el-popover v-if="scope.row.giftImg" placement="top-start" title="" trigger="hover">
            <img style="width: 50px; height: 50px" :src="scope.row.giftImg" alt="" slot="reference">
            <img style="width: 200px; height: 200px" :src="scope.row.giftImg" alt="">
          </el-popover>
          <span v-else>暂无</span>
        </template>
      </el-table-column>
      <el-table-column prop="giftName" label="礼物名称">
      </el-table-column>
      <el-table-column prop="giftMoney" label="金币价格">
      </el-table-column>
      <el-table-column prop="sort" label="排序">
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template slot-scope="scope">
          <span style="color: #008200;" v-if="scope.row.status==1">正常</span>
          <span v-if="scope.row.status==2">下架</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180">
        <template slot-scope="scope">
          <el-button size="mini" type="primary" :disabled="!isAuth('confessionGiftConfig:update')"
            @click="amendBanner(scope.$index, scope.row)">修改
          </el-button>
          <el-button size="mini" type="danger" :disabled="!isAuth('confessionGiftConfig:delete')"
            @click="deletes(scope.row)">删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    <div style="text-align: center;margin-top: 10px;">
      <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
        :page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
        layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
      </el-pagination>
    </div>
    <el-dialog :title="title" :visible.sync="dialogFormVisible" center>
      <div style="margin-bottom: 10px;display: flex;">
        <span style="width: 200px;display: inline-block;text-align: right;">礼物图片：</span>
        <div style=" width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
          <el-upload class="avatar-uploader" v-model="giftImg"
            :action="$http.adornUrl('alioss/upload')" :show-file-list="false"
            :on-success="handleAvatarSuccess">
            <img v-if="giftImg" :src="giftImg" class="avatar"
              style="border-radius: 6px;width: 148px;height: 148px;" />
            <i v-else class="el-icon-plus avatar-uploader-icon"></i>
          </el-upload>
        </div>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">礼物名称：</span>
        <el-input style="width:50%;" v-model="giftName" placeholder="请输入礼物名称"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">金币价格：</span>
        <el-input style="width:50%;" v-model="giftMoney" placeholder="请输入金币价格"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
        <el-input style="width:50%;" v-model="sort" placeholder="请输入排序"
          onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">状态：</span>
        <el-radio-group v-model="status">
          <el-radio :label="1">正常</el-radio>
          <el-radio :label="2">下架</el-radio>
        </el-radio-group>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="addNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
import {
  fetchGiftPage,
  saveGift,
  deleteGift
} from '@/api/soulmate/gift'

/** 表白礼物专用配置页，固定 gift_type=confession */
const CONFESSION_GIFT_TYPE = 'confession'

export default {
  data () {
    return {
      page: 1,
      limit: 10,
      tableDataLoading: true,
      dialogFormVisible: false,
      tableData: { list: [], totalCount: 0 },
      giftName: '',
      giftMoney: '',
      giftImg: '',
      giftId: '',
      sort: '',
      status: 1,
      status1: '',
      title: '添加',
      statuss: [
        { id: '', title: '全部' },
        { id: 1, title: '正常' },
        { id: 2, title: '下架' }
      ],
      search: ''
    }
  },
  methods: {
    dataSelect () {
      this.tableDataLoading = true
      fetchGiftPage({
        page: this.page,
        limit: this.limit,
        status: this.status1,
        giftName: this.search,
        giftType: CONFESSION_GIFT_TYPE
      }).then((returnData) => {
        this.tableDataLoading = false
        this.tableData = returnData
      }).catch((err) => {
        this.tableDataLoading = false
        this.$message.error(err.message || '加载表白礼物失败')
      })
    },
    handleAvatarSuccess (file) {
      this.giftImg = file.data
    },
    addNotice () {
      this.dialogFormVisible = true
      this.title = '添加'
      this.giftId = ''
      this.giftImg = ''
      this.giftName = ''
      this.giftMoney = ''
      this.sort = ''
      this.status = 1
    },
    handleCurrentChange (val) {
      this.page = val
      this.dataSelect()
    },
    handleSizeChange (val) {
      this.limit = val
      this.dataSelect()
    },
    addNoticeTo () {
      if (!this.giftImg) {
        this.$message.warning('请上传礼物图片')
        return
      }
      if (!this.giftName) {
        this.$message.warning('请输入礼物名称')
        return
      }
      if (!this.giftMoney) {
        this.$message.warning('请输入金币价格')
        return
      }
      const isUpdate = this.title !== '添加'
      saveGift({
        giftImg: this.giftImg,
        giftId: this.giftId,
        giftName: this.giftName,
        giftMoney: this.giftMoney,
        giftType: CONFESSION_GIFT_TYPE,
        sort: this.sort,
        status: this.status
      }, isUpdate).then(() => {
        this.dialogFormVisible = false
        this.$message.success('操作成功')
        this.dataSelect()
      }).catch((err) => {
        this.$message.error(err.message || '保存失败')
      })
    },
    amendBanner (index, rows) {
      this.dialogFormVisible = true
      this.giftId = rows.giftId
      this.giftImg = rows.giftImg
      this.giftMoney = rows.giftMoney
      this.sort = rows.sort
      this.giftName = rows.giftName
      this.status = rows.status
      this.title = '修改'
    },
    deletes (row) {
      this.$confirm('确定删除该表白礼物？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        deleteGift(row.giftId).then(() => {
          this.$message.success('删除成功')
          this.dataSelect()
        }).catch((err) => {
          this.$message.error(err.message || '删除失败')
        })
      }).catch(() => {})
    },
    phoneSelect () {
      this.page = 1
      this.dataSelect()
    },
    cleans2 () {
      this.status1 = ''
      this.search = ''
      this.page = 1
      this.dataSelect()
    }
  },
  mounted () {
    this.dataSelect()
  }
}
</script>

<style>
</style>
