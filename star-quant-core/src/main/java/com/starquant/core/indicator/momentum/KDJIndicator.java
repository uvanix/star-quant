package com.starquant.core.indicator.momentum;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.indicator.ma.SMAIndicator;
import com.starquant.core.model.Bar;

public class KDJIndicator extends ValueIndicator {

    private final Indicator rsv;
    private final Indicator k;
    private final Indicator d;

    public KDJIndicator(int length) {
        super(length);
        this.rsv = new RSVIndicator(length);
        this.k = new SMAIndicator(length);
        this.d = new SMAIndicator(length);
    }

    @Override
    public void onBar(Bar bar) {
        this.rsv.onBar(bar);

        double k = 2 / 3d * this.k.value(1, 50) + 1 / 3d * this.rsv.value();
        this.k.calculate(k);

        double d = 2 / 3d * this.d.value(1, 50) + 1 / 3d * k;
        this.d.calculate(d);

        double j = 3 * k - 2 * d;
        calculate(j);
    }

    public Indicator k() {
        return k;
    }

    public Indicator d() {
        return d;
    }

    public Indicator j() {
        return this;
    }
}
