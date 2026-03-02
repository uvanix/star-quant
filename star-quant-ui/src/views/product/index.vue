<script setup lang="ts">

import ProductAPI, {type Product, type ProductQueryParams} from '@/api/product.ts'
import {reactive, ref} from 'vue'
import DictAPI from '@/api/dict.ts'
import {GatewayChannel} from '@/api/gateway.ts'
import ProductContract from '@/views/product/contract.vue'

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
  pageSize: 100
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

  openRatioByMoney: 0,
  openRatioByVolume: 0,
  closeRatioByMoney: 0,
  closeRatioByVolume: 0,
  closeTodayRatioByMoney: 0,
  closeTodayRatioByVolume: 0,

  maxMarketOrderVolume: 0,
  minMarketOrderVolume: 0,
  maxLimitOrderVolume: 0,
  minLimitOrderVolume: 0,

  dayTimeStart: null,
  dayTimeEnd: null,
  nightTimeStart: null,
  nightTimeEnd: null,

  primarySymbol: null,
  secondarySymbol: null
})

const loading = ref(false)
const productVisible = ref(false)
const productTable = ref<Product[]>([])
const total = ref(0)
const contractVisible = ref(false)
const selectedProduct = ref<Product>()

async function loadTable() {
  loading.value = true
  ProductAPI.list(query).then(res => {
    productTable.value = res.content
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
  productVisible.value = true
}

function onClose() {
  productVisible.value = false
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

function onContract(row: Product) {
  selectedProduct.value = row
  contractVisible.value = true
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
      <el-table :data="productTable" v-loading="loading" height="100%" border>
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
        <el-table-column label="币种" prop="currency">
        </el-table-column>
        <el-table-column label="最小变动价位" prop="priceTick">
        </el-table-column>
        <el-table-column label="数量乘数" prop="volumeMultiple">
        </el-table-column>
        <el-table-column label="开仓手续费">
          <template #default="{ row }">
            金额:{{ row.openRatioByVolume }}
            <br />费率:{{ row.openRatioByMoney }}
          </template>
        </el-table-column>
        <el-table-column label="平仓手续费">
          <template #default="{ row }">
            金额:{{ row.closeRatioByVolume }}
            <br />费率:{{ row.closeRatioByMoney }}
          </template>
        </el-table-column>
        <el-table-column label="平今手续费">
          <template #default="{ row }">
            金额:{{ row.closeTodayRatioByVolume }}
            <br />费率:{{ row.closeTodayRatioByMoney }}
          </template>
        </el-table-column>
        <el-table-column label="日盘交易时间">
          <template #default="{ row }">
            <span>{{ row.dayTimeStart }} ~ {{ row.dayTimeEnd }}</span>
          </template>
        </el-table-column>
        <el-table-column label="夜盘交易时间">
          <template #default="{ row }">
            <span>{{ row.nightTimeStart }} ~ {{ row.nightTimeEnd }}</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" align="center" width="160px">
          <template #default="{ row }">
            <el-button @click="onContract(row)" v-if="row.gatewayChannel === GatewayChannel.CTP">合约</el-button>
            <el-button @click="onEdit(row)">修改</el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <el-pagination background
                   class="pagination"
                   layout="total, sizes, prev, pager, next"
                   :current-page="query.page"
                   :page-size="query.pageSize"
                   :total="total"
                   :page-sizes="[10, 50, 200, 500]"
                   @current-change="onPageChange"
                   @size-change="onSizeChange"
    />
  </div>

  <el-dialog :title="`修改[${form.productName}]保证金手续费`" width="25%" v-model="productVisible" destroy-on-close>
    <el-form ref="formRef" :model="form" label-width="auto">
      <el-form-item label="开仓手续费率" prop="openRatioByMoney" required>
        <el-input-number v-model="form.openRatioByMoney" controls-position="right" :precision="9"></el-input-number>
      </el-form-item>
      <el-form-item label="开仓手续费" prop="openRatioByVolume" required>
        <el-input-number v-model="form.openRatioByVolume" controls-position="right"></el-input-number>
      </el-form-item>
      <el-form-item label="平仓手续费率" prop="closeRatioByMoney" required>
        <el-input-number v-model="form.closeRatioByMoney" controls-position="right" :precision="9"></el-input-number>
      </el-form-item>
      <el-form-item label="平仓手续费" prop="closeRatioByVolume" required>
        <el-input-number v-model="form.closeRatioByVolume" controls-position="right"></el-input-number>
      </el-form-item>
      <el-form-item label="平今手续费率" prop="closeTodayRatioByMoney" required>
        <el-input-number v-model="form.closeTodayRatioByMoney" controls-position="right"
                         :precision="9"></el-input-number>
      </el-form-item>
      <el-form-item label="平今手续费" prop="closeTodayRatioByVolume" required>
        <el-input-number v-model="form.closeTodayRatioByVolume" controls-position="right"></el-input-number>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button :disabled="loading" @click="onClose">取消</el-button>
      <el-button type="primary" :loading="loading" @click="onSave">
        {{ loading ? '保存 ...' : '保存' }}
      </el-button>
    </template>
  </el-dialog>

  <el-dialog title="交易合约" width="88%" v-model="contractVisible" destroy-on-close>
    <ProductContract v-if="contractVisible" :product="selectedProduct" />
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
