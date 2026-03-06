import request from '@/utils/request.ts'
import type {RPage} from '@/types/global'
import type {GatewayChannel} from '@/api/gateway.ts'

export interface Product {
  productId: string,
  productName: string,
  exchange: string,
  productClass: string,
  gatewayChannel: GatewayChannel,

  priceTick: number,
  volumeMultiple: number,
  underlyingMultiple: number,
  currency: string,

  openRatioByMoney: number,
  openRatioByVolume: number,
  closeRatioByMoney: number,
  closeRatioByVolume: number,
  closeTodayRatioByMoney: number,
  closeTodayRatioByVolume: number,

  maxMarketOrderVolume: number,
  minMarketOrderVolume: number,
  maxLimitOrderVolume: number,
  minLimitOrderVolume: number,

  dayTimeStart: string | null,
  dayTimeEnd: string | null,
  nightTimeStart: string | null,
  nightTimeEnd: string | null,

  primarySymbol: string | null,
  secondarySymbol: string | null,
}

export interface ProductQueryParams {
  keyword: string | null
  gatewayChannel: GatewayChannel | null
  exchange: string | null
  productClass: string | null
  page: number | 1
  pageSize: number | 10
}

export interface Contract {
  name: string,
  quoteSymbol: string,
  tradingSymbol: string,
  productId: string,
  productName: string
  productClass: string,
  exchange: string,
  currency: string,
  type: string,
  trading: boolean,
  priceTick: number,
  volumeMultiple: number,
  underlyingMultiple: number,
  underlyingSymbol: string,
  strikePrice: number,
  optionsType: string,
  openDate: string,
  lastTradeDate: string,
  maxMarketOrderVolume: number,
  minMarketOrderVolume: number,
  maxLimitOrderVolume: number,
  minLimitOrderVolume: number,
  longMarginRatio: number,
  shortMarginRatio: number,
  minNotional: number,
  openRatioByMoney: number,
  openRatioByVolume: number,
  closeRatioByMoney: number,
  closeRatioByVolume: number,
  closeTodayRatioByMoney: number,
  closeTodayRatioByVolume: number,
  gatewayChannel: GatewayChannel,
  gatewayId: string,
  unifiedSymbol: string
}

export interface ContractQueryParams {
  keyword: string | null
  productId: string | null
  gatewayChannel: GatewayChannel | null
  exchange: string | null
  productClass: string | null
  page: number | 1
  pageSize: number | 10
}

const ProductAPI = {
  list(params: ProductQueryParams) {
    return request.get<any, RPage<Product>>('/product', {params})
  },
  save(product: Product) {
    return request.post<any, Boolean, Product>('/product', product)
  },
  contracts(params: ContractQueryParams) {
    return request.get<any, RPage<Contract>>('/product/contracts', {params})
  },
  contract(channel: GatewayChannel, symbol: string) {
    const params = {channel: channel, symbol: symbol}
    return request.get<any, Contract>('/product/contract', {params})
  }
}

export default ProductAPI
