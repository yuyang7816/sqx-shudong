<template>
  <div class="nf-message-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">反馈中心</span>
      <h2 class="nf-message-page__title">反馈中心</h2>
      <p class="nf-message-page__desc">处理用户反馈与官方公告 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-chat-dot-round"></i>
        <span>筛选查询</span>
      </div>
      <div v-show="activeName === 'first'" class="nf-filter-card__body nf-message-page__filter-body">
        <div class="nf-message-page__filter-field">
          <span class="nf-message-page__filter-label">反馈编号</span>
          <el-input class="nf-message-page__filter-input" @keydown.enter.native="feedbackSelect" clearable
            placeholder="请输入反馈编号" v-model="feedbackNo"></el-input>
        </div>
        <div class="nf-message-page__filter-field">
          <span class="nf-message-page__filter-label">反馈类型</span>
          <el-select v-model="feedbackType" class="nf-message-page__filter-input nf-message-page__filter-input--sm"
            @change="feedbackSelect">
            <el-option v-for="item in feedbackTypeOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-message-page__filter-field">
          <span class="nf-message-page__filter-label">处理状态</span>
          <el-select v-model="feedbackStatus" class="nf-message-page__filter-input nf-message-page__filter-input--sm"
            @change="feedbackSelect">
            <el-option v-for="item in feedbackStatusOptions" :key="item.value" :label="item.label" :value="item.value">
            </el-option>
          </el-select>
        </div>
        <div class="nf-message-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="feedbackSelect">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="feedbackClean">重置</el-button>
        </div>
      </div>
      <div v-show="activeName === 'six'" class="nf-filter-card__body nf-message-page__filter-body nf-message-page__filter-body--end">
        <div class="nf-message-page__filter-actions">
          <el-button :disabled="!isAuth('message:push')" size="mini" type="primary" icon="document"
            @click="magNotice">消息推送</el-button>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-list-tabs nf-message-page__tabs">
    <!-- Soulmate 用户反馈/投诉/注销申请（对接 /admin/feedbacks） -->
    <el-tab-pane label="用户反馈" name="first">
      <div class="nf-table-card nf-message-page__tab-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="feedbackTableLoading" :data="feedbackTableData.list" class="nf-message-table">
        <el-table-column prop="feedbackNo" label="反馈编号" width="150"></el-table-column>
        <el-table-column prop="typeLabel" label="反馈类型" width="110">
          <template slot-scope="scope">
            <el-tag v-if="scope.row.type === feedbackTypeAccountCancel" type="danger" size="mini">注销申请</el-tag>
            <span v-else>{{ scope.row.typeLabel || scope.row.type }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="userPhone" label="用户手机号" width="120"></el-table-column>
        <el-table-column prop="contact" label="联系方式" width="120"></el-table-column>
        <el-table-column prop="detail" label="反馈详情" min-width="180"></el-table-column>
        <el-table-column prop="fromScene" label="来源场景" width="110"></el-table-column>
        <el-table-column prop="images" label="图片" width="120">
          <template slot-scope="scope">
            <div v-if="!scope.row.images || scope.row.images.length === 0">暂无</div>
            <div v-else class="nf-message-page__thumb-wrap">
              <div v-for="(img, idx) in scope.row.images" :key="idx" class="nf-message-page__thumb-item">
                <el-popover placement="top-start" title="" trigger="hover">
                  <img style="width: 50px; height: 50px" :src="img" alt="" slot="reference">
                  <img style="width: 300px; height: auto" :src="img" alt="">
                </el-popover>
              </div>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="statusText" label="状态" width="120">
          <template slot-scope="scope">
            <span v-if="scope.row.status === 'pending'"
              class="nf-message-page__status-tag is-pending">{{ scope.row.statusText || '待处理' }}</span>
            <span v-else class="nf-message-page__status-tag is-success">{{ scope.row.statusText || '已处理' }}</span>
          </template>
        </el-table-column>
        <el-table-column prop="submittedAt" label="提交时间" width="150"></el-table-column>
        <el-table-column prop="auditRemark" label="审核备注" width="120"></el-table-column>
        <el-table-column prop="auditTime" label="审核时间" width="150"></el-table-column>
        <el-table-column label="操作" width="100" fixed="right">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" v-if="scope.row.status === 'pending'"
              @click="feedbackAuditClick(scope.row)">审核</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-message-page__pagination">
        <el-pagination @size-change="feedbackSizeChange" @current-change="feedbackPageChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="feedbackLimit" :current-page="feedbackPage"
          layout="total,sizes, prev, pager, next,jumper" :total="feedbackTableData.totalCount">
        </el-pagination>
      </div>
      </div>
    </el-tab-pane>
    <el-tab-pane v-if="false" label="投诉消息" name="second">
      <span>投诉类型：</span>
      <el-select v-model="platform1" style="width:150px;margin-left: 10px;" @change="animeDat4(platform1)">
        <el-option v-for="item in platformList" :key="item.id" :label="item.name" :value="item.id">
        </el-option>
      </el-select>&nbsp;&nbsp;&nbsp;
      <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="primary"
        icon="document" @click="magNotice">消息推送</el-button>
      <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="danger"
        icon="document" @click="magNoticeDx">短信推送</el-button>
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="userName" label="投诉用户">
          <template slot-scope="scope">
            <!-- <div style="color: #0066CC;cursor: pointer;" @click="updataDetails(scope.row.userId)">
              {{scope.row.userName}}
            </div> -->
            <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary"
              :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.userId)">
              {{scope.row.userName ? scope.row.userName : '未绑定'}}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="userName" label="被投诉用户">
          <template slot-scope="scope">
            <!-- <div style="color: #0066CC;cursor: pointer;" @click="updataDetails(scope.row.byUserId)">
              {{scope.row.byUserName}}
            </div> -->
            <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary"
              :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.byUserId)">
              {{scope.row.byUserName ? scope.row.byUserName : '未绑定'}}
            </el-button>
          </template>
        </el-table-column>
        <el-table-column prop="platform" label="投诉类型">
          <template slot-scope="scope">
            <div v-if="scope.row.platform==1">聊天投诉</div>
            <div v-if="scope.row.platform==2">用户投诉</div>
            <div v-if="scope.row.platform==3">动态投诉</div>
            <div v-if="scope.row.platform==4">服务投诉</div>
          </template>
        </el-table-column>
        <!-- <el-table-column prop="title" label="投诉标题">
        </el-table-column> -->
        <el-table-column prop="content" label="投诉内容" width="200">
        </el-table-column>
        <el-table-column prop="image" label="图片" width="150">
          <template slot-scope="scope">
            <!-- <img :src="scope.row.goodsCover" alt="" width="60" height="60"> -->
            <div v-for="(item,index) in scope.row.image" :key="index"
              style="display: inline-block; margin: 3px;">
              <el-popover placement="top-start" title="" trigger="hover">
                <img style="width: 50px; height: 50px" :src="item" alt="" slot="reference">
                <img style="width: 300px; height: auto" :src="item" alt="">
              </el-popover>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="状态">
          <template slot-scope="scope">
            <div v-if="scope.row.status==0">待审核</div>
            <div v-else>已审核</div>
          </template>
        </el-table-column>
        <el-table-column prop="status" label="处理结果">
          <template slot-scope="scope">
            <div v-if="scope.row.status==0">待处理</div>
            <div v-if="scope.row.status==1">不处理</div>
            <div v-if="scope.row.status==2">已封号</div>
            <div v-if="scope.row.status==3">已删除</div>
            <div v-if="scope.row.status==4">已处理</div>
          </template>
        </el-table-column>
        <el-table-column prop="auditContent" label="审核内容">
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间">
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <el-button size="mini" type="primary" v-if="scope.row.status==0"
              @click="refuseClick(scope.row)">处理
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </el-tab-pane>
    <el-tab-pane v-if="false" label="用户消息" name="fourth">
      <div style="float: right;margin-right:2%;">
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="primary"
          icon="document" @click="magNotice">消息推送</el-button>
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="danger"
          icon="document" @click="magNoticeDx">短信推送</el-button>
      </div>
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="userName" label="用户名称">
        </el-table-column>
        <el-table-column prop="title" label="消息标题">
        </el-table-column>
        <el-table-column prop="content" label="消息内容">
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间">
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <!-- <el-button size="mini" type="primary" @click="updataDetails(scope.row)">用户详情
            </el-button> -->
            <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary"
              :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.userId)">
              用户详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </el-tab-pane>
    <el-tab-pane v-if="false" label="订单消息" name="fiveth">
      <div style="float: right;margin-right:2%;">
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="primary"
          icon="document" @click="magNotice">消息推送</el-button>
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="danger"
          icon="document" @click="magNoticeDx">短信推送</el-button>
      </div>
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="userName" label="用户名称">
        </el-table-column>
        <el-table-column prop="title" label="消息标题">
        </el-table-column>
        <el-table-column prop="content" label="消息内容">
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间">
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <!-- <el-button size="mini" type="primary" @click="updataDetails(scope.row)">用户详情
            </el-button> -->
            <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary"
              :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.userId)">
              用户详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </el-tab-pane>
    <el-tab-pane v-if="false" label="约玩消息" name="seven">
      <!-- <div style="float: right;margin-right:2%;">
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="primary"
          icon="document" @click="magNotice">消息推送</el-button>
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini" type="danger"
          icon="document" @click="magNoticeDx">短信推送</el-button>
      </div> -->
      <el-table v-loading="tableDataLoading" :data="tableData.list">
        <el-table-column prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="userName" label="用户名称">
        </el-table-column>
        <el-table-column prop="title" label="消息标题">
        </el-table-column>
        <el-table-column prop="content" label="消息内容">
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间">
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <!-- <el-button size="mini" type="primary" @click="updataDetails(scope.row)">用户详情
            </el-button> -->
            <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary"
              :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.userId)">
              用户详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
    </el-tab-pane>
    <el-tab-pane label="官方公告" name="six">
      <div class="nf-table-card nf-message-page__tab-body nf-fade-up nf-fade-up--delay-2">
      <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-message-table">
        <el-table-column prop="id" label="编号" width="80">
        </el-table-column>
        <el-table-column prop="userName" label="用户名称">
        </el-table-column>
        <el-table-column prop="title" label="消息标题">
        </el-table-column>
        <el-table-column prop="content" label="消息内容">
        </el-table-column>
        <el-table-column prop="createAt" label="创建时间">
        </el-table-column>
        <el-table-column label="操作">
          <template slot-scope="scope">
            <!-- <el-button size="mini" type="primary" @click="updataDetails(scope.row)">用户详情
            </el-button> -->
            <el-button size="mini" class="nf-message-page__link-btn" type="primary"
              :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.userId)">
              用户详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="nf-message-page__pagination">
        <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
          layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
        </el-pagination>
      </div>
      </div>
    </el-tab-pane>
    <!-- <el-tab-pane label="消息推送" name="seventh">
      <div style="float: right;margin-right:2%;">
        <el-button style='margin: 10px 0;' :disabled="!isAuth('message:push')" size="mini"  type="primary" icon="document" @click="magNotice">消息推送</el-button>
      </div>
      <el-table
      v-loading="tableDataLoading"
        :data="tableData.list">
      <el-table-column
        fixed
       prop="id"
       label="编号"
       width="80">
       </el-table-column>
       <el-table-column
        prop="userName"
        label="用户名称">
        </el-table-column>
        <el-table-column
         prop="title"
         label="消息标题">
         </el-table-column>
        <el-table-column
        prop="content"
        label="消息内容"
        width="280">
        </el-table-column>
        <el-table-column
        prop="createAt"
        label="创建时间">
        </el-table-column>
        <el-table-column
          label="操作"
        width="120">
          <template slot-scope="scope">
            <el-button
              size="mini"
              type="primary"
              @click="updataDetails(scope.row)">用户详情
            </el-button>
            <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary" :disabled="!isAuth('userList:viewDetails')" @click="updataDetails(scope.row.userId)">
              用户详情
            </el-button>
          </template>
        </el-table-column>
      </el-table>
      <div style="text-align: center;margin-top: 10px;">
        <el-pagination
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
          :page-sizes="[5, 10, 20, 50, 100]"
          :page-size="limit"
          :current-page="page"
          layout="total,sizes, prev, pager, next,jumper"
          :total="tableData.totalCount">
        </el-pagination>
      </div>
    </el-tab-pane> -->
    </el-tabs>

    <!-- 消息推送 -->
    <el-dialog title="消息推送" :visible.sync="dialogFormVisible2" center class="nf-message-dialog">
      <div style="margin-bottom: 10px;" v-if="state==6">
        <span style="width: 200px;display: inline-block;text-align: right;">选择：</span>
        <el-select v-model="flag" placeholder="请选择类型" style="width:50%">
          <el-option v-for="item in flags" :key="item.value" :label="item.label" :value="item.value">
          </el-option>
        </el-select>&nbsp;&nbsp;&nbsp;&nbsp;
      </div>
      <div style="margin-bottom: 10px;" v-if="flag==1">
        <span style="width: 200px;display: inline-block;text-align: right;">用户手机号：</span>
        <el-input style="width: 50%;" v-model="phone" placeholder="请输入用户手机号"></el-input>
      </div>
      <div style="margin-bottom: 10px;" v-if="state==6">
        <span style="width: 200px;display: inline-block;text-align: right;">消息标题：</span>
        <span>官网公告</span>
      </div>
      <div style="margin-bottom: 10px;" v-else>
        <span style="width: 200px;display: inline-block;text-align: right;">消息标题：</span>
        <el-input style="width: 50%;" v-model="title" placeholder="请输入消息标题"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span
          style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">消息内容：</span>
        <el-input style="width: 50%;" type="textarea" rows="4" v-model="content" placeholder="请输入消息内容">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible2 = false">取 消</el-button>
        <el-button type="primary" @click="magNoticeTo()">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 反馈审核 -->
    <el-dialog title="反馈审核" :visible.sync="feedbackAuditVisible" center class="nf-message-dialog">
      <div style="margin-bottom: 10px;" v-if="feedbackAuditRow && feedbackAuditRow.type === feedbackTypeAccountCancel">
        <el-tag type="danger">注销账号申请</el-tag>
        <span style="margin-left:10px;color:#999;">审核通过后将冻结用户账号</span>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">审核结果：</span>
        <el-radio-group v-model="feedbackAuditAction">
          <el-radio label="approve">通过</el-radio>
          <el-radio label="reject">驳回</el-radio>
        </el-radio-group>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;position: relative;top: -50px;">审核备注：</span>
        <el-input style="width:50%;" v-model="feedbackAuditRemark" type="textarea" :rows="3" placeholder="请输入审核备注">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="feedbackAuditVisible = false">取 消</el-button>
        <el-button type="primary" :loading="feedbackAuditLoading" @click="feedbackAuditSubmit">确 定</el-button>
      </div>
    </el-dialog>
    <el-dialog title="投诉处理" :visible.sync="dialogFormVisible" center class="nf-message-dialog">
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">审核结果：</span>
        <el-radio-group v-model="radio">
          <el-radio :label="0">通过</el-radio>
          <el-radio :label="1">驳回</el-radio>
        </el-radio-group>
      </div>
      <div style="margin-bottom: 10px;" v-if="radio===1">
        <span
          style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">驳回理由：</span>
        <el-input style="width:50%;" v-model="content" type="textarea" :rows="4" placeholder="请输入驳回理由">
        </el-input>
      </div>
      <div style="margin-bottom: 10px;" v-if="radio===0">
        <span style="width: 200px;display: inline-block;text-align: right;">处理结果：</span>
        <el-radio-group v-model="clStatus">
          <el-radio :label="0">封号</el-radio>
          <el-radio :label="1" v-if="platform==3||platform==4">删除</el-radio>
          <el-radio :label="2">其他</el-radio>
        </el-radio-group>
      </div>
      <div style="margin-bottom: 10px;" v-if="clStatus===2">
        <span
          style="width: 200px;display: inline-block;text-align: right;position: relative;top: -70px;">处理说明：</span>
        <el-input style="width:50%;" v-model="content" type="textarea" :rows="4" placeholder="请输入处理说明">
        </el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible = false">取 消</el-button>
        <el-button type="primary" @click="refuseto()">确 定</el-button>
      </div>
    </el-dialog>
    <!-- 短信推送 -->
    <el-dialog title="短信推送" :visible.sync="dialogFormVisibleDx" center class="nf-message-dialog">
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">用户手机号：</span>
        <el-input style="width: 50%;" v-model="phone" placeholder="请输入用户手机号"></el-input>
      </div>
      <div style="margin-bottom: 10px;">
        <span style="width: 200px;display: inline-block;text-align: right;">短信标题：</span>
        <span v-if="state==4">您好，您有一个订单请尽快处理</span>
        <span v-if="state==5||state==3">您好，您的账号存在违规</span>
        <!-- <el-input style="width: 50%;" v-model="title" placeholder="请输入消息标题"></el-input> -->
      </div>
      <div style="margin-bottom: 10px;">
        <span
          style="width: 200px;display: inline-block;text-align: right;position: relative;top: -65px;">原因：</span>
        <el-input style="width: 50%;" type="textarea" rows="4" v-model="content" placeholder="请输入原因"></el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisibleDx = false">取 消</el-button>
        <el-button type="primary" @click="magNoticeToDx()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import {
    fetchAdminFeedbacks,
    auditAdminFeedback,
    freezeUserAccount,
    normalizeFeedbackPage,
    FEEDBACK_TYPE_OPTIONS,
    FEEDBACK_STATUS_OPTIONS,
    FEEDBACK_TYPE_ACCOUNT_CANCEL
  } from '@/api/soulmate/feedback'

  export default {
    data () {
      return {
        // Soulmate 反馈 Tab
        feedbackPage: 1,
        feedbackLimit: 10,
        feedbackNo: '',
        feedbackType: '',
        feedbackStatus: '',
        feedbackTypeOptions: FEEDBACK_TYPE_OPTIONS,
        feedbackStatusOptions: FEEDBACK_STATUS_OPTIONS,
        feedbackTypeAccountCancel: FEEDBACK_TYPE_ACCOUNT_CANCEL,
        feedbackTableLoading: false,
        feedbackTableData: { list: [], totalCount: 0 },
        feedbackAuditVisible: false,
        feedbackAuditLoading: false,
        feedbackAuditRow: null,
        feedbackAuditAction: '',
        feedbackAuditRemark: '',
        limit: 5,
        page: 1,
        state: 2,
        url: '',
        title: '',
        type: '',
        id: '',
        types: [{
          value: 'word',
          label: '文字'
        },
        {
          value: 'url',
          label: '链接'
        }
        ],
        form: {
          id: '',
          title: '',
          url: '',
          type: '',
          state: '',
          types: [{
            value: 'word',
            label: '文字'
          },
          {
            value: 'url',
            label: '链接'
          }
          ]
        },
        phone: '',
        content: '',
        flag: 1,
        flags: [{
          value: 1,
          label: '单个用户'
        },
        {
          value: 2,
          label: '全部用户'
        }
        ],
        formLabelWidth: '200px',
        activeName: 'first',
        tableDataLoading: false,
        dialogFormVisible1: false,
        dialogFormVisible2: false,
        dialogFormVisible: false,
        tableData: [],
        radio: '',
        clStatus: '',
        messageId: '',
        platform: '',
        platform1: '',
        platformList: [{
          id: '',
          name: '全部'
        },
        {
          id: 1,
          name: '聊天投诉'
        },
        {
          id: 2,
          name: '用户投诉'
        },
        {
          id: 3,
          name: '动态投诉'
        },
        {
          id: 4,
          name: '服务投诉'
        }
        ],
        dialogFormVisibleDx: false

      }
    },
    methods: {
      // Soulmate 反馈列表
      feedbackDataSelect () {
        this.feedbackTableLoading = true
        fetchAdminFeedbacks({
          page: this.feedbackPage,
          limit: this.feedbackLimit,
          feedbackNo: this.feedbackNo || undefined,
          type: this.feedbackType || undefined,
          status: this.feedbackStatus || undefined
        }).then((pageVo) => {
          this.feedbackTableLoading = false
          this.feedbackTableData = normalizeFeedbackPage(pageVo)
        }).catch((err) => {
          this.feedbackTableLoading = false
          this.$message.error(err.message || '加载反馈列表失败')
        })
      },
      feedbackSelect () {
        this.feedbackPage = 1
        this.feedbackDataSelect()
      },
      feedbackClean () {
        this.feedbackNo = ''
        this.feedbackType = ''
        this.feedbackStatus = ''
        this.feedbackPage = 1
        this.feedbackDataSelect()
      },
      feedbackSizeChange (val) {
        this.feedbackLimit = val
        this.feedbackDataSelect()
      },
      feedbackPageChange (val) {
        this.feedbackPage = val
        this.feedbackDataSelect()
      },
      feedbackAuditClick (row) {
        this.feedbackAuditRow = row
        this.feedbackAuditAction = ''
        this.feedbackAuditRemark = ''
        this.feedbackAuditVisible = true
      },
      feedbackAuditSubmit () {
        if (!this.feedbackAuditAction) {
          this.$message.warning('请选择审核结果')
          return
        }
        var row = this.feedbackAuditRow
        if (!row || !row.feedbackNo) {
          return
        }
        this.feedbackAuditLoading = true
        var self = this
        auditAdminFeedback(row.feedbackNo, {
          action: this.feedbackAuditAction,
          remark: this.feedbackAuditRemark || ''
        }).then(function () {
          // 注销申请审核通过后冻结用户
          if (self.feedbackAuditAction === 'approve' &&
            row.type === FEEDBACK_TYPE_ACCOUNT_CANCEL && row.userId) {
            return freezeUserAccount(row.userId)
          }
        }).then(function () {
          self.feedbackAuditLoading = false
          self.feedbackAuditVisible = false
          self.$message.success('审核成功')
          self.feedbackDataSelect()
        }).catch(function (err) {
          self.feedbackAuditLoading = false
          self.$message.error(err.message || '审核失败')
        })
      },
      // 详情跳转
      updataDetails (userId) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: userId
          }
        })
      },
      handleSizeChange (val) {
        this.limit = val
        this.dataSelect()
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      handleClick (tab, event) {
        if (tab._props.label == '用户反馈') {
          this.feedbackPage = 1
          this.feedbackLimit = 10
          this.feedbackDataSelect()
          return
        }
        if (tab._props.label == '投诉消息') {
          this.page = 1
          this.limit = 5
          this.state = 3
          this.platform1 = ''
          this.dataSelect()
        }
        if (tab._props.label == '用户消息') {
          this.page = 1
          this.limit = 5
          this.state = 5
          this.dataSelect()
        }
        if (tab._props.label == '订单消息') {
          this.page = 1
          this.limit = 5
          this.state = 4
          this.dataSelect()
        }
        if (tab._props.label == '消息推送') {
          this.page = 1
          this.limit = 5
          this.state = 8
          this.dataSelect()
        }

        if (tab._props.label == '官方公告') {
          this.page = 1
          this.limit = 5
          this.state = 6
          this.dataSelect()
        }
        if (tab._props.label == '约玩消息') {
          this.page = 1
          this.limit = 5
          this.state = 7
          this.dataSelect()
        }
      },
      // 消息推送
      magNotice () {
        this.title = ''
        this.content = ''
        this.phone = ''
        this.flag = 1
        this.dialogFormVisible2 = true
      },
      // 消息推送
      magNoticeTo () {
        if (this.state == 6) {
          this.title = '官方公告'
          if (this.flag == '') {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '请选择类型',
              type: 'warning'
            })
            return
          }
        }

        if (this.title == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入标题',
            type: 'warning'
          })
          return
        }
        if (this.content == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入内容',
            type: 'warning'
          })
          return
        }
        if (this.flag == 1) {
          if (this.phone == '') {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '请输入用户手机号',
              type: 'warning'
            })
            return
          }
        }
        if (this.state == 3) {
          var state = 5
        } else {
          var state = this.state
        }
        this.$http({
          url: this.$http.adornUrl('cash/sendMsg'),
          method: 'get',
          params: this.$http.adornParams({
            'title': this.title,
            'content': this.content,
            'phone': this.phone,
            'flag': this.flag,
            'state': state

          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.dialogFormVisible2 = false
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {
                this.title = ''
                this.content = ''
                this.phone = ''
                this.flag = 1
                this.dataSelect()
              }
            })
          }
        })
        // }
        // if (this.flag == 2) {
        //   this.$http({
        //     url: this.$http.adornUrl('cash/sendMsg'),
        //     method: 'get',
        //     params: this.$http.adornParams({
        //       'title': this.title,
        //       'content': this.content,
        //       'flag': this.flag,
        //       'state': this.state,
        //     })
        //   }).then(({
        //     data
        //   }) => {

        //     if (data.code == 0) {
        //       this.$message({
        //         message: '操作成功',
        //         type: 'success',
        //         duration: 1500,
        //         onClose: () => {
        //           this.title = ''
        //           this.content = ''
        //           this.flag = ''
        //           this.dialogFormVisible2 = false
        //           this.dataSelect()
        //         }
        //       })
        //     }else{
        //       this.$message({
        //         message: data.msg,
        //         type: 'error',
        //         duration: 1500,
        //         onClose: () => {
        //           this.title = ''
        //           this.content = ''
        //           this.phone = ''
        //           this.flag = ''
        //           this.dataSelect()
        //         }
        //       })
        //     }
        //   })
        // }
      },
      // 短信推送
      magNoticeDx () {
        console.log('this.state', this.state)
        this.dialogFormVisibleDx = true
      },
      // 短信推送
      magNoticeToDx () {
        if (this.content == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入内容',
            type: 'warning'
          })
          return
        }
        if (this.phone == '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请输入用户手机号',
            type: 'warning'
          })
          return
        }
        if (this.state == 4) {
          var states = 'orders'
        }
        if (this.state == 5 || this.state == 3) {
          var states = 'weiGui'
        }
        this.$http({
          url: this.$http.adornUrl('cash/sendSms'),
          method: 'post',
          params: this.$http.adornParams({
            'content': this.content,
            'phone': this.phone,
            'state': states

          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.title = ''
                this.content = ''
                this.phone = ''
                this.flag = ''
                this.dialogFormVisibleDx = false
                this.dataSelect()
              }
            })
          } else {
            this.$message({
              message: data.msg,
              type: 'error',
              duration: 1500,
              onClose: () => {}
            })
          }
        })
      },
      // 获取数据列表
      dataSelect () {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl(`message/selectMessageByType`),
          method: 'get',
          params: this.$http.adornParams({
            'page': this.page,
            'limit': this.limit,
            'state': this.state,
            'platform': this.platform1
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          if (this.state == 2) {
            for (var i in data.data.list) {
              var a = data.data.list[i].content.toString()
              console.log('aaaaa', a)
              if (a == '我要注销账号！') {
                data.data.list[i].content = a
              } else {
                var b = JSON.parse(a)
                if (data.data.list[i].content) {
                  data.data.list[i].content = b.content
                }
              }
            }
          }
          for (var i in data.data.list) {
            if (data.data.list[i].image) {
              data.data.list[i].image = data.data.list[i].image.split(',')
            }
          }

          let returnData = data.data
          this.tableData = returnData
        })
      },
      // 审核弹框
      refuseClick (rows) {
        this.radio = ''
        this.clStatus = ''
        this.content = ''
        this.messageId = rows.id
        this.platform = rows.platform
        this.dialogFormVisible = true
      },
      // 提交审核
      refuseto () {
        if (this.radio === '') {
          this.$notify({
            title: '提示',
            duration: 1800,
            message: '请选择审核结果',
            type: 'warning'
          })
          return
        }
        if (this.radio === 1) {
          if (this.content == '') {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '请输入拒绝理由',
              type: 'warning'
            })
            return
          }
        }
        if (this.radio === 0) {
          if (this.clStatus === '') {
            this.$notify({
              title: '提示',
              duration: 1800,
              message: '请选择处理结果',
              type: 'warning'
            })
            return
          }
        }
        if (this.radio === 0) {
          if (this.clStatus === 2) {
            if (this.content == '') {
              this.$notify({
                title: '提示',
                duration: 1800,
                message: '请输入处理原因',
                type: 'warning'
              })
              return
            }
          }
        }

        var status = ''
        if (this.radio === 1) {
          status = 1
        } else {
          if (this.clStatus === 0) {
            status = 2
          }
          if (this.clStatus === 1) {
            status = 3
          }
          if (this.clStatus === 2) {
            status = 4
          }
        }

        this.$http({
          url: this.$http.adornUrl('message/auditMessage'),
          method: 'post',
          params: this.$http.adornParams({
            'messageId': this.messageId,
            'status': status,
            'auditContent': this.content
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.dialogFormVisible = false
            this.$message({
              message: '操作成功',
              type: 'success',
              duration: 1500,
              onClose: () => {
                this.content = ''
                this.status = -1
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
      },
      animeDat4 () {
        this.dataSelect()
      }
    },
    mounted () {
      this.feedbackDataSelect()
    }
  }
</script>

<style scoped>
  .nf-message-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-message-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-message-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-message-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-message-page__filter-body--end {
    justify-content: flex-end;
  }

  .nf-message-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-message-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-message-page__filter-input {
    width: 160px;
  }

  .nf-message-page__filter-input--sm {
    width: 130px;
  }

  .nf-message-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-message-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-message-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-message-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-message-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-message-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-message-page__tabs >>> .el-tabs__item.is-active {
    color: #7a59ff;
  }

  .nf-message-page__tabs >>> .el-tabs__active-bar {
    background-color: #7a59ff;
  }

  .nf-message-page__tabs >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-message-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-message-table {
    width: 100%;
  }

  .nf-message-table::before {
    display: none;
  }

  .nf-message-page__tab-body .el-table td,
  .nf-message-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-message-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-message-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-message-page__status-tag {
    display: inline-block;
    padding: 2px 8px;
    font-size: 12px;
    line-height: 1.5;
    border-radius: 4px;
    transition: transform 180ms ease;
  }

  .nf-message-page__status-tag.is-pending {
    color: #e87d0d;
    background: #fdf6ec;
  }

  .nf-message-page__status-tag.is-success {
    color: #009900;
    background: #f0f9eb;
  }

  .nf-message-page__tab-body .el-table tr:hover .nf-message-page__status-tag {
    transform: scale(1.02);
  }

  .nf-message-page__thumb-wrap {
    display: flex;
    flex-wrap: wrap;
    gap: 4px;
  }

  .nf-message-page__thumb-item {
    transition: transform 180ms ease;
  }

  .nf-message-page__thumb-item:hover {
    transform: scale(1.05);
  }

  .nf-message-page__link-btn {
    color: #7a59ff !important;
    background: transparent !important;
    border: none !important;
    transition: color 180ms ease, transform 180ms ease;
  }

  .nf-message-page__link-btn:not(.is-disabled):hover {
    color: #5126ff !important;
    transform: translateY(-1px);
  }

  .nf-message-page__tab-body .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-message-page__tab-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-message-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-message-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-message-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-message-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-message-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (max-width: 768px) {
    .nf-message-page {
      padding: 12px;
    }

    .nf-message-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-message-page__filter-input,
    .nf-message-page__filter-input--sm {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-message-page__filter-actions .el-button--mini,
    .nf-message-page__tab-body .el-button--mini,
    .nf-message-page__link-btn,
    .nf-message-page__status-tag,
    .nf-message-page__thumb-item {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
