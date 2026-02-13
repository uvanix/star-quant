package com.starquant.core.indicator.volatility;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.STDIndicator;
import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.indicator.ma.SMAIndicator;

public class BOLLIndicator extends AbstractIndicator {

    private final Indicator mid;
    private final Indicator std;
    private final Indicator upper;
    private final Indicator lower;
    private final double multipler;

    public BOLLIndicator(int length, double multipler) {
        super(length);
        this.mid = new SMAIndicator(length);
        this.std = new STDIndicator(length);
        this.upper = new ValueIndicator(length);
        this.lower = new ValueIndicator(length);
        this.multipler = multipler;
    }

    public BOLLIndicator(int length) {
        this(length, 2);
    }

    @Override
    public double doCalculate(double value) {
        double mid = this.mid.calculate(value);
        double std = this.std.calculate(value);

        double upper = mid + multipler * std;
        this.upper.calculate(upper);
        double lower = mid - multipler * std;
        this.lower.calculate(lower);

        return std;
    }

    public Indicator mid() {
        return mid;
    }

    public Indicator upper() {
        return upper;
    }

    public Indicator lower() {
        return lower;
    }
}
