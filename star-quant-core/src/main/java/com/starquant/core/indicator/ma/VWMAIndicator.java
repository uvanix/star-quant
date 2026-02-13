package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.ValueType;
import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.model.Bar;

public class VWMAIndicator extends AbstractIndicator {

    private final Indicator vol;
    private final Indicator sma1;
    private final Indicator sma2;

    public VWMAIndicator(int length) {
        super(length);
        this.vol = new ValueIndicator(length, ValueType.VOL_DELTA);
        this.sma1 = new SMAIndicator(length);
        this.sma2 = new SMAIndicator(length);
    }

    @Override
    public void onBar(Bar bar) {
        this.vol.onBar(bar);
        super.onBar(bar);
    }

    @Override
    public double doCalculate(double value) {
        double vol = this.vol.value();
        double sma1 = this.sma1.calculate(value * vol);
        double sma2 = this.sma2.calculate(vol);
        return sma1 / sma2;
    }
}
