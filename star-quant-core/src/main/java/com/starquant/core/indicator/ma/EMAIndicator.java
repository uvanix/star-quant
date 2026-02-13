package com.starquant.core.indicator.ma;

public class EMAIndicator extends MAIndicator {

    public EMAIndicator(int length) {
        super(length, 2.0 / (length + 1));
    }
}
