package com.starquant.core.indicator;

import com.starquant.core.Indicator;
import com.starquant.core.model.Bar;

public abstract class AbstractIndicator implements Indicator {

    protected final int length;
    protected final ValueType valueType;
    protected final DoubleRingArray history;
    protected int barIndex = -1;

    protected AbstractIndicator(int length, ValueType valueType) {
        this.length = length;
        this.valueType = valueType;
        this.history = new DoubleRingArray(length);
    }

    protected AbstractIndicator(int length) {
        this(length, ValueType.CLOSE);
    }

    @Override
    public int length() {
        return length;
    }

    @Override
    public double[] values() {
        return history.values();
    }

    @Override
    public double avg() {
        return history.avg();
    }

    @Override
    public double max() {
        return history.max();
    }

    @Override
    public double min() {
        return history.min();
    }

    @Override
    public double value(int history) {
        return this.history.value(history);
    }

    @Override
    public boolean isReady() {
        return history.isFull();
    }

    @Override
    public void onBar(Bar bar) {
        calculate(valueType.resolve(bar));
    }

    @Override
    public double calculate(double value) {
        barIndex++;
        double val = doCalculate(value);
        if (!Double.isNaN(val)) {
            history.add(val);
        }
        return val;
    }

    protected abstract double doCalculate(double value);
}
