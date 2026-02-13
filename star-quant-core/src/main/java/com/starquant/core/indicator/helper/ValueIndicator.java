package com.starquant.core.indicator.helper;

import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.ValueType;

public class ValueIndicator extends AbstractIndicator {

    public ValueIndicator(int length, ValueType valueType) {
        super(length, valueType);
    }

    public ValueIndicator(int length) {
        super(length);
    }

    @Override
    public double doCalculate(double value) {
        return value;
    }
}
