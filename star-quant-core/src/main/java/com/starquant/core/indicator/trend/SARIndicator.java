package com.starquant.core.indicator.trend;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.ClosePriceIndicator;
import com.starquant.core.indicator.helper.HighPriceIndicator;
import com.starquant.core.indicator.helper.LowPriceIndicator;

public class SARIndicator extends AbstractIndicator {

    private final Indicator close;
    private final Indicator high;
    private final Indicator low;
    private final double start;
    private final double inc;
    private final double max;

    private double result = Double.NaN;
    private double maxMin = Double.NaN;
    private double acceleration = Double.NaN;
    private boolean isBelow;

    public SARIndicator(int length, double start, double inc, double max) {
        super(length);
        this.close = new ClosePriceIndicator(length);
        this.high = new HighPriceIndicator(length);
        this.low = new LowPriceIndicator(length);
        this.start = start;
        this.inc = inc;
        this.max = max;
    }

    @Override
    public double doCalculate(double value) {
        this.close.calculate(value);
        this.high.calculate(value);
        this.low.calculate(value);

        boolean isFirstTrendBar = false;
        if (barIndex == 1) {
            if (close.value() > close.value(1)) {
                isBelow = true;
                maxMin = high.value();
                result = low.value(1);
            } else {
                isBelow = false;
                maxMin = low.value();
                result = high.value(1);
            }
            isFirstTrendBar = true;
            acceleration = start;
        }
        result = result + acceleration * (maxMin - result);
        if (isBelow) {
            if (result > low.value()) {
                isFirstTrendBar = true;
                isBelow = false;
                result = Math.max(high.value(), maxMin);
                maxMin = low.value();
                acceleration = start;
            }
        } else {
            if (result < high.value()) {
                isFirstTrendBar = true;
                isBelow = true;
                result = Math.min(low.value(), maxMin);
                maxMin = high.value();
                acceleration = start;
            }
        }
        if (!isFirstTrendBar) {
            if (isBelow) {
                if (high.value() > maxMin) {
                    maxMin = high.value();
                    acceleration = Math.min(acceleration + inc, max);
                }
            } else {
                if (low.value() < maxMin) {
                    maxMin = low.value();
                    acceleration = Math.min(acceleration + inc, max);
                }
            }
        }
        if (isBelow) {
            result = Math.min(result, low.value(1));
            if (barIndex > 1) {
                result = Math.min(result, low.value(2));
            }
        } else {
            result = Math.max(result, high.value(1));
            if (barIndex > 1) {
                result = Math.max(result, high.value(2));
            }
        }
        return result;
    }
}
