package com.starquant.core.strategy;

import com.starquant.core.Indicator;
import com.starquant.core.indicator.helper.HeikinashiIndicator;
import com.starquant.core.indicator.ma.*;
import com.starquant.core.indicator.momentum.KDJIndicator;
import com.starquant.core.indicator.momentum.ROCIndicator;
import com.starquant.core.indicator.momentum.RSIIndicator;
import com.starquant.core.indicator.momentum.RSVIndicator;
import com.starquant.core.indicator.trend.ADXIndicator;
import com.starquant.core.indicator.trend.MACDIndicator;
import com.starquant.core.indicator.trend.SARIndicator;
import com.starquant.core.indicator.volatility.ATRIndicator;
import com.starquant.core.indicator.volatility.BOLLIndicator;
import com.starquant.core.indicator.volatility.RangeFilterIndicator;
import com.starquant.core.indicator.volatility.TRIndicator;
import com.starquant.core.model.Bar;

import java.util.Optional;

public class ManualTradingStrategy extends AbstractStrategy {

    private final Indicator sma;
    private final Indicator rma;
    private final Indicator wma;
    private final Indicator vwma;
    private final Indicator smma;
    private final Indicator hma;
    private final Indicator ema;
    private final Indicator dema;
    private final Indicator tema;
    private final Indicator pema;
    private final Indicator t3;
    private final Indicator rsi;
    private final Indicator rsv;
    private final Indicator roc;
    private final Indicator adx;
    private final Indicator tr;
    private final Indicator atr;
    private final Indicator rf;
    private final Indicator sar;
    private final BOLLIndicator boll;
    private final MACDIndicator macd;
    private final HeikinashiIndicator ha;
    private final KDJIndicator kdj;
    private final Indicator linreg;

    public ManualTradingStrategy(IStrategyContext context) {
        super(context);
        this.sma = new SMAIndicator(10);
        this.addIndicator(sma);
        this.rma = new RMAIndicator(10);
        this.addIndicator(rma);
        this.wma = new WMAIndicator(10);
        this.addIndicator(wma);
        this.vwma = new VWMAIndicator(10);
        this.addIndicator(vwma);
        this.smma = new SMMAIndicator(10);
        this.addIndicator(smma);
        this.hma = new HMAIndicator(10);
        this.addIndicator(hma);
        this.ema = new EMAIndicator(10);
        this.addIndicator(ema);
        this.dema = new DEMAIndicator(3);
        this.addIndicator(dema);
        this.tema = new TEMAIndicator(3);
        this.addIndicator(tema);
        this.pema = new PEMAIndicator(3);
        this.addIndicator(pema);
        this.t3 = new T3MAIndicator(3, 0.1);
        this.addIndicator(t3);
        this.rsi = new RSIIndicator(10);
        this.addIndicator(rsi);
        this.rsv = new RSVIndicator(10);
        this.addIndicator(rsv);
        this.roc = new ROCIndicator(10);
        this.addIndicator(roc);
        this.adx = new ADXIndicator(10);
        this.addIndicator(adx);
        this.tr = new TRIndicator(10);
        this.addIndicator(tr);
        this.atr = new ATRIndicator(10);
        this.addIndicator(atr);
        this.rf = new RangeFilterIndicator(5, 0.7);
        this.addIndicator(rf);
        this.sar = new SARIndicator(3, 0.22, 0.2, 0.12);
        this.addIndicator(sar);
        this.boll = new BOLLIndicator(10);
        this.addIndicator(boll);
        this.macd = new MACDIndicator(3, 16, 8);
        this.addIndicator(macd);
        this.ha = new HeikinashiIndicator(10);
        this.addIndicator(ha);
        this.kdj = new KDJIndicator(10);
        this.addIndicator(kdj);
        this.linreg = new LinRegIndicator(10);
        this.addIndicator(linreg);
    }

    @Override
    public String name() {
        return "手工交易策略";
    }

    @Override
    public void onBar(Bar bar) {
        log.info("Bar: {} {}", bar.actionTime(), bar.closePrice());
        log.info("Last Bar: {}", Optional.ofNullable(context.getBar(1)).map(Bar::actionTime).orElse(null));
        log.info("SMA: " + sma.value());
        log.info("RMA: " + rma.value());
        log.info("WMA: " + wma.value());
        log.info("VWMA: " + vwma.value());
        log.info("SMMA: " + smma.value());
        log.info("HMA: " + hma.value());
        log.info("EMA: " + ema.value());
        log.info("DEMA: " + dema.value());
        log.info("TEMA: " + tema.value());
        log.info("PEMA: " + pema.value());
        log.info("T3: " + t3.value());
        log.info("RSI: " + rsi.value());
        log.info("RSV: " + rsv.value());
        log.info("ROC: " + roc.value());
        log.info("ADX: " + adx.value());
        log.info("TR: " + tr.value());
        log.info("ATR: " + atr.value());
        log.info("RF: " + rf.value());
        log.info("SAR: " + sar.value());
        log.info("BOLL-STD: " + boll.value());
        log.info("BOLL-MID: " + boll.mid().value());
        log.info("BOLL-UPPER: " + boll.upper().value());
        log.info("BOLL-LOWER: " + boll.lower().value());
        log.info("MACD: " + macd.value());
        log.info("MACD-DIF: " + macd.difLine().value());
        log.info("MACD-DEA: " + macd.deaLine().value());
        log.info("HA-OPEN: " + ha.open().value());
        log.info("HA-CLOSE: " + ha.close().value());
        log.info("HA-HIGH: " + ha.high().value());
        log.info("HA-LOW: " + ha.low().value());
        log.info("KDJ-k: " + kdj.k().value());
        log.info("KDJ-d: " + kdj.d().value());
        log.info("KDJ-j: " + kdj.j().value());
        log.info("LinReg: " + linreg.value());
        log.info("====");
    }
}
