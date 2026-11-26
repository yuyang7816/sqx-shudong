<template>
	<div class="nf-reward-tipamount-page">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">金额打赏</span>
			<h2 class="nf-reward-tipamount-page__title">金额打赏配置</h2>
			<p class="nf-reward-tipamount-page__desc">配置打赏金额档位与金币数 · 表白 · 礼物 · 浪漫社交</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-present"></i>
				<span>筛选查询</span>
			</div>
			<div class="nf-filter-card__body nf-reward-tipamount-page__filter-body">
				<div class="nf-reward-tipamount-page__filter-field">
					<span class="nf-reward-tipamount-page__filter-label">状态</span>
					<el-select v-model="statusFilter"
						class="nf-reward-tipamount-page__filter-input nf-reward-tipamount-page__filter-input--sm"
						@change="phoneSelect">
						<el-option v-for="item in statusOptions" :key="String(item.id)" :label="item.title"
							:value="item.id">
						</el-option>
					</el-select>
				</div>
				<div class="nf-reward-tipamount-page__filter-actions">
					<el-button size="mini" type="primary" icon="document" @click="phoneSelect">查询</el-button>
					<el-button size="mini" type="primary" icon="document" @click="cleans2">重置</el-button>
					<el-button :disabled="!isAuth('rewardTipAmount:add')" size="mini" type="primary" icon="document"
						@click="addNotice">添加金额</el-button>
				</div>
			</div>
		</div>

		<div class="nf-table-card nf-reward-tipamount-page__table-body nf-fade-up nf-fade-up--delay-2">
			<el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-reward-tipamount-table">
				<el-table-column fixed prop="id" label="编号" width="80">
				</el-table-column>
				<el-table-column prop="coins" label="打赏金币">
					<template slot-scope="scope">
						<span class="nf-reward-tipamount-page__coins">{{ scope.row.coins }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="sort" label="排序" width="100">
				</el-table-column>
				<el-table-column prop="status" label="状态" width="100">
					<template slot-scope="scope">
						<span v-if="scope.row.status==1"
							class="nf-reward-tipamount-page__status-tag is-active">正常</span>
						<span v-if="scope.row.status==2"
							class="nf-reward-tipamount-page__status-tag is-offline">下架</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="180" fixed="right">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('rewardTipAmount:update')"
							@click="amendBanner(scope.row)">修改
						</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('rewardTipAmount:delete')"
							@click="deletes(scope.row)">删除
						</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-reward-tipamount-page__pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>

		<el-dialog :title="title" :visible.sync="dialogFormVisible" center class="nf-reward-tipamount-dialog">
			<div class="nf-reward-tipamount-page__dialog-row">
				<span class="nf-reward-tipamount-page__dialog-label">打赏金币：</span>
				<el-input class="nf-reward-tipamount-page__dialog-input" v-model="coins" placeholder="请输入金币数"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
			</div>
			<div class="nf-reward-tipamount-page__dialog-row">
				<span class="nf-reward-tipamount-page__dialog-label">排序：</span>
				<el-input class="nf-reward-tipamount-page__dialog-input" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/[^\d]+/g,'')"></el-input>
			</div>
			<div class="nf-reward-tipamount-page__dialog-row">
				<span class="nf-reward-tipamount-page__dialog-label">状态：</span>
				<el-radio-group v-model="status">
					<el-radio :label="1">正常</el-radio>
					<el-radio :label="2">下架</el-radio>
				</el-radio-group>
			</div>
			<div slot="footer" class="dialog-footer">
				<el-button @click="dialogFormVisible = false">取 消</el-button>
				<el-button type="primary" :loading="submitLoading" @click="addNoticeTo()">确 定</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	import {
		fetchTipAmountPage,
		createTipAmount,
		updateTipAmount,
		deleteTipAmount
	} from '@/api/soulmate/tipAmount'

	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				tableDataLoading: true,
				submitLoading: false,
				dialogFormVisible: false,
				tableData: {
					list: [],
					totalCount: 0
				},
				id: '',
				coins: '',
				sort: '',
				status: 1,
				statusFilter: '',
				title: '添加',
				statusOptions: [{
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
				]
			}
		},
		methods: {
			dataSelect() {
				this.tableDataLoading = true
				fetchTipAmountPage({
					page: this.page,
					limit: this.limit,
					status: this.statusFilter === '' ? undefined : this.statusFilter
				}).then((returnData) => {
					this.tableData = returnData || {
						list: [],
						totalCount: 0
					}
				}).catch((err) => {
					this.$message.error(err.message || '加载金额打赏配置失败')
					this.tableData = {
						list: [],
						totalCount: 0
					}
				}).finally(() => {
					this.tableDataLoading = false
				})
			},
			resetForm() {
				this.id = ''
				this.coins = ''
				this.sort = ''
				this.status = 1
				this.title = '添加'
			},
			addNotice() {
				this.resetForm()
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
				if (this.coins === '' || Number(this.coins) <= 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入有效金币数',
						type: 'warning'
					})
					return
				}
				const payload = {
					coins: Number(this.coins),
					sort: this.sort === '' ? 0 : Number(this.sort),
					status: this.status
				}
				this.submitLoading = true
				const req = this.title === '添加' ?
					createTipAmount(payload) :
					updateTipAmount(this.id, payload)
				req.then(() => {
					this.dialogFormVisible = false
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.resetForm()
							this.dataSelect()
						}
					})
				}).catch((err) => {
					this.$message.error(err.message || '保存失败')
				}).finally(() => {
					this.submitLoading = false
				})
			},
			amendBanner(row) {
				this.dialogFormVisible = true
				this.id = row.id
				this.coins = row.coins
				this.sort = row.sort
				this.status = row.status || 1
				this.title = '修改'
			},
			deletes(row) {
				this.$confirm('确定删除此金额档位?', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					deleteTipAmount(row.id).then(() => {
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
				this.statusFilter = ''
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
	.nf-reward-tipamount-page {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-reward-tipamount-page__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-reward-tipamount-page__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-reward-tipamount-page__filter-body {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px 16px;
	}

	.nf-reward-tipamount-page__filter-field {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-reward-tipamount-page__filter-label {
		flex-shrink: 0;
		font-size: 13px;
		color: #606266;
		white-space: nowrap;
	}

	.nf-reward-tipamount-page__filter-input {
		width: 180px;
	}

	.nf-reward-tipamount-page__filter-input--sm {
		width: 120px;
	}

	.nf-reward-tipamount-page__filter-actions {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-reward-tipamount-page__filter-actions .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-reward-tipamount-page__filter-actions .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-reward-tipamount-page__table-body {
		margin-bottom: 0;
		padding: 12px 16px 16px;
	}

	.nf-reward-tipamount-table {
		width: 100%;
	}

	.nf-reward-tipamount-table::before {
		display: none;
	}

	.nf-reward-tipamount-page__table-body .el-table td,
	.nf-reward-tipamount-page__table-body .el-table th {
		background: transparent;
	}

	.nf-reward-tipamount-page__table-body .el-table th {
		background: #f7f8fa !important;
	}

	.nf-reward-tipamount-page__table-body .el-table tr:hover>td {
		background: #fafbff !important;
	}

	.nf-reward-tipamount-page__coins {
		display: inline-flex;
		align-items: center;
		padding: 2px 10px;
		font-size: 13px;
		font-weight: 600;
		color: #7a59ff;
		background: linear-gradient(135deg, #fafbff 0%, #efebff 100%);
		border: 1px solid #e0d6ff;
		border-radius: 6px;
		transition: transform 180ms ease, box-shadow 180ms ease;
	}

	.nf-reward-tipamount-page__table-body .el-table tr:hover .nf-reward-tipamount-page__coins {
		transform: scale(1.03);
		box-shadow: 0 2px 8px rgba(122, 89, 255, 0.12);
	}

	.nf-reward-tipamount-page__status-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
		transition: transform 180ms ease;
	}

	.nf-reward-tipamount-page__status-tag.is-active {
		color: #009900;
		background: #f0f9eb;
	}

	.nf-reward-tipamount-page__status-tag.is-offline {
		color: #999;
		background: #f4f6fa;
	}

	.nf-reward-tipamount-page__table-body .el-table tr:hover .nf-reward-tipamount-page__status-tag {
		transform: scale(1.02);
	}

	.nf-reward-tipamount-page__table-body .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-reward-tipamount-page__table-body .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-reward-tipamount-page__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-reward-tipamount-page__dialog-row {
		display: flex;
		align-items: center;
		gap: 12px;
		margin-bottom: 16px;
	}

	.nf-reward-tipamount-page__dialog-label {
		flex-shrink: 0;
		width: 80px;
		text-align: right;
		font-size: 13px;
		color: #606266;
		line-height: 32px;
	}

	.nf-reward-tipamount-page__dialog-input {
		flex: 1;
		max-width: 420px;
	}

	.nf-reward-tipamount-dialog>>>.el-dialog {
		border-radius: 10px;
		overflow: hidden;
	}

	.nf-reward-tipamount-dialog>>>.el-dialog__header {
		border-bottom: 1px solid #e8eaed;
		padding: 16px 20px;
	}

	.nf-reward-tipamount-dialog>>>.el-dialog__title {
		font-weight: 600;
		color: #1a2433;
	}

	.nf-reward-tipamount-dialog>>>.el-dialog__body {
		padding: 20px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-reward-tipamount-page {
			padding: 12px;
		}

		.nf-reward-tipamount-page__filter-body {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-reward-tipamount-page__filter-input,
		.nf-reward-tipamount-page__filter-input--sm {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-reward-tipamount-page__filter-actions .el-button--mini,
		.nf-reward-tipamount-page__table-body .el-button--mini,
		.nf-reward-tipamount-page__coins,
		.nf-reward-tipamount-page__status-tag {
			animation: none !important;
			transition: none !important;
		}
	}
</style>