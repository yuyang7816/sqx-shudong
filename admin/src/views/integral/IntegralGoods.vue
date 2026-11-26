<template>
	<div class="nf-integral-goods">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">充值配置</span>
			<h2 class="nf-integral-goods__title">充值档位配置</h2>
			<p class="nf-integral-goods__desc">维护 Soulmate 充值售价、到账金币与赠送金币 · 表白 · 礼物 · 浪漫社交</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-coin"></i>
				<span>操作说明</span>
			</div>
			<div class="nf-filter-card__body nf-integral-goods__filter-body">
				<p class="nf-integral-goods__filter-hint">配置各档售价与到账金币，可按排序展示于充值页；赠送金币为额外福利。</p>
				<el-button class="nf-integral-goods__add-btn" :disabled="!isAuth('IntegralGoods:add')" size="mini"
					type="primary" icon="document" @click="addNotice">添加</el-button>
			</div>
		</div>

		<el-tabs v-model="activeName" class="nf-list-tabs nf-integral-goods__tabs">
			<el-tab-pane label="充值档位" name="first">
				<div class="nf-table-card nf-integral-goods__tab-body nf-fade-up nf-fade-up--delay-2">
					<el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-integral-goods-table">
						<el-table-column fixed prop="payClassifyId" label="档位编号" width="80">
						</el-table-column>
						<el-table-column prop="price" label="售价(元)">
						</el-table-column>
						<el-table-column prop="coins" label="到账金币">
						</el-table-column>
						<el-table-column prop="sort" label="排序">
						</el-table-column>
						<el-table-column prop="giveCoins" label="赠送金币">
							<template slot-scope="scope">
								<span v-if="scope.row.giveCoins != null && Number(scope.row.giveCoins) > 0"
									class="nf-integral-goods__gift-tag">{{ scope.row.giveCoins }}</span>
								<span v-else
									class="nf-integral-goods__sub-text">{{ scope.row.giveCoins != null ? scope.row.giveCoins : '0' }}</span>
							</template>
						</el-table-column>
						<el-table-column label="操作" width="180">
							<template slot-scope="scope">
								<el-button size="mini" type="primary" :disabled="!isAuth('IntegralGoods:update')"
									@click="amendBanner(scope.row)">修改
								</el-button>
								<el-button size="mini" type="danger" :disabled="!isAuth('IntegralGoods:delete')"
									@click="deletes(scope.row)">删除
								</el-button>
							</template>
						</el-table-column>
					</el-table>
					<div class="nf-integral-goods__pagination">
						<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
							:page-sizes="[10, 20, 30, 50, 100]" :page-size="limit" :current-page="page"
							layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
						</el-pagination>
					</div>
				</div>
			</el-tab-pane>
		</el-tabs>

		<el-dialog :title="title" :visible.sync="dialogFormVisible" center class="nf-integral-goods-dialog">
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">售价(元)：</span>
				<el-input style="width:50%;" v-model="price" placeholder="请输入售价"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">到账金币：</span>
				<el-input style="width:50%;" v-model="coins" placeholder="请输入到账金币数"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">赠送金币：</span>
				<el-input style="width:50%;" v-model="giveCoins" placeholder="请输入赠送金币"></el-input>
			</div>
			<div style="margin-bottom: 10px;">
				<span style="width: 200px;display: inline-block;text-align: right;">排序：</span>
				<el-input style="width:50%;" v-model="sort" placeholder="请输入排序"
					onkeyup="value=value.replace(/^(0+)|[^\d]+/g,'')"></el-input>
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
		fetchRechargeConfig,
		saveRechargeConfig,
		deleteRechargeConfig
	} from '@/api/soulmate/wallet'

	export default {
		data() {
			return {
				activeName: 'first',
				page: 1,
				limit: 10,
				tableDataLoading: true,
				submitLoading: false,
				dialogFormVisible: false,
				tableData: {
					list: [],
					totalCount: 0
				},
				price: '',
				coins: '',
				giveCoins: '',
				sort: '',
				payClassifyId: '',
				title: '添加'
			}
		},
		methods: {
			// 获取 Soulmate 充值档位配置
			dataSelect() {
				this.tableDataLoading = true
				fetchRechargeConfig().then((data) => {
					this.tableData = data || {
						list: [],
						totalCount: 0
					}
				}).catch((err) => {
					this.$message.error(err.message || '加载充值配置失败')
					this.tableData = {
						list: [],
						totalCount: 0
					}
				}).finally(() => {
					this.tableDataLoading = false
				})
			},
			addNotice() {
				this.coins = ''
				this.payClassifyId = ''
				this.price = ''
				this.giveCoins = '0'
				this.sort = ''
				this.title = '添加'
				this.dialogFormVisible = true
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			},
			handleSizeChange(val) {
				this.limit = val
				this.page = 1
				this.dataSelect()
			},
			addNoticeTo() {
				if (this.price === '' || Number(this.price) <= 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入有效售价',
						type: 'warning'
					})
					return
				}
				if (this.coins === '' || Number(this.coins) <= 0) {
					this.$notify({
						title: '提示',
						duration: 1800,
						message: '请输入有效到账金币',
						type: 'warning'
					})
					return
				}
				if (this.giveCoins === '') {
					this.giveCoins = '0'
				}
				this.submitLoading = true
				saveRechargeConfig({
					payClassifyId: this.payClassifyId || null,
					coins: this.coins,
					price: this.price,
					giveCoins: this.giveCoins,
					sort: this.sort
				}).then(() => {
					this.dialogFormVisible = false
					this.$message({
						message: '操作成功',
						type: 'success',
						duration: 1500,
						onClose: () => {
							this.dataSelect()
						}
					})
				}).catch((err) => {
					this.$message.warning(err.message || '保存失败')
				}).finally(() => {
					this.submitLoading = false
				})
			},
			amendBanner(rows) {
				this.dialogFormVisible = true
				this.payClassifyId = rows.payClassifyId
				this.coins = rows.coins != null ? rows.coins : rows.money
				this.sort = rows.sort
				this.giveCoins = rows.giveCoins != null ? rows.giveCoins : rows.giveMoney
				this.price = rows.price
				this.title = '修改'
			},
			deletes(row) {
				const delid = row.payClassifyId
				this.$confirm('确定删除此充值档位?', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					deleteRechargeConfig(delid).then(() => {
						this.$message({
							message: '删除成功',
							type: 'success',
							duration: 1500,
							onClose: () => {
								this.dataSelect()
							}
						})
					}).catch((err) => {
						this.$message.warning(err.message || '删除失败')
					})
				}).catch(() => {})
			}
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped>
	.nf-integral-goods {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-integral-goods__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-integral-goods__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-integral-goods__filter-body {
		display: flex;
		align-items: center;
		justify-content: space-between;
		gap: 12px;
		flex-wrap: wrap;
	}

	.nf-integral-goods__filter-hint {
		margin: 0;
		flex: 1;
		min-width: 200px;
		font-size: 13px;
		color: #606266;
		line-height: 1.6;
	}

	.nf-integral-goods__add-btn {
		flex-shrink: 0;
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-integral-goods__add-btn:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-integral-goods__tabs {
		margin-bottom: 0 !important;
	}

	.nf-integral-goods__tabs>>>.el-tabs__header {
		margin-bottom: 0;
		background: #fff;
		border: 1px solid #e8eaed;
		border-bottom: none;
		border-radius: 8px 8px 0 0;
		padding: 0 12px;
		box-shadow: 0 1px 4px rgba(0, 0, 0, 0.06);
	}

	.nf-integral-goods__tabs>>>.el-tabs__nav-wrap::after {
		height: 1px;
		background-color: #e8eaed;
	}

	.nf-integral-goods__tabs>>>.el-tabs__item.is-active {
		color: #7a59ff;
	}

	.nf-integral-goods__tabs>>>.el-tabs__active-bar {
		background-color: #7a59ff;
	}

	.nf-integral-goods__tabs>>>.el-tabs__content {
		overflow: visible;
	}

	.nf-integral-goods__tab-body {
		margin-bottom: 0;
		margin-top: 0;
		border-top-left-radius: 0;
		border-top-right-radius: 0;
		padding: 12px 16px 16px;
	}

	.nf-integral-goods-table {
		width: 100%;
	}

	.nf-integral-goods-table::before {
		display: none;
	}

	.nf-integral-goods__tab-body .el-table td,
	.nf-integral-goods__tab-body .el-table th {
		background: transparent;
	}

	.nf-integral-goods__tab-body .el-table th {
		background: #f7f8fa !important;
	}

	.nf-integral-goods__tab-body .el-table tr:hover>td {
		background: #fafbff !important;
	}

	.nf-integral-goods__gift-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
		color: #7a59ff;
		background: #efebff;
		transition: transform 180ms ease;
	}

	.nf-integral-goods__sub-text {
		color: #999;
	}

	.nf-integral-goods__tab-body .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-integral-goods__tab-body .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-integral-goods__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-integral-goods-dialog>>>.el-dialog {
		border-radius: 10px;
		overflow: hidden;
	}

	.nf-integral-goods-dialog>>>.el-dialog__header {
		border-bottom: 1px solid #e8eaed;
		padding: 16px 20px;
	}

	.nf-integral-goods-dialog>>>.el-dialog__title {
		font-weight: 600;
		color: #1a2433;
	}

	.nf-integral-goods-dialog>>>.el-dialog__body {
		padding: 20px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-integral-goods {
			padding: 12px;
		}

		.nf-integral-goods__filter-body {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-integral-goods__add-btn {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-integral-goods__add-btn,
		.nf-integral-goods__gift-tag,
		.nf-integral-goods__tab-body .el-button--mini {
			animation: none !important;
			transition: none !important;
		}
	}
</style>