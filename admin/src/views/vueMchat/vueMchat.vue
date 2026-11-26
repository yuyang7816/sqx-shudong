<template>
  <div class="nf-vue-mchat-page">
    <div class="nf-page-hero nf-fade-up">
      <span class="nf-page-badge">在线客服</span>
      <h2 class="nf-vue-mchat-page__title">在线客服</h2>
      <p class="nf-vue-mchat-page__desc">实时与用户沟通 · 表白 · 礼物 · 浪漫社交</p>
    </div>

    <div class="nf-filter-card nf-fade-up nf-fade-up--delay">
      <div class="nf-filter-card__head">
        <i class="el-icon-search"></i>
        <span>搜索联系人</span>
      </div>
      <div class="nf-filter-card__body nf-vue-mchat-page__filter-body">
        <el-input
          class="nf-vue-mchat-page__filter-input"
          placeholder="搜索联系人"
          suffix-icon="el-icon-search"
          v-model="userName"
          clearable
          @change="changeSearch"
          @input="searchChange"
        ></el-input>
      </div>
    </div>

    <div class="nf-table-card nf-vue-mchat-page__chat-card nf-fade-up nf-fade-up--delay-2">
    <div class="whole-wrapper">
      <!-- 左边的聊天列表 -->
      <div class="left_whole_wrapper">
        <!-- 聊天列表 -->
        <div class="left_wrapper" style="overflow-y: auto" v-if="chatList">
          <div class="left-item" style="position: relative; cursor: pointer"
            v-bind:class="{ blue: index == current }" v-for="(item, index) in chatList" :key="index"
            @click="clickItem(item, index)">
            <div class="left-item-left">
              <div class="left-item-head" v-if="item.userHead == null || item.userHead == ''">
                <img src="~@/assets/img/head.png" />
              </div>
              <div class="left-item-head" v-else><img :src="item.userHead" /></div>
              <div class="left-item-info">
                <div class="left-item-info_title">{{ item.userName }}</div>
                <div class="left-item-info_content">{{ item.content }}</div>
              </div>
            </div>
            <div class="left-item-time">
              <div class="left-item-time-time" v-if="item.contentTime == null"></div>
              <div class="left-item-time-time" v-else>
                {{ item.contentTime.substring(11, 16) }}
              </div>
              <div class="left-item-time-number" style="position: absolute; left: 59px; top: 8px"
                v-if="item.storeCount">
                {{ item.storeCount }}
              </div>
              <div class="" @click="deletes(item)" style="position: relative; top: 6px"
                v-if="isAuth('vueMchat:delete')">
                <img src="~@/assets/img/delete.png" alt="" width="25" height="25" />
              </div>
            </div>
          </div>
        </div>
      </div>
      <!-- 中间的对话-->
      <div class="center_whole_wrapper">
        <div class="center_wrapper">
          <!-- 上面的表头 -->
          <div class="center_wrapper_top">
            <div class="center_wrapper_top_name">{{ name }}</div>
            <el-button
              v-if="name"
              size="mini"
              type="primary"
              class="nf-vue-mchat-page__detail-btn"
              @click="updates(userId)"
            >用户详情</el-button>
          </div>
          <!-- 中间的聊天框，尝试模拟数据 -->
          <div class="center_wrapper_center" id="ele" style="overflow-y: auto" ref="dialogue_box">
            <!-- <div class="item loading">{{loadText}}<span>{{"第" + pageNum + "页"}}</span></div> -->
            <div v-for="(item, index) in dialogueList" :key="index" :class="
                item.sendType == '1'
                  ? center_wrapper_center_item
                  : center_wrapper_center_item_reserve
              ">
              <div class="left-item-head">
                <img v-if="item.sendType == '1' && userHead !== null" :src="userHead" />
                <img v-else-if="item.sendType == '1' && userHead == null"
                  src="~@/assets/img/head.png" />
                <img v-else src="~@/assets/img/avatar.png" />
              </div>
              <!-- 文字 -->
              <div class="center-item-info_wrapper" v-if="item.type == 1">
                <div class="center-item-tip">
                  <div class="center-item-info">
                    {{ item.content }}
                  </div>
                </div>
                <div class="center-item-time">{{ item.createTime }}</div>
              </div>
              <!-- 图片 -->
              <div class="center-item-info_wrapper" v-if="item.type == 2">
                <div class="center-item-tip">
                  <div>
                    <el-popover placement="top-start" title="" trigger="hover">
                      <img style="width: 100px; height: 100px" :src="item.content" alt=""
                        slot="reference" />
                      <img style="width: 300px; height: 300px" :src="item.content" alt="" />
                    </el-popover>
                    <!-- <img :src="item.content" alt="" width="100" height="100">           -->
                  </div>
                </div>
                <div class="center-item-time">{{ item.createTime }}</div>
              </div>
              <!-- 订单 -->
              <div class="center-item-info_wrapper" v-if="item.type == 3">
                <div class="center-item-tip" style="background-color: #fff;cursor: pointer;padding: 10px;border-radius: 4px;">
                  <div class="" @click="orderDetails(item.content.split(',')[2])">
                    <div style="display: flex">
                      <img :src="item.content.split(',')[0]" alt="" width="40" height="40" />
                      <div style="
                          width: 145px;
                          font-size: 13px;
                          line-height: 20px;
                          margin-left: 5px;
                          overflow: hidden;
                          text-overflow: ellipsis;
                          display: -webkit-box;
                          -webkit-line-clamp: 2;
                          -webkit-box-orient: vertical;
                        ">
                        {{ item.content.split(",")[1] }}
                      </div>
                    </div>
                    <p class="hoverp" style="font-size: 13px; color: #999999">
                      订单编号: {{ item.content.split(",")[3] }}
                    </p>
                    <p style="font-size: 13px; color: #999999">
                      创建时间:{{ item.content.split(",")[4] }}
                    </p>
                  </div>
                </div>
                <div class="center-item-time">{{ item.createTime }}</div>
              </div>
              <!-- 商品 -->
              <div class="center-item-info_wrapper" v-if="item.type == 4">
                <div class="center-item-tip"
                  style="background-color: #fff; padding: 10px; border-radius: 4px">
                  <div class="">
                    <img :src="item.content.split(',')[0]" alt="" width="160" height="120" />
                    <p style="width: 160px; line-height: 20px; margin-bottom: 0">
                      {{ item.content.split(",")[1] }}
                    </p>
                    <p style="color: #f56c6c; margin-bottom: 0">
                      ¥{{ item.content.split(",")[2] }}
                    </p>
                  </div>
                </div>
                <div class="center-item-time">{{ item.createTime }}</div>
              </div>
            </div>
            <!-- <a id="mao2"></a> -->
          </div>
          <!-- 下面的输入框，发送 -->
          <div class="center_wrapper_right">
            <div class="icon-list">
              <!-- 表情 -->
              <!-- <div class="icon-item" title="表情">
                            <el-popover v-model="emojiShow" placement="top-start" width="400" trigger="click" class="emoBox">
                                <div class="emotionList">
                                    <a href="javascript:void(0);" @click="getEmo(index)" v-for="(item,index) in faceList" :key="index" class="emotionItem">{{item}}</a>
                                </div>
                                <el-button
                                style="background: transparent;border: none;"
                                class="emotionSelect"
                                icon="iconfont icon-biaoqing"
                                slot="reference"
                                >😁</el-button>
                            </el-popover>
                        </div> -->
              <!-- 上传文件 -->
              <div class="icon-item">
                <el-upload class="avatar-uploader" v-model="coverImg"
                  :action="$http.adornUrl('alioss/upload')"
                  :show-file-list="false" :on-success="handleAvatarSuccess" :before-upload="beforeAvatarUpload">
                  <div class="icon-item" title="发送文件">
                    <img class="icon-item-img" src="~@/assets/img/wenjian.png" />
                  </div>
                </el-upload>
              </div>
            </div>
            <el-input type="textarea" id="textarea" :rows="2" placeholder="请输入内容" v-model="content"
              @keyup.enter.native="sendTextarea(1)"></el-input>
            <el-button type="primary" class="nf-vue-mchat-page__send-btn" v-if="content" @click="sendTextarea(1)">发送</el-button>
            <el-button type="primary" class="nf-vue-mchat-page__send-btn" v-else disabled @click="sendTextarea(1)">发送</el-button>
          </div>
        </div>
      </div>
    </div>
    </div>
  </div>
</template>

<script>
  export default {
    data () {
      return {
        chatList: [],
        page: 1,
        size: 5,
        storeId: 0,
        targetId: '',
        userName: '',
        userId: '',
        chatId: '',
        type: '',
        current: 0,
        coverImg: '',
        sendType: '2',
        // 表情包列表
        faceList: [],
        // 发送文字
        content: '',
        // 模拟对话
        name: '',
        userHead: '',
        numlist: {},
        info: {
          stockDate: this.getNowTime() // 日期
        },
        emojiShow: false,
        dialogueInfo: {},
        dialogueList: [],
        loadText: '加载中...',
        pageNum: 1,
        loadText1: '加载中...',
        pageNum1: 1,
        center_wrapper_center_item: 'center_wrapper_center_item',
        center_wrapper_center_item_reserve: 'center_wrapper_center_item_reserve'
      }
  },
    created () {
      this.loadEmojis()
  },
    watch: {
      $route: function (to, from) {
        if (to.name == 'vueMchat') {
          let ele = document.getElementById('ele')
          this.$nextTick(() => {
            ele.scrollTop = ele.scrollHeight
          })
        }
      }
    },
    activated () {
      let {
        userId,
        userName
      } = this.$route.query
      if (userId && userName) {
        this.userName = userName
        this.current = 0
      } else {
        this.userName = ''
      }
      this.dataSelect()
      this.initWebSocket()
  },
    methods: {
      initWebSocket () {
        this.websock = new WebSocket(this.$http.adornWss('websocket/0'))
        this.websock.onmessage = this.websocketonmessage
        this.websock.onerror = this.websocketonerror
        this.websock.onopen = this.websocketonopen
        this.websock.onclose = this.websocketclose
      },
      websocketonopen () {
        // 连接建立之后执行send方法发送数据，这个和自己的后端沟通好需要传什么数据，我的是要进行token验证
        console.log('WebSocket连接成功')
      },
      websocketonerror () {
        // 连接错误
        console.log('WebSocket连接失败')
      },
      websocketonmessage (e) {
        // 数据接收
        let msg = JSON.parse(e.data)
        this.dialogueList.push(msg)
        console.log(msg)

        let ele = document.getElementById('ele')
        this.dataSelect()
        this.$nextTick(() => {
          ele.scrollTop = ele.scrollHeight
        })
      },
      websocketclose (e) {
        // 关闭连接
        console.log('已关闭连接', e)
      },
      // 加载表情，存放到表情列表中
      loadEmojis () {
        const appData = require('@/assets/img/emojis.json')
        for (let i in appData) {
          this.faceList.push(appData[i].char)
        }
      },
      // 处理默认选中当前日期
      getNowTime () {
        var now = new Date()
        var year = now.getFullYear() // 得到年份
        var month = now.getMonth() // 得到月份
        var date = now.getDate() // 得到日期
        var hour = now.getHours()
        var minute = now.getMinutes()
        var second = now.getSeconds()
        month = month + 1
        month = month.toString().padStart(2, '0')
        date = date.toString().padStart(2, '0')
        var defaultDate = `${year}-${month}-${date} ${hour}:${minute}:${second}`
        return defaultDate
        this.$set(this.info, 'stockDate', defaultDate)
      },
      // 详情跳转
      updates (userId) {
        this.$router.push({
          path: '/userDetail',
          query: {
            userId: userId
          }
        })
      },
      // 订单详情跳转
      orderDetails (id) {
        this.$router.push({
          path: '/orderDetails',
          query: {
            id: id
          }
        })
      },
      // 获取用户点击之后的标签 ，存放到输入框内
      getEmo (index) {
        var textArea = document.getElementById('textarea')

        function changeSelectedText (obj, str) {
          if (window.getSelection) {
          // 非IE浏览器
            textArea.setRangeText(str)
        // 在未选中文本的情况下，重新设置光标位置
            textArea.selectionStart += str.length
            textArea.focus()
          } else if (document.selection) {
          // IE浏览器
            obj.focus()
            var sel = document.selection.createRange()
            sel.text = str
          }
        }
        changeSelectedText(textArea, this.faceList[index])
        this.description = textArea.value // 要同步data中的数据
    // console.log(this.faceList[index]);
        this.emojiShow = false
      },
      changeSearch (e) {
        if (!e) {
          this.userName = ''
          this.dataSelect()
        }
      },
      searchChange () {
        this.dataSelect()
      },
      // 点击聊天列表的某一项
      clickItem (item, index) {
        this.current = index
        this.userId = item.userId
        this.name = item.userName
        this.userHead = item.userHead
        this.chatId = item.chatId
        this.chatList[index].storeCount = 0
        this.clickItem2()
        this.initWebSocket()
      },

      clickItem2 () {
        this.$http({
          url: this.$http.adornUrl('chatsContent/storeList'),
          method: 'get',
          params: this.$http.adornParams({
            chatId: this.chatId
          })
        }).then(({
          data
        }) => {
          let returnData = data.data
          this.dialogueList = returnData
          let ele = document.getElementById('ele')
          this.$nextTick(() => {
            ele.scrollTop = ele.scrollHeight
          })
        })
      },
      // 点击发送
      sendTextarea (type) {
        let data = {
          content: this.content,
          type: type,
          createTime: this.info.stockDate,
          sendType: this.sendType,
          userId: this.userId,
          storeId: this.storeId,
          chatId: this.chatId
        }
        this.numlist = data
        data = JSON.stringify(data)
        this.websock.send(data)
        this.content = ''
        this.dialogueList.push(this.numlist)
        let ele = document.getElementById('ele')
        this.$nextTick(() => {
          ele.scrollTop = ele.scrollHeight
        })
        this.initWebSocket()
        this.dataSelect()
      // this.clickItem2()
      },
      // 删除会话
      deletes (item) {
        this.$confirm(`确定删除聊天记录，删除后不能恢复?`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
          .then(() => {
            this.$http({
              url: this.$http.adornUrl(`chats/delete/?id=${item.chatId}`),
              method: 'get',
              params: this.$http.adornParams({})
            }).then(({
              data
            }) => {
              this.$message({
                message: '删除成功',
                type: 'success',
                duration: 1500,
                onClose: () => {
                  this.dataSelect()
                }
              })
            })
          })
          .catch(() => {})
      },
      // 上传成功
      handleAvatarSuccess (file, fileList) {
        this.coverImg = file.data
        this.content = this.coverImg
        this.sendTextarea(2)
      },
      // 获取左边实时聊天用户列表
      dataSelect () {
        this.tableDataLoading = true
        this.$http({
          url: this.$http.adornUrl('chats/list'),
          method: 'get',
          params: this.$http.adornParams({
            userName: this.userName,
            storeId: this.storeId
          })
        }).then(({
          data
        }) => {
          this.tableDataLoading = false
          let returnData = data.data
          this.chatList = returnData
          this.clickItem(this.chatList[this.current], this.current)
        })
      },
      // 验证只能上传音频
      beforeAvatarUpload (file) {
        var testmsg = file.name.substring(file.name.lastIndexOf('.') + 1)
        var extension
        if (testmsg == 'png' || testmsg == 'jpg' || testmsg == 'jpeg' || testmsg == 'gif') {
          extension = testmsg
        }
        // const extension = testmsg==='png'
        if (!extension) {
          this.$message({
            message: '只能上传图片！',
            type: 'error'
          })
        }
        return extension
      }
    },
    mounted () {
      // this.timer = window.setInterval(() => {
      // setTimeout(() => {
      //   this.dataSelect()
      // },0)
      // },2000)
    },
    destroyed () {
      window.clearInterval(this.timer)
      if (this.websock) {
        this.websock.close() // 页面销毁后断开websocket连接
      }
    }
  }
</script>
<style scoped>
  .nf-vue-mchat-page {
    padding: 12px 16px 16px;
    overflow-x: hidden;
  }

  .nf-vue-mchat-page__title {
    margin: 0 0 6px;
    font-size: 20px;
    font-weight: 600;
    color: #1a2433;
    line-height: 1.3;
  }

  .nf-vue-mchat-page__desc {
    margin: 0;
    font-size: 13px;
    color: #909399;
    line-height: 1.5;
  }

  .nf-vue-mchat-page__filter-body {
    display: flex;
    align-items: center;
    flex-wrap: wrap;
    gap: 12px;
  }

  .nf-vue-mchat-page__filter-input {
    width: 280px;
    max-width: 100%;
  }

  .nf-vue-mchat-page__chat-card {
    margin-bottom: 0;
    padding: 0;
    overflow: hidden;
  }

  .whole-wrapper {
    display: flex;
    background: #fff;
    height: 560px;
    position: relative;
    border-radius: 8px;
    overflow: hidden;
  }

  /* 左边部分 */
  .left_whole_wrapper {
    display: flex;
    flex-direction: column;
    width: 28%;
    min-width: 240px;
    border-right: 1px solid #e8eaed;
  }

  .left_wrapper {
    flex: 1;
    background-color: #f7f8fa;
  }

  .left-item {
    display: flex;
    justify-content: space-between;
    padding: 14px 16px;
    background-color: transparent;
    border-left: 3px solid transparent;
    transition: background-color 180ms ease, border-color 180ms ease;
  }

  .left-item:hover {
    background-color: #fafbff;
  }

  .left-item.blue {
    background-color: #efebff;
    border-left-color: #7a59ff;
  }

  .left-item-left {
    display: flex;
    min-width: 0;
  }

  .left-item-head > img {
    width: 44px;
    height: 44px;
    border-radius: 50%;
    object-fit: cover;
    border: 2px solid #fff;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
    transition: transform 180ms ease, box-shadow 180ms ease;
  }

  .left-item.blue .left-item-head > img,
  .left-item:hover .left-item-head > img {
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.18);
  }

  .left-item-info {
    margin-left: 12px;
    max-width: 135px;
    display: flex;
    flex-direction: column;
    justify-content: space-around;
    min-width: 0;
  }

  .left-item-info_title {
    font-size: 14px;
    font-weight: 500;
    text-align: left;
    color: #1a2433;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .left-item.blue .left-item-info_title {
    color: #7a59ff;
  }

  .left-item-info_content {
    font-size: 13px;
    text-align: left;
    color: #909399;
    margin-top: 4px;
    white-space: nowrap;
    overflow: hidden;
    text-overflow: ellipsis;
  }

  .left-item-time {
    display: flex;
    flex-direction: column;
    text-align: right;
    align-items: flex-end;
    flex-shrink: 0;
  }

  .left-item-time-time {
    font-size: 12px;
    text-align: right;
    color: #909399;
  }

  .left-item-time-number {
    width: 18px;
    height: 18px;
    line-height: 18px;
    border-radius: 50%;
    background: #7a59ff;
    color: #ffffff;
    text-align: center;
    font-size: 11px;
    margin-top: 5px;
  }

  /* 中间部分 */
  .center_whole_wrapper {
    flex: 1;
    background: #f4f6fa;
    min-width: 0;
  }

  .center_wrapper {
    height: 100%;
    display: flex;
    flex-direction: column;
  }

  .center_wrapper_top {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 16px 20px;
    background: #fff;
    border-bottom: 1px solid #e8eaed;
    flex-shrink: 0;
  }

  .center_wrapper_top_name {
    font-size: 16px;
    font-weight: 600;
    text-align: left;
    color: #1a2433;
  }

  .nf-vue-mchat-page__detail-btn {
    border-radius: 6px;
    font-size: 12px;
    transition: border-color 180ms ease, color 180ms ease, background-color 180ms ease, transform 180ms ease;
  }

  .nf-vue-mchat-page__detail-btn:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .center_wrapper_center {
    flex: 1;
    padding: 16px 20px 0;
    overflow-y: auto;
  }

  .center_wrapper_center_item {
    display: flex;
    margin-bottom: 24px;
  }

  .center_wrapper_right {
    flex-shrink: 0;
    background-color: #ffffff;
    padding: 12px 16px 16px;
    position: relative;
    border-top: 1px solid #e8eaed;
  }

  .center-item-info_wrapper {
    margin: 0 12px;
    max-width: 70%;
  }

  .center-item-tip {
    display: flex;
    align-items: center;
  }

  .center_wrapper_center_item .center-item-info {
    background: #ffffff;
    border-radius: 12px 12px 12px 4px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
  }

  .center_wrapper_center_item_reserve .center-item-info {
    background: linear-gradient(135deg, #7a59ff 0%, #9b7dff 100%);
    border-radius: 12px 12px 4px 12px;
    color: #fff;
    box-shadow: 0 2px 8px rgba(122, 89, 255, 0.25);
  }

  .center-item-info {
    max-width: 336px;
    font-size: 14px;
    text-align: left;
    color: #333333;
    line-height: 22px;
    padding: 12px 16px;
    word-wrap: break-word;
    word-break: break-all;
  }

  .center_wrapper_center_item_reserve .center-item-info {
    color: #fff;
  }

  .center-item-time {
    font-size: 12px;
    text-align: left;
    color: #909399;
    line-height: 22px;
    margin-top: 8px;
  }

  .center_wrapper_center_item_reserve {
    display: flex;
    flex-direction: row-reverse;
    margin-bottom: 24px;
  }

  .center_wrapper_center_item_reserve .center-item-time {
    text-align: right;
  }

  .center_wrapper_center_item_reserve .center-item-tip {
    display: flex;
    flex-direction: row-reverse;
    align-items: center;
  }

  .center-item-name {
    font-size: 12px;
  }

  .center-item-info_img {
    width: 150px;
  }

  .center-item-info_img > img {
    width: 100%;
    height: 100%;
  }

  .icon-list {
    display: flex;
    margin-bottom: 8px;
  }

  .icon-list > div:not(:first-child) {
    margin-left: 12px;
  }

  .icon-item-img {
    width: 22px;
    opacity: 0.75;
    transition: opacity 180ms ease, transform 180ms ease;
  }

  .icon-item:hover .icon-item-img {
    opacity: 1;
    transform: scale(1.08);
  }

  .nf-vue-mchat-page__send-btn {
    width: 88px;
    height: 36px;
    position: absolute;
    bottom: 16px;
    right: 16px;
    font-size: 13px;
    border-radius: 6px;
    transition: border-color 180ms ease, color 180ms ease, background-color 180ms ease, transform 180ms ease;
  }

  .nf-vue-mchat-page__send-btn:not(.is-disabled):hover {
    transform: translateY(-1px);
  }

  .loading {
    text-align: center;
    color: #909399;
  }

  .loading span {
    margin-left: 10px;
  }

  .center_wrapper_center_item_reserve,
  .center_wrapper_center_item {
    position: relative;
  }

  .center_wrapper_center_item .left-item-head > img,
  .center_wrapper_center_item_reserve .left-item-head > img {
    width: 36px;
    height: 36px;
    border-radius: 50%;
    object-fit: cover;
  }

  .center_wrapper_center_item_reserve .center-item-info::after {
    content: "";
    position: absolute;
    right: 55px;
    top: 12px;
    width: 0;
    height: 0;
    border: 5px solid #7a59ff;
    border-top-color: transparent;
    border-right-color: transparent;
    border-bottom-color: transparent;
  }

  .center_wrapper_center_item .center-item-info::after {
    content: "";
    position: absolute;
    left: 55px;
    top: 12px;
    width: 0;
    height: 0;
    border: 5px solid #ffffff;
    border-top-color: transparent;
    border-left-color: transparent;
    border-bottom-color: transparent;
  }

  .whole-wrapper >>> .el-input__inner {
    border-radius: 6px;
    border-color: #e8eaed;
    transition: border-color 180ms ease, box-shadow 180ms ease;
  }

  .whole-wrapper >>> .el-input__inner:focus {
    border-color: #7a59ff;
    box-shadow: 0 0 0 2px rgba(122, 89, 255, 0.12);
  }

  .whole-wrapper >>> .el-textarea__inner {
    min-height: 72px;
    resize: none;
    border: none;
    background: #f7f8fa;
    padding: 8px 12px;
    border-radius: 8px;
    transition: background-color 180ms ease, box-shadow 180ms ease;
  }

  .whole-wrapper >>> .el-textarea__inner:focus {
    background: #fff;
    box-shadow: 0 0 0 2px rgba(122, 89, 255, 0.12);
  }

  .nf-vue-mchat-page__chat-card >>> .el-button--primary {
    background-color: transparent;
    border-color: #7a59ff;
    color: #7a59ff;
  }

  .nf-vue-mchat-page__chat-card >>> .el-button--primary:not(.is-disabled):hover {
    background-color: #efebff;
    border-color: #5126ff;
    color: #5126ff;
  }

  .nf-vue-mchat-page__chat-card >>> .el-button--primary.is-disabled {
    background-color: transparent;
    border-color: #dcdfe6;
    color: #c0c4cc;
  }

  .nf-vue-mchat-page__filter-input >>> .el-input__inner:focus {
    border-color: #7a59ff;
    box-shadow: 0 0 0 2px rgba(122, 89, 255, 0.12);
  }

  .nf-fade-up--delay {
    animation-delay: 80ms;
  }

  .nf-fade-up--delay-2 {
    animation-delay: 160ms;
  }

  @media (prefers-reduced-motion: reduce) {
    .nf-fade-up,
    .nf-fade-up--delay,
    .nf-fade-up--delay-2,
    .left-item,
    .left-item-head > img,
    .icon-item-img,
    .nf-vue-mchat-page__send-btn,
    .nf-vue-mchat-page__detail-btn {
      animation: none !important;
      transition: none !important;
    }
  }
</style>
<style lang="scss">
  /* el-popover是和app同级的，所以scoped的局部属性设置了无效 */
  /* 需要设置全局style */
  .el-popover {
    height: 200px;
    width: 400px;
    overflow: scroll;
    overflow-x: auto;
    font-size: 20px;
  }
</style>
