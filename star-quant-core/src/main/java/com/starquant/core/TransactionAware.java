package com.starquant.core;

import com.starquant.core.model.Order;
import com.starquant.core.model.Trade;

public interface TransactionAware {

    /**
     * 响应订单
     */
    void onOrder(Order order);

    /**
     * 响应成交
     */
    void onTrade(Trade trade);
}
