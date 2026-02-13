package com.starquant.core.indicator.ma;

public class RMAIndicator extends MAIndicator {

    public RMAIndicator(int length) {
        super(length, 1.0 / length);
    }
}
