package com.starquant.core.indicator.helper;

import com.starquant.core.indicator.ValueType;

public class HighPriceIndicator extends ValueIndicator {

    public HighPriceIndicator(int length) {
        super(length, ValueType.HIGH);
    }
}
