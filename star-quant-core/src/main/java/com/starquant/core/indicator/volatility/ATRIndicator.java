package com.starquant.core.indicator.volatility;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.indicator.ma.RMAIndicator;
import com.starquant.core.model.Bar;

public class ATRIndicator extends ValueIndicator {

    private final Indicator tr;
    private final Indicator rma;

    public ATRIndicator(int length) {
        super(length);
        this.tr = new TRIndicator(length);
        this.rma = new RMAIndicator(length);
    }

    @Override
    public void onBar(Bar bar) {
        this.tr.onBar(bar);
        double atr = this.rma.calculate(tr.value());
        calculate(atr);
    }
}
