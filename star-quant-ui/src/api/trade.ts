import type {GatewayChannel} from '@/api/gateway.ts'
import request from '@/utils/request.ts'

export interface Tick {
  gatewayId: string,
  gatewayChannel: string,
  quoteSymbol: string,
  tradingSymbol: string,
  exchange: string,
  productClass: string,
  currency: string,
  systemTimestamp: number,
  actionTimestamp: number,
  actionTime: string,
  actionDay: string,
  tradingDay: string,
  lastTradeDate: string,
  openDate: string,
  priceTick: number,
  lastPrice: number,
  upperLimit: number,
  lowerLimit: number,
  settlePrice: number,
  avgPrice: number,
  volume: number,
  volumeDelta: number,
  turnover: number,
  turnoverDelta: number,
  openInterest: number,
  openInterestDelta: number,
  preOpenInterest: number,
  preClosePrice: number,
  preSettlePrice: number,
  bidPrice: number[],
  askPrice: number[],
  bidVolume: number[],
  askVolume: number[],
}

export interface Bar {
  mergeTimestamp: number,
  actionTimestamp: number,
  actionTime: string,
  actionDay: string,
  openPrice: number,
  highPrice: number,
  lowPrice: number,
  closePrice: number,
  volume: number,
  turnover: number,
  openInterest: number,
  volumeDelta: number,
  turnoverDelta: number,
  openInterestDelta: number,
  lastTick: Tick
}

const TradeApi = {
  kLine(symbol: string, gatewayChannel: GatewayChannel) {
    const params = {gatewayChannel: gatewayChannel, symbol: symbol}
    return request.get<any, Bar[]>('/trade/kLine', {params})
  }
}

export default TradeApi
