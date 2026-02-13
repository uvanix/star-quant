import request from '@/utils/request.ts'

export enum GatewayChannel {
  CTP = 'CTP',
  BINANCE_FUTURES = 'BINANCE_FUTURES',
  BINANCE_SPOT = 'BINANCE_SPOT',
  BINANCE_MARGIN = 'BINANCE_MARGIN'
}

export enum GatewayUsage {
  MARKET = 'MARKET',
  TRADE = 'TRADE'
}

export enum ConnectionState {
  CONNECTING = 'CONNECTING',
  CONNECTED = 'CONNECTED',
  DISCONNECTING = 'DISCONNECTING',
  DISCONNECTED = 'DISCONNECTED'
}

export interface Gateway {
  name: string,
  desc: string | null,
  channel: GatewayChannel,
  usage: GatewayUsage,
  autoConnect: boolean,
  marketGatewayId: string | null,
  subscribedContracts: string[] | null,
  settings: object | null,
  state: ConnectionState
}

export const settingsTemplates: Record<string, any> = {
  CTP: {
    userId: '',
    password: '',
    brokerName: 'SimNow第一套第一组',
    brokerId: '9999',
    hosts: ['182.254.243.31'],
    mdPort: 30011,
    tdPort: 30001,
    appId: 'simnow_client_test',
    authCode: '0000000000000000',
    timeout: 15000
  },
  BINANCE_FUTURES: {
    apiKey: '',
    secretKey: '',
    real: false,
    timeout: 15000
  },
  BINANCE_SPOT: {
    apiKey: '',
    secretKey: '',
    real: false,
    timeout: 15000
  },
  BINANCE_MARGIN: {
    apiKey: '',
    secretKey: '',
    real: false,
    isolated: false,
    isolatedSymbol: '',
    maxLeverage: 5,
    timeout: 15000
  }
}

const GatewayAPI = {
  list(usage: GatewayUsage) {
    return request.get<any, Gateway[]>('/gateway', {params: {usage}})
  },
  create(gateway: Gateway) {
    return request.post<any, Boolean, Gateway>('/gateway', gateway)
  },
  delete(gatewayId: string) {
    return request.delete<any, Boolean>('/gateway', {params: {gatewayId}})
  },
  update(gateway: Gateway) {
    return request.put<any, Boolean, Gateway>('/gateway', gateway)
  },
  connect(gatewayId: string) {
    return request.get<any, Boolean>('/gateway/connection', {params: {gatewayId}})
  },
  disconnect(gatewayId: string) {
    return request.delete<any, Boolean>('/gateway/connection', {params: {gatewayId}})
  },
  subscribe(gatewayId: string, symbol: string) {
    return request.get<any, Boolean>('/gateway/subscribe', {params: {gatewayId, symbol}})
  },
  unsubscribe(gatewayId: string, symbol: string) {
    return request.delete<any, Boolean>('/gateway/unsubscribe', {params: {gatewayId, symbol}})
  }
}

export default GatewayAPI
