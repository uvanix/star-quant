package com.starquant.core.indicator.volatility;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.ClosePriceIndicator;
import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.indicator.ma.EMAIndicator;

public class RangeFilterIndicator extends AbstractIndicator {

    private final double mult;
    private final Indicator src;
    private final Indicator avRange;
    private final Indicator smoothRng;
    private final Indicator upward;
    private final Indicator downward;

    public RangeFilterIndicator(int length, double mult) {
        super(length);
        this.mult = mult;
        this.src = new ClosePriceIndicator(length);
        this.avRange = new EMAIndicator(length);
        this.smoothRng = new EMAIndicator(length * 2 - 1);
        this.upward = new ValueIndicator(length);
        this.downward = new ValueIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double srcVal = src.calculate(value);
        double range = Math.abs(srcVal - src.value(1));
        double avRange = this.avRange.calculate(range);
        double _smoothRng = this.smoothRng.calculate(avRange) * mult;
        double diffRng = srcVal - _smoothRng;
        double sumRng = srcVal + _smoothRng;

        double preValue = value(1);
        double val, preVal = Double.isNaN(preValue) ? 0 : preValue;
        if (srcVal > preVal) {
            val = Math.max(diffRng, preVal);
        } else {
            val = Math.min(sumRng, preVal);
        }
        if (val > preValue) {
            double preUp = upward.value(1, 0);
            upward.calculate(preUp + 1);
            downward.calculate(0);
        } else if (val < preValue) {
            upward.calculate(0);
            double preDown = downward.value(1, 0);
            downward.calculate(preDown + 1);
        } else {
            double preUp = upward.value(1, 0);
            upward.calculate(preUp);
            double preDown = downward.value(1, 0);
            downward.calculate(preDown);
        }
        return val;
    }

    public double rng() {
        return smoothRng.value() * mult;
    }

    public double hBand() {
        return value() + rng();
    }

    public double lLand() {
        return value() - rng();
    }

    public double upward() {
        return upward.value();
    }

    public double downward() {
        return downward.value();
    }
}
