package com.starquant.core.indicator.helper;

import com.starquant.core.indicator.ValueType;

public class ClosePriceIndicator extends ValueIndicator {

    public ClosePriceIndicator(int length) {
        super(length, ValueType.CLOSE);
    }
}
