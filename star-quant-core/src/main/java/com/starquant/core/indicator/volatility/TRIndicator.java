package com.starquant.core.indicator.volatility;

import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.model.Bar;

public class TRIndicator extends ValueIndicator {

    private double close;

    public TRIndicator(int length) {
        super(length);
    }

    @Override
    public void onBar(Bar bar) {
        double difHighLow = bar.highPrice() - bar.lowPrice();
        double difHighClose = Math.abs(bar.highPrice() - close);
        double difLowClose = Math.abs(bar.lowPrice() - close);
        double val = Math.max(difHighLow, Math.max(difHighClose, difLowClose));
        this.close = bar.closePrice();
        calculate(val);
    }
}
