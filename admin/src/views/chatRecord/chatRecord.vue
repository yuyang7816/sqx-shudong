<template>
	<div class="nf-chat-record">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">社交互动</span>
			<h2 class="nf-chat-record__title">聊天记录</h2>
			<p class="nf-chat-record__desc">查看用户聊天会话与消息内容 · 表白 · 礼物 · 浪漫社交</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-chat-dot-round"></i>
				<span>筛选查询</span>
			</div>
			<div class="nf-filter-card__body nf-chat-record__filter-body">
				<div class="nf-chat-record__filter-field">
					<span class="nf-chat-record__filter-label">用户昵称</span>
					<el-input class="nf-chat-record__filter-input" @keydown.enter.native="select" clearable
						placeholder="请输入用户昵称" v-model="nickName" />
				</div>
				<div class="nf-chat-record__filter-actions">
					<el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
				</div>
			</div>
		</div>

		<div class="nf-table-card nf-chat-record__table-body nf-fade-up nf-fade-up--delay-2">
			<el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-chat-record-table">
				<el-table-column fixed prop="chatConversationId" label="id" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="用户昵称" width="150">
					<template slot-scope="scope">
						<div class="nf-chat-record__link" @click="updates(scope.row.userId)">
							{{scope.row.userName ? scope.row.userName : '未绑定'}}</div>
						<div class="nf-chat-record__link" @click="updates(scope.row.byUserId)">
							{{scope.row.byUserName ? scope.row.byUserName : '未绑定'}}</div>
					</template>
				</el-table-column>
				<el-table-column prop="picture" label="用户头像">
					<template slot-scope="scope">
						<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
							暂无图片
						</div>
						<div v-else>
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__avatar" :src="scope.row.avatar" alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview" :src="scope.row.avatar" alt="">
							</el-popover>
						</div>
						<div v-if="scope.row.byAvatar == null || scope.row.byAvatar == ''">
							暂无图片
						</div>
						<div v-else class="nf-chat-record__avatar-wrap">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__avatar" :src="scope.row.byAvatar" alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview" :src="scope.row.byAvatar" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="content" label="最新聊天内容">
					<template slot-scope="scope">
						<div v-if="scope.row.messageType==1">{{scope.row.content}}</div>
						<div v-if="scope.row.messageType==2">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__thumb" :src="scope.row.content" alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview" :src="scope.row.content" alt="">
							</el-popover>
						</div>
						<div v-if="scope.row.messageType==3">
							<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
						</div>
						<div v-if="scope.row.messageType==4">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__thumb" :src="$http.adornUrlIcon('emoji/'+scope.row.content)"
									alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview"
									:src="$http.adornUrlIcon('emoji/'+scope.row.content)" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="updateTime" label="创建时间" width="160">
				</el-table-column>
				<!-- <el-table-column fixed='right' prop="contentCount" label="状态" width="100">
          <template slot-scope="scope">
            <span style="color: #7a59ff;" v-if="scope.row.contentCount==0 ">未读</span>
            <span v-if="scope.row.contentCount == 1 ">已读</span>
          </template>
        </el-table-column> -->
				<el-table-column fixed='right' label="操作" width="150">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" @click="complainDetails(scope.row)">聊天内容
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-chat-record__pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>

		<!-- 聊天内容 -->
		<el-dialog title="聊天内容" :visible.sync="dialogFormVisible" center class="nf-chat-record-dialog">
			<div class="nf-chat-record__dialog-filter">
				<div class="nf-chat-record__filter-field">
					<span class="nf-chat-record__filter-label">内容</span>
					<el-input class="nf-chat-record__filter-input" @keydown.enter.native="select1" clearable
						placeholder="请输入聊天内容" v-model="content" />
				</div>
				<div class="nf-chat-record__filter-actions">
					<el-button size="mini" type="primary" icon="document" @click="select1">查询</el-button>
					<el-button size="mini" type="primary" icon="document" @click="cleans1">重置</el-button>
				</div>
			</div>
			<el-table v-loading="tableDataLoading" :data="userData.list"
				class="nf-chat-record-table nf-chat-record-table--dialog">
				<el-table-column prop="chatContentId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="userName" label="用户昵称">
					<template slot-scope="scope">
						<div class="nf-chat-record__link" @click="updates(scope.row.userId)">
							{{scope.row.userName ? scope.row.userName : '未绑定'}}</div>
					</template>
				</el-table-column>
				<el-table-column prop="title" label="用户头像">
					<template slot-scope="scope">
						<div v-if="scope.row.avatar == null || scope.row.avatar == ''">
							暂无图片
						</div>
						<div v-else>
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__avatar" :src="scope.row.avatar" alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview" :src="scope.row.avatar" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="content" label="信息内容" width="280">
					<template slot-scope="scope">
						<div v-if="scope.row.messageType==1">{{scope.row.content}}</div>
						<div v-if="scope.row.messageType==2">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__thumb" :src="scope.row.content" alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview" :src="scope.row.content" alt="">
							</el-popover>
						</div>
						<div v-if="scope.row.messageType==3">
							<audio :src="scope.row.content" type="audio/wav" controls="controls"></audio>
						</div>
						<div v-if="scope.row.messageType==4">
							<el-popover placement="top-start" title="" trigger="hover">
								<img class="nf-chat-record__thumb" :src="$http.adornUrlIcon('emoji/'+scope.row.content)"
									alt="" slot="reference">
								<img class="nf-chat-record__avatar-preview"
									:src="$http.adornUrlIcon('emoji/'+scope.row.content)" alt="">
							</el-popover>
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="150">
				</el-table-column>
				<el-table-column prop="createTime" label="操作" width="100" fixed="right">
					<template slot-scope="scope">
						<el-button size="mini" type="danger" :disabled="!isAuth('userList:delete')"
							@click="deleteuser(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-chat-record__pagination">
				<el-pagination @size-change="handleSizeChange1" @current-change="handleCurrentChange1"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next" :total="userData.totalCount">
				</el-pagination>
			</div>
		</el-dialog>

		<!-- 处理任务 -->
		<el-dialog title="处理任务" :visible.sync="dialogFormVisible1" center class="nf-chat-record-dialog">
			<div class="nf-chat-record__dialog-row">
				<span class="nf-chat-record__dialog-label">任务状态：</span>
				<el-radio-group v-model="state">
					<el-radio :label="2">下架</el-radio>
					<el-radio :label="3">不下架</el-radio>
				</el-radio-group>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible1 = false">取 消</el-button>
				<el-button type="primary" @click="complainTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	export default {
		data() {
			return {
				limit: 10,
				page: 1,
				userId: '',
				content: '',
				nickName: '',
				form: {
					id: '',
					content: '',
					picture: '',
					state: ''
				},
				state: '',
				imgs: [],
				formLabelWidth: '200px',
				activeName: 'first',
				tableDataLoading: false,
				dialogFormVisible: false,
				dialogFormVisible1: false,
				tableData: {},
				userData: {},
				chatConversationId: ''
			}
		},
		methods: {
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange1(val) {
				this.limit = val
				this.neirongSelect(this.chatConversationId)
			},
			handleCurrentChange1(val) {
				this.page = val
				this.neirongSelect(this.chatConversationId)
			},
			// 用户详情跳转
			updates(userid) {
				this.$router.push({
					path: '/userDetail',
					query: {
						userId: userid
					}
				})
			},
			// 删除任务投诉
			deleteStair(row) {
				let delid = row.id
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`helpClassify/deleteClassifyById/?id=${delid}`),
						method: 'post',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.name = ''
								this.classifySelect()
							}
						})
					})
				}).catch(() => {})
			},
			// 查询
			select() {
				this.page = 1
				this.dataSelect()
			},
			// 重置
			cleans() {
				this.page = 1
				this.nickName = ''
				this.dataSelect()
			},
			// 聊天内容
			complainDetails(row) {
				this.chatConversationId = row.chatConversationId
				this.neirongSelect(this.chatConversationId)
				this.dialogFormVisible = true
			},
			select1() {
				this.page = 1
				this.neirongSelect(this.chatConversationId)
			},
			// 重置
			cleans1() {
				this.content = ''
				this.page = 1
				this.neirongSelect(this.chatConversationId)
			},
			// 处理
			amendNoticeTo() {
				this.dialogFormVisible1 = true
			},
			// 处理投诉
			complainTo() {
				this.$http({
					url: this.$http.adornUrl(`/helpComplaint/solveHelpComplaint/${this.form.id}/${this.state}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code === 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dialogFormVisible = false
								this.dialogFormVisible1 = false
								this.dataSelect()
							}
						})
					}
				})
			},
			// 获取聊天会话列表
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatConversationPage'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						// 'userId': this.userId
						'nickName': this.nickName
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.tableData = returnData
				})
			},
			// 获取聊天内容列表
			neirongSelect(chatConversationId) {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('chat/selectChatContent'),
					method: 'get',
					params: this.$http.adornParams({
						'page': this.page,
						'limit': this.limit,
						'chatConversationId': this.chatConversationId,
						'content': this.content
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					let returnData = data.data
					this.userData = returnData
				})
			},
			// 删除聊天
			deleteuser(row) {
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl('chat/deleteChatContentById?chatContentId=' + row
							.chatContentId),
						method: 'post',
						params: this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.code === 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => {
									this.neirongSelect(this.chatConversationId)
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
			}
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped>
	.nf-chat-record {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-chat-record__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-chat-record__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-chat-record__filter-body {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px 16px;
	}

	.nf-chat-record__filter-field {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-chat-record__filter-label {
		flex-shrink: 0;
		font-size: 13px;
		color: #606266;
		white-space: nowrap;
	}

	.nf-chat-record__filter-input {
		width: 180px;
	}

	.nf-chat-record__filter-actions {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-chat-record__filter-actions .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-chat-record__filter-actions .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-chat-record__table-body {
		margin-bottom: 0;
		padding: 12px 16px 16px;
	}

	.nf-chat-record-table {
		width: 100%;
	}

	.nf-chat-record-table::before {
		display: none;
	}

	.nf-chat-record__table-body .el-table td,
	.nf-chat-record__table-body .el-table th,
	.nf-chat-record-table--dialog td,
	.nf-chat-record-table--dialog th {
		background: transparent;
	}

	.nf-chat-record__table-body .el-table th,
	.nf-chat-record-table--dialog th {
		background: #f7f8fa !important;
	}

	.nf-chat-record__table-body .el-table tr:hover>td,
	.nf-chat-record-table--dialog tr:hover>td {
		background: #fafbff !important;
	}

	.nf-chat-record__link {
		color: #7a59ff;
		cursor: pointer;
		transition: color 180ms ease;
	}

	.nf-chat-record__link:hover {
		color: #5126ff;
	}

	.nf-chat-record__avatar-wrap {
		margin-top: 5px;
	}

	.nf-chat-record__avatar,
	.nf-chat-record__thumb {
		width: 50px;
		height: 50px;
		border-radius: 6px;
		object-fit: cover;
		transition: transform 180ms ease, box-shadow 180ms ease;
	}

	.nf-chat-record__avatar-preview {
		width: 200px;
		height: 200px;
		border-radius: 8px;
		object-fit: cover;
	}

	.nf-chat-record__table-body .el-table tr:hover .nf-chat-record__avatar,
	.nf-chat-record__table-body .el-table tr:hover .nf-chat-record__thumb {
		transform: scale(1.04);
		box-shadow: 0 2px 8px rgba(122, 89, 255, 0.15);
	}

	.nf-chat-record__table-body .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-chat-record__table-body .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-chat-record__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-chat-record__dialog-filter {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px 16px;
		margin-bottom: 16px;
	}

	.nf-chat-record__dialog-row {
		margin-bottom: 10px;
	}

	.nf-chat-record__dialog-label {
		display: inline-block;
		width: 200px;
		text-align: right;
		font-size: 13px;
		color: #606266;
	}

	.nf-chat-record-dialog>>>.el-dialog {
		border-radius: 10px;
		overflow: hidden;
	}

	.nf-chat-record-dialog>>>.el-dialog__header {
		border-bottom: 1px solid #e8eaed;
		padding: 16px 20px;
	}

	.nf-chat-record-dialog>>>.el-dialog__title {
		font-weight: 600;
		color: #1a2433;
	}

	.nf-chat-record-dialog>>>.el-dialog__body {
		padding: 20px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-chat-record {
			padding: 12px;
		}

		.nf-chat-record__filter-body,
		.nf-chat-record__dialog-filter {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-chat-record__filter-input {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-chat-record__filter-actions .el-button--mini,
		.nf-chat-record__avatar,
		.nf-chat-record__thumb,
		.nf-chat-record__table-body .el-button--mini,
		.nf-chat-record__link {
			animation: none !important;
			transition: none !important;
		}
	}
</style>