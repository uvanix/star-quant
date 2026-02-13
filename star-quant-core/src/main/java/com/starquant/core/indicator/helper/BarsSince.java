package com.starquant.core.indicator.helper;

import com.starquant.core.indicator.AbstractIndicator;

public class BarsSince extends AbstractIndicator {

    private int lastTrueIndex = -1;

    public BarsSince() {
        super(2);
    }

    @Override
    public double doCalculate(double value) {
        if (Double.isNaN(value)) {
            lastTrueIndex = barIndex;
            return 0;
        }
        return lastTrueIndex < 0 ? Double.NaN : barIndex - lastTrueIndex;
    }
}
