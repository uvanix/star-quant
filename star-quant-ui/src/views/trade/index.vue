<script setup lang="ts">
import {nextTick, onMounted, onUnmounted, ref} from 'vue'
import {type Chart, dispose, init} from 'klinecharts'
import GatewayAPI, {ConnectionState, type Gateway, GatewayChannel, GatewayUsage} from '@/api/gateway.ts'
import TradeApi from '@/api/trade.ts'
import ProductAPI, {type Contract} from '@/api/product.ts'

const marketGateways = ref<Gateway[]>([])
const tradeGateways = ref<Gateway[]>([])
const subscribedContracts = ref<string[]>([])
const tradeGateway = ref<Gateway | null>(null)
const selectedSymbol = ref<string | null>(null)

const loading = ref(false)
const chart = ref<Chart | null>(null)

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
  selectedSymbol.value = null
  disposeChart()
}

function onContractChange(symbol: string) {
  const channel = tradeGateway.value?.channel || GatewayChannel.CTP
  loading.value = true
  ProductAPI.contract(channel, symbol).then(res => {
    loadChart(res)
  }).finally(() => {
    loading.value = false
  })
}

function disposeChart() {
  if (chart.value) {
    dispose(chart.value)
    chart.value = null
  }
}

function loadChart(contract: Contract) {
  disposeChart()
  chart.value = init('kLineChart')
  chart.value?.setLocale('zh-CN')
  chart.value?.setSymbol({ticker: contract.quoteSymbol})
  chart.value?.setPeriod({span: 1, type: 'minute'})
  chart.value?.createIndicator('VOL')
  chart.value?.createIndicator('MA', true, {id: 'candle_pane'})
  chart.value?.setDataLoader({
    getBars: ({callback}) => {
      console.log(contract)
      TradeApi.kLine(contract.quoteSymbol, contract.gatewayChannel).then(res => {
        const kline = res.map(bar => {
          return {
            timestamp: bar.actionTimestamp,
            open: bar.openPrice,
            high: bar.highPrice,
            low: bar.lowPrice,
            close: bar.closePrice,
            volume: bar.volumeDelta,
            turnover: bar.turnoverDelta
          }
        })
        callback(kline)
      })
    }
  })
}

function resizeChart() {
  if (chart.value) {
    chart.value.resize()
  }
}

onMounted(() => {
  loading.value = true
  loadGateway()
  nextTick(() => {
    window.addEventListener('resize', resizeChart)
    loading.value = false
  })
})

onUnmounted(() => {
  disposeChart()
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
        <el-select v-model="selectedSymbol" placeholder="请选择合约" style="min-width: 200px"
                   @change="onContractChange">
          <el-option v-for="n in subscribedContracts" :key="n" :label="n" :value="n" />
        </el-select>
      </el-form-item>
      <el-form-item label="行情延迟">
        <span>{{ 0 }} 毫秒</span>
      </el-form-item>
    </el-form>

    <div id="kLineChart" v-loading="loading" class="kline-container">
      <el-empty v-if="!chart" description="未有数据，请先选择合约" />
    </div>
  </div>
</template>

<style lang="scss" scoped>
.page-container {
  height: 100%;
  display: flex;
  flex-direction: column;
}

.query-form {
  margin: 6px 6px 0 6px;
}

.kline-container {
  flex: 1;
}
</style>
