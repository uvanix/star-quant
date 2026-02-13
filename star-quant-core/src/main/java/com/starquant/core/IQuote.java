package com.starquant.core;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

public interface IQuote extends Comparable<IQuote> {

    String quoteSymbol();

    String tradingSymbol();

    long actionTimestamp();

    LocalTime actionTime();

    LocalDate actionDay();

    LocalDate tradingDay();

    double priceTick();

    double lastPrice();

    double upperLimit();

    double lowerLimit();

    List<Double> bidPrice();

    List<Double> askPrice();

    List<Number> bidVolume();

    List<Number> askVolume();

    default LocalDateTime actionDateTime() {
        return LocalDateTime.of(actionDay(), actionTime());
    }

    @Override
    default int compareTo(IQuote o) {
        return Long.compare(actionTimestamp(), o.actionTimestamp());
    }

    default int pricePrecision() {
        assert priceTick() > 0;
        for (int i = 0; i < 10; i++) {
            if (priceTick() * Math.pow(10, i) >= 1) {
                return i;
            }
        }
        throw new IllegalArgumentException("价格精度最多为小数点后九位");
    }
}
