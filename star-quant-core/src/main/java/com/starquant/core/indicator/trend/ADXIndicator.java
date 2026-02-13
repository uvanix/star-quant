package com.starquant.core.indicator.trend;

import com.starquant.core.indicator.ma.MAIndicator;
import com.starquant.core.model.Bar;

public class ADXIndicator extends MAIndicator {

    private double close;
    private double high;
    private double low;
    private double str;
    private double sdmp;
    private double sdmm;

    public ADXIndicator(int length) {
        super(length);
    }

    @Override
    public void onBar(Bar bar) {
        this.str(bar);
        this.sdm(bar, true);
        this.sdm(bar, false);
        this.close = bar.closePrice();
        this.high = bar.highPrice();
        this.low = bar.lowPrice();

        double dip = dip(), dim = dim();
        double dx = Math.abs(dip - dim) / (dip + dim) * 100;
        calculate(dx);
    }

    public double dip() {
        return sdmp / str * 100;
    }

    public double dim() {
        return sdmm / str * 100;
    }

    private void str(Bar bar) {
        double tr = tr(bar);
        double pre = str;
        str = pre - pre / length() + tr;
    }

    private double tr(Bar bar) {
        double difHighLow = bar.highPrice() - bar.lowPrice();
        double difHighClose = Math.abs(bar.highPrice() - close);
        double difLowClose = Math.abs(bar.lowPrice() - close);
        return Math.max(difHighLow, Math.max(difHighClose, difLowClose));
    }

    private void sdm(Bar bar, boolean plus) {
        double dm = dm(bar, plus);
        double pre = plus ? sdmp : sdmm;
        double val = pre - pre / length() + dm;
        if (plus) {
            sdmp = val;
        } else {
            sdmm = val;
        }
    }

    private double dm(Bar bar, boolean plus) {
        double h = bar.highPrice(), preH = high;
        double l = bar.lowPrice(), preL = low;
        double dh = h - preH;
        double dl = preL - l;
        if (plus) {
            return dh > dl ? Math.max(dh, 0) : 0;
        } else {
            return dl > dh ? Math.max(dl, 0) : 0;
        }
    }
}
