import request from '@/utils/request'

const DictAPI = {
  gatewayChannel(market: Boolean) {
    return request.get<any, OptionType[]>('/dict/gatewayChannel?market=' + market)
  },
  exchange() {
    return request.get<any, OptionType[]>('/dict/exchange')
  },
  productClass() {
    return request.get<any, OptionType[]>('/dict/productClass')
  }
}

export default DictAPI
