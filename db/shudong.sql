/*
 树洞（Soulmate）数据库结构导出

 Source Server Type    : MySQL
 Source Server Version : 5.7 / 8.0
 Source Schema         : shudong
 File Encoding         : 65001

 说明：仅表结构，无业务数据。请导入到本地空库 shudong。
*/

SET NAMES utf8mb4;
SET FOREIGN_KEY_CHECKS = 0;

-- ----------------------------
-- Table structure for app
-- ----------------------------
DROP TABLE IF EXISTS `app`;
CREATE TABLE `app` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `android_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL,
  `create_at` varchar(600) DEFAULT NULL,
  `des` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL,
  `ios_version` varchar(255) DEFAULT NULL,
  `ios_wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL,
  `method` varchar(600) DEFAULT NULL,
  `version` varchar(600) DEFAULT NULL,
  `wgt_url` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=big5 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for banner
-- ----------------------------
DROP TABLE IF EXISTS `banner`;
CREATE TABLE `banner` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'bannerid',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `name` varchar(64) DEFAULT NULL COMMENT '名称',
  `image_url` varchar(255) DEFAULT NULL COMMENT '图片地址',
  `state` int(11) DEFAULT NULL COMMENT '状态1正常2隐藏',
  `classify` int(11) DEFAULT NULL COMMENT '分类1banner图2金刚区分类',
  `url` varchar(255) DEFAULT NULL COMMENT '跳转地址 ',
  `sort` int(11) DEFAULT NULL COMMENT '顺序',
  `describes` varchar(255) DEFAULT NULL COMMENT '描述',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=40 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for cash_out
-- ----------------------------
DROP TABLE IF EXISTS `cash_out`;
CREATE TABLE `cash_out` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '申请提现id',
  `create_at` varchar(255) DEFAULT NULL COMMENT '申请时间',
  `is_out` int(11) DEFAULT NULL COMMENT '是否转账',
  `money` decimal(10,2) DEFAULT NULL COMMENT '提现金额',
  `out_at` varchar(255) DEFAULT NULL COMMENT '转账时间',
  `relation_id` varchar(255) DEFAULT NULL COMMENT '会员编号',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `zhifubao` varchar(255) DEFAULT NULL COMMENT '支付宝账号',
  `zhifubao_name` varchar(64) DEFAULT NULL COMMENT '支付宝姓名',
  `order_number` varchar(255) DEFAULT NULL COMMENT '订单编号',
  `state` int(11) DEFAULT NULL COMMENT '状态 0待转账 1成功 -1退款',
  `refund` varchar(1000) DEFAULT NULL COMMENT '退款原因',
  `classify` int(11) DEFAULT NULL COMMENT '提现方式 1支付宝 2微信小程序  3微信公众号',
  `wx_img` varchar(600) DEFAULT NULL COMMENT '微信图片',
  `rate` varchar(10) DEFAULT NULL COMMENT '利息',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=154 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for chat_content
-- ----------------------------
DROP TABLE IF EXISTS `chat_content`;
CREATE TABLE `chat_content` (
  `chat_content_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '聊天内容id',
  `chat_conversation_id` int(11) DEFAULT NULL COMMENT '聊天会话id',
  `content` varchar(2000) DEFAULT NULL COMMENT '内容',
  `message_type` int(11) DEFAULT NULL COMMENT '类型 1文字 2图片 3语音',
  `width` varchar(64) DEFAULT NULL COMMENT '图片宽度',
  `height` varchar(64) DEFAULT NULL COMMENT '图片高度',
  `user_id` int(11) DEFAULT NULL COMMENT '发送用户id',
  `status` int(11) DEFAULT NULL COMMENT '0未读 1已读',
  `create_time` varchar(64) DEFAULT NULL COMMENT '发送时间',
  `voice_length` varchar(64) DEFAULT NULL,
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1875 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for chat_conversation
-- ----------------------------
DROP TABLE IF EXISTS `chat_conversation`;
CREATE TABLE `chat_conversation` (
  `chat_conversation_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '聊天会话id',
  `user_id` int(11) DEFAULT NULL COMMENT '发送用户id',
  `focused_user_id` int(11) DEFAULT NULL COMMENT '接受用户id',
  `status` varchar(255) DEFAULT NULL COMMENT '状态',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `is_send_msg` int(11) DEFAULT NULL,
  `is_wx_msg` int(11) DEFAULT NULL,
  PRIMARY KEY (`chat_conversation_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=754 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for chats
-- ----------------------------
DROP TABLE IF EXISTS `chats`;
CREATE TABLE `chats` (
  `chat_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会话id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `user_count` int(11) DEFAULT '0' COMMENT '用户未读条数',
  `user_count2` int(11) DEFAULT '0' COMMENT '好友未读条数',
  `user_head` varchar(255) DEFAULT NULL COMMENT '用户头像',
  `user_head2` varchar(255) DEFAULT NULL COMMENT '好友头像',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(20) DEFAULT NULL COMMENT '好友id',
  `user_name` varchar(255) DEFAULT NULL COMMENT '用户昵称',
  `user_name2` varchar(255) DEFAULT NULL COMMENT '好友昵称',
  `store_count` int(11) DEFAULT '0' COMMENT '后台未读条数',
  `store_head` varchar(255) DEFAULT NULL COMMENT '后台头像',
  `store_id` bigint(20) DEFAULT NULL COMMENT '总后台id(总后台传0',
  `store_name` varchar(255) DEFAULT NULL COMMENT '商户昵称',
  PRIMARY KEY (`chat_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='聊天会话';

-- ----------------------------
-- Table structure for chats_content
-- ----------------------------
DROP TABLE IF EXISTS `chats_content`;
CREATE TABLE `chats_content` (
  `chat_content_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会话内容id',
  `chat_id` bigint(20) DEFAULT NULL COMMENT '会话Id',
  `content` text COMMENT '聊天内容',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `send_type` bigint(20) DEFAULT NULL COMMENT '消息来源（1用户消息 2好友消息）',
  `status` int(11) DEFAULT '1' COMMENT '是否已读(1未读 2已读)',
  `type` int(11) DEFAULT NULL COMMENT '类型（1文字 2图片 3链接）',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `user_id2` bigint(20) DEFAULT NULL COMMENT '好友id',
  `store_id` bigint(20) DEFAULT NULL COMMENT '后台id（总后台传0）',
  PRIMARY KEY (`chat_content_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='聊天会话内容';

-- ----------------------------
-- Table structure for comment
-- ----------------------------
DROP TABLE IF EXISTS `comment`;
CREATE TABLE `comment` (
  `comment_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '评论id',
  `parent_id` int(11) DEFAULT '0',
  `talk_id` int(11) DEFAULT NULL COMMENT '动态id',
  `by_user_id` int(11) DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `content` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '内容id',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`comment_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for comment_fabulous
-- ----------------------------
DROP TABLE IF EXISTS `comment_fabulous`;
CREATE TABLE `comment_fabulous` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '点赞id',
  `taking_comment_id` bigint(20) DEFAULT NULL COMMENT '接单评论id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for common_info
-- ----------------------------
DROP TABLE IF EXISTS `common_info`;
CREATE TABLE `common_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '配置文件id',
  `create_at` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `max` varchar(255) DEFAULT NULL,
  `min` varchar(2000) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '配置文件名称',
  `type` int(11) DEFAULT NULL COMMENT '类型',
  `value` longtext CHARACTER SET utf8mb4 COLLATE utf8mb4_bin COMMENT '值',
  `condition_from` varchar(255) DEFAULT NULL COMMENT '分类',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=906 DEFAULT CHARSET=big5 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for consortia
-- ----------------------------
DROP TABLE IF EXISTS `consortia`;
CREATE TABLE `consortia` (
  `consortia_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公会id',
  `consortia_name` varchar(255) DEFAULT NULL COMMENT '公会名称',
  `consortia_img` varchar(2000) DEFAULT NULL COMMENT '公会图片',
  `consortia_no` varchar(64) DEFAULT NULL COMMENT '公会编号',
  `consortia_content` text COMMENT '公会公告',
  `user_id` int(11) DEFAULT NULL COMMENT '会长id',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`consortia_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for consortia_apply
-- ----------------------------
DROP TABLE IF EXISTS `consortia_apply`;
CREATE TABLE `consortia_apply` (
  `consortia_apply_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '公会申请id',
  `consortia_id` int(11) DEFAULT NULL COMMENT '公会id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `status` int(11) DEFAULT NULL COMMENT '状态 1待审核 2同意  3拒绝',
  `content` varchar(255) DEFAULT NULL COMMENT '审批内容',
  `classify` int(11) DEFAULT NULL COMMENT '分类 1申请 2退出',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`consortia_apply_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for fast_order
-- ----------------------------
DROP TABLE IF EXISTS `fast_order`;
CREATE TABLE `fast_order` (
  `fast_order_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '快速越玩id',
  `game_id` int(11) DEFAULT NULL COMMENT '游戏id',
  `service_type` varchar(255) DEFAULT NULL COMMENT '服务类型',
  `sex` int(11) DEFAULT NULL COMMENT '性别要求',
  `money` varchar(255) DEFAULT NULL COMMENT '单价区间',
  `skill` varchar(255) DEFAULT NULL COMMENT '技能水平',
  `location` varchar(255) DEFAULT NULL COMMENT '期望TA擅长的位置',
  `hero` varchar(255) DEFAULT NULL COMMENT '期望TA擅长的英雄',
  `order_level` varchar(255) DEFAULT NULL COMMENT '期望Ta包上分段位',
  `my_level` varchar(255) DEFAULT NULL COMMENT '玩家当前段位',
  `my_system` varchar(255) DEFAULT NULL COMMENT '玩家系统',
  `my_area` varchar(255) DEFAULT NULL COMMENT '玩家大区',
  `num` int(11) DEFAULT NULL COMMENT '约完局数',
  `order_taking_time` varchar(64) DEFAULT NULL COMMENT '陪玩时间',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `status` int(11) DEFAULT NULL COMMENT '1发起中 2匹配成功  3取消约玩',
  `orders_user_id` int(11) DEFAULT NULL COMMENT '接单用户id',
  `orders_id` int(11) DEFAULT NULL COMMENT '订单id',
  `fast_money` decimal(10,2) DEFAULT NULL COMMENT '约玩费用',
  PRIMARY KEY (`fast_order_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for fast_order_take
-- ----------------------------
DROP TABLE IF EXISTS `fast_order_take`;
CREATE TABLE `fast_order_take` (
  `fast_order_take_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '快速约玩接单记录id',
  `fast_order_id` int(11) DEFAULT NULL COMMENT '快速约玩id',
  `content` varchar(500) DEFAULT NULL COMMENT '接单文字',
  `voice` varchar(500) DEFAULT NULL COMMENT '接单语音',
  `sec` varchar(200) DEFAULT NULL,
  `user_id` int(11) DEFAULT NULL COMMENT '接单用户id',
  `status` varchar(64) DEFAULT NULL COMMENT '1待确认 2接单成功 3已取消',
  `create_time` varchar(64) DEFAULT NULL COMMENT '接单时间',
  PRIMARY KEY (`fast_order_take_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for game
-- ----------------------------
DROP TABLE IF EXISTS `game`;
CREATE TABLE `game` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '游戏id',
  `game_name` varchar(64) DEFAULT NULL COMMENT '游戏名称',
  `status` int(11) DEFAULT NULL COMMENT '0启用1删除\r\n',
  `game_img` varchar(500) DEFAULT NULL COMMENT '游戏图分类图片',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) DEFAULT NULL COMMENT '修改时间',
  `game_type` varchar(5) NOT NULL COMMENT '1.手游 2.端游 3.语音 4.电影',
  `sort` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for gift
-- ----------------------------
DROP TABLE IF EXISTS `gift`;
CREATE TABLE `gift` (
  `gift_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '礼物id',
  `gift_img` varchar(500) DEFAULT NULL COMMENT '礼物图片',
  `gift_name` varchar(255) DEFAULT NULL COMMENT '礼物名称',
  `gift_type` varchar(16) NOT NULL DEFAULT 'tip' COMMENT '礼物类型 confession|tip',
  `gift_cat` varchar(64) NOT NULL DEFAULT '' COMMENT '礼物分类展示文案，如浪漫纪念',
  `gift_money` decimal(10,2) DEFAULT NULL COMMENT '礼物价格',
  `gift_gif` varchar(500) DEFAULT NULL,
  `status` int(11) DEFAULT NULL COMMENT '状态',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`gift_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=16 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for gift_user
-- ----------------------------
DROP TABLE IF EXISTS `gift_user`;
CREATE TABLE `gift_user` (
  `gift_user_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '用户礼物id',
  `gift_id` int(11) DEFAULT NULL COMMENT '礼物id',
  `gift_name` varchar(255) DEFAULT NULL COMMENT '礼物名称',
  `gift_money` decimal(10,2) DEFAULT NULL COMMENT '礼物金额',
  `gift_img` varchar(255) DEFAULT NULL COMMENT '礼物图片',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `send_user_id` int(11) DEFAULT NULL COMMENT '赠送用户id',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  `user_money` decimal(10,2) DEFAULT NULL,
  `consortia_rate` decimal(10,2) DEFAULT NULL,
  `consortia_user_id` int(11) DEFAULT NULL,
  `ping_money` decimal(10,2) DEFAULT NULL,
  `room_id` int(11) DEFAULT NULL,
  `room_user_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`gift_user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for good_talk
-- ----------------------------
DROP TABLE IF EXISTS `good_talk`;
CREATE TABLE `good_talk` (
  `good_talk_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '点赞id',
  `talk_id` int(11) DEFAULT NULL COMMENT '动态id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`good_talk_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for help_classify
-- ----------------------------
DROP TABLE IF EXISTS `help_classify`;
CREATE TABLE `help_classify` (
  `help_classify_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '帮助中心分类',
  `help_classify_name` varchar(500) DEFAULT NULL COMMENT '分类名称',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `parent_id` int(11) DEFAULT NULL COMMENT '上级id',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`help_classify_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for help_word
-- ----------------------------
DROP TABLE IF EXISTS `help_word`;
CREATE TABLE `help_word` (
  `help_word_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '帮助文档id',
  `help_word_title` varchar(255) DEFAULT NULL COMMENT '帮助标题',
  `help_word_content` longtext COMMENT '帮助文档内容',
  `help_classify_id` int(11) DEFAULT NULL COMMENT '帮助分类id',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`help_word_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for invite
-- ----------------------------
DROP TABLE IF EXISTS `invite`;
CREATE TABLE `invite` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` int(11) DEFAULT NULL COMMENT '邀请者id',
  `invitee_user_id` int(11) DEFAULT NULL COMMENT '被邀请者id',
  `money` decimal(10,2) DEFAULT NULL COMMENT '收益',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `money_type` int(11) DEFAULT NULL COMMENT '1会员2陪玩',
  `state` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1804 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='邀请信息';

-- ----------------------------
-- Table structure for invite_money
-- ----------------------------
DROP TABLE IF EXISTS `invite_money`;
CREATE TABLE `invite_money` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '收益钱包id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `money_sum` decimal(10,2) DEFAULT NULL COMMENT '总获取收益',
  `money` decimal(10,2) DEFAULT NULL COMMENT '当前金额',
  `cash_out` decimal(10,2) DEFAULT NULL COMMENT '累计提现',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for member
-- ----------------------------
DROP TABLE IF EXISTS `member`;
CREATE TABLE `member` (
  `member_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '会员特权id',
  `member_img` varchar(255) DEFAULT NULL COMMENT '特权图标',
  `member_name` varchar(255) DEFAULT NULL COMMENT '特权名称',
  `sort` varchar(255) DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`member_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=13 DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for message_info
-- ----------------------------
DROP TABLE IF EXISTS `message_info`;
CREATE TABLE `message_info` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '消息id',
  `content` varchar(1024) CHARACTER SET utf8mb4 COLLATE utf8mb4_bin DEFAULT NULL COMMENT '内容',
  `create_at` varchar(600) DEFAULT NULL COMMENT '创建时间',
  `image` varchar(600) DEFAULT NULL COMMENT '图片',
  `is_see` varchar(600) DEFAULT NULL,
  `send_state` varchar(600) DEFAULT NULL,
  `send_time` varchar(600) DEFAULT NULL,
  `state` varchar(600) DEFAULT NULL COMMENT '分类',
  `title` varchar(600) CHARACTER SET utf8 COLLATE utf8_unicode_ci DEFAULT NULL COMMENT '标题',
  `url` varchar(600) DEFAULT NULL COMMENT '地址',
  `type` varchar(600) DEFAULT NULL,
  `platform` varchar(500) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '来源',
  `user_id` varchar(255) DEFAULT NULL COMMENT '用户id',
  `user_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '用户名',
  `audit_content` varchar(1000) CHARACTER SET utf8mb4 DEFAULT NULL,
  `status` int(11) DEFAULT NULL,
  `by_user_id` int(11) DEFAULT NULL,
  `platform_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=20509 DEFAULT CHARSET=big5 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for msg
-- ----------------------------
DROP TABLE IF EXISTS `msg`;
CREATE TABLE `msg` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `code` varchar(255) DEFAULT NULL COMMENT '短信验证码',
  `phone` varchar(255) DEFAULT NULL COMMENT '电话',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `index_name` (`code`,`phone`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=big5 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for order_taking
-- ----------------------------
DROP TABLE IF EXISTS `order_taking`;
CREATE TABLE `order_taking` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '接单id',
  `game_id` int(11) DEFAULT NULL COMMENT '游戏id类型',
  `my_level` varchar(50) DEFAULT NULL COMMENT '我的段位',
  `order_level` varchar(50) DEFAULT NULL COMMENT '接单段位',
  `order_taking_time` varchar(64) DEFAULT NULL COMMENT '接单时间',
  `order_taking_area` varchar(50) DEFAULT NULL COMMENT '接单大区',
  `money` decimal(10,2) DEFAULT NULL COMMENT '价格',
  `member_money` decimal(10,2) DEFAULT NULL COMMENT '会员价格',
  `old_money` decimal(10,2) DEFAULT NULL COMMENT '原价 发布价格',
  `unit_type` varchar(20) DEFAULT NULL COMMENT '接单类型单位',
  `voice_introduce` varchar(255) DEFAULT NULL COMMENT '语音介绍',
  `homepage_img` varchar(2000) DEFAULT NULL COMMENT '主页图片',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `status` varchar(4) DEFAULT NULL COMMENT '接单状态0进行中1待审核2已下架3拒绝',
  `update_time` varchar(64) DEFAULT NULL COMMENT '修改时间',
  `is_recommend` int(11) DEFAULT NULL COMMENT '是否是推荐接单0是1不是',
  `user_id` bigint(20) DEFAULT NULL COMMENT '发布人',
  `city` varchar(20) DEFAULT NULL COMMENT '城市',
  `count` int(11) DEFAULT NULL COMMENT '服务人数',
  `order_score` double(10,2) DEFAULT NULL COMMENT '评分',
  `longitude` varchar(255) DEFAULT NULL COMMENT '精度',
  `latitude` varchar(255) DEFAULT NULL COMMENT '维度',
  `isdelete` int(11) DEFAULT NULL COMMENT '假删除0显示1删除',
  `content` varchar(1000) DEFAULT NULL COMMENT '审核理由',
  `sec` varchar(255) DEFAULT NULL COMMENT '时长',
  `classify` int(11) DEFAULT NULL COMMENT '1 线上 2线下',
  `unit` varchar(255) DEFAULT NULL COMMENT '单位',
  `details` text,
  `label` varchar(1000) DEFAULT NULL,
  `enabled` tinyint(4) NOT NULL DEFAULT '1' COMMENT '服务项目启停 0停用 1启用',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=250 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for order_taking_reward
-- ----------------------------
DROP TABLE IF EXISTS `order_taking_reward`;
CREATE TABLE `order_taking_reward` (
  `reward_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '服务打赏id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `order_taking_id` int(11) DEFAULT NULL COMMENT '服务id',
  `money` decimal(10,2) DEFAULT NULL COMMENT '打赏金额',
  `create_time` varchar(255) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`reward_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for orders
-- ----------------------------
DROP TABLE IF EXISTS `orders`;
CREATE TABLE `orders` (
  `orders_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '订单id',
  `orders_no` varchar(32) DEFAULT NULL COMMENT '订单编号',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `order_taking_id` bigint(20) DEFAULT NULL COMMENT '接单id',
  `pay_money` decimal(10,2) DEFAULT NULL COMMENT '支付金额',
  `state` int(11) DEFAULT NULL COMMENT '订单状态0待支付1进行中2已完成3已取消',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `refund_content` varchar(255) DEFAULT NULL COMMENT '退款原因',
  `orders_type` int(11) DEFAULT NULL COMMENT '订单种类1接单2会员',
  `remarks` varchar(255) DEFAULT NULL COMMENT '备注',
  `order_number` int(11) DEFAULT NULL COMMENT '订单数量',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  `order_score` double(10,2) DEFAULT NULL COMMENT '评分',
  `vip_details_id` bigint(20) DEFAULT NULL COMMENT '会员类型id',
  `type` int(11) DEFAULT NULL COMMENT '1会员2非会员',
  `isdelete` int(11) DEFAULT NULL COMMENT '假删除0显示1删除',
  `rate` decimal(10,2) DEFAULT NULL COMMENT '技师佣金',
  `zhi_rate` decimal(10,2) DEFAULT NULL COMMENT '一级佣金',
  `zhi_user_id` int(11) DEFAULT NULL COMMENT '一级用户id',
  `fei_rate` decimal(10,2) DEFAULT NULL COMMENT '二级佣金',
  `fei_user_id` int(11) DEFAULT NULL COMMENT '二级用户id',
  `ping_rate` decimal(10,2) DEFAULT NULL COMMENT '平台利润',
  `coupon_id` int(11) DEFAULT NULL COMMENT '优惠券id',
  `coupon_money` decimal(10,2) DEFAULT NULL COMMENT '优惠金额',
  `end_time` varchar(64) DEFAULT NULL COMMENT '结束时间完成时间',
  `order_taking_user_id` int(11) DEFAULT NULL COMMENT '发布人id',
  `fast_order_id` int(11) DEFAULT NULL COMMENT '快速约玩id',
  `fast_order_take_id` int(11) DEFAULT NULL COMMENT '快速约玩抢单id',
  `order_type` int(11) DEFAULT NULL COMMENT '订单类型1下单 2约玩',
  `order_taking_money` decimal(10,2) DEFAULT NULL,
  `consortia_rate` decimal(10,2) DEFAULT NULL,
  `consortia_user_id` int(11) DEFAULT NULL,
  PRIMARY KEY (`orders_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for pay_classify
-- ----------------------------
DROP TABLE IF EXISTS `pay_classify`;
CREATE TABLE `pay_classify` (
  `pay_classify_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '充值分类id',
  `price` decimal(10,2) DEFAULT NULL COMMENT '售价',
  `give_money` decimal(10,2) DEFAULT NULL COMMENT '赠送数量',
  `money` decimal(10,2) DEFAULT NULL COMMENT '水晶数量',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`pay_classify_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for pay_details
-- ----------------------------
DROP TABLE IF EXISTS `pay_details`;
CREATE TABLE `pay_details` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '充值id',
  `classify` varchar(4) DEFAULT NULL COMMENT '分类（ 1app微信 2微信公众号 3微信小程序 4支付宝）',
  `order_id` varchar(32) DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(32) DEFAULT NULL COMMENT '支付宝支付单号',
  `money` decimal(10,2) DEFAULT NULL COMMENT '充值金额',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `state` int(11) DEFAULT NULL COMMENT '0待支付 1支付成功 2失败',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `pay_time` varchar(64) DEFAULT NULL COMMENT '支付时间',
  `type` int(11) DEFAULT NULL COMMENT '支付类型 1 用户  2会员',
  `remark` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1053 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for pay_order
-- ----------------------------
DROP TABLE IF EXISTS `pay_order`;
CREATE TABLE `pay_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `orders_no` varchar(64) DEFAULT NULL COMMENT '订单编号',
  `trade_no` varchar(64) DEFAULT NULL COMMENT '支付宝支付单号',
  `money` decimal(11,2) DEFAULT NULL COMMENT '金币金额',
  `pay_money` decimal(10,2) DEFAULT NULL COMMENT '支付金额',
  `pay_way` int(11) DEFAULT NULL COMMENT '支付方式 1微信小程序  2微信公众号 3微信App 4支付宝',
  `state` int(11) DEFAULT NULL COMMENT '状态 0待支付  1已支付  2已退款',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `refund_content` varchar(255) DEFAULT NULL COMMENT '退款原因',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `give_money` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1125 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for risk
-- ----------------------------
DROP TABLE IF EXISTS `risk`;
CREATE TABLE `risk` (
  `risk_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '风险记录',
  `risk_type` varchar(255) DEFAULT NULL COMMENT '风险类型（1ip属地风险 2动态评价风险 3聊天风险）',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `content` varchar(255) DEFAULT NULL COMMENT '触犯原因',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`risk_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for search
-- ----------------------------
DROP TABLE IF EXISTS `search`;
CREATE TABLE `search` (
  `search_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '搜索id',
  `search_name` varchar(255) DEFAULT NULL COMMENT '搜索名称',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`search_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for self_coupon
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon`;
CREATE TABLE `self_coupon` (
  `coupon_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券id',
  `coupon_name` varchar(255) DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `goods_ids` varchar(255) DEFAULT NULL COMMENT '商品ids(多个)',
  `goods_images` varchar(255) DEFAULT NULL COMMENT '商品图片(多个)',
  `less_money` varchar(255) DEFAULT NULL COMMENT '优惠券面值',
  `min_money` varchar(255) DEFAULT NULL COMMENT '优惠券最低消费',
  `sort` int(11) DEFAULT NULL COMMENT '排序',
  `status` int(11) DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  `type` int(11) DEFAULT NULL COMMENT '充值金额',
  `valid_day` int(11) DEFAULT NULL COMMENT '优惠券有效期限(天)',
  PRIMARY KEY (`coupon_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='优惠券规则';

-- ----------------------------
-- Table structure for self_coupon_issue
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon_issue`;
CREATE TABLE `self_coupon_issue` (
  `coupon_issue_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券发布id',
  `coupon_id` bigint(20) DEFAULT NULL COMMENT '优惠券id',
  `coupon_name` varchar(255) DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '创建时间',
  `end_time` varchar(255) DEFAULT NULL COMMENT '领券结束时间',
  `goods_ids` varchar(255) DEFAULT NULL COMMENT '商品ids(多个)',
  `is_limit` int(11) DEFAULT NULL COMMENT '是否限量（1限量 2不限量）',
  `issue_number` int(11) DEFAULT NULL COMMENT '发布数量',
  `remain_number` int(11) DEFAULT NULL COMMENT '剩余数量',
  `start_time` varchar(255) DEFAULT NULL COMMENT '领取开启时间',
  `status` int(11) DEFAULT NULL COMMENT '状态（1开启 2关闭）',
  `type` int(11) DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  PRIMARY KEY (`coupon_issue_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='优惠券发布';

-- ----------------------------
-- Table structure for self_coupon_user
-- ----------------------------
DROP TABLE IF EXISTS `self_coupon_user`;
CREATE TABLE `self_coupon_user` (
  `coupon_user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '优惠券用户id',
  `coupon_id` bigint(20) DEFAULT NULL COMMENT '优惠券id',
  `coupon_issue_id` bigint(20) DEFAULT NULL COMMENT '优惠券发布id',
  `coupon_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '优惠券名称',
  `create_time` varchar(255) DEFAULT NULL COMMENT '领取时间',
  `failure_time` varchar(255) DEFAULT NULL COMMENT '失效时间',
  `goods_ids` varchar(255) DEFAULT NULL COMMENT '商品id',
  `less_money` varchar(255) DEFAULT NULL COMMENT '优惠券面值',
  `min_money` varchar(255) DEFAULT NULL COMMENT '优惠券最低消费',
  `nick_name` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '用户昵称',
  `status` int(11) DEFAULT NULL COMMENT '状态（1未使用 2已使用 3已过期）',
  `type` int(11) DEFAULT NULL COMMENT '优惠券类型（1通用券 2商品券）',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  PRIMARY KEY (`coupon_user_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC COMMENT='优惠券领取记录';

-- ----------------------------
-- Table structure for soulmate_chat_session
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_chat_session`;
CREATE TABLE `soulmate_chat_session` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `session_no` varchar(32) NOT NULL COMMENT '会话业务编号 CS...',
  `chat_conversation_id` bigint(20) NOT NULL COMMENT '关联 chat_conversation.chat_conversation_id',
  `order_no` varchar(32) NOT NULL DEFAULT '' COMMENT '关联订单业务编号',
  `staff_no` varchar(32) NOT NULL DEFAULT '' COMMENT '店员业务编号',
  `user_id` bigint(20) NOT NULL COMMENT '下单用户 tb_user.user_id',
  `staff_user_id` bigint(20) NOT NULL COMMENT '店员用户 tb_user.user_id',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  `user_cleared_at` datetime DEFAULT NULL COMMENT '用户侧清空水位：仅对该用户隐藏此前消息',
  `staff_cleared_at` datetime DEFAULT NULL COMMENT '店员侧清空水位：仅对该店员隐藏此前消息',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_session_no` (`session_no`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_updated` (`user_id`,`updated_at`),
  KEY `idx_staff_user_updated` (`staff_user_id`,`updated_at`),
  KEY `idx_chat_conversation` (`chat_conversation_id`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 聊天会话（订单+角色关联）';

-- ----------------------------
-- Table structure for soulmate_confession
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_confession`;
CREATE TABLE `soulmate_confession` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `confession_no` varchar(32) NOT NULL COMMENT '表白业务编号',
  `from_user_id` bigint(20) NOT NULL COMMENT '发布用户 tb_user.user_id',
  `from_user_name` varchar(64) NOT NULL DEFAULT '' COMMENT '发布用户展示名快照',
  `to_staff_no` varchar(32) NOT NULL COMMENT '目标店员业务编号',
  `to_staff_name` varchar(64) NOT NULL DEFAULT '' COMMENT '目标店员展示名快照',
  `content` varchar(1000) NOT NULL DEFAULT '' COMMENT '表白文案',
  `gift_id` varchar(32) NOT NULL DEFAULT '' COMMENT '礼物业务 ID',
  `gift_name` varchar(64) NOT NULL DEFAULT '' COMMENT '礼物名称',
  `gift_cat` varchar(64) NOT NULL DEFAULT '' COMMENT '礼物分类展示文案',
  `pay_type` varchar(16) NOT NULL DEFAULT 'coin' COMMENT '支付方式 coin/wechat/alipay',
  `amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '现金金额',
  `coins` int(11) NOT NULL DEFAULT '0' COMMENT '消耗金币',
  `anonymous` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否匿名 0否 1是',
  `status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT '审核状态 pending/approved/rejected',
  `status_text` varchar(32) NOT NULL DEFAULT '待审核' COMMENT '状态展示文案',
  `audit_remark` varchar(256) NOT NULL DEFAULT '' COMMENT '审核备注',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `order_no` varchar(32) NOT NULL DEFAULT '' COMMENT '关联 confessionGift 订单号',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_confession_no` (`confession_no`),
  KEY `idx_to_staff_created` (`to_staff_no`,`created_at`),
  KEY `idx_from_user` (`from_user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=10 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 表白墙';

-- ----------------------------
-- Table structure for soulmate_feedback
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_feedback`;
CREATE TABLE `soulmate_feedback` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `feedback_no` varchar(32) NOT NULL COMMENT '反馈业务编号 fb...',
  `user_id` bigint(20) NOT NULL COMMENT '用户 tb_user.user_id',
  `type` varchar(32) NOT NULL DEFAULT 'feature' COMMENT '类型 feature/staff/payment/other',
  `type_label` varchar(32) NOT NULL DEFAULT '' COMMENT '类型展示文案',
  `from_scene` varchar(32) NOT NULL DEFAULT '' COMMENT '来源场景 wallet/settings/cancel-account 等',
  `detail` varchar(2000) NOT NULL DEFAULT '' COMMENT '反馈详情',
  `contact` varchar(32) NOT NULL DEFAULT '' COMMENT '联系方式',
  `images_json` text COMMENT '图片 JSON 数组',
  `status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/processing/done',
  `status_text` varchar(32) NOT NULL DEFAULT '待处理' COMMENT '状态展示文案',
  `audit_remark` varchar(256) NOT NULL DEFAULT '' COMMENT '审核备注',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_feedback_no` (`feedback_no`),
  KEY `idx_user_created` (`user_id`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 投诉建议';

-- ----------------------------
-- Table structure for soulmate_notify_message
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_notify_message`;
CREATE TABLE `soulmate_notify_message` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `message_no` varchar(64) NOT NULL COMMENT '消息业务编号 NM... / TIP-... / EVAL-...',
  `user_id` bigint(20) NOT NULL COMMENT '接收用户 tb_user.user_id',
  `audience_role` varchar(16) NOT NULL DEFAULT 'user' COMMENT '受众角色 user|shop',
  `category` varchar(16) NOT NULL COMMENT '分类 system|tip|eval',
  `title` varchar(128) NOT NULL DEFAULT '' COMMENT '标题',
  `preview` varchar(512) NOT NULL DEFAULT '' COMMENT '摘要预览',
  `link_route` varchar(256) NOT NULL DEFAULT '' COMMENT 'uniapp 跳转路由',
  `biz_ref` varchar(64) NOT NULL DEFAULT '' COMMENT '关联业务键（订单号/评价 id 等）',
  `is_read` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否已读 0否 1是',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_message_no_user` (`message_no`,`user_id`),
  KEY `idx_user_role_cat_read` (`user_id`,`audience_role`,`category`,`is_read`),
  KEY `idx_user_created` (`user_id`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=57819 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 系统/打赏/评价通知';

-- ----------------------------
-- Table structure for soulmate_order
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_order`;
CREATE TABLE `soulmate_order` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `order_no` varchar(32) NOT NULL COMMENT '订单业务编号',
  `order_type` varchar(32) NOT NULL COMMENT 'designated|blindbox|tip|confessionGift',
  `user_id` bigint(20) NOT NULL COMMENT '下单用户 tb_user.user_id',
  `staff_no` varchar(32) NOT NULL DEFAULT '' COMMENT '目标店员业务编号',
  `staff_name` varchar(64) NOT NULL DEFAULT '' COMMENT '店员展示名',
  `service_key` varchar(64) NOT NULL DEFAULT '' COMMENT '服务类型 key',
  `service_label` varchar(64) NOT NULL DEFAULT '' COMMENT '服务展示名',
  `duration` varchar(32) NOT NULL DEFAULT '' COMMENT '服务时长',
  `contact` varchar(128) NOT NULL DEFAULT '' COMMENT '联系方式/微信号',
  `tip_mode` varchar(16) NOT NULL DEFAULT '' COMMENT '打赏方式 gift|amount',
  `gift_id` varchar(32) NOT NULL DEFAULT '' COMMENT '礼物业务 ID',
  `gift_name` varchar(64) NOT NULL DEFAULT '' COMMENT '礼物名称',
  `coin_amount` int(11) NOT NULL DEFAULT '0' COMMENT '金币数',
  `amount_yuan` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '应付金额（元）',
  `gender` varchar(16) NOT NULL DEFAULT '' COMMENT '盲盒性别偏好',
  `level` varchar(32) NOT NULL DEFAULT '' COMMENT '盲盒等级偏好',
  `exclude_staff` varchar(256) NOT NULL DEFAULT '' COMMENT '盲盒排除店员',
  `customer_name` varchar(64) NOT NULL DEFAULT '' COMMENT '下单用户展示名快照',
  `pay_type` varchar(16) NOT NULL DEFAULT 'coin' COMMENT '支付方式 coin/wechat/alipay',
  `message` varchar(500) NOT NULL DEFAULT '' COMMENT '留言',
  `anonymous` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否匿名 0否 1是',
  `status` varchar(16) NOT NULL DEFAULT 'completed' COMMENT 'pending/accepted/completed/cancelled',
  `evaluated` tinyint(4) NOT NULL DEFAULT '0' COMMENT '是否已评价 0否 1是',
  `accepted_at` datetime DEFAULT NULL COMMENT '店员接单时间',
  `completed_at` datetime DEFAULT NULL COMMENT '完成时间',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime DEFAULT NULL COMMENT '更新时间',
  `legacy_orders_id` bigint(20) DEFAULT NULL COMMENT '关联旧 orders 表主键（兼容）',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_order_no` (`order_no`),
  KEY `idx_user_type_created` (`user_id`,`order_type`,`created_at`),
  KEY `idx_staff_no` (`staff_no`),
  KEY `idx_staff_status_created` (`staff_no`,`status`,`created_at`),
  KEY `idx_order_type_status` (`order_type`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=25 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 订单';

-- ----------------------------
-- Table structure for soulmate_partner_application
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_partner_application`;
CREATE TABLE `soulmate_partner_application` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `apply_no` varchar(32) NOT NULL COMMENT '申请业务编号 PA...',
  `user_id` bigint(20) NOT NULL COMMENT '申请人 tb_user.user_id',
  `shop_name` varchar(128) NOT NULL DEFAULT '' COMMENT '店铺名称',
  `contact_name` varchar(64) NOT NULL DEFAULT '' COMMENT '联系人姓名',
  `phone` varchar(20) NOT NULL DEFAULT '' COMMENT '联系电话',
  `description` varchar(1000) NOT NULL DEFAULT '' COMMENT '合作说明',
  `status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  `status_text` varchar(32) NOT NULL DEFAULT '审核中' COMMENT '状态展示文案',
  `audit_remark` varchar(256) NOT NULL DEFAULT '' COMMENT '审核备注',
  `submit_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_apply_no` (`apply_no`),
  KEY `idx_user_status` (`user_id`,`status`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 合作开店申请';

-- ----------------------------
-- Table structure for soulmate_service_catalog
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_service_catalog`;
CREATE TABLE `soulmate_service_catalog` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `service_key` varchar(64) NOT NULL COMMENT '业务 key，如 chat',
  `name` varchar(64) NOT NULL DEFAULT '' COMMENT '服务名称',
  `icon_url` varchar(512) NOT NULL DEFAULT '' COMMENT '图标 URL',
  `prices_json` text NOT NULL COMMENT '时长价格 JSON [{duration,price}]',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '排序，越小越前',
  `status` varchar(16) NOT NULL DEFAULT 'active' COMMENT 'active/inactive',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_service_key` (`service_key`),
  KEY `idx_status_sort` (`status`,`sort`)
) ENGINE=InnoDB AUTO_INCREMENT=8 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 全局服务目录';

-- ----------------------------
-- Table structure for soulmate_shop_order_settings
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_shop_order_settings`;
CREATE TABLE `soulmate_shop_order_settings` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `staff_no` varchar(32) NOT NULL COMMENT '店员业务编号',
  `user_id` bigint(20) NOT NULL COMMENT '店员用户 tb_user.user_id',
  `auto_accept` tinyint(4) NOT NULL DEFAULT '1' COMMENT '自动接单 0否 1是',
  `order_limit` int(11) NOT NULL DEFAULT '5' COMMENT '同时接单上限',
  `time_slot` varchar(32) NOT NULL DEFAULT '10:00 - 22:00' COMMENT '接单时间段',
  `keywords` varchar(256) NOT NULL DEFAULT '' COMMENT '拒单关键词',
  `sound_notify` tinyint(4) NOT NULL DEFAULT '1' COMMENT '声音通知 0否 1是',
  `vibrate_notify` tinyint(4) NOT NULL DEFAULT '0' COMMENT '振动通知 0否 1是',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_staff_no` (`staff_no`),
  UNIQUE KEY `uk_user_id` (`user_id`)
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 店员接单设置';

-- ----------------------------
-- Table structure for soulmate_staff_application
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_staff_application`;
CREATE TABLE `soulmate_staff_application` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `apply_no` varchar(32) NOT NULL COMMENT '申请业务编号 SA...',
  `user_id` bigint(20) NOT NULL COMMENT '申请人 tb_user.user_id',
  `nickname` varchar(64) NOT NULL DEFAULT '' COMMENT '申请昵称',
  `gender` varchar(16) NOT NULL DEFAULT '' COMMENT '性别',
  `age` int(11) NOT NULL DEFAULT '0' COMMENT '年龄',
  `signature` varchar(256) NOT NULL DEFAULT '' COMMENT '个性签名',
  `real_name` varchar(64) NOT NULL DEFAULT '' COMMENT '真实姓名',
  `phone` varchar(20) NOT NULL DEFAULT '' COMMENT '联系电话',
  `main_photo` varchar(512) NOT NULL DEFAULT '' COMMENT '主照片路径',
  `extra_photos` text COMMENT '附加照片 JSON 数组',
  `status` varchar(16) NOT NULL DEFAULT 'pending' COMMENT 'pending/approved/rejected',
  `status_text` varchar(32) NOT NULL DEFAULT '审核中' COMMENT '状态展示文案',
  `audit_remark` varchar(256) NOT NULL DEFAULT '' COMMENT '审核备注',
  `submit_time` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '提交时间',
  `audit_time` datetime DEFAULT NULL COMMENT '审核时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_apply_no` (`apply_no`),
  KEY `idx_user_status` (`user_id`,`status`)
) ENGINE=InnoDB AUTO_INCREMENT=6 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 店员申请';

-- ----------------------------
-- Table structure for soulmate_staff_level
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_staff_level`;
CREATE TABLE `soulmate_staff_level` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `name` varchar(32) NOT NULL COMMENT '等级名称，如金牌/钻石',
  `share_rate` decimal(5,2) NOT NULL DEFAULT '70.00' COMMENT '店员收益比例（百分比，如 70=得70%）',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '排序，越小越前',
  `status` varchar(16) NOT NULL DEFAULT 'active' COMMENT 'active/inactive',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_name` (`name`),
  KEY `idx_status_sort` (`status`,`sort`)
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 店员等级（收益分成）';

-- ----------------------------
-- Table structure for soulmate_staff_profile
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_staff_profile`;
CREATE TABLE `soulmate_staff_profile` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `staff_no` varchar(32) NOT NULL COMMENT '店员业务编号，如 S20001',
  `user_id` bigint(20) NOT NULL COMMENT '关联用户 tb_user.user_id',
  `display_name` varchar(64) NOT NULL DEFAULT '' COMMENT '对外展示昵称',
  `avatar` varchar(512) NOT NULL DEFAULT '' COMMENT '头像文件路径',
  `signature` varchar(256) NOT NULL DEFAULT '' COMMENT '个性签名',
  `quote` varchar(512) NOT NULL DEFAULT '' COMMENT '对外展示语录',
  `tags` varchar(512) NOT NULL DEFAULT '' COMMENT '服务标签 JSON 数组',
  `services_json` varchar(512) NOT NULL DEFAULT '[]' COMMENT '服务类型 key 数组 JSON',
  `region` varchar(64) NOT NULL DEFAULT '' COMMENT '所在地区',
  `horoscope` varchar(32) NOT NULL DEFAULT '' COMMENT '星座',
  `badge` varchar(32) NOT NULL DEFAULT '金牌' COMMENT '店员角标，如金牌/金牌店员/镇店',
  `media_json` text COMMENT '展示图 JSON',
  `online_status` tinyint(4) NOT NULL DEFAULT '0' COMMENT '在线状态 0离线 1在线',
  `accept_order` tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否接单 0否 1是',
  `rank_score` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '排行积分',
  `favorite_count` int(11) NOT NULL DEFAULT '0' COMMENT '收藏数',
  `status` varchar(16) NOT NULL DEFAULT 'active' COMMENT '状态 active/inactive',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_staff_no` (`staff_no`),
  UNIQUE KEY `uk_user_id` (`user_id`),
  KEY `idx_status_rank` (`status`,`rank_score`)
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 店员资料';

-- ----------------------------
-- Table structure for soulmate_staff_service
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_staff_service`;
CREATE TABLE `soulmate_staff_service` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `staff_no` varchar(32) NOT NULL COMMENT '店员编号',
  `service_id` bigint(20) NOT NULL COMMENT '服务目录 ID',
  `enabled` tinyint(4) NOT NULL DEFAULT '1' COMMENT '是否开启 0否 1是',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_staff_service` (`staff_no`,`service_id`),
  KEY `idx_service_id` (`service_id`)
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 店员服务开关';

-- ----------------------------
-- Table structure for soulmate_tip_amount
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_tip_amount`;
CREATE TABLE `soulmate_tip_amount` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `coins` int(11) NOT NULL COMMENT '打赏金币数',
  `sort` int(11) NOT NULL DEFAULT '0' COMMENT '排序，越小越前',
  `status` tinyint(4) NOT NULL DEFAULT '1' COMMENT '1正常 2下架',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  `updated_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
  PRIMARY KEY (`id`),
  KEY `idx_status_sort` (`status`,`sort`)
) ENGINE=InnoDB AUTO_INCREMENT=7 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 金额打赏档位';

-- ----------------------------
-- Table structure for soulmate_wallet_deduct_log
-- ----------------------------
DROP TABLE IF EXISTS `soulmate_wallet_deduct_log`;
CREATE TABLE `soulmate_wallet_deduct_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '主键',
  `user_id` bigint(20) NOT NULL COMMENT '用户 tb_user.user_id',
  `biz_type` varchar(32) NOT NULL COMMENT '业务类型 consume/tip/confession/refund',
  `biz_id` varchar(64) NOT NULL COMMENT '业务幂等键，如订单号',
  `amount` decimal(10,2) NOT NULL DEFAULT '0.00' COMMENT '扣减金币数',
  `detail_id` bigint(20) DEFAULT NULL COMMENT '关联 user_money_details.id',
  `created_at` datetime NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_user_biz` (`user_id`,`biz_type`,`biz_id`),
  KEY `idx_user_created` (`user_id`,`created_at`)
) ENGINE=InnoDB AUTO_INCREMENT=30 DEFAULT CHARSET=utf8mb4 COMMENT='Soulmate 钱包幂等扣款日志';

-- ----------------------------
-- Table structure for sys_captcha
-- ----------------------------
DROP TABLE IF EXISTS `sys_captcha`;
CREATE TABLE `sys_captcha` (
  `uuid` char(36) NOT NULL COMMENT 'uuid',
  `code` varchar(6) NOT NULL COMMENT '验证码',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  PRIMARY KEY (`uuid`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统验证码';

-- ----------------------------
-- Table structure for sys_config
-- ----------------------------
DROP TABLE IF EXISTS `sys_config`;
CREATE TABLE `sys_config` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `param_key` varchar(50) DEFAULT NULL COMMENT 'key',
  `param_value` varchar(2000) DEFAULT NULL COMMENT 'value',
  `status` tinyint(4) DEFAULT '1' COMMENT '状态   0：隐藏   1：显示',
  `remark` varchar(500) DEFAULT NULL COMMENT '备注',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `param_key` (`param_key`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统配置信息表';

-- ----------------------------
-- Table structure for sys_dict
-- ----------------------------
DROP TABLE IF EXISTS `sys_dict`;
CREATE TABLE `sys_dict` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `name` varchar(100) NOT NULL COMMENT '字典名称',
  `type` varchar(100) NOT NULL COMMENT '字典类型',
  `code` varchar(100) NOT NULL COMMENT '字典码',
  `value` varchar(1000) NOT NULL COMMENT '字典值',
  `order_num` int(11) DEFAULT '0' COMMENT '排序',
  `remark` varchar(255) DEFAULT NULL COMMENT '备注',
  `del_flag` tinyint(4) DEFAULT '0' COMMENT '删除标记  -1：已删除  0：正常',
  PRIMARY KEY (`id`) USING BTREE,
  UNIQUE KEY `type` (`type`,`code`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=31 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='数据字典表';

-- ----------------------------
-- Table structure for sys_log
-- ----------------------------
DROP TABLE IF EXISTS `sys_log`;
CREATE TABLE `sys_log` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) DEFAULT NULL COMMENT '用户名',
  `operation` varchar(50) DEFAULT NULL COMMENT '用户操作',
  `method` varchar(200) DEFAULT NULL COMMENT '请求方法',
  `params` varchar(5000) DEFAULT NULL COMMENT '请求参数',
  `time` bigint(20) NOT NULL COMMENT '执行时长(毫秒)',
  `ip` varchar(64) DEFAULT NULL COMMENT 'IP地址',
  `create_date` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=408 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统日志';

-- ----------------------------
-- Table structure for sys_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_menu`;
CREATE TABLE `sys_menu` (
  `menu_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `parent_id` bigint(20) DEFAULT NULL COMMENT '父菜单ID，一级菜单为0',
  `name` varchar(50) DEFAULT NULL COMMENT '菜单名称',
  `url` varchar(200) DEFAULT NULL COMMENT '菜单URL',
  `perms` varchar(500) DEFAULT NULL COMMENT '授权(多个用逗号分隔，如：user:list,user:create)',
  `type` int(11) DEFAULT NULL COMMENT '类型   0：目录   1：菜单   2：按钮',
  `icon` varchar(50) DEFAULT NULL COMMENT '菜单图标',
  `order_num` int(11) DEFAULT NULL COMMENT '排序',
  PRIMARY KEY (`menu_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=221 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='菜单管理';

-- ----------------------------
-- Table structure for sys_oss
-- ----------------------------
DROP TABLE IF EXISTS `sys_oss`;
CREATE TABLE `sys_oss` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `url` varchar(200) DEFAULT NULL COMMENT 'URL地址',
  `create_date` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='文件上传';

-- ----------------------------
-- Table structure for sys_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_role`;
CREATE TABLE `sys_role` (
  `role_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_name` varchar(100) DEFAULT NULL COMMENT '角色名称',
  `remark` varchar(100) DEFAULT NULL COMMENT '备注',
  `create_user_id` bigint(20) DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`role_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='角色';

-- ----------------------------
-- Table structure for sys_role_menu
-- ----------------------------
DROP TABLE IF EXISTS `sys_role_menu`;
CREATE TABLE `sys_role_menu` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  `menu_id` bigint(20) DEFAULT NULL COMMENT '菜单ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5172 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='角色与菜单对应关系';

-- ----------------------------
-- Table structure for sys_user
-- ----------------------------
DROP TABLE IF EXISTS `sys_user`;
CREATE TABLE `sys_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT,
  `username` varchar(50) NOT NULL COMMENT '用户名',
  `password` varchar(100) DEFAULT NULL COMMENT '密码',
  `salt` varchar(20) DEFAULT NULL COMMENT '盐',
  `email` varchar(100) DEFAULT NULL COMMENT '邮箱',
  `mobile` varchar(100) DEFAULT NULL COMMENT '手机号',
  `status` tinyint(4) DEFAULT NULL COMMENT '状态  0：禁用   1：正常',
  `create_user_id` bigint(20) DEFAULT NULL COMMENT '创建者ID',
  `create_time` datetime DEFAULT NULL COMMENT '创建时间',
  `inviter_code` varchar(255) DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE KEY `username` (`username`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统用户';

-- ----------------------------
-- Table structure for sys_user_role
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_role`;
CREATE TABLE `sys_user_role` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT,
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户ID',
  `role_id` bigint(20) DEFAULT NULL COMMENT '角色ID',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=4 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='用户与角色对应关系';

-- ----------------------------
-- Table structure for sys_user_token
-- ----------------------------
DROP TABLE IF EXISTS `sys_user_token`;
CREATE TABLE `sys_user_token` (
  `user_id` bigint(20) NOT NULL,
  `token` varchar(100) NOT NULL COMMENT 'token',
  `expire_time` datetime DEFAULT NULL COMMENT '过期时间',
  `update_time` datetime DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`user_id`) USING BTREE,
  UNIQUE KEY `token` (`token`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='系统用户Token';

-- ----------------------------
-- Table structure for taking_commnt
-- ----------------------------
DROP TABLE IF EXISTS `taking_commnt`;
CREATE TABLE `taking_commnt` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '接单评论id',
  `order_taking_id` bigint(20) DEFAULT NULL COMMENT '接单id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `content` varchar(255) DEFAULT NULL COMMENT '评论内容',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `mail` varchar(40) DEFAULT NULL COMMENT '联系方式',
  `score` int(11) DEFAULT NULL COMMENT '评分',
  `orders_id` int(11) DEFAULT NULL COMMENT '评论id',
  `order_no` varchar(32) NOT NULL DEFAULT '' COMMENT 'Soulmate 订单业务编号',
  `staff_no` varchar(32) NOT NULL DEFAULT '' COMMENT '被评价店员业务编号',
  `merchant_reply` varchar(512) NOT NULL DEFAULT '' COMMENT '店员回复内容',
  `images_json` varchar(1024) NOT NULL DEFAULT '[]' COMMENT '评价图片 JSON 数组',
  PRIMARY KEY (`id`) USING BTREE,
  KEY `idx_taking_commnt_order_no` (`order_no`),
  KEY `idx_taking_commnt_staff_no` (`staff_no`)
) ENGINE=InnoDB AUTO_INCREMENT=90 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for talk
-- ----------------------------
DROP TABLE IF EXISTS `talk`;
CREATE TABLE `talk` (
  `talk_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '动态id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `gambit_id` int(11) DEFAULT NULL COMMENT '话题id',
  `content` text CHARACTER SET utf8mb4 COMMENT '内容',
  `img` varchar(5000) DEFAULT NULL COMMENT '图片',
  `status` varchar(255) DEFAULT NULL COMMENT '状态 1待审核 2已发布 3已下架',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `share_num` int(11) DEFAULT NULL COMMENT '分享次数',
  `audit_content` varchar(255) DEFAULT NULL,
  `is_delete` int(11) DEFAULT NULL,
  `video_url` varchar(500) DEFAULT NULL,
  PRIMARY KEY (`talk_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for talk_reward
-- ----------------------------
DROP TABLE IF EXISTS `talk_reward`;
CREATE TABLE `talk_reward` (
  `reward_id` int(11) NOT NULL AUTO_INCREMENT COMMENT '打赏id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `talk_id` int(11) DEFAULT NULL COMMENT '动态id',
  `money` int(11) DEFAULT NULL COMMENT '金额',
  `create_time` varchar(64) DEFAULT NULL COMMENT '时间',
  PRIMARY KEY (`reward_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for tb_user
-- ----------------------------
DROP TABLE IF EXISTS `tb_user`;
CREATE TABLE `tb_user` (
  `user_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户id',
  `user_name` varchar(500) DEFAULT NULL COMMENT '用户名',
  `phone` varchar(20) DEFAULT NULL COMMENT '手机号',
  `avatar` varchar(255) DEFAULT NULL COMMENT '头像',
  `sex` int(11) DEFAULT NULL COMMENT '性别 1男 2女',
  `age` int(11) DEFAULT NULL COMMENT '年龄',
  `open_id` varchar(500) DEFAULT NULL COMMENT '微信小程序openId',
  `wx_open_id` varchar(500) DEFAULT NULL COMMENT '微信App  openId',
  `password` varchar(64) DEFAULT NULL COMMENT '密码',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  `apple_id` varchar(64) DEFAULT NULL COMMENT '苹果id',
  `sys_phone` int(11) DEFAULT NULL COMMENT '手机类型 1安卓 2ios',
  `status` int(11) DEFAULT NULL COMMENT '状态 1正常 2禁用',
  `platform` varchar(255) DEFAULT NULL COMMENT '来源 APP 小程序  公众号',
  `jifen` int(11) DEFAULT NULL COMMENT '积分',
  `invitation_code` varchar(255) DEFAULT NULL COMMENT '邀请码',
  `inviter_code` varchar(255) DEFAULT NULL COMMENT '邀请人邀请码',
  `clientid` varchar(255) DEFAULT NULL COMMENT 'app推送id',
  `zhi_fu_bao_name` varchar(255) DEFAULT NULL COMMENT '支付宝名称',
  `zhi_fu_bao` varchar(255) DEFAULT NULL COMMENT '支付宝账号',
  `is_authentication` int(11) DEFAULT NULL COMMENT '是否认证',
  `is_send_msg` int(11) DEFAULT NULL COMMENT '是否推送消息',
  `wx_img` varchar(600) DEFAULT NULL COMMENT '微信提现图片',
  `msg` text COMMENT '最近一条信息内容',
  `rate` decimal(10,2) DEFAULT NULL COMMENT '佣金比例',
  `zhi_rate` decimal(10,2) DEFAULT NULL COMMENT '直属佣金',
  `fei_rate` decimal(10,2) DEFAULT NULL COMMENT '非直属佣金',
  `consortia_id` int(11) DEFAULT NULL COMMENT '公会id',
  `consortia_orders_rate` decimal(10,2) DEFAULT NULL COMMENT '公会订单抽成',
  `consortia_gift_rate` decimal(10,2) DEFAULT NULL COMMENT '公会礼物抽成',
  `user_ip` varchar(255) DEFAULT NULL COMMENT '用户ip',
  `ip_address` varchar(255) DEFAULT NULL COMMENT 'ip归属地',
  `risk` int(11) DEFAULT NULL COMMENT '是否风险用户 1是',
  `recently_data` varchar(255) DEFAULT NULL,
  `on_line` int(11) DEFAULT NULL COMMENT '是否在线',
  `baby_model` int(11) DEFAULT NULL COMMENT '是否开启青少年模式',
  `baby_pwd` varchar(255) DEFAULT NULL COMMENT '青少年模式密码',
  `is_new_user` int(11) DEFAULT NULL,
  PRIMARY KEY (`user_id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1478 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC COMMENT='用户';

-- ----------------------------
-- Table structure for user_browse
-- ----------------------------
DROP TABLE IF EXISTS `user_browse`;
CREATE TABLE `user_browse` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `by_browse_id` bigint(20) DEFAULT NULL COMMENT '浏览用户id',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  `taking_id` bigint(20) DEFAULT NULL COMMENT '接单id',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for user_certification
-- ----------------------------
DROP TABLE IF EXISTS `user_certification`;
CREATE TABLE `user_certification` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '用户实名认证id',
  `name` varchar(20) DEFAULT NULL COMMENT '真实姓名',
  `id_number` varchar(36) DEFAULT NULL COMMENT '身份证号码',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(32) DEFAULT NULL COMMENT '创建时间',
  `front` varchar(255) DEFAULT NULL COMMENT '正面照',
  `back` varchar(255) DEFAULT NULL COMMENT '反面照',
  `status` int(11) DEFAULT NULL COMMENT '0审核中1审核成功2拒绝',
  `remek` varchar(255) DEFAULT NULL COMMENT '说明',
  `update_time` varchar(32) DEFAULT NULL COMMENT '修改时间',
  `details` varchar(2000) DEFAULT NULL COMMENT '个人介绍',
  `video_url` varchar(2000) DEFAULT NULL COMMENT '视频',
  `skill_img` varchar(2000) DEFAULT NULL COMMENT '技能图片',
  `service_type` varchar(255) DEFAULT NULL COMMENT '服务类型',
  `life_photo` varchar(2000) DEFAULT NULL COMMENT '生活照',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for user_follow
-- ----------------------------
DROP TABLE IF EXISTS `user_follow`;
CREATE TABLE `user_follow` (
  `follow_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `follow_user_id` bigint(20) DEFAULT NULL COMMENT '关注用户id',
  `staff_no` varchar(32) NOT NULL DEFAULT '' COMMENT '店员业务编号',
  `staff_name` varchar(64) NOT NULL DEFAULT '' COMMENT '店员展示名快照',
  `staff_avatar` varchar(512) NOT NULL DEFAULT '' COMMENT '店员头像快照',
  `staff_quote` varchar(512) NOT NULL DEFAULT '' COMMENT '店员签名/语录快照',
  `staff_tags_json` varchar(1024) NOT NULL DEFAULT '[]' COMMENT '店员标签 JSON 快照',
  `staff_online` tinyint(4) NOT NULL DEFAULT '0' COMMENT '收藏时在线状态 0离线 1在线',
  `create_time` varchar(64) DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`follow_id`) USING BTREE,
  KEY `idx_user_staff_no` (`user_id`,`staff_no`)
) ENGINE=InnoDB AUTO_INCREMENT=358 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for user_money
-- ----------------------------
DROP TABLE IF EXISTS `user_money`;
CREATE TABLE `user_money` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '钱包id',
  `money` decimal(10,2) DEFAULT NULL COMMENT '钱包金额',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `earnings_money` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=1416 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for user_money_details
-- ----------------------------
DROP TABLE IF EXISTS `user_money_details`;
CREATE TABLE `user_money_details` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT '钱包详情id',
  `user_id` int(11) DEFAULT NULL COMMENT '用户id',
  `by_user_id` int(11) DEFAULT NULL COMMENT '邀请用户id',
  `title` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '标题',
  `classify` int(11) DEFAULT NULL COMMENT '1注册   2购买 3提现',
  `type` int(11) DEFAULT NULL COMMENT '类型（1充值 2.提现）',
  `state` int(11) DEFAULT '1' COMMENT '状态 1待支付 2已到账 3取消',
  `money` decimal(10,2) DEFAULT NULL COMMENT '金额',
  `content` varchar(255) CHARACTER SET utf8mb4 DEFAULT NULL COMMENT '内容',
  `create_time` varchar(64) COLLATE utf8mb4_bin DEFAULT NULL COMMENT '创建时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=5322 DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_bin ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for user_vip
-- ----------------------------
DROP TABLE IF EXISTS `user_vip`;
CREATE TABLE `user_vip` (
  `vip_id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '会员id',
  `vip_name_type` int(11) DEFAULT NULL COMMENT '会员类型0月1季2年',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `create_time` varchar(255) DEFAULT NULL COMMENT '购买时间',
  `end_time` varchar(255) DEFAULT NULL COMMENT '到期时间',
  `is_vip` int(11) DEFAULT NULL COMMENT '1是会员2不是',
  PRIMARY KEY (`vip_id`) USING BTREE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for user_visitor
-- ----------------------------
DROP TABLE IF EXISTS `user_visitor`;
CREATE TABLE `user_visitor` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT '访客id',
  `user_id` bigint(20) DEFAULT NULL COMMENT '用户id',
  `by_user_id` bigint(20) DEFAULT NULL COMMENT '访问用户id',
  `update_time` varchar(64) DEFAULT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=3030 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for vip_details
-- ----------------------------
DROP TABLE IF EXISTS `vip_details`;
CREATE TABLE `vip_details` (
  `id` bigint(20) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `vip_name_type` int(11) DEFAULT NULL COMMENT '会员类型0月1季2年',
  `money` decimal(10,2) DEFAULT NULL COMMENT '会员价格',
  `vip_name` varchar(255) DEFAULT NULL COMMENT '会员名称',
  `rate` decimal(10,2) DEFAULT NULL,
  `award` decimal(10,2) DEFAULT NULL,
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=9 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

-- ----------------------------
-- Table structure for vip_discount
-- ----------------------------
DROP TABLE IF EXISTS `vip_discount`;
CREATE TABLE `vip_discount` (
  `id` int(11) NOT NULL AUTO_INCREMENT COMMENT 'id',
  `discount` decimal(10,0) DEFAULT NULL COMMENT '优惠金币',
  PRIMARY KEY (`id`) USING BTREE
) ENGINE=InnoDB AUTO_INCREMENT=2 DEFAULT CHARSET=utf8mb4 ROW_FORMAT=DYNAMIC;

SET FOREIGN_KEY_CHECKS = 1;
