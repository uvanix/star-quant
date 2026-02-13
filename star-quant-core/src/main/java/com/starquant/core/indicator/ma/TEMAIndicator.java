package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;

public class TEMAIndicator extends AbstractIndicator {

    private final Indicator ema1;
    private final Indicator ema2;
    private final Indicator ema3;

    public TEMAIndicator(int length) {
        super(length);
        this.ema1 = new EMAIndicator(length);
        this.ema2 = new EMAIndicator(length);
        this.ema3 = new EMAIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double ema1Val = ema1.calculate(value);
        double ema2Val = ema2.calculate(ema1Val);
        double ema3Val = ema3.calculate(ema2Val);
        return 3 * (ema1Val - ema2Val) + ema3Val;
    }
}
