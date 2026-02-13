package com.starquant.core.indicator.ma;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.AbstractIndicator;

public class T3MAIndicator extends AbstractIndicator {

    private final double c1;
    private final double c2;
    private final double c3;
    private final double c4;
    private final Indicator ema1;
    private final Indicator ema2;
    private final Indicator ema3;
    private final Indicator ema4;
    private final Indicator ema5;
    private final Indicator ema6;

    public T3MAIndicator(int length, double alpha) {
        super(length);
        double alphaSquare = Math.pow(alpha, 2);
        double cubeSquare = Math.pow(alpha, 3);
        this.c1 = -cubeSquare;
        this.c2 = 3 * alphaSquare + 3 * cubeSquare;
        this.c3 = -6 * alphaSquare - 3 * alpha - 3 * cubeSquare;
        this.c4 = 1 + 3 * alpha + cubeSquare + 3 * alphaSquare;
        this.ema1 = new EMAIndicator(length);
        this.ema2 = new EMAIndicator(length);
        this.ema3 = new EMAIndicator(length);
        this.ema4 = new EMAIndicator(length);
        this.ema5 = new EMAIndicator(length);
        this.ema6 = new EMAIndicator(length);
    }

    @Override
    public double doCalculate(double value) {
        double ema1 = this.ema1.calculate(value);
        double ema2 = this.ema2.calculate(ema1);
        double ema3 = this.ema3.calculate(ema2);
        double ema4 = this.ema4.calculate(ema3);
        double ema5 = this.ema5.calculate(ema4);
        double ema6 = this.ema6.calculate(ema5);
        return c1 * ema6 + c2 * ema5 + c3 * ema4 + c4 * ema3;
    }
}
