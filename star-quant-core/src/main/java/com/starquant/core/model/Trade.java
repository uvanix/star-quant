package com.starquant.core.model;

import com.starquant.core.Instrument;
import com.starquant.core.constant.*;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;

@Builder(toBuilder = true)
public record Trade(
    GatewayChannel gatewayChannel,              // 网关渠道
    String gatewayId,                           // 网关id
    String userId,                              // 账户id
    String orderId,                             // 报单id
    String orderRef,                            // 报单引用
    String orderSysId,                          // 报单编号
    String tradeId,                             // 成交编号

    String quoteSymbol,                         // 行情合约代码
    String tradingSymbol,                       // 交易合约代码
    Exchange exchange,                          // 交易所
    ProductClass productClass,                  // 产品类型
    String currency,                            // 币种

    Direction direction,                        // 方向
    OffsetFlag offsetFlag,                      // 开平
    HedgeFlag hedgeFlag,                        // 投机套保标识
    double price,                               // 价格
    double volume,                              // 数量

    LocalDate tradingDay,                       // 交易日
    LocalDate tradeDate,                        // 成交日期
    LocalTime tradeTime,                        // 成交时间(HHmmssSSS)
    long tradeTimestamp,                        // 成交时间戳
    long tradeSystemTimestamp,                  // 成交系统时间戳

    TradeType tradeType,                        // 成交类型
    PriceSource priceSource                     // 价格来源
) implements Instrument {

    public boolean isOpen() {
        return offsetFlag.isOpen();
    }

    public boolean isClose() {
        return offsetFlag.isClose();
    }
}
