package com.starquant.core.indicator.momentum;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.ClosePriceIndicator;

public class ROCIndicator extends AbstractIndicator {

    private final Indicator src;

    public ROCIndicator(int length) {
        super(length);
        this.src = new ClosePriceIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double s = src.calculate(value);
        double p = src.value(length - 1);
        return 100 * (s - p) / p;
    }
}
