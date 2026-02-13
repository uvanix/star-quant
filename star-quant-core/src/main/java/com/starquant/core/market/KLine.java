package com.starquant.core.market;

import com.starquant.core.BarAware;
import com.starquant.core.Indicator;
import com.starquant.core.TickAware;
import com.starquant.core.constant.PeriodUnit;
import com.starquant.core.model.Bar;
import com.starquant.core.model.Tick;
import com.starquant.core.util.BarGenerator;
import com.starquant.core.util.RingArray;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

public class KLine implements TickAware, BarAware {

    private final BarGenerator barGenerator;
    private final Consumer<Bar> barConsumer;
    private final RingArray<Bar> bars;
    private final List<Indicator> indicators;

    public KLine(int barPeriod, PeriodUnit barUnit, Consumer<Bar> barConsumer, int barCacheSize) {
        this.barGenerator = new BarGenerator(barPeriod, barUnit, this::onBar);
        this.barConsumer = barConsumer;
        this.bars = new RingArray<>(barCacheSize);
        this.indicators = new ArrayList<>();
    }

    public Bar getBar(int history) {
        return bars.value(history);
    }

    public void addIndicator(Indicator indicator) {
        indicators.add(indicator);
    }

    @Override
    public void onTick(Tick tick) {
        barGenerator.onTick(tick);
    }

    @Override
    public void onBar(Bar bar) {
        bars.add(bar);
        indicators.forEach(indicator -> indicator.onBar(bar));
        barConsumer.accept(bar);
    }
}
