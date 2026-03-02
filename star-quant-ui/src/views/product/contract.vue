<script setup lang="ts">

import {ref, watch} from 'vue'
import ProductAPI, {type Contract, type ContractQueryParams, type Product} from '@/api/product.ts'

const props = defineProps<{
  product: Product
}>()

const loading = ref(false)
const contractTable = ref<Contract[]>([])
const total = ref(0)
const query = <ContractQueryParams>({
  keyword: null,
  productId: props.product.productId,
  gatewayChannel: props.product.gatewayChannel,
  exchange: props.product.exchange,
  productClass: props.product.productClass,
  page: 1,
  pageSize: 100
})

const loadContract = async () => {
  loading.value = true
  ProductAPI.contracts(query).then(res => {
    contractTable.value = res.content
    total.value = res.total
  }).finally(() => {
    loading.value = false
  })
}

function onPageChange(page: number) {
  query.page = page
  loadContract()
}

function onSizeChange(size: number) {
  query.pageSize = size
  query.page = 1
  loadContract()
}

watch(
  () => props.product,
  () => loadContract(),
  {immediate: true}
)

</script>

<template>
  <div class="page-container">
    <div class="table-wrapper">
      <el-table :data="contractTable" v-loading="loading" height="500px" border>
        <el-table-column label="序号" type="index">
        </el-table-column>
        <el-table-column label="产品名称" prop="productName" sortable>
        </el-table-column>
        <el-table-column label="产品类型" prop="productClass" sortable>
        </el-table-column>
        <el-table-column label="期权类型" prop="optionsType" sortable v-if="product.productClass === 'OPTION'">
        </el-table-column>
        <el-table-column label="执行价格" prop="strikePrice" sortable v-if="product.productClass === 'OPTION'">
        </el-table-column>
        <el-table-column label="合约名称" prop="name" sortable>
        </el-table-column>
        <el-table-column label="合约编码" prop="quoteSymbol" sortable>
        </el-table-column>
        <el-table-column label="保证金率" v-if="product.productClass === 'FUTURES'">
          <template #default="{ row }">
            多:{{ row.longMarginRatio }}
            <br />空:{{ row.longMarginRatio }}
          </template>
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
        <el-table-column label="下单数量限制">
          <template #default="{ row }">
            市价单:{{ row.minMarketOrderVolume }} ~ {{ row.maxMarketOrderVolume }}
            <br />限价单:{{ row.minLimitOrderVolume }} ~ {{ row.maxLimitOrderVolume }}
          </template>
        </el-table-column>
        <el-table-column label="最小变动价位" prop="priceTick">
        </el-table-column>
        <el-table-column label="数量乘数" prop="volumeMultiple">
        </el-table-column>
        <el-table-column label="上市日期" prop="openDate">
        </el-table-column>
        <el-table-column label="最后交易日" prop="lastTradeDate">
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
</template>

<style scoped>
.page-container {
  width: 100%;
  height: 100%;
  display: flex;
  flex-direction: column;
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
