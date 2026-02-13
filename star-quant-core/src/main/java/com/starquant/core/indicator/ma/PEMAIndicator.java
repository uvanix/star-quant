package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;

public class PEMAIndicator extends AbstractIndicator {

    private final Indicator ema1;
    private final Indicator ema2;
    private final Indicator ema3;
    private final Indicator ema4;
    private final Indicator ema5;
    private final Indicator ema6;
    private final Indicator ema7;
    private final Indicator ema8;

    public PEMAIndicator(int length) {
        super(length);
        this.ema1 = new EMAIndicator(length);
        this.ema2 = new EMAIndicator(length);
        this.ema3 = new EMAIndicator(length);
        this.ema4 = new EMAIndicator(length);
        this.ema5 = new EMAIndicator(length);
        this.ema6 = new EMAIndicator(length);
        this.ema7 = new EMAIndicator(length);
        this.ema8 = new EMAIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double ema1 = this.ema1.calculate(value);
        double ema2 = this.ema2.calculate(ema1);
        double ema3 = this.ema3.calculate(ema2);
        double ema4 = this.ema4.calculate(ema3);
        double ema5 = this.ema5.calculate(ema4);
        double ema6 = this.ema6.calculate(ema5);
        double ema7 = this.ema7.calculate(ema6);
        double ema8 = this.ema8.calculate(ema7);
        return 8 * ema1 - 28 * ema2 + 56 * ema3 - 70 * ema4 + 56 * ema5 - 28 * ema6 + 8 * ema7 - ema8;
    }
}
