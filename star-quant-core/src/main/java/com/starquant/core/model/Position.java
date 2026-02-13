package com.starquant.core.model;

import com.starquant.core.Instrument;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.PositionDirection;
import com.starquant.core.constant.ProductClass;
import lombok.Builder;

@Builder(toBuilder = true)
public record Position(
    long updateTimestamp,                     // 更新时间
    GatewayChannel gatewayChannel,            // 网关渠道
    String gatewayId,                         // 网关id

    String quoteSymbol,                       // 行情合约代码
    String tradingSymbol,                     // 交易合约代码
    Exchange exchange,                        // 交易所
    ProductClass productClass,                // 产品类型
    String currency,                          // 币种

    PositionDirection positionDirection,      // 仓位方向
    double position,                          // 持仓数量
    double frozen,                            // 冻结数量
    double ydPosition,                        // 昨持仓数量
    double ydFrozen,                          // 昨仓冻结数量
    double tdPosition,                        // 今持仓数量
    double tdFrozen,                          // 今仓冻结数量
    double openCost,                          // 开仓成本
    double positionCost,                      // 持仓成本
    double settlementPrice,                   // 本次结算价
    double positionProfit,                    // 持仓盈亏
    double positionProfitRatio,               // 持仓盈亏比例
    double useMargin,                         // 占用保证金
    double exchangeMargin,                    // 交易所保证金
    double openPrice,                         // 开仓均价
    double openPriceDiff,                     // 开仓均价浮动盈亏

    Tick lastTick
) implements Instrument {

    public String id() {
        return unifiedSymbol() + "@" + gatewayId + "@" + positionDirection;
    }
}
