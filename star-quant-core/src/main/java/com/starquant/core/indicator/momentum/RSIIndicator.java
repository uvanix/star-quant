package com.starquant.core.indicator.momentum;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.ClosePriceIndicator;
import com.starquant.core.indicator.ma.RMAIndicator;

public class RSIIndicator extends AbstractIndicator {

    private final Indicator src;
    private final Indicator numerator;
    private final Indicator denominator;

    public RSIIndicator(int length) {
        super(length);
        this.src = new ClosePriceIndicator(length);
        this.numerator = new RMAIndicator(length);
        this.denominator = new RMAIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double s = src.calculate(value);
        double u = Math.max(s - src.value(1), 0);
        double d = Math.max(src.value(1) - s, 0);
        double rs = numerator.calculate(u) / denominator.calculate(d);
        return 100 - 100 / (1 + rs);
    }
}
