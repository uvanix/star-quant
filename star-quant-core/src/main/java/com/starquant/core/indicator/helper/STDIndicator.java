package com.starquant.core.indicator.helper;

public class STDIndicator extends ValueIndicator {

    private int count = 0;
    private double mean = 0;
    private double sumSqDiff = 0;

    public STDIndicator(int length) {
        super(length);
    }

    @Override
    public double doCalculate(double value) {
        count++;
        double delta = value - mean;
        mean += delta / count;
        sumSqDiff += delta * (value - mean);
        if (count > 1) {
            return Math.sqrt(sumSqDiff / (count - 1));
        }
        return Double.NaN;
    }
}
