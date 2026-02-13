package com.starquant.core.indicator.momentum;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.HighPriceIndicator;
import com.starquant.core.indicator.helper.LowPriceIndicator;
import com.starquant.core.model.Bar;

public class RSVIndicator extends AbstractIndicator {

    private final Indicator high;
    private final Indicator low;

    public RSVIndicator(int length) {
        super(length);
        this.high = new HighPriceIndicator(length);
        this.low = new LowPriceIndicator(length);
    }

    @Override
    public void onBar(Bar bar) {
        this.high.onBar(bar);
        this.low.onBar(bar);
        calculate(bar.closePrice());
    }

    @Override
    public double doCalculate(double value) {
        double hlv = high.max() - low.min();
        if (hlv == 0) {
            return Double.NaN;
        }
        return (value - low.min()) / hlv * 100;
    }
}
