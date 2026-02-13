package com.starquant.core.strategy;

import com.starquant.core.IStrategy;
import com.starquant.core.model.Order;
import com.starquant.core.model.Tick;
import com.starquant.core.model.Trade;
import org.slf4j.Logger;

public abstract class AbstractStrategy implements IStrategy {

    protected final Logger log;
    protected final IStrategyContext context;

    protected AbstractStrategy(IStrategyContext context) {
        this.log = context.logger(getClass());
        this.context = context;
    }

    @Override
    public IStrategyContext context() {
        return context;
    }

    @Override
    public void onTick(Tick tick) {
        if (log.isDebugEnabled()) {
            log.debug("Tick: {} {} {}", tick.actionDateTime(), tick.quoteSymbol(), tick.lastPrice());
        }
    }

    @Override
    public void onOrder(Order order) {
        if (log.isDebugEnabled()) {
            log.debug("Order: {} {}", order.orderId(), order.tradingSymbol());
        }
    }

    @Override
    public void onTrade(Trade trade) {
        if (log.isDebugEnabled()) {
            log.debug("Trade: {} {}", trade.orderId(), trade.tradingSymbol());
        }
    }
}
