package com.starquant.core.strategy;

import com.starquant.core.*;
import com.starquant.core.model.Bar;
import com.starquant.core.model.Order;
import org.slf4j.ILoggerFactory;
import org.slf4j.Logger;

public interface IStrategyContext extends TickAware, BarAware, TransactionAware {

    ILoggerFactory loggerFactory();

    default Logger logger(Class<?> clazz) {
        return loggerFactory().getLogger(clazz.getName());
    }

    String name();

    Bar getBar(int history);

    void addIndicator(Indicator indicator);

    void setStrategy(IStrategy strategy);

    IAccount account();

    default Order submitOrder(Order order) {
        return account().submitOrder(order);
    }

    default Order cancelOrder(Order order) {
        return account().cancelOrder(order);
    }
}
