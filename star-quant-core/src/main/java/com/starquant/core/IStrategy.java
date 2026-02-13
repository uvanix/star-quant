package com.starquant.core;

import com.starquant.core.strategy.IStrategyContext;

public interface IStrategy extends TickAware, BarAware, TransactionAware {

    /**
     * 策略名称
     */
    String name();

    /**
     * 策略上下文
     */
    IStrategyContext context();

    /**
     * 添加指标
     */
    default void addIndicator(Indicator indicator) {
        context().addIndicator(indicator);
    }
}
