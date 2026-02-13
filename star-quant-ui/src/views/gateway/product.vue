<script setup lang="ts">

import ProductAPI, {type Product, type ProductQueryParams} from '@/api/product.ts'
import {reactive, ref} from 'vue'
import DictAPI from '@/api/dict.ts'

const GatewayChannelList = ref<OptionType[]>([])
const ExchangeList = ref<OptionType[]>([])
const ProductClassList = ref<OptionType[]>([])

async function loadQueryData() {
  loading.value = true
  DictAPI.gatewayChannel(true).then(data => {
    GatewayChannelList.value = data
  }).finally(() => {
    loading.value = false
  })
  DictAPI.exchange().then(data => {
    ExchangeList.value = data
  }).finally(() => {
    loading.value = false
  })
  DictAPI.productClass().then(data => {
    ProductClassList.value = data
  }).finally(() => {
    loading.value = false
  })
}

const query = reactive<ProductQueryParams>({
  keyword: null,
  gatewayChannel: null,
  exchange: null,
  productClass: null,
  page: 1,
  pageSize: 10
})

const form = reactive<Product>({
  productId: '',
  productName: '',
  exchange: '',
  productClass: '',
  gatewayChannel: '',

  priceTick: 0,
  volumeMultiple: 0,
  underlyingMultiple: 0,
  currency: '',
  longMarginRatio: 0,
  shortMarginRatio: 0,
  minNotional: 0,

  commissionRatioByMoney: 0,
  commissionRatioByVolume: 0,
  commissionCloseTodayRatioByMoney: 0,
  commissionCloseTodayRatioByVolume: 0,

  maxMarketOrderVolume: 0,
  minMarketOrderVolume: 0,
  maxLimitOrderVolume: 0,
  minLimitOrderVolume: 0,

  primarySymbol: null,
  secondarySymbol: null,
  dayTime: [],
  nightTime: []
})

const visible = ref(false)
const loading = ref(false)
const tableData = ref<Product[]>([])
const total = ref(0)

async function loadTable() {
  loading.value = true
  ProductAPI.list(query).then(res => {
    tableData.value = res.content
    total.value = res.total
  }).finally(() => {
    loading.value = false
  })
}

function onSearch() {
  query.page = 1
  loadTable()
}

function onReset() {
  query.keyword = null
  query.productClass = null
  query.exchange = null
  query.page = 1
  loadTable()
}

function onPageChange(page: number) {
  query.page = page
  loadTable()
}

function onSizeChange(size: number) {
  query.pageSize = size
  query.page = 1
  loadTable()
}

function onEdit(row: Product) {
  Object.assign(form, row)
  visible.value = true
}

function onClose() {
  visible.value = false
}

async function onSave() {
  loading.value = true
  await ProductAPI.save({...form}).then(() => {
    loadTable()
    onClose()
  }).finally(() => {
    loading.value = false
  })
}

loadQueryData()
loadTable()

</script>

<template>
  <div class="page-container">
    <el-form :inline="true" :model="query" label-width="auto" class="query-form">
      <el-form-item label="编码名称">
        <el-input v-model="query.keyword" placeholder="请输入编码名称" clearable />
      </el-form-item>
      <el-form-item label="网关渠道">
        <el-select v-model="query.gatewayChannel" placeholder="全部" clearable style="min-width: 100px">
          <el-option v-for="i in GatewayChannelList" :label="i.label" :value="i.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="交易所">
        <el-select v-model="query.exchange" placeholder="全部" clearable style="min-width: 100px">
          <el-option v-for="i in ExchangeList" :label="i.label" :value="i.value" />
        </el-select>
      </el-form-item>
      <el-form-item label="类型">
        <el-select v-model="query.productClass" placeholder="全部" clearable style="min-width: 100px">
          <el-option v-for="i in ProductClassList" :label="i.label" :value="i.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" @click="onSearch">查询</el-button>
        <el-button @click="onReset">重置</el-button>
      </el-form-item>
    </el-form>

    <div class="table-wrapper">
      <el-table :data="tableData" v-loading="loading" height="100%" border>
        <el-table-column label="序号" type="index">
        </el-table-column>
        <el-table-column label="编码" prop="productId" sortable>
        </el-table-column>
        <el-table-column label="名称" prop="productName" sortable>
        </el-table-column>
        <el-table-column label="网关渠道" prop="gatewayChannel" sortable>
        </el-table-column>
        <el-table-column label="交易所" prop="exchange" sortable>
        </el-table-column>
        <el-table-column label="类型" prop="productClass" sortable>
        </el-table-column>
        <el-table-column label="最小变动价位" prop="priceTick">
        </el-table-column>
        <el-table-column label="数量乘数" prop="volumeMultiple">
        </el-table-column>
        <el-table-column label="保证金率">
          <template #default="{ row }">
            多:{{ row.longMarginRatio }}
            <br />空:{{ row.shortMarginRatio }}
          </template>
        </el-table-column>
        <el-table-column label="开平手续费">
          <template #default="{ row }">
            金额:{{ row.commissionRatioByVolume }}
            <br />费率:{{ row.commissionRatioByMoney }}
          </template>
        </el-table-column>
        <el-table-column label="平今手续费">
          <template #default="{ row }">
            金额:{{ row.commissionCloseTodayRatioByVolume }}
            <br />费率:{{ row.commissionCloseTodayRatioByMoney }}
          </template>
        </el-table-column>
        <el-table-column label="下单数量限制">
          <template #default="{ row }">
            市价单:{{ row.minMarketOrderVolume }} ~ {{ row.maxMarketOrderVolume }}
            <br />限价单:{{ row.minLimitOrderVolume }} ~ {{ row.maxLimitOrderVolume }}
          </template>
        </el-table-column>
        <el-table-column label="日盘交易时间">
          <template #default="{ row }">
          <span v-for="(t, i) in row.dayTime" :key="i" style="display: block">
            {{ t }}
          </span>
          </template>
        </el-table-column>
        <el-table-column label="夜盘交易时间">
          <template #default="{ row }">
          <span v-for="(t, i) in row.nightTime" :key="i" style="display: block">
            {{ t }}
          </span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="160px">
          <template #default="{ row }">
            <el-button @click="onEdit(row)">修改</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-pagination
      class="pagination"
      background
      layout="total, sizes, prev, pager, next"
      :current-page="query.page"
      :page-size="query.pageSize"
      :total="total"
      :page-sizes="[10, 50, 200, 500]"
      @current-change="onPageChange"
      @size-change="onSizeChange"
    />
  </div>

  <el-dialog
    :title="`修改[${form.productName}]保证金手续费`"
    width="25%"
    v-model="visible"
    destroy-on-close
  >
    <el-form ref="formRef" :model="form" label-width="auto">
      <el-form-item label="多头保证金率" prop="longMarginRatio" required>
        <el-input-number v-model="form.longMarginRatio" controls-position="right" :precision="2" :min="0"
                         :max="1"></el-input-number>
      </el-form-item>
      <el-form-item label="空头保证金率" prop="shortMarginRatio" required>
        <el-input-number v-model="form.shortMarginRatio" controls-position="right" :precision="2" :min="0"
                         :max="1"></el-input-number>
      </el-form-item>
      <el-form-item label="开平手续费率" prop="commissionRatioByMoney" required>
        <el-input-number v-model="form.commissionRatioByMoney" controls-position="right"
                         :precision="9"></el-input-number>
      </el-form-item>
      <el-form-item label="开平手续费" prop="commissionRatioByVolume" required>
        <el-input-number v-model="form.commissionRatioByVolume" controls-position="right"></el-input-number>
      </el-form-item>
      <el-form-item label="平今手续费率" prop="commissionCloseTodayRatioByMoney" required>
        <el-input-number v-model="form.commissionCloseTodayRatioByMoney" controls-position="right"
                         :precision="9"></el-input-number>
      </el-form-item>
      <el-form-item label="平今手续费" prop="commissionCloseTodayRatioByVolume" required>
        <el-input-number v-model="form.commissionCloseTodayRatioByVolume" controls-position="right"></el-input-number>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="loading" @click="onClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="onSave">
        {{ loading ? '保存 ...' : '保存' }}
      </el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.page-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
}

.query-form {
  margin: 16px 16px 0 16px;
}

.table-wrapper {
  flex: 1;
  overflow: hidden;
}

.pagination {
  display: flex;
  justify-content: flex-end;
  align-self: center;
  margin: 16px;
}
</style>
