package com.starquant.core.gateway;

import com.starquant.core.IGateway;
import com.starquant.core.model.Order;

public interface TradeGateway extends IGateway {

    default String bindMarketGatewayId() {
        return gateway().getMarketGatewayId();
    }

    Order submitOrder(Order order);

    Order cancelOrder(Order order);
}
