package com.starquant.core.indicator.helper;

import com.starquant.core.indicator.ValueType;

public class OpenPriceIndicator extends ValueIndicator {

    public OpenPriceIndicator(int length) {
        super(length, ValueType.OPEN);
    }
}
