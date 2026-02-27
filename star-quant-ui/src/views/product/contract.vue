<script setup lang="ts">

import {ref, watch} from 'vue'
import ProductAPI, {type Contract, type ContractQueryParams, type Product} from '@/api/product.ts'

const props = defineProps<{
  product: Product
}>()

const loading = ref(false)
const contractTable = ref<Contract[]>([])

const loadContract = async () => {
  loading.value = true
  try {
    const contractQuery = <ContractQueryParams>({
      keyword: null,
      productId: props.product.productId,
      gatewayChannel: props.product.gatewayChannel,
      exchange: props.product.exchange,
      productClass: props.product.productClass,
      page: 1,
      pageSize: 100
    })
    ProductAPI.contracts(contractQuery).then(res => {
      contractTable.value = res.content
    })
  } finally {
    loading.value = false
  }
}

watch(
  () => props.product,
  () => loadContract(),
  {immediate: true}
)

</script>

<template>
  <el-table :data="contractTable" v-loading="loading" height="500" border>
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
    <el-table-column label="合约编码">
      <template #default="{ row }">
        报价:{{ row.quoteSymbol }}
        <br />交易:{{ row.tradingSymbol }}
      </template>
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
</template>

<style scoped>
</style>
