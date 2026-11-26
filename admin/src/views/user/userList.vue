<template>
  <div class="nf-userlist-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">用户中心</span>
      <h2 class="nf-userlist-page__title">用户列表</h2>
      <p class="nf-userlist-page__desc">管理 Soulmate 平台用户 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-user"></i>
        <span>筛选查询</span>
      </div>
      <div v-show="activeName === 'first'" class="nf-filter-card__body nf-userlist-page__filter-body">
        <div class="nf-userlist-page__filter-field">
          <span class="nf-userlist-page__filter-label">用户昵称</span>
          <el-input class="nf-userlist-page__filter-input nf-userlist-page__filter-input--sm"
            @keydown.enter.native="select" clearable placeholder="请输入用户昵称" v-model="userName"></el-input>
        </div>
        <div class="nf-userlist-page__filter-field">
          <span class="nf-userlist-page__filter-label">手机号</span>
          <el-input class="nf-userlist-page__filter-input nf-userlist-page__filter-input--sm"
            @keydown.enter.native="select" clearable placeholder="请输入手机号" v-model="phone"></el-input>
        </div>
<!-- invite search hidden -->
        <div class="nf-userlist-page__filter-field">
          <span class="nf-userlist-page__filter-label">开始时间</span>
          <el-date-picker class="nf-userlist-page__filter-date" v-model="startTime" align="right"
            type="datetime" default-time="00:00:00" placeholder="选择开始时间">
          </el-date-picker>
        </div>
        <div class="nf-userlist-page__filter-field">
          <span class="nf-userlist-page__filter-label">截止时间</span>
          <el-date-picker class="nf-userlist-page__filter-date" v-model="endTime" align="right"
            type="datetime" default-time="23:59:59" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div class="nf-userlist-page__filter-actions">
          <el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
          <el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
        </div>
      </div>
    </div>

    <el-tabs v-model="activeName" @tab-click="handleClick" class="nf-list-tabs nf-userlist-page__tabs">
      <el-tab-pane label="全部用户" name="first">
        <div class="nf-table-card nf-userlist-page__tab-body nf-fade-up nf-fade-up--delay-2">
        <el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-userlist-table">
          <el-table-column fixed prop="userName" label="昵称" width="150">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="性别">
            <template slot-scope="scope">
              <span v-if="scope.row.sex==1">男</span>
              <span v-else-if="scope.row.sex==2">女</span>
              <span v-else>未设置</span>
            </template>
          </el-table-column>
          <el-table-column label="图像">
            <template slot-scope="scope">
              <img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
                height="40">
              <img v-else :src="scope.row.avatar" alt="" width="40" height="40">
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;" @click="updates(scope.row)">
                {{ scope.row.phone ? scope.row.phone : '未绑定' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="当前余额" width="80"></el-table-column>
          <el-table-column prop="coinBalance" label="金币余额" width="90">
            <template slot-scope="scope">
              <span>{{ scope.row.coinBalance != null ? scope.row.coinBalance : (scope.row.money || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="hasShopAccess" label="店员权限" width="90">
            <template slot-scope="scope">
              <span v-if="scope.row.hasShopAccess === true || scope.row.hasShopAccess === 1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="staffNo" label="Soulmate店员" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.staffNo">{{ scope.row.staffNo }}</span>
              <span v-else-if="scope.row.isStaff">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="rate" label="陪玩官佣金比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.rate?scope.row.rate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'rate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="zhiRate" label="一级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'zhiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="feiRate" label="二级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'feiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="rate" label="公会订单抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaOrdersRate?scope.row.consortiaOrdersRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaOrdersRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="zhiRate" label=" 公会礼物抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="是否实名">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">已实名</span>
              <span v-else>未实名</span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="isVip" label="是否是会员">
            <template slot-scope="scope">
              <span v-if="scope.row.isVip==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="isVip" label="是否是陪玩官">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="invitationCode" label="邀请码"></el-table-column>
          <el-table-column v-if="false" label="邀请人邀请码">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;"
                @click="updates2(scope.row)">{{ scope.row.inviterCode ? scope.row.inviterCode : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBaoName" label="支付宝名称">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBao" label="支付宝账号">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wxImg" label="收款二维码" width="150">
            <template slot-scope="scope">
              <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                暂无收款二维码
              </div>
              <div v-else style="display:flex;flex-wrap: wrap;">
                <div style="margin: 2px;">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
                      slot="reference">
                    <img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column v-if="false" prop="vipEndTime" label="会员到期时间" width="160"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column prop="state " label="状态" >
            <template slot-scope="scope">
              <el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
                :active-value="openValue" :disabled="!isAuth('userList:delete')"
                :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="180">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>

              <el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
                @click="deleteuser(scope.row)">删除用户</el-button>
              <el-button v-if="false" size="mini" type="primary" @click="updates1(scope.row)">{{scope.row.isAuthentication==1?'取消陪玩官':'设置陪玩官'}}</el-button>
              <el-button v-if="false" size="mini" type="primary" @click="updates3(scope.row)">设置1个月会员</el-button>
              <!-- <el-button size = "mini" type = "danger" @click = "updates1(scope.row)">封号</el-button> -->
            </template>
          </el-table-column>
        </el-table>
        <div class="nf-userlist-page__pagination">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
          </el-pagination>
        </div>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="普通用户" name="second">
        <div style="margin:2% 0;display: inline-block;">
          <span>用户昵称:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
            v-model="userName"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>手机号:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="phone"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>邀请人邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码"
            v-model="inviterCode"></el-input>
        </div>&emsp;&emsp;
        <div style="display: inline-block;">
          <span>开始时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="startTime" align="right"
            type="datetime" default-time="00:00:00" placeholder="选择开始时间">
          </el-date-picker>&nbsp;&nbsp;&nbsp;
          </div>
          <div style="display: inline-block;">
          <span>截止时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="endTime" align="right"
            type="datetime" default-time="23:59:59" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div style="display: inline-block;">
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="tableData.list">
          <el-table-column fixed prop="userName" label="昵称" width="150">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="性别">
            <template slot-scope="scope">
              <span v-if="scope.row.sex==1">男</span>
              <span v-else-if="scope.row.sex==2">女</span>
              <span v-else>未设置</span>
            </template>
          </el-table-column>
          <el-table-column label="图像">
            <template slot-scope="scope">
              <img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
                height="40">
              <img v-else :src="scope.row.avatar" alt="" width="40" height="40">
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;" @click="updates(scope.row)">
                {{ scope.row.phone ? scope.row.phone : '未绑定' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="当前余额" width="80"></el-table-column>
          <el-table-column prop="coinBalance" label="金币余额" width="90">
            <template slot-scope="scope">
              <span>{{ scope.row.coinBalance != null ? scope.row.coinBalance : (scope.row.money || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="hasShopAccess" label="店员权限" width="90">
            <template slot-scope="scope">
              <span v-if="scope.row.hasShopAccess === true || scope.row.hasShopAccess === 1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="staffNo" label="Soulmate店员" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.staffNo">{{ scope.row.staffNo }}</span>
              <span v-else-if="scope.row.isStaff">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="陪玩官佣金比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.rate?scope.row.rate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'rate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label="一级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'zhiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="feiRate" label="二级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'feiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="公会订单抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaOrdersRate?scope.row.consortiaOrdersRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaOrdersRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label=" 公会礼物抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="是否实名">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">已实名</span>
              <span v-else>未实名</span>
            </template>
          </el-table-column>
          <el-table-column prop="isVip" label="是否是会员">
            <template slot-scope="scope">
              <span v-if="scope.row.isVip==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="isVip" label="是否是陪玩官">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="invitationCode" label="邀请码"></el-table-column>
          <el-table-column label="邀请人邀请码">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;"
                @click="updates2(scope.row)">{{ scope.row.inviterCode ? scope.row.inviterCode : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBaoName" label="支付宝名称">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBao" label="支付宝账号">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wxImg" label="收款二维码" width="150">
            <template slot-scope="scope">
              <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                暂无收款二维码
              </div>
              <div v-else style="display:flex;flex-wrap: wrap;">
                <div style="margin: 2px;">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
                      slot="reference">
                    <img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column prop="state " label="状态">
            <template slot-scope="scope">
              <el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
                :active-value="openValue" :disabled="!isAuth('userList:delete')"
                :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="180">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
                @click="deleteuser(scope.row)">删除用户</el-button>
              <!-- <el-button size = "mini" type = "danger" @click = "updates1(scope.row)">封号</el-button> -->
              <el-button size="mini" type="primary" @click="updates1(scope.row)">{{scope.row.isAuthentication==1?'取消陪玩官':'设置陪玩官'}}</el-button>
              <el-button size="mini" type="primary" @click="updates3(scope.row)">设置1个月会员</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="会员用户" name="third">
        <div style="margin:2% 0;display: inline-block;">
          <span>用户昵称:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
            v-model="userName"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>手机号:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="phone"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>邀请人邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码"
            v-model="inviterCode"></el-input>
        </div>&emsp;&emsp;
        <div style="display: inline-block;">
          <span>开始时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="startTime" align="right"
            type="datetime" default-time="00:00:00" placeholder="选择开始时间">
          </el-date-picker>&nbsp;&nbsp;&nbsp;
          </div>
          <div style="display: inline-block;">
          <span>截止时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="endTime" align="right"
            type="datetime" default-time="23:59:59" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div style="display: inline-block;">
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="tableData.list">
          <el-table-column fixed prop="userName" label="昵称" width="150">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="性别">
            <template slot-scope="scope">
              <span v-if="scope.row.sex==1">男</span>
              <span v-else-if="scope.row.sex==2">女</span>
              <span v-else>未设置</span>
            </template>
          </el-table-column>
          <el-table-column label="图像">
            <template slot-scope="scope">
              <img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
                height="40">
              <img v-else :src="scope.row.avatar" alt="" width="40" height="40">
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;" @click="updates(scope.row)">
                {{ scope.row.phone ? scope.row.phone : '未绑定' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="当前余额" width="80"></el-table-column>
          <el-table-column prop="coinBalance" label="金币余额" width="90">
            <template slot-scope="scope">
              <span>{{ scope.row.coinBalance != null ? scope.row.coinBalance : (scope.row.money || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="hasShopAccess" label="店员权限" width="90">
            <template slot-scope="scope">
              <span v-if="scope.row.hasShopAccess === true || scope.row.hasShopAccess === 1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="staffNo" label="Soulmate店员" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.staffNo">{{ scope.row.staffNo }}</span>
              <span v-else-if="scope.row.isStaff">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="陪玩官佣金比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.rate?scope.row.rate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'rate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label="一级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'zhiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="feiRate" label="二级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'feiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="公会订单抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaOrdersRate?scope.row.consortiaOrdersRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaOrdersRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label=" 公会礼物抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="是否实名">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">已实名</span>
              <span v-else>未实名</span>
            </template>
          </el-table-column>
          <el-table-column prop="isVip" label="是否是会员">
            <template slot-scope="scope">
              <span v-if="scope.row.isVip==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="isVip" label="是否是陪玩官">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="invitationCode" label="邀请码"></el-table-column>
          <el-table-column label="邀请人邀请码">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;"
                @click="updates2(scope.row)">{{ scope.row.inviterCode ? scope.row.inviterCode : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBaoName" label="支付宝名称">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBao" label="支付宝账号">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wxImg" label="收款二维码" width="150">
            <template slot-scope="scope">
              <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                暂无收款二维码
              </div>
              <div v-else style="display:flex;flex-wrap: wrap;">
                <div style="margin: 2px;">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
                      slot="reference">
                    <img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column prop="state " label="状态">
            <template slot-scope="scope">
              <el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
                :active-value="openValue" :disabled="!isAuth('userList:delete')"
                :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="180">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
                @click="deleteuser(scope.row)">删除用户</el-button>
              <!-- <el-button size = "mini" type = "danger" @click = "updates1(scope.row)">封号</el-button> -->
              <el-button size="mini" type="primary" @click="updates1(scope.row)">{{scope.row.isAuthentication==1?'取消陪玩官':'设置陪玩官'}}</el-button>
              <el-button size="mini" type="primary" @click="updates3(scope.row)">设置1个月会员</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="陪玩官用户" name="four">
        <div style="margin:2% 0;display: inline-block;">
          <span>用户昵称:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
            v-model="userName"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>手机号:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="phone"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>邀请人邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码"
            v-model="inviterCode"></el-input>
        </div>&emsp;&emsp;
        <div style="display: inline-block;">
          <span>开始时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="startTime" align="right"
            type="datetime" default-time="00:00:00" placeholder="选择开始时间">
          </el-date-picker>&nbsp;&nbsp;&nbsp;
          </div>
          <div style="display: inline-block;">
          <span>截止时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="endTime" align="right"
            type="datetime" default-time="23:59:59" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div style="display: inline-block;">
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="tableData.list">
          <el-table-column fixed prop="userName" label="昵称" width="150">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="性别">
            <template slot-scope="scope">
              <span v-if="scope.row.sex==1">男</span>
              <span v-else-if="scope.row.sex==2">女</span>
              <span v-else>未设置</span>
            </template>
          </el-table-column>
          <el-table-column label="图像">
            <template slot-scope="scope">
              <img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
                height="40">
              <img v-else :src="scope.row.avatar" alt="" width="40" height="40">
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;" @click="updates(scope.row)">
                {{ scope.row.phone ? scope.row.phone : '未绑定' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="当前余额" width="80"></el-table-column>
          <el-table-column prop="coinBalance" label="金币余额" width="90">
            <template slot-scope="scope">
              <span>{{ scope.row.coinBalance != null ? scope.row.coinBalance : (scope.row.money || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="hasShopAccess" label="店员权限" width="90">
            <template slot-scope="scope">
              <span v-if="scope.row.hasShopAccess === true || scope.row.hasShopAccess === 1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="staffNo" label="Soulmate店员" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.staffNo">{{ scope.row.staffNo }}</span>
              <span v-else-if="scope.row.isStaff">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="陪玩官佣金比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.rate?scope.row.rate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'rate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label="一级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'zhiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="feiRate" label="二级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'feiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="公会订单抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaOrdersRate?scope.row.consortiaOrdersRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaOrdersRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label=" 公会礼物抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="是否实名">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">已实名</span>
              <span v-else>未实名</span>
            </template>
          </el-table-column>
          <el-table-column prop="isVip" label="是否是会员">
            <template slot-scope="scope">
              <span v-if="scope.row.isVip==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="isVip" label="是否是陪玩官">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="invitationCode" label="邀请码"></el-table-column>
          <el-table-column label="邀请人邀请码">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;"
                @click="updates2(scope.row)">{{ scope.row.inviterCode ? scope.row.inviterCode : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBaoName" label="支付宝名称">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBao" label="支付宝账号">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wxImg" label="收款二维码" width="150">
            <template slot-scope="scope">
              <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                暂无收款二维码
              </div>
              <div v-else style="display:flex;flex-wrap: wrap;">
                <div style="margin: 2px;">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
                      slot="reference">
                    <img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column prop="state " label="状态">
            <template slot-scope="scope">
              <el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
                :active-value="openValue" :disabled="!isAuth('userList:delete')"
                :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="180">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
                @click="deleteuser(scope.row)">删除用户</el-button>
              <!-- <el-button size = "mini" type = "danger" @click = "updates1(scope.row)">封号</el-button> -->
              <el-button size="mini" type="primary" @click="updates1(scope.row)">{{scope.row.isAuthentication==1?'取消陪玩官':'设置陪玩官'}}</el-button>
              <el-button size="mini" type="primary" @click="updates3(scope.row)">设置1个月会员</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="团长用户" name="tuanzhang">
        <div style="margin:2% 0;display: inline-block;">
          <span>用户昵称:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
            v-model="userName"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>手机号:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="phone"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>邀请人邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码"
            v-model="inviterCode"></el-input>
        </div>&emsp;&emsp;
        <!-- <div style="margin:2% 0;display: inline-block;">
          <span>邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请码"
            v-model="invitationCode"></el-input>
        </div>&emsp;&emsp; -->
        <div style="display: inline-block;">
          <span>开始时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="startTime" align="right"
            type="datetime" default-time="00:00:00" placeholder="选择开始时间">
          </el-date-picker>&nbsp;&nbsp;&nbsp;
        </div>
        <div style="display: inline-block;">
          <span>截止时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="endTime" align="right"
            type="datetime" default-time="23:59:59" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div style="display: inline-block;">
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="tableData.list">
          <el-table-column fixed prop="userName" label="昵称" width="150">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sex" label="性别">
            <template slot-scope="scope">
              <span v-if="scope.row.sex==1">男</span>
              <span v-else-if="scope.row.sex==2">女</span>
              <span v-else>未设置</span>
            </template>
          </el-table-column>
          <el-table-column label="图像">
            <template slot-scope="scope">
              <img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
                height="40">
              <img v-else :src="scope.row.avatar" alt="" width="40" height="40">
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="150">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;" @click="updates(scope.row)">
                {{ scope.row.phone ? scope.row.phone : '未绑定' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="当前余额" width="80"></el-table-column>
          <el-table-column prop="coinBalance" label="金币余额" width="90">
            <template slot-scope="scope">
              <span>{{ scope.row.coinBalance != null ? scope.row.coinBalance : (scope.row.money || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="hasShopAccess" label="店员权限" width="90">
            <template slot-scope="scope">
              <span v-if="scope.row.hasShopAccess === true || scope.row.hasShopAccess === 1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="staffNo" label="Soulmate店员" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.staffNo">{{ scope.row.staffNo }}</span>
              <span v-else-if="scope.row.isStaff">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="陪玩官佣金比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.rate?scope.row.rate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'rate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label="一级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'zhiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="feiRate" label="二级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'feiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="公会订单抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaOrdersRate?scope.row.consortiaOrdersRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaOrdersRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label=" 公会礼物抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="是否实名">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">已实名</span>
              <span v-else>未实名</span>
            </template>
          </el-table-column>
          <el-table-column prop="consortiaName" label="公会名称" width="160"></el-table-column>
          <!-- <el-table-column prop="consortiaNo" label="公会编号" width="100"></el-table-column> -->
          <!-- <el-table-column prop="member" label="会员等级" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.member?scope.row.member:'1'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;" @click="xiugai1(scope.row)">修改
              </el-button>
              </span>
            </template>
          </el-table-column> -->
          <el-table-column prop="isVip" label="是否是陪玩官">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <!-- <el-table-column prop="isSafetyMoney" label="是否是缴纳保证金">
            <template slot-scope="scope">
              <span v-if="scope.row.isSafetyMoney==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column> -->
          <el-table-column prop="invitationCode" label="邀请码"></el-table-column>
          <el-table-column label="邀请人邀请码">
            <template slot-scope="scope">
              <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary" @click="updates2(scope.row)">
                {{scope.row.inviterCode ? scope.row.inviterCode : '未绑定'}}
              </el-button>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBaoName" label="支付宝名称">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBao" label="支付宝账号">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wxImg" label="收款二维码" width="150">
            <template slot-scope="scope">
              <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                暂无收款二维码
              </div>
              <div v-else style="display:flex;flex-wrap: wrap;">
                <div style="margin: 2px;">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
                      slot="reference">
                    <img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column prop="state " label="状态">
            <template slot-scope="scope">
              <el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
                :active-value="openValue" :disabled="!isAuth('userList:delete')"
                :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="180">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
                @click="deleteuser(scope.row)">删除用户</el-button>
              <!-- <el-button size = "mini" type = "danger" @click = "updates1(scope.row)">封号</el-button> -->
              <el-button size="mini" type="primary" @click="updates1(scope.row)">{{scope.row.isAuthentication==1?'取消陪玩官':'设置陪玩官'}}</el-button>
              <el-button size="mini" type="primary" @click="updates3(scope.row)">设置1个月会员</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
      <el-tab-pane v-if="false" label="会长用户" name="gonghui">
        <div style="margin:2% 0;display: inline-block;">
          <span>用户昵称:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入用户昵称"
            v-model="userName"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>手机号:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入手机号"
            v-model="phone"></el-input>
        </div>&emsp;&emsp;
        <div style="margin:2% 0;display: inline-block;">
          <span>邀请人邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请人邀请码"
            v-model="inviterCode"></el-input>
        </div>&emsp;&emsp;
        <!-- <div style="margin:2% 0;display: inline-block;">
          <span>邀请码:</span>
          <el-input style="width: 150px;" @keydown.enter.native="select" clearable placeholder="请输入邀请码"
            v-model="invitationCode"></el-input>
        </div>&emsp;&emsp; -->
        <div style="display: inline-block;">
          <span>开始时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="startTime" align="right"
            type="datetime" default-time="00:00:00" placeholder="选择开始时间">
          </el-date-picker>&nbsp;&nbsp;&nbsp;
        </div>
        <div style="display: inline-block;">
          <span>截止时间：</span>
          <el-date-picker style="width: 250px;margin-left: 10px;" v-model="endTime" align="right"
            type="datetime" default-time="23:59:59" placeholder="选择截止时间">
          </el-date-picker>
        </div>
        <div style="display: inline-block;">
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="select">查询
          </el-button>
          <el-button style="margin-left:15px;" size="mini" type="primary" icon="document" @click="cleans">重置
          </el-button>
        </div>
        <el-table v-loading="tableDataLoading" :data="tableData.list">
          <el-table-column fixed prop="userName" label="昵称" width="150">
            <template slot-scope="scope">
              <span style="color: #f56c6c;">{{ scope.row.userName ? scope.row.userName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="sex" label="性别">
            <template slot-scope="scope">
              <span v-if="scope.row.sex==1">男</span>
              <span v-else-if="scope.row.sex==2">女</span>
              <span v-else>未设置</span>
            </template>
          </el-table-column>
          <el-table-column label="图像">
            <template slot-scope="scope">
              <img v-if="scope.row.avatar==null" src="~@/assets/img/avatar.png" alt="" width="40"
                height="40">
              <img v-else :src="scope.row.avatar" alt="" width="40" height="40">
            </template>
          </el-table-column>
          <el-table-column prop="phone" label="手机号" width="150">
            <template slot-scope="scope">
              <span style="color: #7a59ff;cursor: pointer;" @click="updates(scope.row)">
                {{ scope.row.phone ? scope.row.phone : '未绑定' }}
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="money" label="当前余额" width="80"></el-table-column>
          <el-table-column prop="coinBalance" label="金币余额" width="90">
            <template slot-scope="scope">
              <span>{{ scope.row.coinBalance != null ? scope.row.coinBalance : (scope.row.money || 0) }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="hasShopAccess" label="店员权限" width="90">
            <template slot-scope="scope">
              <span v-if="scope.row.hasShopAccess === true || scope.row.hasShopAccess === 1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="staffNo" label="Soulmate店员" width="120">
            <template slot-scope="scope">
              <span v-if="scope.row.staffNo">{{ scope.row.staffNo }}</span>
              <span v-else-if="scope.row.isStaff">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="陪玩官佣金比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.rate?scope.row.rate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'rate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label="一级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.zhiRate?scope.row.zhiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'zhiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="feiRate" label="二级佣金比例"  width="150">
            <template slot-scope="scope">
              <span>{{scope.row.feiRate?scope.row.feiRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'feiRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="rate" label="公会订单抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaOrdersRate?scope.row.consortiaOrdersRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaOrdersRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiRate" label=" 公会礼物抽成比例" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.consortiaGiftRate?scope.row.consortiaGiftRate:'0'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;"
                @click="xiugai(scope.row,'consortiaGiftRate')">修改</el-button>
              </span>
            </template>
          </el-table-column>
          <el-table-column prop="isAuthentication" label="是否实名">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">已实名</span>
              <span v-else>未实名</span>
            </template>
          </el-table-column>
          <el-table-column prop="consortiaName" label="公会名称" width="160"></el-table-column>
          <!-- <el-table-column prop="consortiaNo" label="公会编号" width="100"></el-table-column> -->
          <!-- <el-table-column prop="member" label="会员等级" width="150">
            <template slot-scope="scope">
              <span>{{scope.row.member?scope.row.member:'1'}}</span>
              <el-button size="mini" :disabled="!isAuth('userList:updatebl')"
                style="color: #7a59ff;background: #fff;border: none;" @click="xiugai1(scope.row)">修改
              </el-button>
              </span>
            </template>
          </el-table-column> -->
          <el-table-column prop="isVip" label="是否是陪玩官">
            <template slot-scope="scope">
              <span v-if="scope.row.isAuthentication==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column>
          <!-- <el-table-column prop="isSafetyMoney" label="是否是缴纳保证金">
            <template slot-scope="scope">
              <span v-if="scope.row.isSafetyMoney==1">是</span>
              <span v-else>否</span>
            </template>
          </el-table-column> -->
          <el-table-column prop="invitationCode" label="邀请码"></el-table-column>
          <el-table-column label="邀请人邀请码">
            <template slot-scope="scope">
              <el-button size="mini" style="color: #7a59ff;background: #fff;border: none;" type="primary" @click="updates2(scope.row)">
                {{scope.row.inviterCode ? scope.row.inviterCode : '未绑定'}}
              </el-button>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBaoName" label="支付宝名称">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBaoName ? scope.row.zhiFuBaoName : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="zhiFuBao" label="支付宝账号">
            <template slot-scope="scope">
              <span>{{ scope.row.zhiFuBao ? scope.row.zhiFuBao : '未绑定' }}</span>
            </template>
          </el-table-column>
          <el-table-column prop="wxImg" label="收款二维码" width="150">
            <template slot-scope="scope">
              <div v-if="scope.row.wxImg == null || scope.row.wxImg == ''">
                暂无收款二维码
              </div>
              <div v-else style="display:flex;flex-wrap: wrap;">
                <div style="margin: 2px;">
                  <el-popover placement="top-start" title="" trigger="hover">
                    <img style="width: 50px; height: 50px" :src="scope.row.wxImg" alt=""
                      slot="reference">
                    <img style="width: 300px; height: 300px" :src="scope.row.wxImg" alt="">
                  </el-popover>
                </div>
              </div>
            </template>
          </el-table-column>
          <el-table-column prop="vipEndTime" label="会员到期时间" width="160"></el-table-column>
          <el-table-column prop="createTime" label="创建时间" width="160"></el-table-column>
          <el-table-column prop="state " label="状态">
            <template slot-scope="scope">
              <el-switch v-model="scope.row.status" @change="change(scope.row.status,scope.row.userId)"
                :active-value="openValue" :disabled="!isAuth('userList:delete')"
                :inactive-value="closeValue" active-color="#13ce66" inactive-color="#ff4949">
              </el-switch>
            </template>
          </el-table-column>
          <el-table-column fixed="right" label="操作" width="180">
            <template slot-scope="scope">
              <el-button size="mini" type="primary" @click="updates(scope.row)">用户详情</el-button>
              <el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
                @click="deleteuser(scope.row)">删除用户</el-button>
              <!-- <el-button size = "mini" type = "danger" @click = "updates1(scope.row)">封号</el-button> -->
              <el-button size="mini" type="primary" @click="updates1(scope.row)">{{scope.row.isAuthentication==1?'取消陪玩官':'设置陪玩官'}}</el-button>
              <el-button size="mini" type="primary" @click="updates3(scope.row)">设置1个月会员</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="text-align: center;margin-top: 10px;">
          <el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
            :page-sizes="[5, 10, 15, 20]" :page-size="limit" :current-page="page"
            layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
          </el-pagination>
        </div>
      </el-tab-pane>
    </el-tabs>

    <!-- 修改比例 -->
    <el-dialog :title="titleBl" :visible.sync="dialogFormVisible2" center class="nf-userlist-dialog">
      <div class="nf-userlist-page__dialog-row">
        <span class="nf-userlist-page__dialog-label">比例：</span>
        <el-input class="nf-userlist-page__dialog-input" v-model="proportion" type="number" :min="0"
          :controls="false" :placeholder="titleBl"></el-input>
      </div>
      <div slot="footer" class="dialog-footer">
        <el-button @click="dialogFormVisible2 = false">取 消</el-button>
        <el-button type="primary" @click="StairNoticeTo2()">确 定</el-button>
      </div>
    </el-dialog>
  </div>
</template>

<script>
  import { fetchUserList, mapSoulmateUserList } from '@/api/soulmate/user'

  export default {
    data () {
      return {
        openValue: 1,
        closeValue: 2,
        state: 'false',
        limit: 10,
        page: 1,
        userName: '',
        inviterCode: '',
        isAuthentication: -1,
        nickNam: '',
        phone: '',
        platform: 'all',
        isRelation: -1,
        isTuan: -1,
        value: '',
        member: -1,
        payData: [],
        nickName: '',
        grade: '',
        name: '',
        activeName: 'first',
        tableDataLoading: true,
        dialogFormVisible2: false,
        tableData: [],
        platforms: [{
          value: 'all',
          label: '全部'
        }, {
          value: 'wap',
          label: '网站'
        }, {
          value: 'app',
          label: 'APP'
        }, {
          value: 'weixin',
          label: '微信公众号'
        },
        {
          value: 'mp',
          label: '微信小程序'
        }
        ],
        campus: '',
        homeData1: [],
        startTime: '',
        endTime: '',
        info: {
          stockDate: this.getNowTime() // 日期
        },
        info1: {
          stockDate1: this.getNowTime1() // 日期
        },
        info2: {
          stockDate2: this.getNowTime2() // 日期
        },
        proportion: '',
        texts: '',
        userIdss: '',
        titleBl: '修改佣金比例',
        invitationCode: ''
      }
    },
    methods: {
      // 处理默认选中当前日期
      getNowTime1 () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() // 得到月份
        var date = now.getDate() // 得到日期
        var hh = now.getHours() < 10 ? '0' + now.getHours() : now.getHours()
        var mm = now.getMinutes() < 10 ? '0' + now.getMinutes() : now.getMinutes()
        var ss = now.getSeconds() < 10 ? '0' + now.getSeconds() : now.getSeconds()
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      getNowTime2 () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() // 得到月份
        var date = now.getDate() // 得到日期
        var hh = now.getHours() < 10 ? '0' + now.getHours() : now.getHours()
        var mm = now.getMinutes() < 10 ? '0' + now.getMinutes() : now.getMinutes()
        var ss = now.getSeconds() < 10 ? '0' + now.getSeconds() : now.getSeconds()
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      // 处理默认选中当前日期
      getNowTime () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() - now.getMonth() // 得到月份
        var date = now.getDate() - now.getDate() + 1 // 得到日期
        var hh = now.getHours() < 10 ? '0' + now.getHours() : now.getHours()
        var mm = now.getMinutes() < 10 ? '0' + now.getMinutes() : now.getMinutes()
        var ss = now.getSeconds() < 10 ? '0' + now.getSeconds() : now.getSeconds()
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date} ${hh}:${mm}:${ss}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      // tabs切换
      handleClick (tab, event) {
        this.page = 1
        this.limit = 10
        this.startTime = ''
        this.endTime = ''
        this.phone = ''
        if (tab._props.label == '全部用户') {
          this.member = -1
          this.isAuthentication = -1
          this.dataSelect()
        }
        if (tab._props.label == '普通用户') {
          this.member = 0
          this.isAuthentication = 0
          this.dataSelect()
        }
        if (tab._props.label == '会员用户') {
          this.member = 1
          this.isAuthentication = -1
          this.dataSelect()
        }
        if (tab._props.label == '陪玩官用户') {
          this.member = -1
          this.isAuthentication = 1
          this.dataSelect()
        }
        if (tab._props.label == '团长用户') {
          this.member = -1
          this.isAuthentication = 2
          this.dataSelect()
        }
        if (tab._props.label == '会长用户') {
          this.member = -1
          this.isAuthentication = 3
          this.dataSelect()
        }
      },
      // 状态
      change (val, userId) {
        this.$http({
          url: this.$http.adornUrl(`user/updateUserStatusByUserId?userId=${userId}`),
          method: 'get',
          data: this.$http.adornData({})
        }).then(({
          data
        }) => {
          this.$message({
            message: '操作成功',
            type: 'success',
            duration: 1500,
            onClose: () => {
              this.dataSelect()
            }
          })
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
      // 详情跳转
      updates2 (row) {
        // this.$router.push({
        //   path: '/userDetail',
        //   query: {
        //     userId: row.superior
        //   }
        // })
        this.$http({
          url: this.$http.adornUrl('user/selectUserByInvitationCode'),
          method: 'get',
          params: this.$http.adornParams({
            'invitationCode': row.inviterCode
          })
        }).then(({
          data
        }) => {
          if (data.code == 0) {
            this.$router.push({
              path: '/userDetail',
              query: {
                userId: data.data.userEntity.userId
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
      handleSizeChange (val) {
        this.limit = val
        this.dataSelect()
      },
      handleCurrentChange (val) {
        this.page = val
        this.dataSelect()
      },
      handleSizeChange1 (val) {
        this.limit = val
        this.paySelect()
      },
      handleCurrentChange1 (val) {
        this.page = val
        this.paySelect()
      },
      // select自动选择
      selectTrigger () {
        this.dataSelect()
      },
      // 查询
      select () {
        this.page = 1
        this.dataSelect()
      },
      select2 () {
        this.paySelect()
      },
      // 重置
      cleans () {
        this.page = 1
        this.startTime = ''
        this.endTime = ''
        this.userName = ''
        this.inviterCode = ''
        this.phone = ''
        this.dataSelect()
      },
      // 删除用户
      deleteuser (row) {
        let delid = row.userId
        this.$confirm(`确定删除此条信息?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl(`user/deleteUserByUserId/${delid}`),
            method: 'post',
            params: this.$http.adornData({})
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
        })
      },
      // 设置陪玩官
      updates1 (row) {
        this.$confirm(`确定进行此操作?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('user/updateUserIsAuthentication'),
            method: 'post',
            data: this.$http.adornData({
              'userId': row.userId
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
        })
      },
      // 设置会员
      updates3 (row) {
        this.$confirm(`确定要设置1个月会员?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }).then(() => {
          this.$http({
            url: this.$http.adornUrl('user/updateUserVip'),
            method: 'post',
            params: this.$http.adornParams({
              'userId': row.userId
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
        })
      },
      // 获取社区数据列表
      homeSelect () {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('helpCampus/selectCampusList'),
          method: 'get',
          params: this.$http.adornParams({
            // 'page':this.page,
            // 'limit':this.limit,
            // 'content':this.content
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.homeData1 = returnData
        })
      },
      // 筛选信息
      animeDat2 (state) {
        this.dataSelect()
      },
      // 获取数据列表
      dataSelect () {
        this.tableDataLoading = true
        fetchUserList({
          'page': this.page,
          'limit': this.limit,
          'member': this.member,
          'userName': this.userName,
          'inviterCode': this.inviterCode,
          'startTime': this.startTime,
          'endTime': this.endTime,
          'isAuthentication': this.isAuthentication,
          'phone': this.phone
        }).then((returnData) => {
          this.tableDataLoading = false
          this.tableData = mapSoulmateUserList(returnData)
        }).catch((err) => {
          this.tableDataLoading = false
          this.$message.error(err.message || '加载用户列表失败')
        })
      },
      xiugai (row, text) {
        this.titleBl = '修改佣金比例'
        if (text == 'rate') {
          this.proportion = row.rate
        }
        if (text == 'zhiRate') {
          this.proportion = row.zhiRate
        }
        if (text == 'feiRate') {
          this.proportion = row.feiRate
        }
        if (text == 'consortiaOrdersRate') {
          this.titleBl = '公会订单抽成比例'
          this.proportion = row.consortiaOrdersRate
        }
        if (text == 'consortiaGiftRate') {
          this.titleBl = '公会礼物抽成比例'
          this.proportion = row.consortiaGiftRate
        }
        this.texts = text
        this.userIdss = row.userId
        this.dialogFormVisible2 = true
      },
      StairNoticeTo2 () {
        var datas = {}
        if (this.texts == 'rate') {
          datas.rate = this.proportion
        }
        if (this.texts == 'zhiRate') {
          datas.zhiRate = this.proportion
        }
        if (this.texts == 'feiRate') {
          datas.feiRate = this.proportion
        }
        if (this.texts == 'consortiaOrdersRate') {
          datas.consortiaOrdersRate = this.proportion
        }
        if (this.texts == 'consortiaGiftRate') {
          datas.consortiaGiftRate = this.proportion
        }
        datas.userId = this.userIdss
        this.$http({
          url: this.$http.adornUrl('user/updateUserByUserId'),
          method: 'post',
          data: this.$http.adornData(datas)
        }).then(({
          data
        }) => {
          console.log('data', data)
          this.$message({
            message: '修改成功',
            type: 'success',
            duration: 1500,
            onClose: () => {
              this.dialogFormVisible2 = false
              this.dataSelect()
            }
          })
        })
      }
    },
    mounted () {
      // this.homeSelect()
      this.dataSelect()
    }
  }
</script>

<style scoped>
  .nf-userlist-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-userlist-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-userlist-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-userlist-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px 16px;
  }

  .nf-userlist-page__filter-field {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-userlist-page__filter-label {
    flex-shrink: 0;
    font-size: 13px;
    color: #606266;
    white-space: nowrap;
  }

  .nf-userlist-page__filter-input {
    width: 160px;
  }

  .nf-userlist-page__filter-input--sm {
    width: 150px;
  }

  .nf-userlist-page__filter-date {
    width: 220px;
  }

  .nf-userlist-page__filter-actions {
    display: flex;
    align-items: center;
    gap: 8px;
  }

  .nf-userlist-page__filter-actions .el-button--mini {
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-userlist-page__filter-actions .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-userlist-page__tabs {
    margin-bottom: 0 !important;
  }

  .nf-userlist-page__tabs >>> .el-tabs__header {
    margin-bottom: 0;
    background: #fff;
    border: 1px solid #e8eaed;
    border-bottom: none;
    border-radius: 8px 8px 0 0;
    padding: 0 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .nf-userlist-page__tabs >>> .el-tabs__nav-wrap::after {
    height: 1px;
    background-color: #e8eaed;
  }

  .nf-userlist-page__tabs >>> .el-tabs__item.is-active {
    color: #7a59ff;
  }

  .nf-userlist-page__tabs >>> .el-tabs__active-bar {
    background-color: #7a59ff;
  }

  .nf-userlist-page__tabs >>> .el-tabs__content {
    overflow: visible;
  }

  .nf-userlist-page__tab-body {
    margin-bottom: 0;
    margin-top: 0;
    border-top-left-radius: 0;
    border-top-right-radius: 0;
    padding: 12px 16px 16px;
  }

  .nf-userlist-table {
    width: 100%;
  }

  .nf-userlist-table::before {
    display: none;
  }

  .nf-userlist-page__tab-body .el-table td,
  .nf-userlist-page__tab-body .el-table th {
    background: transparent;
  }

  .nf-userlist-page__tab-body .el-table th {
    background: #f7f8fa !important;
  }

  .nf-userlist-page__tab-body .el-table tr:hover > td {
    background: #fafbff !important;
  }

  .nf-userlist-page__tab-body .el-table img {
    border-radius: 8px;
    border: 1px solid #e8eaed;
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .nf-userlist-page__tab-body .el-table tr:hover img {
    transform: scale(1.04);
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
  }

  .nf-userlist-page__tab-body .el-button--mini {
    margin: 2px;
    transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
  }

  .nf-userlist-page__tab-body .el-button--mini:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .nf-userlist-page__pagination {
    display: flex;
    justify-content: center;
    margin-top: 12px;
    padding-top: 4px;
  }

  .nf-userlist-page__dialog-row {
    display: flex;
    align-items: center;
    gap: 12px;
    margin-bottom: 10px;
  }

  .nf-userlist-page__dialog-label {
    flex-shrink: 0;
    width: 80px;
    text-align: right;
    font-size: 13px;
    color: #606266;
  }

  .nf-userlist-page__dialog-input {
    flex: 1;
    max-width: 320px;
  }

  .nf-userlist-dialog >>> .el-dialog {
    border-radius: 10px;
    overflow: hidden;
  }

  .nf-userlist-dialog >>> .el-dialog__header {
    border-bottom: 1px solid #e8eaed;
    padding: 16px 20px;
  }

  .nf-userlist-dialog >>> .el-dialog__title {
    font-weight: 600;
    color: #1a2433;
  }

  .nf-userlist-dialog >>> .el-dialog__body {
    padding: 20px;
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  .el-button + .el-button {
    margin-left: 0 !important;
    margin-top: 5px !important;
  }

  @media (max-width: 768px) {
    .nf-userlist-page {
      padding: 12px;
    }

    .nf-userlist-page__filter-body {
      flex-direction: column;
      align-items: stretch;
    }

    .nf-userlist-page__filter-input,
    .nf-userlist-page__filter-input--sm,
    .nf-userlist-page__filter-date {
      width: 100%;
    }
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .nf-userlist-page__filter-actions .el-button--mini,
    .nf-userlist-page__tab-body .el-button--mini,
    .nf-userlist-page__tab-body .el-table img {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
