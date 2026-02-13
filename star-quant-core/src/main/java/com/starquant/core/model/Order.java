package com.starquant.core.model;

import com.starquant.core.Instrument;
import com.starquant.core.constant.*;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.Map;
import java.util.Objects;

@Builder(toBuilder = true)
public record Order(
    GatewayChannel gatewayChannel,              // 网关渠道
    String gatewayId,                           // 网关id
    String userId,                              // 账户id
    String orderId,                             // 订单id(自定义)
    String orderRef,                            // 报单引用(提交到柜台)
    String orderSysId,                          // 报单编号(交易所返回)
    String openOrderRef,                        // 开仓报单引用

    String quoteSymbol,                         // 行情合约代码
    String tradingSymbol,                       // 交易合约代码
    Exchange exchange,                          // 交易所
    ProductClass productClass,                  // 产品类型
    String currency,                            // 币种

    OrderPriceType orderPriceType,              // 订单价格类型
    Direction direction,                        // 合约买卖方向
    OffsetFlag offsetFlag,                      // 开平标识
    HedgeFlag hedgeFlag,                        // 投机套保标识
    VolumeCondition volumeCondition,            // 成交量条件
    ContingentCondition contingentCondition,    // 触发条件
    TimeCondition timeCondition,                // 订单时效
    ForceCloseReason forceCloseReason,          // 强平原因
    String gtdDate,                             // GTD日期
    String sideEffectType,                      // 自动借款

    double strategyPrice,                       // 策略价格
    double price,                               // 下单价格
    double tradedPrice,                         // 成交价格
    double volume,                              // 下单数量
    double minVolume,                           // 最小成交量
    double tradedVolume,                        // 已成交数量
    double volumeTotal,                         // 剩余数量

    double stopPrice,                           // 止损价格
    double stopTick,                            // 止损跳动
    double profitPrice,                         // 止盈价格
    double profitTick,                          // 止盈跳动

    double trailPrice,                          // 追踪价格(换月追踪最初价格)
    double trailActiveTick,                     // 追踪止损激活跳动
    double trailActivePrice,                    // 追踪止损激活价格
    double trailOffsetTick,                     // 追踪止损偏移跳动
    double trailMovePrice,                      // 追踪止损激活移动价格(激活后计算回调)

    LocalDate tradingDay,                       // 交易日
    LocalDate orderDate,                        // 下单日
    LocalTime orderTime,                        // 下单时间
    LocalDate tradeDate,                        // 成交日
    LocalTime tradeTime,                        // 成交时间
    LocalTime cancelTime,                       // 撤销时间
    long tickTimestamp,                         // Tick时间戳
    long tradeTimestamp,                        // 成交时间戳
    long cancelTimestamp,                       // 撤销时间戳
    long tickSystemTimestamp,                   // Tick系统时间戳
    long submitSystemTimestamp,                 // 报单系统时间戳
    long updateSystemTimestamp,                 // 更新系统时间戳
    long actionTimestamp,                       // K线归属时间戳

    OrderStatus orderStatus,                    // 订单状态
    String orderStatusMsg,                      // 订单状态信息
    String remark,                              // 备注

    double maxProfit,                           // 最大利润
    double maxLoss,                             // 最大亏损

    Map<String, Trade> trades                   // 成交记录
) implements Instrument {

    public boolean isOpen() {
        return offsetFlag.isOpen();
    }

    public boolean isClose() {
        return offsetFlag.isClose();
    }

    public boolean finalTraded() {
        if (OrderStatus.OS_AllTraded == orderStatus) {
            return true;
        }
        return OrderStatus.OS_Canceled == orderStatus && tradedVolume > 0;
    }

    public boolean allCanceled() {
        if (OrderStatus.OS_Rejected == orderStatus) {
            return true;
        }
        return OrderStatus.OS_Canceled == orderStatus && tradedVolume == 0;
    }

    public Order update(Order order) {
        if (this == order || orderStatus.done()) {
            return this;
        }
        OrderBuilder builder = this.toBuilder();
        if (Objects.nonNull(order.orderRef)) {
            builder.orderRef(order.orderRef);
        }
        if (Objects.nonNull(order.orderSysId)) {
            builder.orderSysId(order.orderSysId);
        }
        if (Objects.nonNull(order.forceCloseReason)) {
            builder.forceCloseReason(order.forceCloseReason);
        }
        if (order.tradedPrice > 0) {
            builder.tradedPrice(order.tradedPrice);
        }
        if (order.tradedVolume > 0) {
            builder.tradedVolume(order.tradedVolume);
        }
        if (order.volumeTotal > 0) {
            builder.volumeTotal(order.volumeTotal);
        }
        // TODO
        return builder.build();
    }
}
