package com.starquant.core.indicator.helper;

import com.starquant.core.Indicator;
import com.starquant.core.model.Bar;

public class HeikinashiIndicator extends ValueIndicator {

    private final Indicator close;
    private final Indicator high;
    private final Indicator low;

    public HeikinashiIndicator(int length) {
        super(length);
        this.close = new ValueIndicator(length);
        this.high = new ValueIndicator(length);
        this.low = new ValueIndicator(length);
    }

    @Override
    public void onBar(Bar bar) {
        double c = (bar.openPrice() + bar.highPrice() + bar.lowPrice() + bar.closePrice()) / 4;
        this.close.calculate(c);

        double value, pre = value();
        if (Double.isNaN(pre)) {
            value = bar.openPrice();
        } else {
            value = (pre + this.close.value(1)) / 2;
        }

        double h = Math.max(Math.max(c, value), bar.highPrice());
        this.high.calculate(h);

        double l = Math.min(Math.min(c, value), bar.lowPrice());
        this.low.calculate(l);

        calculate(value);
    }

    public Indicator open() {
        return this;
    }

    public Indicator close() {
        return close;
    }

    public Indicator high() {
        return high;
    }

    public Indicator low() {
        return low;
    }
}
