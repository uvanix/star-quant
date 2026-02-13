package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;

public class HMAIndicator extends AbstractIndicator {

    private final Indicator wma1;
    private final Indicator wma2;
    private final Indicator wma3;

    public HMAIndicator(int length) {
        super(length);
        this.wma1 = new WMAIndicator(length);
        this.wma2 = new WMAIndicator(length / 2);
        this.wma3 = new WMAIndicator((int) (Math.round(Math.sqrt(length))));
    }

    @Override
    public double doCalculate(double value) {
        double wma1 = this.wma1.calculate(value);
        double wma2 = this.wma2.calculate(value);
        double val = 2 * wma2 - wma1;
        return this.wma3.calculate(val);
    }
}
