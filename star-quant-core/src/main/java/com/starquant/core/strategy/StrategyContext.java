package com.starquant.core.strategy;

import com.starquant.core.*;
import com.starquant.core.constant.PeriodUnit;
import com.starquant.core.constant.StrategyUsage;
import com.starquant.core.playback.PlaybackAccount;
import com.starquant.core.trade.TradeAccount;
import com.starquant.core.model.*;
import com.starquant.core.util.BarGenerator;
import com.starquant.core.util.RingArray;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StrategyContext implements IStrategyContext {

    private final Map<String, Contract> contractMap = new HashMap<>();
    private final List<Indicator> indicators = new ArrayList<>();

    private final String name;
    private final Logger log;
    private final ILoggerFactory loggerFactory;
    private final BarGenerator barGenerator;
    private final RingArray<Bar> bars;
    private final StrategyAccount strategyAccount;
    private IStrategy strategy;

    public StrategyContext(ILoggerFactory loggerFactory, String name, StrategyUsage usage,
                           int barPeriod, PeriodUnit barUnit, int barSize,
                           double initBalance, LocalDate startDate, LocalDate endDate,
                           List<Contract> contracts) {
        this.name = name;
        this.log = loggerFactory.getLogger(getClass().getName());
        this.loggerFactory = loggerFactory;
        this.barGenerator = new BarGenerator(barPeriod, barUnit, this::onBar);
        this.bars = new RingArray<>(barSize);
        for (Contract contract : contracts) {
            contractMap.put(contract.unifiedSymbol(), contract);
        }

        IAccount account;
        if (usage.playback()) {
            account = new PlaybackAccount(this);
        } else {
            account = new TradeAccount(null); // TODO
        }
        this.strategyAccount = new StrategyAccount(log, account, contracts, initBalance, startDate, endDate);
    }

    @Override
    public ILoggerFactory loggerFactory() {
        return loggerFactory;
    }

    @Override
    public String name() {
        return name;
    }

    @Override
    public Bar getBar(int history) {
        return bars.value(history);
    }

    @Override
    public void addIndicator(Indicator indicator) {
        indicators.add(indicator);
    }

    @Override
    public void setStrategy(IStrategy strategy) {
        this.strategy = strategy;
    }

    @Override
    public IAccount account() {
        return strategyAccount;
    }

    @Override
    public void onTick(Tick tick) {
        if (!contractMap.containsKey(tick.unifiedSymbol())) {
            return;
        }
        if (log.isDebugEnabled()) {
            log.debug("Tick: {} {} {}", tick.actionDateTime(), tick.quoteSymbol(), tick.lastPrice());
        }
        strategyAccount.onTick(tick);
        strategy.onTick(tick);
        barGenerator.onTick(tick);
    }

    @Override
    public void onBar(Bar bar) {
        if (!contractMap.containsKey(bar.unifiedSymbol())) {
            return;
        }
        if (log.isDebugEnabled()) {
            log.debug("Bar: {} {} {}", bar.actionDateTime(), bar.quoteSymbol(), bar.lastPrice());
        }
        bars.add(bar);
        indicators.forEach(indicator -> indicator.onBar(bar));
        strategy.onBar(bar);
    }

    @Override
    public void onOrder(Order order) {
        if (!contractMap.containsKey(order.unifiedSymbol())) {
            return;
        }
        strategyAccount.onOrder(order);
        strategy.onOrder(order);
    }

    @Override
    public void onTrade(Trade trade) {
        if (!contractMap.containsKey(trade.unifiedSymbol())) {
            return;
        }
        strategyAccount.onTrade(trade);
        strategy.onTrade(trade);
    }
}
