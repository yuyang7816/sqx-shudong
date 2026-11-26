<template>
	<div class="nf-banner-list">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">首页装修</span>
			<h2 class="nf-banner-list__title">背景图管理</h2>
			<p class="nf-banner-list__desc">配置首页背景展示图 · 表白 · 礼物 · 浪漫社交</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-picture-outline"></i>
				<span>操作说明</span>
			</div>
			<div class="nf-filter-card__body nf-banner-list__filter-body">
				<p class="nf-banner-list__filter-hint">首页背景图仅支持一张，上传后可在下方列表中编辑、启用或删除。</p>
				<el-button class="nf-banner-list__add-btn" :disabled="!isAuth('bannerList:add')" size="mini"
					type="primary" icon="document" @click="onAdd">添加</el-button>
			</div>
		</div>

		<div class="nf-table-card nf-banner-list__table-body nf-fade-up nf-fade-up--delay-2">
			<el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-banner-table">
				<el-table-column fixed prop="id" label="编号" width="50" />
				<el-table-column prop="imageUrl" label="图片">
					<template slot-scope="scope">
						<img :src="scope.row.imageUrl" width="60" height="60" class="nf-banner-list__thumb" />
					</template>
				</el-table-column>
				<el-table-column prop="name" label="名称" />
				<el-table-column prop="describes" label="活动描述" />
				<el-table-column prop="url" label="链接" width="180" />
				<el-table-column prop="sort" label="排序" />
				<el-table-column prop="state" label="状态">
					<template slot-scope="scope">
						<span v-if="scope.row.state == 1" class="nf-banner-list__state-tag is-show">显示</span>
						<span v-if="scope.row.state == 2" class="nf-banner-list__state-tag is-hide">隐藏</span>
					</template>
				</el-table-column>
				<el-table-column prop="state" label="是否启用">
					<template slot-scope="scope">
						<el-switch v-model="scope.row.state" @change="change(scope.row.state, scope.row)"
							:disabled="!isAuth('bannerList:update')" :active-value="openValue"
							:inactive-value="closeValue" active-color="#7a59ff" inactive-color="#ff4949" />
					</template>
				</el-table-column>
				<el-table-column prop="createTime" label="创建时间" width="160" />
				<el-table-column label="操作" width="180">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('bannerList:update')"
							@click="onEdit(scope.row)">修改</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('bannerList:delete')"
							@click="onDelete(scope.row)">删除</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-banner-list__pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount" />
			</div>
		</div>

		<el-dialog :title="dialogTitle" :visible.sync="dialogVisible" center class="nf-banner-dialog">
			<div style="margin-bottom: 10px;display: flex;">
				<span style="width: 200px;display: inline-block;text-align: right;">图片：</span>
				<div
					style="width:148px;height:148px;border: 1px dashed #c0ccda;border-radius: 6px;text-align: center;line-height: 148px;">
					<el-upload class="avatar-uploader" :action="$http.adornUrl('alioss/upload')" :show-file-list="false"
						:on-success="handleAvatarSuccess">
						<img v-if="form.imageUrl" :src="form.imageUrl" class="avatar"
							style="border-radius: 6px;width: 148px;height: 148px;" />
						<i v-else class="el-icon-plus avatar-uploader-icon"></i>
					</el-upload>
				</div>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">链接：</span>
				<el-input style="width:50%;" v-model="form.url" placeholder="请输入链接" />
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">名称：</span>
				<el-input style="width:50%;" v-model="form.name" placeholder="请输入名称" />
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">备注：</span>
				<el-input style="width:50%;" v-model="form.describes" placeholder="请输入描述" />
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="form.sort" type="number" placeholder="请输入排序" />
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogVisible = false">取 消</el-button>
				<el-button type="primary" @click="onSubmit">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	/** 首页装修：仅保留背景图（classify=5） */
	const BG_CLASSIFY = 5

	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				classify: BG_CLASSIFY,
				openValue: 1,
				closeValue: 2,
				state: -1,
				tableDataLoading: true,
				tableData: {
					list: [],
					totalCount: 0
				},
				dialogVisible: false,
				dialogMode: 'add',
				form: {
					id: '',
					name: '',
					imageUrl: '',
					url: '',
					sort: '',
					state: '',
					describes: ''
				}
			}
		},
		computed: {
			dialogTitle() {
				return this.dialogMode === 'edit' ? '修改背景图' : '添加背景图'
			}
		},
		mounted() {
			this.dataSelect()
		},
		methods: {
			resetForm() {
				this.form = {
					id: '',
					name: '',
					imageUrl: '',
					url: '',
					sort: '',
					state: '',
					describes: ''
				}
			},
			handleAvatarSuccess(file) {
				this.form.imageUrl = file.data
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			change(val, row) {
				this.$http({
					url: this.$http.adornUrl(`banner/updateBannerStateById?id=${row.id}`),
					method: 'post',
					data: this.$http.adornData({})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => this.dataSelect()
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500
						})
					}
				})
			},
			onAdd() {
				const list = (this.tableData && this.tableData.list) || []
				if (list.length >= 1) {
					this.$message({
						message: '背景图只能添加一张',
						type: 'warning',
						duration: 1800
					})
					return
				}
				this.dialogMode = 'add'
				this.resetForm()
				this.dialogVisible = true
			},
			onEdit(row) {
				this.dialogMode = 'edit'
				this.form = {
					id: row.id,
					name: row.name,
					imageUrl: row.imageUrl,
					url: row.url,
					sort: row.sort,
					state: row.state,
					describes: row.describes
				}
				this.dialogVisible = true
			},
			onSubmit() {
				if (!this.form.imageUrl) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					})
					return
				}
				if (!this.form.name) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入名称',
						type: 'warning'
					})
					return
				}
				if (this.dialogMode === 'add') {
					this.$http({
						url: this.$http.adornUrl('banner/insertBanner'),
						method: 'post',
						data: this.$http.adornData({
							classify: BG_CLASSIFY,
							imageUrl: this.form.imageUrl,
							state: this.form.state,
							url: this.form.url,
							name: this.form.name,
							describes: this.form.describes,
							sort: this.form.sort
						})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.dialogVisible = false
							this.$message({
								message: '操作成功',
								type: 'success',
								duration: 1500,
								onClose: () => this.dataSelect()
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500
							})
						}
					})
					return
				}
				this.$http({
					url: this.$http.adornUrl('banner/updateBannerById'),
					method: 'post',
					data: this.$http.adornData({
						id: this.form.id,
						imageUrl: this.form.imageUrl,
						url: this.form.url,
						state: this.form.state,
						sort: this.form.sort,
						name: this.form.name,
						describes: this.form.describes
					})
				}).then(({
					data
				}) => {
					if (data.code == 0) {
						this.dialogVisible = false
						this.$message({
							message: '操作成功',
							type: 'success',
							duration: 1500,
							onClose: () => this.dataSelect()
						})
					} else {
						this.$message({
							message: data.msg,
							type: 'warning',
							duration: 1500
						})
					}
				})
			},
			onDelete(row) {
				this.$confirm('确定删除此条信息?', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					this.$http({
						url: this.$http.adornUrl(`banner/deleteBannerById?ids=${row.id}`),
						method: 'get',
						data: this.$http.adornData({})
					}).then(({
						data
					}) => {
						if (data.code == 0) {
							this.$message({
								message: '删除成功',
								type: 'success',
								duration: 1500,
								onClose: () => this.dataSelect()
							})
						} else {
							this.$message({
								message: data.msg,
								type: 'warning',
								duration: 1500
							})
						}
					})
				}).catch(() => {})
			},
			dataSelect() {
				this.tableDataLoading = true
				this.$http({
					url: this.$http.adornUrl('banner/selectBannerPage'),
					method: 'get',
					params: this.$http.adornParams({
						page: this.page,
						limit: this.limit,
						state: this.state,
						classify: BG_CLASSIFY
					})
				}).then(({
					data
				}) => {
					this.tableDataLoading = false
					if (data && data.code === 0) {
						this.tableData = data.data || {
							list: [],
							totalCount: 0
						}
					}
				}).catch(() => {
					this.tableDataLoading = false
				})
			}
		}
	}
</script>

<style scoped>
	.nf-banner-list {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-banner-list__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-banner-list__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-banner-list__filter-body {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 12px;
		flex-wrap: wrap;
	}

	.nf-banner-list__filter-hint {
		margin: 0;
		flex: 1;
		min-width: 200px;
		font-size: 13px;
		color: #606266;
		line-height: 1.6;
	}

	.nf-banner-list__add-btn {
		flex-shrink: 0;
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-banner-list__add-btn:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-banner-list__table-body {
		margin-bottom: 0;
		padding: 12px 16px 16px;
	}

	.nf-banner-table {
		width: 100%;
	}

	.nf-banner-table::before {
		display: none;
	}

	.nf-banner-list__table-body .el-table td,
	.nf-banner-list__table-body .el-table th {
		background: transparent;
	}

	.nf-banner-list__table-body .el-table th {
		background: #f7f8fa !important;
	}

	.nf-banner-list__table-body .el-table tr:hover>td {
		background: #fafbff !important;
	}

	.nf-banner-list__thumb {
		border-radius: 6px;
		object-fit: cover;
		transition: transform 180ms ease, box-shadow 180ms ease;
	}

	.nf-banner-list__table-body .el-table tr:hover .nf-banner-list__thumb {
		transform: scale(1.04);
		box-shadow: 0 2px 8px rgba(122, 89, 255, 0.15);
	}

	.nf-banner-list__state-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
	}

	.nf-banner-list__state-tag.is-show {
		color: #7a59ff;
		background: #efebff;
	}

	.nf-banner-list__state-tag.is-hide {
		color: #f56c6c;
		background: #fef0f0;
	}

	.nf-banner-list__table-body .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-banner-list__table-body .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-banner-list__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-banner-dialog>>>.el-dialog {
		border-radius: 10px;
		overflow: hidden;
	}

	.nf-banner-dialog>>>.el-dialog__header {
		border-bottom: 1px solid #e8eaed;
		padding: 16px 20px;
	}

	.nf-banner-dialog>>>.el-dialog__title {
		font-weight: 600;
		color: #1a2433;
	}

	.nf-banner-dialog>>>.el-dialog__body {
		padding: 20px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-banner-list {
			padding: 12px;
		}

		.nf-banner-list__filter-body {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-banner-list__add-btn {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-banner-list__add-btn,
		.nf-banner-list__thumb,
		.nf-banner-list__table-body .el-button--mini {
			animation: none !important;
			transition: none !important;
		}
	}
</style>