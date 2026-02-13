<script setup lang="ts">
import {nextTick, onMounted, onUnmounted, ref} from 'vue'
import {type Chart, dispose, init} from 'klinecharts'
import GatewayAPI, {ConnectionState, type Gateway, GatewayChannel, GatewayUsage} from '@/api/gateway.ts'
import ProductAPI, {type Contract} from '@/api/product.ts'

const marketGateways = ref<Gateway[]>([])
const tradeGateways = ref<Gateway[]>([])
const subscribedContracts = ref<string[]>([])
const tradeGateway = ref<Gateway | null>(null)
const symbol = ref(null)
const contract = ref<Contract | null>(null)

const loading = ref(false)
const chart = ref<Chart | null>(null)

function resizeChart() {
  if (chart.value) {
    chart.value.resize()
  }
}

function loadGateway() {
  GatewayAPI.list(GatewayUsage.MARKET).then(res => {
    marketGateways.value = res
  })
  GatewayAPI.list(GatewayUsage.TRADE).then(res => {
    tradeGateways.value = res
  })
}

function onGatewayChange(gateway: Gateway) {
  const gw = marketGateways.value.find(p => p.name === gateway.marketGatewayId)
  subscribedContracts.value = gw?.subscribedContracts ?? []
  symbol.value = null
  contract.value = null
}

function onContractChange(symbol: string) {
  const channel = tradeGateway.value?.channel || GatewayChannel.CTP
  ProductAPI.contract(channel, symbol).then(res => {
    console.log(res)
    contract.value = res
  })
}

onMounted(() => {
  loading.value = true
  loadGateway()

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
    window.addEventListener('resize', resizeChart)
  })
})

onUnmounted(() => {
  if (chart.value) {
    dispose(chart.value)
    chart.value = null
  }
  window.removeEventListener('resize', resizeChart)
})
</script>

<template>
  <div class="page-container">
    <el-form :inline="true" label-width="auto" class="query-form">
      <el-form-item label="交易网关">
        <el-select v-model="tradeGateway" value-key="name" placeholder="请选择网关" style="min-width: 200px"
                   @change="onGatewayChange">
          <el-option v-for="(n,i) in tradeGateways" :key="i" :label="n.name" :value="n">
            <span style="float: left; margin-right: 20px;">{{ n.name }}</span>
            <span style="float: right" v-if="n.state === ConnectionState.CONNECTING">连接中</span>
            <span style="float: right" v-else-if="n.state === ConnectionState.CONNECTED"
                  class="color-green">已连接</span>
            <span style="float: right" v-else-if="n.state === ConnectionState.DISCONNECTING">断开中</span>
            <span style="float: right" v-else-if="n.state === ConnectionState.DISCONNECTED"
                  class="color-red">已断开</span>
          </el-option>
        </el-select>
      </el-form-item>
      <el-form-item label="绑定合约">
        <el-select v-model="symbol" placeholder="请选择合约" style="min-width: 200px" @change="onContractChange">
          <el-option v-for="n in subscribedContracts" :key="n" :label="n" :value="n" />
        </el-select>
      </el-form-item>
      <el-form-item label="行情延迟">
        <span>{{ 0 }} 毫秒</span>
      </el-form-item>
    </el-form>

    <el-splitter lazy layout="vertical">
      <el-splitter-panel collapsible class="splitter-panel">
        <div class="demo-panel">
          <div id="kLineChart" v-loading="loading" class="kline-container" />
        </div>
      </el-splitter-panel>
      <el-splitter-panel collapsible class="splitter-panel">
        <div class="demo-panel">2</div>
      </el-splitter-panel>
    </el-splitter>
  </div>
</template>

<style lang="scss" scoped>
.page-container {
  width: 100%;
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.query-form {
  margin: 16px 16px 0 16px;
}

.splitter-panel {
  display: flex;
  flex-direction: column;
  flex: 1;
}

.demo-panel {
  display: flex;
  align-items: center;
  justify-content: center;
  height: 100%;
}

.kline-container {
  flex: 1;
  width: 100%;
  height: 100%;
}
</style>
