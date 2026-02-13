package com.starquant.core.indicator.trend;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;
import com.starquant.core.indicator.helper.ValueIndicator;
import com.starquant.core.indicator.ma.EMAIndicator;

public class MACDIndicator extends AbstractIndicator {

    private final Indicator shortLine;
    private final Indicator longLine;
    private final Indicator difLine;
    private final Indicator deaLine;

    public MACDIndicator(int shortBarCount, int longBarCount, int signalBarCount) {
        super(signalBarCount);
        this.shortLine = new EMAIndicator(shortBarCount);
        this.longLine = new EMAIndicator(longBarCount);
        this.difLine = new ValueIndicator(signalBarCount);
        this.deaLine = new EMAIndicator(signalBarCount);
    }

    @Override
    public double doCalculate(double value) {
        double sl = this.shortLine.calculate(value);
        double ll = this.longLine.calculate(value);
        double dif = this.difLine.calculate(sl - ll);
        double dea = this.deaLine.calculate(dif);
        return dif - dea;
    }

    public Indicator difLine() {
        return difLine;
    }

    public Indicator deaLine() {
        return deaLine;
    }
}
