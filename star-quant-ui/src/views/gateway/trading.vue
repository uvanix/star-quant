<script setup lang="ts">
import {nextTick, onMounted, onUnmounted, ref} from 'vue'
import {type Chart, dispose, init} from 'klinecharts'
import {type Gateway} from '@/api/gateway.ts'

const tradeGateways = ref<Gateway[]>([])
const subscribedContracts = ref<string[]>([])
const tradeGateway = ref<Gateway | null>(null)
const unifiedSymbol = ref(null)

function onGatewayChange(value: Gateway) {
  const gw = tradeGateways.value.find(p => p.name === value.marketGatewayId)
  subscribedContracts.value = gw?.subscribedContracts ?? []
  unifiedSymbol.value = null
}

function onContractChange(value: string) {
  console.log(value)
}

const loading = ref(false)
const chart = ref<Chart | null>(null)

onMounted(() => {
  loading.value = true
  nextTick(() => {
    chart.value = init('kLineChart')
    if (chart.value) {
      chart.value.setSymbol({ticker: 'TestSymbol'})
      chart.value.setPeriod({span: 1, type: 'day'})
      chart.value.setDataLoader({
        getBars: ({callback}) => {
          fetch('https://klinecharts.com/datas/kline.json')
            .then(res => res.json())
            .then(dataList => {
              callback(dataList)
            })
        }
      })
      loading.value = false
    } else {
      console.error('图表库初始化失败...')
    }
  })
})

onUnmounted(() => {
  if (chart.value) {
    dispose(chart.value)
    chart.value = null
  }
})
</script>

<template>
  <div class="page-container">
    <el-form label-width="auto" :inline="true">
      <el-form-item label="交易网关">
        <el-select v-model="tradeGateway" value-key="name" placeholder="请选择网关" style="min-width: 200px"
                   @change="onGatewayChange">
          <el-option v-for="(n,i) in tradeGateways" :key="i" :label="n.name" :value="n">
            <span style="float: left; margin-right: 20px;">{{ n.name }}</span>
            <span style="float: right"> {{ n.state }} </span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="绑定合约">
        <el-select v-model="unifiedSymbol" placeholder="请选择合约" style="min-width: 200px" @change="onContractChange">
          <el-option v-for="n in subscribedContracts" :key="n" :label="n" :value="n" />
        </el-select>
      </el-form-item>
      <el-form-item label="行情延迟">
        <span>{{ 0 }} 毫秒</span>
      </el-form-item>
    </el-form>

    <div id="kLineChart" v-loading="loading" class="kline-container" />
  </div>
</template>

<style scoped>
.page-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.kline-container {
  flex: 1;
  width: 100%;
}
</style>
