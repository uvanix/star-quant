package com.starquant.core.util;

import com.starquant.core.BarAware;
import com.starquant.core.TickAware;
import com.starquant.core.constant.PeriodUnit;
import com.starquant.core.model.Bar;
import com.starquant.core.model.Tick;

import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.function.Consumer;

public class BarGenerator implements TickAware, BarAware {

    private final int barPeriod;
    private final PeriodUnit barUnit;
    private final Consumer<Bar> barConsumer;

    private long barStartTimestamp;
    private double openPrice;
    private double highPrice;
    private double lowPrice;
    private double closePrice;
    private double volume;
    private double turnover;
    private double openInterest;
    private double volumeDelta;
    private double turnoverDelta;
    private double openInterestDelta;

    public BarGenerator(int barPeriod, PeriodUnit barUnit, Consumer<Bar> barConsumer) {
        this.barPeriod = barPeriod;
        this.barUnit = barUnit;
        this.barConsumer = barConsumer;
    }

    @Override
    public synchronized void onTick(Tick tick) {
        long barStart = DateTimeUtil.calBarStart(
            tick.actionTimestamp(),
            barPeriod,
            barUnit.unit,
            tick.openDate()
        );
        if (barStartTimestamp == 0 || barStartTimestamp < barStart) {
            if (barStartTimestamp > 0) {
                LocalDateTime barTime = Instant.ofEpochMilli(barStartTimestamp)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDateTime();
                this.onBar(Bar.builder()
                    .mergeTimestamp(tick.actionTimestamp())
                    .actionTimestamp(barStartTimestamp)
                    .actionTime(barTime.toLocalTime())
                    .actionDay(barTime.toLocalDate())
                    .openPrice(openPrice)
                    .highPrice(highPrice)
                    .lowPrice(lowPrice)
                    .closePrice(closePrice)
                    .volume(volume)
                    .turnover(turnover)
                    .openInterest(openInterest)
                    .volumeDelta(volumeDelta)
                    .turnoverDelta(turnoverDelta)
                    .openInterestDelta(openInterestDelta)
                    .lastTick(tick)
                    .build()
                );
            }
            barStartTimestamp = barStart;
            openPrice = tick.lastPrice();
            highPrice = tick.lastPrice();
            lowPrice = tick.lastPrice();
            closePrice = tick.lastPrice();
            volume = tick.volume();
            turnover = tick.turnover();
            openInterest = tick.openInterest();
            volumeDelta = tick.volumeDelta();
            turnoverDelta = tick.turnoverDelta();
            openInterestDelta = tick.openInterestDelta();
        } else {
            highPrice = Math.max(highPrice, tick.lastPrice());
            lowPrice = Math.min(lowPrice, tick.lastPrice());
            closePrice = tick.lastPrice();
            volume = tick.volume();
            turnover = tick.turnover();
            openInterest = tick.openInterest();
            volumeDelta += tick.volumeDelta();
            turnoverDelta += tick.turnoverDelta();
            openInterestDelta += tick.openInterestDelta();
        }
    }

    @Override
    public void onBar(Bar bar) {
        barConsumer.accept(bar);
    }
}
