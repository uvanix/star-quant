package com.starquant.core.indicator.ma;

import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.DoubleRingArray;

public class LinRegIndicator extends AbstractIndicator {

    private final int offset;
    private final DoubleRingArray sample;

    public LinRegIndicator(int length, int offset) {
        super(length);
        this.offset = offset;
        this.sample = new DoubleRingArray(length);
    }

    public LinRegIndicator(int length) {
        this(length, 0);
    }

    @Override
    public double doCalculate(double value) {
        this.sample.add(value);

        double sumX = 0, sumY = 0;
        for (int i = 0; i < length; i++) {
            sumX += i;
            sumY += sample.value(i);
        }
        double meanX = sumX / length;
        double meanY = sumY / length;

        double numerator = 0, denominator = 0;
        for (int i = 0; i < length; i++) {
            numerator += (i - meanX) * (sample.value(i) - meanY);
            denominator += (i - meanX) * (i - meanX);
        }

        double slope = numerator / denominator;
        double intercept = meanY - slope * meanX;

        return intercept + slope * (length - 1 - offset);
    }
}
