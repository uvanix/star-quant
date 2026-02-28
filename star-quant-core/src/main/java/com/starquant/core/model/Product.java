package com.starquant.core.model;

import com.starquant.core.constant.*;
import lombok.Builder;

import java.time.LocalTime;

@Builder(toBuilder = true)
public record Product(
    String productId,                                   // 产品id
    String productName,                                 // 产品名称
    Exchange exchange,                                  // 交易所
    ProductClass productClass,                          // 产品类型
    GatewayChannel gatewayChannel,                      // 网关渠道

    double priceTick,                                   // 最小变动价位
    double volumeMultiple,                              // 合约数量乘数
    double underlyingMultiple,                          // 合约基础商品乘数
    String currency,                                    // 币种
    double longMarginRatio,                             // 多头保证金率
    double shortMarginRatio,                            // 空头保证金率
    double minNotional,                                 // 最小名义价值

    double openRatioByMoney,                            // 开仓手续费率
    double openRatioByVolume,                           // 开仓手续费
    double closeRatioByMoney,                           // 平仓手续费率
    double closeRatioByVolume,                          // 平仓手续费
    double closeTodayRatioByMoney,                      // 平今手续费率
    double closeTodayRatioByVolume,                     // 平今手续费

    double maxMarketOrderVolume,                        // 市价单最大下单量
    double minMarketOrderVolume,                        // 限价单最小下单量
    double maxLimitOrderVolume,                         // 限价单最大下单量
    double minLimitOrderVolume,                         // 限价单最小下单量

    LocalTime dayTimeStart,                             // 日盘开盘时间
    LocalTime dayTimeEnd,                               // 日盘收盘时间
    LocalTime nightTimeStart,                           // 夜盘开盘时间
    LocalTime nightTimeEnd                              // 夜盘收盘时间
) implements Comparable<Product> {

    @Override
    public int compareTo(Product o) {
        int compare = this.gatewayChannel.compareTo(o.gatewayChannel);
        if (compare == 0) {
            compare = this.productClass.compareTo(o.productClass);
            if (compare == 0) {
                compare = this.exchange.compareTo(o.exchange);
                if (compare == 0) {
                    compare = this.productId.compareTo(o.productId);
                }
            }
        }
        return compare;
    }

    public Contract toContract(ContractType type) {
        return Contract.builder()
            .name(productName + type.label)
            .quoteSymbol(productId + type.code)
            .productId(productId)
            .productName(productName)
            .productClass(productClass)
            .exchange(exchange)
            .currency(currency)
            .type(type)
            .trading(true)
            .priceTick(priceTick)
            .volumeMultiple(volumeMultiple)
            .underlyingMultiple(underlyingMultiple)
            .underlyingSymbol(productId)
            .longMarginRatio(Math.min(longMarginRatio, 1))
            .shortMarginRatio(Math.min(shortMarginRatio, 1))
            .openRatioByMoney(openRatioByMoney)
            .openRatioByVolume(openRatioByVolume)
            .closeRatioByMoney(closeRatioByMoney)
            .closeRatioByVolume(closeRatioByVolume)
            .closeTodayRatioByMoney(closeTodayRatioByMoney)
            .closeTodayRatioByVolume(closeTodayRatioByVolume)
            .maxMarketOrderVolume(maxMarketOrderVolume)
            .minMarketOrderVolume(minMarketOrderVolume)
            .maxLimitOrderVolume(maxLimitOrderVolume)
            .minLimitOrderVolume(minLimitOrderVolume)
            .gatewayChannel(gatewayChannel)
            .build();
    }

    public double openCommission(int volume, double price) {
        return volume * openRatioByVolume
            + volume * price * volumeMultiple * openRatioByMoney;
    }

    public double closeCommission(int volume, double price, boolean closeToday) {
        if (closeToday) {
            return volume * closeTodayRatioByVolume
                + volume * price * volumeMultiple * closeTodayRatioByMoney;
        }
        return volume * closeRatioByVolume
            + volume * price * volumeMultiple * closeRatioByMoney;
    }

    public double profit(int openVolume, double openPrice,
                         int closeVolume, double closePrice,
                         Direction direction, boolean closeToday) {
        double commission = openCommission(openVolume, openPrice) + closeCommission(closeVolume, closePrice, closeToday);
        double o = openVolume * openPrice * volumeMultiple;
        double c = closeVolume * closePrice * volumeMultiple;
        double profit = (c - o) * direction.factor;
        return Math.round((profit - commission) * 100) / 100D;
    }
}
