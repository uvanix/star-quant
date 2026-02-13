package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;

public class SMMAIndicator extends AbstractIndicator {

    private final Indicator wma;
    private final Indicator sma;

    public SMMAIndicator(int length) {
        super(length);
        this.wma = new WMAIndicator(length);
        this.sma = new SMAIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        this.wma.calculate(value);
        double wma1 = this.wma.value(1);
        if (Double.isNaN(wma1)) {
            return this.sma.calculate(value);
        } else {
            return (wma1 * (length - 1) + value) / length;
        }
    }
}
