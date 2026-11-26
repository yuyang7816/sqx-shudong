<template>
	<div class="nf-confession-list">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">浪漫社交</span>
			<h2 class="nf-confession-list__title">表白墙管理</h2>
			<p class="nf-confession-list__desc">查看用户表白上墙记录 · 礼物 · 金币 · 浪漫互动</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-star-on"></i>
				<span>筛选查询</span>
			</div>
			<div class="nf-filter-card__body nf-confession-list__filter-body">
				<div class="nf-confession-list__filter-field">
					<span class="nf-confession-list__filter-label">表白编号</span>
					<el-input class="nf-confession-list__filter-input nf-confession-list__filter-input--md"
						@keydown.enter.native="select" clearable placeholder="请输入表白编号"
						v-model="confessionNo"></el-input>
				</div>
				<div class="nf-confession-list__filter-field">
					<span class="nf-confession-list__filter-label">目标店员编号</span>
					<el-input class="nf-confession-list__filter-input" @keydown.enter.native="select" clearable
						placeholder="店员业务编号" v-model="toStaffNo"></el-input>
				</div>
				<div class="nf-confession-list__filter-field">
					<span class="nf-confession-list__filter-label">发布人</span>
					<el-input class="nf-confession-list__filter-input nf-confession-list__filter-input--sm"
						@keydown.enter.native="select" clearable placeholder="发布人昵称" v-model="fromName"></el-input>
				</div>
				<div class="nf-confession-list__filter-field">
					<span class="nf-confession-list__filter-label">状态</span>
					<el-select v-model="statusFilter"
						class="nf-confession-list__filter-input nf-confession-list__filter-input--sm" @change="select">
						<el-option v-for="item in statusOptions" :key="item.value" :label="item.label"
							:value="item.value">
						</el-option>
					</el-select>
				</div>
				<div class="nf-confession-list__filter-actions">
					<el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
				</div>
				<p class="nf-confession-list__filter-hint">已支付成功的表白都会出现在此列表；未支付取消的不会落库。已上墙表白可退款。</p>
			</div>
		</div>

		<div class="nf-table-card nf-confession-list__table-body nf-fade-up nf-fade-up--delay-2">
			<el-table v-loading="tableDataLoading" :data="tableData.list" class="nf-confession-table">
				<el-table-column prop="confessionNo" label="表白编号" width="160" fixed="left"></el-table-column>
				<el-table-column prop="fromName" label="发布人" width="120">
					<template slot-scope="scope">
						<span>{{ scope.row.fromName || '-' }}</span>
						<span v-if="scope.row.anonymous" class="nf-confession-list__anon-tag" style="margin-left:4px">对用户匿名</span>
					</template>
				</el-table-column>
				<el-table-column prop="toStaffNo" label="目标店员编号" width="120"></el-table-column>
				<el-table-column prop="toName" label="目标店员" width="100"></el-table-column>
				<el-table-column prop="giftName" label="礼物名称" width="100"></el-table-column>
				<el-table-column prop="coins" label="消耗金币" width="90"></el-table-column>
				<el-table-column prop="price" label="现金价" width="80"></el-table-column>
				<el-table-column prop="payType" label="支付方式" width="110">
					<template slot-scope="scope">
						<span>{{ formatPayType(scope.row.payType) }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="content" label="表白内容" min-width="180">
					<template slot-scope="scope">
						<el-popover placement="top-start" title="" trigger="hover">
							<div class="nf-confession-list__content-clip" slot="reference">{{ scope.row.content }}</div>
							<div class="nf-confession-list__content-pop">{{ scope.row.content }}</div>
						</el-popover>
					</template>
				</el-table-column>
				<el-table-column prop="anonymous" label="对用户匿名" width="100">
					<template slot-scope="scope">
						<span>{{ scope.row.anonymous ? '是' : '否' }}</span>
					</template>
				</el-table-column>
				<el-table-column prop="orderNo" label="关联订单号" width="150"></el-table-column>
				<el-table-column prop="time" label="发布时间" width="150"></el-table-column>
				<el-table-column prop="statusText" label="状态" width="120">
					<template slot-scope="scope">
						<span v-if="scope.row.status === 'approved'"
							class="nf-confession-list__status-tag is-approved">{{ scope.row.statusText || '对方已收到' }}</span>
						<span v-else-if="scope.row.status === 'refunded'"
							class="nf-confession-list__status-tag is-rejected">{{ scope.row.statusText || '已退款' }}</span>
						<span v-else-if="scope.row.status === 'rejected'"
							class="nf-confession-list__status-tag is-rejected">{{ scope.row.statusText || '已驳回' }}</span>
						<span v-else
							class="nf-confession-list__status-tag is-default">{{ scope.row.statusText || scope.row.status }}</span>
					</template>
				</el-table-column>
				<el-table-column label="操作" width="100" fixed="right">
					<template slot-scope="scope">
						<el-button v-if="scope.row.canRefund || scope.row.status === 'approved'" type="text"
							size="small" style="color:#f56c6c" @click="refundConfession(scope.row)">退款</el-button>
						<span v-else>-</span>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-confession-list__pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[5, 10, 20, 50, 100]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>
	</div>
</template>

<script>
	import {
		fetchAdminConfessions,
		refundAdminConfession,
		CONFESSION_STATUS_OPTIONS
	} from '@/api/soulmate/confession'

	import {
		formatPayType
	} from '@/utils/payType'

	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				confessionNo: '',
				toStaffNo: '',
				fromName: '',
				statusFilter: '',
				statusOptions: CONFESSION_STATUS_OPTIONS,
				tableDataLoading: false,
				tableData: {
					list: [],
					totalCount: 0
				}
			}
		},
		methods: {
			formatPayType,
			dataSelect() {
				this.tableDataLoading = true
				fetchAdminConfessions({
					page: this.page,
					limit: this.limit,
					confessionNo: this.confessionNo || undefined,
					toStaffNo: this.toStaffNo || undefined,
					fromName: this.fromName || undefined,
					status: this.statusFilter || undefined
				}).then((returnData) => {
					this.tableDataLoading = false
					this.tableData = returnData
				}).catch((err) => {
					this.tableDataLoading = false
					this.$message.error(err.message || '加载表白列表失败')
				})
			},
			refundConfession(row) {
				if (!row || !row.confessionNo) return
				this.$confirm('确定退款该表白？金币将退回用户钱包，并扣回店员表白收益，表白将下墙。', '提示', {
					confirmButtonText: '确定',
					cancelButtonText: '取消',
					type: 'warning'
				}).then(() => {
					refundAdminConfession(row.confessionNo).then(() => {
						this.$message.success('退款成功')
						this.dataSelect()
					}).catch((err) => {
						this.$message.error(err.message || '退款失败')
					})
				})
			},
			select() {
				this.page = 1
				this.dataSelect()
			},
			cleans() {
				this.confessionNo = ''
				this.toStaffNo = ''
				this.fromName = ''
				this.statusFilter = ''
				this.page = 1
				this.dataSelect()
			},
			handleSizeChange(val) {
				this.limit = val
				this.dataSelect()
			},
			handleCurrentChange(val) {
				this.page = val
				this.dataSelect()
			}
		},
		mounted() {
			this.dataSelect()
		}
	}
</script>

<style scoped>
	.nf-confession-list {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-confession-list__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-confession-list__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-confession-list__filter-body {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px 16px;
	}

	.nf-confession-list__filter-field {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-confession-list__filter-label {
		flex-shrink: 0;
		font-size: 13px;
		color: #606266;
		white-space: nowrap;
	}

	.nf-confession-list__filter-input {
		width: 140px;
	}

	.nf-confession-list__filter-input--sm {
		width: 120px;
	}

	.nf-confession-list__filter-input--md {
		width: 160px;
	}

	.nf-confession-list__filter-actions {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-confession-list__filter-actions .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-confession-list__filter-actions .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-confession-list__filter-hint {
		flex: 1 1 100%;
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-confession-list__table-body {
		margin-bottom: 0;
		padding: 12px 16px 16px;
	}

	.nf-confession-table {
		width: 100%;
	}

	.nf-confession-table::before {
		display: none;
	}

	.nf-confession-list__table-body .el-table td,
	.nf-confession-list__table-body .el-table th {
		background: transparent;
	}

	.nf-confession-list__table-body .el-table th {
		background: #f7f8fa !important;
	}

	.nf-confession-list__table-body .el-table tr:hover>td {
		background: #fafbff !important;
	}

	.nf-confession-list__content-clip {
		display: -webkit-box;
		-webkit-box-orient: vertical;
		-webkit-line-clamp: 2;
		overflow: hidden;
		max-height: 48px;
		line-height: 1.5;
		color: #303133;
	}

	.nf-confession-list__content-pop {
		width: 300px;
		line-height: 1.6;
		color: #303133;
	}

	.nf-confession-list__anon-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
		color: #7a59ff;
		background: #efebff;
	}

	.nf-confession-list__status-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
		transition: transform 180ms ease;
	}

	.nf-confession-list__status-tag.is-approved {
		color: #67c23a;
		background: #f0f9eb;
	}

	.nf-confession-list__status-tag.is-rejected {
		color: #f56c6c;
		background: #fef0f0;
	}

	.nf-confession-list__status-tag.is-default {
		color: #606266;
		background: #f4f6fa;
	}

	.nf-confession-list__table-body .el-table tr:hover .nf-confession-list__status-tag {
		transform: scale(1.02);
	}

	.nf-confession-list__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-confession-list {
			padding: 12px;
		}

		.nf-confession-list__filter-body {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-confession-list__filter-input,
		.nf-confession-list__filter-input--sm,
		.nf-confession-list__filter-input--md {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-confession-list__filter-actions .el-button--mini,
		.nf-confession-list__status-tag {
			animation: none !important;
			transition: none !important;
		}
	}
</style>