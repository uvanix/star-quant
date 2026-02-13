package com.starquant.core.model;

import com.starquant.core.IQuote;
import com.starquant.core.Instrument;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

@Builder(toBuilder = true)
public record Tick(
    String gatewayId,
    GatewayChannel gatewayChannel,

    String quoteSymbol,            // 报价合约
    String tradingSymbol,          // 交易合约
    Exchange exchange,             // 交易所
    ProductClass productClass,     // 产品类型
    String currency,               // 币种

    long systemTimestamp,          // 服务器接收时间
    long actionTimestamp,          // 行情归属时间戳
    LocalTime actionTime,          // 行情归属时间
    LocalDate actionDay,           // 行情归属日
    LocalDate tradingDay,          // 交易日
    LocalDate lastTradeDate,       // 最后交易日
    LocalDateTime openDate,        // 上市日

    double priceTick,              // 价格跳动
    double lastPrice,              // 最新价
    double upperLimit,             // 涨停价
    double lowerLimit,             // 跌停价
    double settlePrice,            // 结算价
    double avgPrice,               // 均价

    double volume,                 // 当天成交总量
    double volumeDelta,            // 成交量变化/现手
    double turnover,               // 当天成交总额
    double turnoverDelta,          // 当天成交总额变化
    double openInterest,           // 总持仓量
    double openInterestDelta,      // 持仓量变化/增仓

    double preOpenInterest,        // 昨持仓
    double preClosePrice,          // 昨收盘价
    double preSettlePrice,         // 昨结算价

    List<Double> bidPrice,         // 买价
    List<Double> askPrice,         // 卖价
    List<Number> bidVolume,        // 买量
    List<Number> askVolume         // 卖量
) implements Instrument, IQuote {
}
