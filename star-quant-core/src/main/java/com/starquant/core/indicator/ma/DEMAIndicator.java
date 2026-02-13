package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;

public class DEMAIndicator extends AbstractIndicator {

    private final Indicator ema1;
    private final Indicator ema2;

    public DEMAIndicator(int length) {
        super(length);
        this.ema1 = new EMAIndicator(length);
        this.ema2 = new EMAIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double ema1Val = ema1.calculate(value);
        double ema2Val = ema2.calculate(ema1Val);
        return 2 * ema1Val - ema2Val;
    }
}
