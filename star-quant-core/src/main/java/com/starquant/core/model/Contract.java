package com.starquant.core.model;

import com.starquant.core.Instrument;
import com.starquant.core.constant.*;
import lombok.Builder;

import java.time.LocalDate;
import java.util.Objects;

@Builder(toBuilder = true)
public record Contract(
    String name,                                       // 合约名称
    String quoteSymbol,                                // 行情合约代码
    String tradingSymbol,                              // 交易合约代码
    String productId,                                  // 产品ID
    String productName,                                // 产品名称
    ProductClass productClass,                         // 产品类型
    Exchange exchange,                                 // 交易所
    String currency,                                   // 币种
    ContractType type,                                 // 合约类型
    boolean trading,                                   // 是否可交易

    double priceTick,                                  // 最小变动价位
    double volumeMultiple,                             // 合约数量乘数
    double underlyingMultiple,                         // 合约基础商品乘数
    String underlyingSymbol,                           // 基础商品代码
    double strikePrice,                                // 期权执行价
    OptionsType optionsType,                           // 期权类型

    LocalDate openDate,                                // 上市日
    LocalDate lastTradeDate,                           // 最后交易日

    double maxMarketOrderVolume,                       // 市价单最大下单量
    double minMarketOrderVolume,                       // 限价单最小下单量
    double maxLimitOrderVolume,                        // 限价单最大下单量
    double minLimitOrderVolume,                        // 限价单最小下单量

    double longMarginRatio,                            // 多头保证金率
    double shortMarginRatio,                           // 空头保证金率
    double minNotional,                                // 最小名义价值
    double openRatioByMoney,                           // 开仓手续费率
    double openRatioByVolume,                          // 开仓手续费
    double closeRatioByMoney,                          // 平仓手续费率
    double closeRatioByVolume,                         // 平仓手续费
    double closeTodayRatioByMoney,                     // 平今手续费率
    double closeTodayRatioByVolume,                    // 平今手续费率

    GatewayChannel gatewayChannel,                     // 网关渠道
    String gatewayId                                   // 网关id
) implements Instrument, Comparable<Contract> {

    @Override
    public int hashCode() {
        return Objects.hash(unifiedSymbol());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        Contract other = (Contract) obj;
        return this.unifiedSymbol().equals(other.unifiedSymbol());
    }

    @Override
    public int compareTo(Contract o) {
        int compare = this.gatewayChannel.compareTo(o.gatewayChannel);
        if (compare == 0) {
            compare = this.productClass.compareTo(o.productClass);
            if (compare == 0) {
                compare = this.exchange.compareTo(o.exchange);
                if (compare == 0) {
                    compare = this.quoteSymbol.compareTo(o.quoteSymbol);
                }
            }
        }
        return compare;
    }
}
