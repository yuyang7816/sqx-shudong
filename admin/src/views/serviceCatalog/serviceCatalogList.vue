<template>
	<div class="nf-service-catalog-page">
		<div class="nf-page-hero nf-fade-up">
			<span class="nf-page-badge">服务管理</span>
			<h2 class="nf-service-catalog-page__title">Soulmate 服务目录</h2>
			<p class="nf-service-catalog-page__desc">维护下单可选服务 · 时长档位 · 表白 · 礼物 · 浪漫社交</p>
		</div>

		<div class="nf-filter-card nf-fade-up nf-fade-up--delay">
			<div class="nf-filter-card__head">
				<i class="el-icon-goods"></i>
				<span>筛选查询</span>
			</div>
			<div class="nf-filter-card__body nf-service-catalog-page__filter-body">
				<div class="nf-service-catalog-page__filter-field">
					<span class="nf-service-catalog-page__filter-label">名称</span>
					<el-input class="nf-service-catalog-page__filter-input" v-model="name" clearable placeholder="服务名称"
						@keydown.enter.native="select"></el-input>
				</div>
				<div class="nf-service-catalog-page__filter-field">
					<span class="nf-service-catalog-page__filter-label">状态</span>
					<el-select v-model="statusFilter"
						class="nf-service-catalog-page__filter-input nf-service-catalog-page__filter-input--sm"
						@change="select">
						<el-option v-for="item in statusOptions" :key="item.value" :label="item.label"
							:value="item.value"></el-option>
					</el-select>
				</div>
				<div class="nf-service-catalog-page__filter-actions">
					<el-button size="mini" type="primary" icon="document" @click="select">查询</el-button>
					<el-button size="mini" type="primary" icon="document" @click="cleans">重置</el-button>
					<el-button size="mini" type="primary" icon="document" :disabled="!isAuth('serviceCatalogList:add')"
						@click="openEdit()">新增服务</el-button>
				</div>
			</div>
		</div>

		<div class="nf-table-card nf-service-catalog-page__table-body nf-fade-up nf-fade-up--delay-2">
			<el-table v-loading="loading" :data="tableData.list" class="nf-service-catalog-table">
				<el-table-column prop="id" label="ID" width="70"></el-table-column>
				<el-table-column label="图标" width="80">
					<template slot-scope="scope">
						<img v-if="scope.row.iconUrl" :src="scope.row.iconUrl" class="nf-service-catalog-page__icon" />
						<span v-else class="nf-service-catalog-page__icon-empty">无</span>
					</template>
				</el-table-column>
				<el-table-column prop="name" label="服务名称" width="140"></el-table-column>
				<el-table-column prop="serviceKey" label="Key" width="110"></el-table-column>
				<el-table-column label="时长价格" min-width="260">
					<template slot-scope="scope">
						<span v-if="scope.row.prices && scope.row.prices.length">
							{{ formatPrices(scope.row.prices) }}
						</span>
						<span v-else class="nf-service-catalog-page__text-muted">—</span>
					</template>
				</el-table-column>
				<el-table-column prop="startPrice" label="起步价" width="90">
					<template slot-scope="scope">¥{{ scope.row.startPrice || 0 }}</template>
				</el-table-column>
				<el-table-column prop="sort" label="排序" width="70"></el-table-column>
				<el-table-column label="状态" width="80">
					<template slot-scope="scope">
						<span v-if="scope.row.status === 'active'"
							class="nf-service-catalog-page__status-tag is-active">启用</span>
						<span v-else class="nf-service-catalog-page__status-tag is-inactive">停用</span>
					</template>
				</el-table-column>
				<el-table-column prop="updatedAt" label="更新时间" width="160"></el-table-column>
				<el-table-column label="操作" width="160" fixed="right">
					<template slot-scope="scope">
						<el-button size="mini" type="primary" :disabled="!isAuth('serviceCatalogList:update')"
							@click="openEdit(scope.row)">编辑</el-button>
						<el-button size="mini" type="danger" :disabled="!isAuth('serviceCatalogList:delete')"
							@click="onDelete(scope.row)">停用</el-button>
					</template>
				</el-table-column>
			</el-table>
			<div class="nf-service-catalog-page__pagination">
				<el-pagination @size-change="handleSizeChange" @current-change="handleCurrentChange"
					:page-sizes="[10, 20, 50]" :page-size="limit" :current-page="page"
					layout="total,sizes, prev, pager, next,jumper" :total="tableData.totalCount">
				</el-pagination>
			</div>
		</div>

		<el-dialog :title="form && form.id ? '编辑服务' : '新增服务'" :visible.sync="editVisible" width="640px" center
			class="nf-service-catalog-dialog">
			<el-form v-if="form" label-width="100px" size="small">
				<el-form-item label="服务 Key" v-if="!form.id">
					<el-input v-model="form.serviceKey" placeholder="如 chat / video（字母开头）"></el-input>
				</el-form-item>
				<el-form-item label="服务名称">
					<el-input v-model="form.name" maxlength="20"></el-input>
				</el-form-item>
				<el-form-item label="图标">
					<div class="icon-upload">
						<el-upload class="avatar-uploader" :action="$http.adornUrl('alioss/upload')"
							:headers="uploadHeaders" :show-file-list="false" :on-success="onIconSuccess">
							<img v-if="form.iconUrl" :src="form.iconUrl" class="icon-preview" />
							<i v-else class="el-icon-plus avatar-uploader-icon"></i>
						</el-upload>
					</div>
				</el-form-item>
				<el-form-item label="时长价格">
					<div v-for="(row, idx) in priceRows" :key="'price-' + idx" class="price-row">
						<el-input v-model="row.duration" placeholder="时长，如 30分钟" maxlength="20"
							style="width:140px;"></el-input>
						<el-input-number v-model="row.price" :min="1" :precision="0"
							style="margin-left:12px;"></el-input-number>
						<span style="margin-left:6px;color:#999;">元</span>
						<el-button type="text" style="margin-left:8px;color:#F56C6C;" :disabled="priceRows.length <= 1"
							@click="removePriceRow(idx)">删除</el-button>
					</div>
					<div style="margin-top:6px;">
						<el-button size="mini" type="primary" plain @click="addPriceRow()">添加档位</el-button>
						<el-dropdown v-if="durationPresets.length" trigger="click" style="margin-left:8px;"
							@command="addPriceRow">
							<el-button size="mini">快捷时长<i class="el-icon-arrow-down el-icon--right"></i></el-button>
							<el-dropdown-menu slot="dropdown">
								<el-dropdown-item v-for="p in durationPresets" :key="p" :command="p"
									:disabled="priceRows.some(r => r.duration === p)">{{ p }}</el-dropdown-item>
							</el-dropdown-menu>
						</el-dropdown>
					</div>
				</el-form-item>
				<el-form-item label="排序">
					<el-input-number v-model="form.sort" :min="0" :step="1"></el-input-number>
				</el-form-item>
				<el-form-item label="状态">
					<el-radio-group v-model="form.status">
						<el-radio label="active">启用</el-radio>
						<el-radio label="inactive">停用</el-radio>
					</el-radio-group>
				</el-form-item>
			</el-form>
			<div slot="footer">
				<el-button @click="editVisible = false">取消</el-button>
				<el-button type="primary" :loading="saving" @click="confirmSave">保存</el-button>
			</div>
		</el-dialog>
	</div>
</template>

<script>
	import {
		fetchServiceCatalog,
		createServiceCatalog,
		updateServiceCatalog,
		deleteServiceCatalog,
		SERVICE_DURATION_PRESETS,
		SERVICE_STATUS_OPTIONS
	} from '@/api/soulmate/serviceCatalog'

	function defaultPriceRows() {
		return [{
			duration: '1小时',
			price: 188
		}]
	}

	export default {
		data() {
			return {
				page: 1,
				limit: 10,
				name: '',
				statusFilter: '',
				statusOptions: SERVICE_STATUS_OPTIONS,
				durationPresets: SERVICE_DURATION_PRESETS,
				loading: false,
				tableData: {
					list: [],
					totalCount: 0
				},
				editVisible: false,
				saving: false,
				form: null,
				priceRows: defaultPriceRows()
			}
		},
		computed: {
			uploadHeaders() {
				const token = (this.$cookie && this.$cookie.get('token')) || ''
				return token ? {
					token
				} : {}
			}
		},
		methods: {
			formatPrices(prices) {
				return (prices || []).map(p => p.duration + '¥' + p.price).join('、')
			},
			dataSelect() {
				this.loading = true
				fetchServiceCatalog({
					page: this.page,
					limit: this.limit,
					name: this.name || undefined,
					status: this.statusFilter || undefined
				}).then(data => {
					this.loading = false
					this.tableData = data
				}).catch(err => {
					this.loading = false
					this.$message.error(err.message || '加载失败')
				})
			},
			select() {
				this.page = 1
				this.dataSelect()
			},
			cleans() {
				this.name = ''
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
			},
			addPriceRow(duration) {
				const text = typeof duration === 'string' ? duration : ''
				if (text && this.priceRows.some(r => r.duration === text)) {
					return
				}
				this.priceRows.push({
					duration: text,
					price: 100
				})
			},
			removePriceRow(idx) {
				if (this.priceRows.length <= 1) return
				this.priceRows.splice(idx, 1)
			},
			openEdit(row) {
				if (row) {
					this.form = {
						id: row.id,
						serviceKey: row.serviceKey,
						name: row.name || '',
						iconUrl: row.iconUrl || '',
						sort: row.sort != null ? row.sort : 0,
						status: row.status || 'active'
					}
					const prices = row.prices || []
					this.priceRows = prices.length ?
						prices.map(p => ({
							duration: p.duration || '',
							price: Number(p.price) || 100
						})) :
						defaultPriceRows()
				} else {
					this.form = {
						id: null,
						serviceKey: '',
						name: '',
						iconUrl: '',
						sort: 0,
						status: 'active'
					}
					this.priceRows = defaultPriceRows()
				}
				this.editVisible = true
			},
			onIconSuccess(res) {
				if (res && res.data) {
					this.form.iconUrl = res.data
				} else {
					this.$message.error('图标上传失败')
				}
			},
			buildPrices() {
				const prices = []
				const seen = {}
				this.priceRows.forEach(row => {
					const duration = (row.duration || '').trim()
					if (!duration || seen[duration]) return
					seen[duration] = true
					prices.push({
						duration,
						price: Number(row.price)
					})
				})
				return prices
			},
			confirmSave() {
				if (!this.form || !this.form.name || !this.form.name.trim()) {
					this.$message.warning('请输入服务名称')
					return
				}
				if (!this.form.id && (!this.form.serviceKey || !this.form.serviceKey.trim())) {
					this.$message.warning('请输入服务 Key')
					return
				}
				const emptyDuration = this.priceRows.some(r => !(r.duration || '').trim())
				if (emptyDuration) {
					this.$message.warning('请填写全部时长文案')
					return
				}
				const prices = this.buildPrices()
				if (!prices.length) {
					this.$message.warning('请至少配置一档时长并填写价格')
					return
				}
				const badPrice = prices.some(p => !p.price || p.price <= 0)
				if (badPrice) {
					this.$message.warning('价格必须大于 0')
					return
				}
				const payload = {
					serviceKey: this.form.serviceKey,
					name: this.form.name.trim(),
					iconUrl: this.form.iconUrl || '',
					prices,
					sort: this.form.sort,
					status: this.form.status
				}
				this.saving = true
				const req = this.form.id ?
					updateServiceCatalog(this.form.id, payload) :
					createServiceCatalog(payload)
				req.then(() => {
					this.saving = false
					this.editVisible = false
					this.$message.success('保存成功')
					this.dataSelect()
				}).catch(err => {
					this.saving = false
					this.$message.error(err.message || '保存失败')
				})
			},
			onDelete(row) {
				this.$confirm('确认停用该服务？停用后店员端与下单页将不再展示。', '提示', {
					type: 'warning'
				}).then(() => {
					deleteServiceCatalog(row.id).then(() => {
						this.$message.success('已停用')
						this.dataSelect()
					}).catch(err => {
						this.$message.error(err.message || '操作失败')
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
	.nf-service-catalog-page {
		padding: 12px 16px 16px;
		overflow-x: hidden;
	}

	.nf-service-catalog-page__title {
		margin: 0 0 6px;
		font-size: 20px;
		font-weight: 600;
		color: #1a2433;
		line-height: 1.3;
	}

	.nf-service-catalog-page__desc {
		margin: 0;
		font-size: 13px;
		color: #909399;
		line-height: 1.5;
	}

	.nf-service-catalog-page__filter-body {
		display: flex;
		align-items: center;
		flex-wrap: wrap;
		gap: 12px 16px;
	}

	.nf-service-catalog-page__filter-field {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-service-catalog-page__filter-label {
		flex-shrink: 0;
		font-size: 13px;
		color: #606266;
		white-space: nowrap;
	}

	.nf-service-catalog-page__filter-input {
		width: 160px;
	}

	.nf-service-catalog-page__filter-input--sm {
		width: 110px;
	}

	.nf-service-catalog-page__filter-actions {
		display: flex;
		align-items: center;
		gap: 8px;
	}

	.nf-service-catalog-page__filter-actions .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-service-catalog-page__filter-actions .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-service-catalog-page__table-body {
		margin-bottom: 0;
		padding: 12px 16px 16px;
	}

	.nf-service-catalog-table {
		width: 100%;
	}

	.nf-service-catalog-table::before {
		display: none;
	}

	.nf-service-catalog-page__table-body .el-table td,
	.nf-service-catalog-page__table-body .el-table th {
		background: transparent;
	}

	.nf-service-catalog-page__table-body .el-table th {
		background: #f7f8fa !important;
	}

	.nf-service-catalog-page__table-body .el-table tr:hover>td {
		background: #fafbff !important;
	}

	.nf-service-catalog-page__icon {
		width: 40px;
		height: 40px;
		object-fit: cover;
		border-radius: 8px;
		transition: transform 180ms ease;
	}

	.nf-service-catalog-page__table-body .el-table tr:hover .nf-service-catalog-page__icon {
		transform: scale(1.05);
	}

	.nf-service-catalog-page__icon-empty,
	.nf-service-catalog-page__text-muted {
		color: #999;
	}

	.nf-service-catalog-page__status-tag {
		display: inline-block;
		padding: 2px 8px;
		font-size: 12px;
		line-height: 1.5;
		border-radius: 4px;
		transition: transform 180ms ease;
	}

	.nf-service-catalog-page__status-tag.is-active {
		color: #009900;
		background: #f0f9eb;
	}

	.nf-service-catalog-page__status-tag.is-inactive {
		color: #f56c6c;
		background: #fef0f0;
	}

	.nf-service-catalog-page__table-body .el-table tr:hover .nf-service-catalog-page__status-tag {
		transform: scale(1.02);
	}

	.nf-service-catalog-page__table-body .el-button--mini {
		transition: border-color 180ms ease, color 180ms ease, transform 180ms ease;
	}

	.nf-service-catalog-page__table-body .el-button--mini:not(.is-disabled):hover {
		transform: translateY(-1px);
	}

	.nf-service-catalog-page__pagination {
		display: flex;
		justify-content: center;
		margin-top: 12px;
		padding-top: 4px;
	}

	.nf-service-catalog-dialog>>>.el-dialog {
		border-radius: 10px;
		overflow: hidden;
	}

	.nf-service-catalog-dialog>>>.el-dialog__header {
		border-bottom: 1px solid #e8eaed;
		padding: 16px 20px;
	}

	.nf-service-catalog-dialog>>>.el-dialog__title {
		font-weight: 600;
		color: #1a2433;
	}

	.nf-service-catalog-dialog>>>.el-dialog__body {
		padding: 20px;
	}

	.icon-upload .avatar-uploader {
		border: 1px dashed #c0ccda;
		border-radius: 8px;
		width: 72px;
		height: 72px;
		display: inline-flex;
		align-items: center;
		justify-content: center;
		cursor: pointer;
		overflow: hidden;
		background: #fafafa;
		transition: border-color 180ms ease;
	}

	.icon-upload .avatar-uploader:hover {
		border-color: #7a59ff;
	}

	.icon-preview {
		width: 72px;
		height: 72px;
		object-fit: cover;
		display: block;
	}

	.avatar-uploader-icon {
		font-size: 24px;
		color: #8c939d;
	}

	.price-row {
		display: flex;
		align-items: center;
		margin-bottom: 8px;
	}

	.nf-fade-up--delay {
		animation-delay: 80ms;
	}

	.nf-fade-up--delay-2 {
		animation-delay: 160ms;
	}

	@media (max-width: 768px) {
		.nf-service-catalog-page {
			padding: 12px;
		}

		.nf-service-catalog-page__filter-body {
			flex-direction: column;
			align-items: stretch;
		}

		.nf-service-catalog-page__filter-input,
		.nf-service-catalog-page__filter-input--sm {
			width: 100%;
		}
	}

	@media (prefers-reduced-motion: reduce) {

		.nf-fade-up,
		.nf-fade-up--delay,
		.nf-fade-up--delay-2,
		.nf-service-catalog-page__filter-actions .el-button--mini,
		.nf-service-catalog-page__table-body .el-button--mini,
		.nf-service-catalog-page__icon,
		.nf-service-catalog-page__status-tag,
		.icon-upload .avatar-uploader {
			animation: none !important;
			transition: none !important;
		}
	}
</style>