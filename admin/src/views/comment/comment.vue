<template>
  <div class="nf-comment-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">订单评价</span>
      <h2 class="nf-comment-page__title">评价管理</h2>
      <p class="nf-comment-page__desc">查看 Soulmate 订单用户评价与店员回复 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-star-on"></i>
        <span>筛选查询</span>
      </div>
      <div class="nf-filter-card__body nf-comment-page__filter-body">
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">订单编号</span>
          <el-input class="nf-comment-page__filter-input nf-comment-page__filter-input--md"
            @keydown.enter.native="soulmateSelect" clearable placeholder="请输入订单编号"
            v-model="soulmateOrderNo"></el-input>
        </div>
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">用户昵称</span>
          <el-input class="nf-comment-page__filter-input"
            @keydown.enter.native="soulmateSelect" clearable placeholder="请输入用户昵称"
            v-model="soulmateUserName"></el-input>
        </div>
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">手机号</span>
          <el-input class="nf-comment-page__filter-input"
            @keydown.enter.native="soulmateSelect" clearable placeholder="请输入手机号"
            v-model="soulmatePhone"></el-input>
        </div>
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">评价内容</span>
          <el-input class="nf-comment-page__filter-input nf-comment-page__filter-input--md"
            @keydown.enter.native="soulmateSelect" clearable placeholder="关键字"
            v-model="soulmateContent"></el-input>
        </div>
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">店员编号</span>
          <el-input class="nf-comment-page__filter-input nf-comment-page__filter-input--sm"
            @keydown.enter.native="soulmateSelect" clearable placeholder="店员编号"
            v-model="soulmateStaffNo"></el-input>
        </div>
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">店员名称</span>
          <el-input class="nf-comment-page__filter-input nf-comment-page__filter-input--sm"
            @keydown.enter.native="soulmateSelect" clearable placeholder="店员名称"
            v-model="soulmateStaffName"></el-input>
        </div>
        <div class="nf-comment-page__filter-field">
          <span class="nf-comment-page__filter-label">评价等级</span>
          <el-select v-model="soulmateFilter" class="nf-comment-page__filter-input nf-comment-page__filter-input--sm"
            @change="soulmateSelect">
            <el-option v-for="item in soulmateFilterOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-comment-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="soulmateSelect">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="soulmateClean">重置</el-button>
          <el-button size="mini" type="primary" icon="document" @click="soulmateDataSelect">刷新</el-button>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-list-tabs nf-comment-page__tabs">
      <!-- Soulmate 订单评价（主 Tab，对接 /admin/reviews） -->
      <el-tab-pane label="Soulmate评价" name="soulmate">
        <div class="nf-table-card nf-comment-page__tab-body nf-fade-up nf-fade-up--delay-2">
          <el-table v-loading="soulmateTableLoading" :data="soulmateTableData.list" class="nf-comment-table">
            <el-table-column prop="reviewId" label="评价编号" width="120"></el-table-column>
            <el-table-column prop="orderNo" label="订单编号" width="160"></el-table-column>
            <el-table-column prop="userName" label="用户昵称" width="120">
              <template slot-scope="scope">
                <span class="nf-comment-page__link"
                  @click="updates(scope.row)">{{ scope.row.userName || '未绑定' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="userPhone" label="手机号" width="120"></el-table-column>
            <el-table-column prop="staffName" label="接单店员" width="120">
              <template slot-scope="scope">
                <span>{{ scope.row.staffName || '-' }}</span>
                <span v-if="scope.row.staffNo" class="nf-comment-page__sub-text">({{ scope.row.staffNo }})</span>
              </template>
            </el-table-column>
            <el-table-column prop="score" label="评分" width="70">
              <template slot-scope="scope">
                <span>{{ scope.row.score != null ? scope.row.score : '暂无' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="level" label="评价等级" width="90">
              <template slot-scope="scope">
                <span v-if="scope.row.level === 'good'" class="nf-comment-page__level-tag is-good">好评</span>
                <span v-else-if="scope.row.level === 'medium'" class="nf-comment-page__level-tag is-medium">中评</span>
                <span v-else>{{ scope.row.level || '-' }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="content" label="评价内容" min-width="160"></el-table-column>
            <el-table-column prop="images" label="评价图片" width="120">
              <template slot-scope="scope">
                <div v-if="!scope.row.images || scope.row.images.length === 0">暂无图片</div>
                <div v-else class="nf-comment-page__img-list">
                  <div v-for="(img, idx) in scope.row.images" :key="idx" class="nf-comment-page__img-item">
                    <el-popover placement="top-start" title="" trigger="hover">
                      <img class="nf-comment-page__thumb" :src="img" alt="" slot="reference">
                      <img class="nf-comment-page__thumb-preview" :src="img" alt="">
                    </el-popover>
                  </div>
                </div>
              </template>
            </el-table-column>
            <el-table-column prop="merchantReply" label="店员回复" width="120">
              <template slot-scope="scope">
                <el-button v-if="scope.row.merchantReply" size="mini" type="text"
                  @click="showMerchantReply(scope.row)">查看回复</el-button>
                <span v-else class="nf-comment-page__sub-text">暂无回复</span>
              </template>
            </el-table-column>
            <el-table-column prop="createdAt" label="评价时间" width="160"></el-table-column>
          </el-table>
          <div class="nf-comment-page__pagination">
            <el-pagination @size-change="soulmateSizeChange" @current-change="soulmatePageChange"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="soulmateLimit" :current-page="soulmatePage"
              layout="total,sizes, prev, pager, next" :total="soulmateTableData.totalCount">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane v-if="false" label="技能评论" name="first">
        <div class="nf-table-card nf-comment-page__tab-body">
          <div class="nf-comment-page__filter-body nf-comment-page__filter-body--inline">
            <div class="nf-comment-page__filter-field">
              <span class="nf-comment-page__filter-label">用户昵称</span>
              <el-input class="nf-comment-page__filter-input" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
                v-model="userName"></el-input>
            </div>
            <div class="nf-comment-page__filter-field">
              <span class="nf-comment-page__filter-label">手机号</span>
              <el-input class="nf-comment-page__filter-input" @keydown.enter.native="select" clearable placeholder="请输入手机号"
                v-model="phone"></el-input>
            </div>
            <div class="nf-comment-page__filter-field">
              <span class="nf-comment-page__filter-label">评论内容/关键字</span>
              <el-input class="nf-comment-page__filter-input nf-comment-page__filter-input--lg" @keydown.enter.native="select" clearable placeholder="请输入评论内容/关键字"
                v-model="content"></el-input>
            </div>
            <div class="nf-comment-page__filter-actions">
              <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
              <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
              <el-button size="mini" type="primary" icon="document" @click="refresh">刷新</el-button>
            </div>
          </div>
          <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-comment-table">
            <el-table-column prop="id" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="userName" label="用户昵称" width="150">
              <template slot-scope="scope">
                <span class="nf-comment-page__link"
                  @click="updates(scope.row)">{{scope.row.userName ? scope.row.userName : '未绑定'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="avatar" label="头像">
              <template slot-scope="scope">
                <img :src="scope.row.avatar" alt="" width="60" height="60">
              </template>
            </el-table-column>
            <el-table-column prop="content" label="评论内容">
            </el-table-column>
            <el-table-column prop="score" label="评分">
              <template slot-scope="scope">
                <span>{{scope.row.score?scope.row.score:'暂无评分'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
            </el-table-column>
            <el-table-column fixed="right" label="操作" width="150">
              <template slot-scope="scope">
                <el-button size="mini" type="danger" :disabled="!isAuth('comment:delete')"
                  @click="deletes(scope.row)">删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-comment-page__pagination">
            <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
              layout="total,sizes, prev, pager, next" :total="tableData.totalCount">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>

      <el-tab-pane v-if="false" label="动态评论" name="scond">
        <div class="nf-table-card nf-comment-page__tab-body">
          <div class="nf-comment-page__filter-body nf-comment-page__filter-body--inline">
            <div class="nf-comment-page__filter-field">
              <span class="nf-comment-page__filter-label">用户昵称</span>
              <el-input class="nf-comment-page__filter-input" @keydown.enter.native="selectDt" clearable placeholder="请输入用户昵称"
                v-model="userName"></el-input>
            </div>
            <div class="nf-comment-page__filter-field">
              <span class="nf-comment-page__filter-label">手机号</span>
              <el-input class="nf-comment-page__filter-input" @keydown.enter.native="selectDt" clearable placeholder="请输入手机号"
                v-model="phone"></el-input>
            </div>
            <div class="nf-comment-page__filter-field">
              <span class="nf-comment-page__filter-label">评论内容/关键字</span>
              <el-input class="nf-comment-page__filter-input nf-comment-page__filter-input--lg" @keydown.enter.native="selectDt" clearable placeholder="请输入评论内容/关键字"
                v-model="content"></el-input>
            </div>
            <div class="nf-comment-page__filter-actions">
              <el-button size="mini" type="primary" icon="document" @click="selectDt">查询</el-button>
              <el-button size="mini" type="primary" icon="document" @click="cleansDt">重置</el-button>
              <el-button size="mini" type="primary" icon="document" @click="refreshDt">刷新</el-button>
            </div>
          </div>
          <el-table v-loading="tableDataLoading" :data="tableData.records" class="nf-comment-table">
            <el-table-column prop="commentId" label="编号" width="80">
            </el-table-column>
            <el-table-column prop="nickName" label="用户昵称" width="150">
              <template slot-scope="scope">
                <span class="nf-comment-page__link"
                  @click="updates(scope.row)">{{scope.row.nickName ? scope.row.nickName : '未绑定'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="imageUrl" label="头像">
              <template slot-scope="scope">
                <img :src="scope.row.imageUrl" alt="" width="60" height="60">
              </template>
            </el-table-column>
            <el-table-column prop="content" label="评论内容">
            </el-table-column>
            <el-table-column prop="phone" label="手机号">
            </el-table-column>
            <el-table-column prop="score" label="评分">
              <template slot-scope="scope">
                <span>{{scope.row.score?scope.row.score:'暂无评分'}}</span>
              </template>
            </el-table-column>
            <el-table-column prop="createTime" label="创建时间" width="180">
            </el-table-column>
            <el-table-column fixed="right" label="操作" width="150">
              <template slot-scope="scope">
                <el-button size="mini" type="danger" :disabled="!isAuth('comment:delete')"
                  @click="pldeletes(scope.row)">删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          <div class="nf-comment-page__pagination">
            <el-pagination @size-change="handleSizeChangeDt" @current-change="handleCurrentChangeDt"
              :page-sizes="[10, 20, 30, 50, 100]" :page-size="size" :current-page="page"
              layout="total,sizes, prev, pager, next" :total="tableData.total">
            </el-pagination>
          </div>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 店员回复查看 -->
    <el-dialog title="店员回复" :visible.sync="merchantReplyVisible" center class="nf-comment-dialog">
      <div class="nf-comment-page__reply-content">{{ merchantReplyContent || '暂无回复内容' }}</div>
      <div slot="footer" class="dialog-footer">
        <el-button type="primary" @click="merchantReplyVisible = false">关 闭</el-button>
      </div>
    </el-dialog>
    <!-- 回复 -->
    <el-dialog title="回复" :visible.sync="dialogFormVisible" center class="nf-comment-dialog">
      <el-form :model="form">
        <el-form-item label="回复内容：" :label-width="formLabelWidth">
          <el-input v-model="form.reply" type="textarea" :rows="4" style="width:65%;"
            placeholder="请输入回复内容">
          </el-input>
        </el-form-item>
      </el-form>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="replyNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    fetchAdminReviews,
    normalizeReviewPage,
    REVIEW_FILTER_OPTIONS
  } from '@/api/soulmate/review'

  export default {
    data () {
      return {
        // Soulmate 评价 Tab
        soulmatePage: 1,
        soulmateLimit: 10,
        soulmateOrderNo: '',
        soulmateUserName: '',
        soulmatePhone: '',
        soulmateContent: '',
        soulmateStaffNo: '',
        soulmateStaffName: '',
        soulmateFilter: '',
        soulmateFilterOptions: REVIEW_FILTER_OPTIONS,
        soulmateTableLoading: false,
        soulmateTableData: { list: [], totalCount: 0 },
        merchantReplyVisible: false,
        merchantReplyContent: '',
        size: 10,
        page: 1,
        goodsId: '',
        form: {
          commentId: '',
          reply: ''
        },
        scoreType: 0,
        scoreTypes: [{
          value: 0,
          label: '全部'
        },
        {
          value: 1,
          label: '好评'
        },
        {
          value: 2,
          label: '中评'
        },
        {
          value: 3,
          label: '差评'
        }
        ],
        formLabelWidth: '200px',
        tableDataLoading: false,
        dialogFormVisible: false,
        tableData: [],
        content: '',
        title: '',
        userName: '',
        phone: '',
        activeName: 'soulmate'

      }
    },
    methods: {
      // Soulmate 评价列表
      soulmateDataSelect () {
        this.soulmateTableLoading = true
        fetchAdminReviews({
          page: this.soulmatePage,
          limit: this.soulmateLimit,
          orderNo: this.soulmateOrderNo || undefined,
          userName: this.soulmateUserName || undefined,
          phone: this.soulmatePhone || undefined,
          content: this.soulmateContent || undefined,
          staffNo: this.soulmateStaffNo || undefined,
          staffName: this.soulmateStaffName || undefined,
          filter: this.soulmateFilter || undefined
        }).then((pageVo) => {
          this.soulmateTableLoading = false
          this.soulmateTableData = normalizeReviewPage(pageVo)
        }).catch((err) => {
          this.soulmateTableLoading = false
          this.$message.error(err.message || '加载 Soulmate 评价失败')
        })
      },
      soulmateSelect () {
        this.soulmatePage = 1
        this.soulmateDataSelect()
      },
      soulmateClean () {
        this.soulmateOrderNo = ''
        this.soulmateUserName = ''
        this.soulmatePhone = ''
        this.soulmateContent = ''
        this.soulmateStaffNo = ''
        this.soulmateStaffName = ''
        this.soulmateFilter = ''
        this.soulmatePage = 1
        this.soulmateDataSelect()
      },
      soulmateSizeChange (val) {
        this.soulmateLimit = val
        this.soulmateDataSelect()
      },
      soulmatePageChange (val) {
        this.soulmatePage = val
        this.soulmateDataSelect()
      },
      showMerchantReply (row) {
        this.merchantReplyContent = row.merchantReply || ''
        this.merchantReplyVisible = true
      },
      // 返回上一级
      prev () {
        this.$router.back()
      },
      handleSizeChange (val) {
        this.size = val
        this.dataSelect()
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      handleSizeChangeDt (val) {
        this.size = val
        this.dataSelectDt()
      },
      handleCurrentChangeDt (val) {
        this.page = val
        this.dataSelectDt()
      },
      // tabs切换
      handleClick (tab, event) {
        if (tab._props.label == 'Soulmate评价') {
          this.soulmatePage = 1
          this.soulmateDataSelect()
          return
        }
        this.phone = ''
        this.page = 1
        this.userName = ''
        if (tab._props.label == '技能评论') {
          this.dataSelect()
        }
        if (tab._props.label == '动态评论') {
          this.dataSelectDt()
        }
      },
      // 刷新
      refresh () {
        this.dataSelect()
      },
      // 搜索
      select () {
        this.page = 1
        this.dataSelect()
      },
      // 重置
      cleans () {
        this.title = ''
        this.userName = ''
        this.phone = ''
        this.content = ''
        this.page = 1
        this.dataSelect()
      },
      // 刷新
      refreshDt () {
        this.dataSelectDt()
      },
      // 搜索
      selectDt () {
        this.page = 1
        this.dataSelectDt()
      },
      // 重置
      cleansDt () {
        this.userName = ''
        this.phone = ''
        this.content = ''
        this.page = 1
        this.dataSelectDt()
      },
      // 回复
      replyClick (row) {
        this.dialogFormVisible = true
        this.form.commentId = row.commentId
        this.form.reply = row.reply
      },
      replyNoticeTo () {
        this.$http({
          url: this.$http.adornUrl('/selfGoodsComment/reply'),
          method: 'get',
          params: this.$http.adornParams({
            'commentId': this.form.commentId,
            'reply': this.form.reply
          })
        }).then(({
          data
        }) => {
          this.$message({
            message: '回复成功',
            type: 'success',
            duration: 1500,
            onClose: () => {
              this.dataSelect()
            }
          })
          this.dialogFormVisible = false
        })
      },
      // 删除评论
      deletes (row) {
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`takingComment/deleteOrderTakingComment/${row.id}`),
            method: 'post',
            params: this.$http.adornParams({})
          }).then(({
            data
          }) => {
            if (data.code == 0) {
              this.$message({
                message: '删除成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            } else {
              this.$message({
                message: data.msg,
                type: 'warning',
                duration: 1500,
                onClose: () => {}
              })
            }
          })
        }).catch(() => {})
      },
      // 获取技能评论数据
      dataSelect () {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('takingComment/selectOrderTakingComment'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.size,
            'userName': this.userName,
            'content': this.content,
            'phone': this.phone
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.tableData = returnData
        })
      },
      // 获取动态评论
      dataSelectDt () {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('app/gambit/selectCommentPageAdmin'),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.size,
            'userName': this.userName,
            'content': this.content,
            'phone': this.phone
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.tableData = returnData
        })
      },
      // 详情跳转
      updates (row) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: row.userId
          }
        })
      },
      // 商品跳转
      toGoods (title) {
        this.$router.push({
          path: '/shopAdmin1',
          query: {
            title: title
          }
        })
      },
      // 删除动态评论
      pldeletes (row) {
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`gambit/deleteCommentById`),
            method: 'post',
            params: this.$http.adornParams({
              'commentId': row.commentId
            })
          }).then(({
            data
          }) => {
            this.$message({
              message: '删除成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.dataSelectDt()
              }
            })
          })
        })
      }
    },
    activated () {
      if (this.activeName === 'soulmate') {
        this.soulmateDataSelect()
      } else if (this.activeName === 'first') {
        this.dataSelect()
      } else if (this.activeName === 'scond') {
        this.dataSelectDt()
      }
    },
    mounted () {
      this.soulmateDataSelect()
    }
  }
</script>

<style scoped>
  .nf-comment-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-comment-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-comment-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-comment-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-comment-page__filter-body--inline {
    margin-bottom: 16px;
    padding-bottom: 12px;
    border-bottom: 1px solid #e8eaed;
  }

  .nf-comment-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-comment-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-comment-page__filter-input {
    width: 150px;
  }

  .nf-comment-page__filter-input--sm {
    width: 120px;
  }

  .nf-comment-page__filter-input--md {
    width: 160px;
  }

  .nf-comment-page__filter-input--lg {
    width: 200px;
  }

  .nf-comment-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-comment-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-comment-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-comment-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-comment-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-comment-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-comment-page__tabs >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-comment-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-comment-table {
    width: 100%;
  }

  .nf-comment-table::before {
    display: none;
  }

  .nf-comment-page__tab-body .el-table td,
  .nf-comment-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-comment-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-comment-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-comment-page__link {
    color: #7a59ff;
    cursor: pointer;
    transition: color 180ms ease;
  }

  .nf-comment-page__link:hover {
    color: #5126ff;
  }

  .nf-comment-page__sub-text {
    color: #999;
  }

  .nf-comment-page__level-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-comment-page__level-tag.is-good {
    color: #67c23a;
    background: #f0f9eb;
  }

  .nf-comment-page__level-tag.is-medium {
    color: #e6a23c;
    background: #fdf6ec;
  }

  .nf-comment-page__img-list {
    display: flex;
    flex-wrap: wrap;
  }

  .nf-comment-page__img-item {
    margin: 2px;
  }

  .nf-comment-page__thumb {
    width: 50px;
    height: 50px;
    border-radius: 6px;
    object-fit: cover;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-comment-page__thumb-preview {
    width: 200px;
    height: 200px;
    border-radius: 8px;
    object-fit: cover;
  }

  .nf-comment-page__tab-body .el-table tr:hover .nf-comment-page__thumb {
    transform: scale(1.04);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.15);
  }

  .nf-comment-page__tab-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-comment-page__tab-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-comment-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-comment-page__reply-content {
    padding: 10px 20px;
    line-height: 1.6;
    color: #303133;
  }

  .nf-comment-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-comment-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-comment-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-comment-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-comment-page {
      padding: 12px;
    }

    .nf-comment-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-comment-page__filter-input,
    .nf-comment-page__filter-input--sm,
    .nf-comment-page__filter-input--md,
    .nf-comment-page__filter-input--lg {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-comment-page__filter-actions .el-button--mini,
    .nf-comment-page__thumb,
    .nf-comment-page__tab-body .el-button--mini,
    .nf-comment-page__link,
    .nf-comment-page__level-tag {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
