package com.starquant.core.indicator.ma;

import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.DoubleRingArray;

public abstract class MAIndicator extends AbstractIndicator {

    public final DoubleRingArray sample;
    public final double factor;

    public MAIndicator(int length, double factor) {
        super(length);
        this.sample = new DoubleRingArray(length);
        this.factor = factor;
    }

    public MAIndicator(int length) {
        this(length, Double.NaN);
    }

    @Override
    public double doCalculate(double value) {
        if (Double.isNaN(factor)) {
            sample.add(value);
            return sample.avg();
        }
        double pre = value();
        if (Double.isNaN(pre)) {
            sample.add(value);
            return sample.avg();
        }
        return value * factor + (1 - factor) * pre;
    }
}
