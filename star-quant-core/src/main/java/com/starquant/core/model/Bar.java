package com.starquant.core.model;

import com.starquant.core.IQuote;
import com.starquant.core.Instrument;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import lombok.Builder;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Builder(toBuilder = true)
public record Bar(
    long mergeTimestamp,           // K线合成时间戳
    long actionTimestamp,          // K线归属时间戳
    LocalTime actionTime,          // K线归属时间
    LocalDate actionDay,           // K线归属日

    double openPrice,              // 开盘价
    double highPrice,              // 最高价
    double lowPrice,               // 最低价
    double closePrice,             // 收盘价

    double volume,                 // 当天成交总量
    double turnover,               // 当天成交总额
    double openInterest,           // 总持仓量
    double volumeDelta,            // K线成交量/现手
    double turnoverDelta,          // K线成交总额变化
    double openInterestDelta,      // K线持仓量变化/增仓

    Tick lastTick                  // 最新行情
) implements Instrument, IQuote {

    @Override
    public String quoteSymbol() {
        return lastTick.quoteSymbol();
    }

    @Override
    public String tradingSymbol() {
        return lastTick.tradingSymbol();
    }

    @Override
    public Exchange exchange() {
        return lastTick.exchange();
    }

    @Override
    public ProductClass productClass() {
        return lastTick.productClass();
    }

    @Override
    public String currency() {
        return lastTick.currency();
    }

    @Override
    public GatewayChannel gatewayChannel() {
        return lastTick.gatewayChannel();
    }

    @Override
    public LocalDate tradingDay() {
        return lastTick.tradingDay();
    }

    @Override
    public double priceTick() {
        return lastTick.priceTick();
    }

    @Override
    public double lastPrice() {
        return lastTick.lastPrice();
    }

    @Override
    public double upperLimit() {
        return lastTick.upperLimit();
    }

    @Override
    public double lowerLimit() {
        return lastTick.lowerLimit();
    }

    @Override
    public List<Double> bidPrice() {
        return lastTick.bidPrice();
    }

    @Override
    public List<Double> askPrice() {
        return lastTick.askPrice();
    }

    @Override
    public List<Number> bidVolume() {
        return lastTick.bidVolume();
    }

    @Override
    public List<Number> askVolume() {
        return lastTick.askVolume();
    }
}
