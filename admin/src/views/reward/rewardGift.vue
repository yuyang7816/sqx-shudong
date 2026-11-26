<template>
	<div class="nf-reward-gift-page">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">礼物库</span>
			<h2 class="nf-reward-gift-page__title">礼物管理</h2>
			<p class="nf-reward-gift-page__desc">配置打赏礼物与金币价格 · 表白 · 礼物 · 浪漫社交</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-present"></i>
				<span>筛选查询</span>
			</div>
			<div class="nf-filter-card__body nf-reward-gift-page__filter-body">
				<div class="nf-reward-gift-page__filter-field">
					<span class="nf-reward-gift-page__filter-label">状态</span>
					<el-select v-model="status1"
						class="nf-reward-gift-page__filter-input nf-reward-gift-page__filter-input--sm"
						@change="phoneSelect(status1)">
						<el-option v-for="item in statuss" :key="item.value" :label="item.title" :value="item.id">
						</el-option>
					</el-select>
				</div>
				<div class="nf-reward-gift-page__filter-field">
					<span class="nf-reward-gift-page__filter-label">名称</span>
					<el-input class="nf-reward-gift-page__filter-input" @keydown.enter.native="phoneSelect" clearable
						placeholder="请输入名称" v-model="search">
					</el-input>
				</div>
				<div class="nf-reward-gift-page__filter-actions">
					<el-button size="mini" type="primary" icon="document" @click="phoneSelect">查询</el-button>
					<el-button size="mini" type="primary" icon="document" @click="cleans2">重置</el-button>
					<el-button :disabled="!isAuth('rewardGift:add')" size="mini" type="primary" icon="document"
						@click="addNotice">添加礼物</el-button>
				</div>
			</div>
		</div>

		<div class="nf-table-card nf-reward-gift-page__table-body nf-fade-up nf-fade-up--delay-2">
			<el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-reward-gift-table">
				<el-table-column fixed prop="giftId" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="giftImg" label="图片" width="100">
					<template slot-scope="scope">
						<div class="nf-reward-gift-page__gift-thumb">
							<img :src="scope.row.giftImg" width="60" height="60" />
						</div>
					</template>
				</el-table-column>
				<el-table-column prop="giftName" label="名称">
				</el-table-column>
				<el-table-column prop="giftMoney" label="金币" width="100">
				</el-table-column>
				<el-table-column prop="sort" label="排序" width="80">
				</el-table-column>
				<el-table-column prop="status" label="状态" width="100">
					<template slot-scope="scope">
						<span v-if="scope.row.status==1" class="nf-reward-gift-page__status-tag is-active">正常</span>
						<span v-if="scope.row.status==2" class="nf-reward-gift-page__status-tag is-offline">下架</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="180" fixed="right">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('rewardGift:update')"
							@click="amendBanner(scope.$index, scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('rewardGift:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-reward-gift-page__pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>

		<el-dialog :title="title" :visible.sync="dialogFormVisible" center class="nf-reward-gift-dialog">
			<div class="nf-reward-gift-page__dialog-row nf-reward-gift-page__dialog-row--upload">
				<span class="nf-reward-gift-page__dialog-label">图片：</span>
				<div class="nf-reward-gift-page__upload-box">
					<el-upload class="avatar-uploader" v-model="giftImg" :action="$http.adornUrl('alioss/upload')"
						:show-file-list="false" :on-success="handleAvatarSuccess">
						<img v-if="giftImg" :src="giftImg" class="nf-reward-gift-page__upload-preview" />
						<i v-else class="el-icon-plus nf-reward-gift-page__upload-icon"></i>
					</el-upload>
				</div>
			</div>
			<div class="nf-reward-gift-page__dialog-row">
				<span class="nf-reward-gift-page__dialog-label">名称：</span>
				<el-input class="nf-reward-gift-page__dialog-input" v-model="giftName" placeholder="请输入名称"></el-input>
			</div>
			<div class="nf-reward-gift-page__dialog-row">
				<span class="nf-reward-gift-page__dialog-label">价格：</span>
				<el-input class="nf-reward-gift-page__dialog-input" v-model="giftMoney"
					placeholder="请输入金币价格"></el-input>
			</div>
			<div class="nf-reward-gift-page__dialog-row">
				<span class="nf-reward-gift-page__dialog-label">排序：</span>
				<el-input class="nf-reward-gift-page__dialog-input" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
			</div>
			<div class="nf-reward-gift-page__dialog-row">
				<span class="nf-reward-gift-page__dialog-label">状态：</span>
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

	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				tableDataLoading: true,
				dialogFormVisible: false,
				tableData: [],
				giftName: '',
				giftMoney: '',
				giftImg: '',
				giftId: '',
				sort: '',
				status: 1,
				status1: '',
				title: '添加',
				statuss: [{
						id: '',
						title: '全部'
					},
					{
						id: 1,
						title: '正常'
					},
					{
						id: 2,
						title: '下架'
					}
				],
				search: ''
			}
		},
		methods: {
			dataSelect() {
				this.tableDataLoading = true
				fetchGiftPage({
					page: this.page,
					limit: this.limit,
					status: this.status1,
					giftName: this.search
				}).then((returnData) => {
					this.tableDataLoading = false
					this.tableData = returnData
				}).catch((err) => {
					this.tableDataLoading = false
					this.$message.error(err.message || '加载礼物列表失败')
				})
			},
			handleAvatarSuccess(file) {
				this.giftImg = file.data
			},
			addNotice() {
				this.dialogFormVisible = true
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			addNoticeTo() {
				if (this.giftImg == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请上传图片',
						type: 'warning'
					})
					return
				}
				if (this.giftName == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入名称',
						type: 'warning'
					})
					return
				}
				if (this.giftMoney == '') {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入价格',
						type: 'warning'
					})
					return
				}

				const isUpdate = this.title !== '添加'
				saveGift({
					giftImg: this.giftImg,
					giftId: this.giftId,
					giftName: this.giftName,
					giftMoney: this.giftMoney,
					giftType: 'tip',
					sort: this.sort,
					status: this.status
				}, isUpdate).then(() => {
					this.dialogFormVisible = false
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.giftImg = ''
							this.giftId = ''
							this.giftName = ''
							this.status = 1
							this.giftMoney = ''
							this.sort = ''
							this.title = '添加'
							this.dataSelect()
						}
					})
				}).catch((err) => {
					this.$message.error(err.message || '保存失败')
				})
			},
			amendBanner(index, rows) {
				this.dialogFormVisible = true
				this.giftId = rows.giftId
				this.giftImg = rows.giftImg
				this.giftMoney = rows.giftMoney
				this.sort = rows.sort
				this.giftName = rows.giftName
				this.status = rows.status
				this.title = '修改'
			},
			deletes(row) {
				let delid = row.giftId
				this.$confirm(`确定删除此条信息?`, '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					deleteGift(delid).then(() => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}).catch((err) => {
						this.$message.error(err.message || '删除失败')
					})
				}).catch(() => {})
			},
			phoneSelect() {
				this.page = 1
				this.dataSelect()
			},
			cleans2() {
				this.status1 = ''
				this.search = ''
				this.page = 1
				this.dataSelect()
			}
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped>
	.nf-reward-gift-page {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-reward-gift-page__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-reward-gift-page__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-reward-gift-page__filter-body {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px 16px;
	}

	.nf-reward-gift-page__filter-field {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-reward-gift-page__filter-label {
		flex-shrink: 0;
		font-size: 13px;
		color: #606266;
		white-space: nowrap;
	}

	.nf-reward-gift-page__filter-input {
		width: 180px;
	}

	.nf-reward-gift-page__filter-input--sm {
		width: 120px;
	}

	.nf-reward-gift-page__filter-actions {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-reward-gift-page__filter-actions .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-reward-gift-page__filter-actions .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-reward-gift-page__table-body {
		margin-bottom: 0;
		padding: 12px 16px 16px;
	}

	.nf-reward-gift-table {
		width: 100%;
	}

	.nf-reward-gift-table::before {
		display: none;
	}

	.nf-reward-gift-page__table-body .el-table td,
	.nf-reward-gift-page__table-body .el-table th {
		background: transparent;
	}

	.nf-reward-gift-page__table-body .el-table th {
		background: #f7f8fa !important;
	}

	.nf-reward-gift-page__table-body .el-table tr:hover>td {
		background: #fafbff !important;
	}

	.nf-reward-gift-page__gift-thumb {
		display: inline-flex;
		align-items: center;
		justify-content: center;
		width: 68px;
		height: 68px;
		border-radius: 10px;
		border: 1px solid #e8eaed;
		background: linear-gradient(135deg, #fafbff 0%, #fff 100%);
		overflow: hidden;
		transition: transform 200ms ease, box-shadow 200ms ease, border-color 200ms ease;
	}

	.nf-reward-gift-page__gift-thumb img {
		object-fit: cover;
		border-radius: 8px;
		transition: transform 200ms ease;
	}

	.nf-reward-gift-page__table-body .el-table tr:hover .nf-reward-gift-page__gift-thumb {
		transform: scale(1.04);
		border-color: #c9b8ff;
		box-shadow: 0 4px 12px rgba(122, 89, 255, 0.12);
	}

	.nf-reward-gift-page__status-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
		transition: transform 180ms ease;
	}

	.nf-reward-gift-page__status-tag.is-active {
		color: #009900;
		background: #f0f9eb;
	}

	.nf-reward-gift-page__status-tag.is-offline {
		color: #999;
		background: #f4f6fa;
	}

	.nf-reward-gift-page__table-body .el-table tr:hover .nf-reward-gift-page__status-tag {
		transform: scale(1.02);
	}

	.nf-reward-gift-page__table-body .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-reward-gift-page__table-body .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-reward-gift-page__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-reward-gift-page__dialog-row {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 16px;
	}

	.nf-reward-gift-page__dialog-row--upload {
		align-items: flex-start;
	}

	.nf-reward-gift-page__dialog-label {
		flex-shrink: 0;
		width: 80px;
		text-align: right;
		font-size: 13px;
		color: #606266;
		line-height: 32px;
	}

	.nf-reward-gift-page__dialog-row--upload .nf-reward-gift-page__dialog-label {
		line-height: 148px;
	}

	.nf-reward-gift-page__dialog-input {
		flex: 1;
		max-width: 420px;
	}

	.nf-reward-gift-page__upload-box {
		width: 148px;
		height: 148px;
		border: 1px dashed #c9b8ff;
		border-radius: 10px;
		text-align: center;
		line-height: 148px;
		background: linear-gradient(135deg, #fafbff 0%, #fff 100%);
		transition: border-color 200ms ease, box-shadow 200ms ease;
	}

	.nf-reward-gift-page__upload-box:hover {
		border-color: #7a59ff;
		box-shadow: 0 4px 12px rgba(122, 89, 255, 0.1);
	}

	.nf-reward-gift-page__upload-preview {
		border-radius: 8px;
		width: 148px;
		height: 148px;
		object-fit: cover;
	}

	.nf-reward-gift-page__upload-icon {
		font-size: 28px;
		color: #7a59ff;
	}

	.nf-reward-gift-dialog>>>.el-dialog {
		border-radius: 10px;
		overflow: hidden;
	}

	.nf-reward-gift-dialog>>>.el-dialog__header {
		border-bottom: 1px solid #e8eaed;
		padding: 16px 20px;
	}

	.nf-reward-gift-dialog>>>.el-dialog__title {
		font-weight: 600;
		color: #1a2433;
	}

	.nf-reward-gift-dialog>>>.el-dialog__body {
		padding: 20px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-reward-gift-page {
			padding: 12px;
		}

		.nf-reward-gift-page__filter-body {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-reward-gift-page__filter-input,
		.nf-reward-gift-page__filter-input--sm {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-reward-gift-page__filter-actions .el-button--mini,
		.nf-reward-gift-page__table-body .el-button--mini,
		.nf-reward-gift-page__gift-thumb,
		.nf-reward-gift-page__gift-thumb img,
		.nf-reward-gift-page__status-tag,
		.nf-reward-gift-page__upload-box {
			animation: none !important;
			transition: none !important;
		}
	}
</style>