package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.ClosePriceIndicator;

public class WMAIndicator extends AbstractIndicator {

    private final Indicator src;

    public WMAIndicator(int length) {
        super(length);
        this.src = new ClosePriceIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        this.src.calculate(value);
        double weight, norm = 0, sum = 0;
        for (int i = 0; i < length; i++) {
            weight = (length - i) * length;
            norm += weight;
            sum += this.src.value(i) * weight;
        }
        return sum / norm;
    }
}
