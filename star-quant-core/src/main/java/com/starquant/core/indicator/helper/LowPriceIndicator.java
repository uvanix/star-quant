package com.starquant.core.indicator.helper;

import com.starquant.core.indicator.ValueType;

public class LowPriceIndicator extends ValueIndicator {

    public LowPriceIndicator(int length) {
        super(length, ValueType.LOW);
    }
}
