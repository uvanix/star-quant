package com.starquant.admin.service;

import com.starquant.core.model.Order;
import com.starquant.core.model.Position;
import com.starquant.core.model.Trade;

import java.util.List;

public interface TradeService {

    Order submit(Order order);

    Order cancel(Order order);

    void clear(String gatewayId);

    List<Position> positions(String gatewayId);

    List<Order> orders(String gatewayId);

    List<Trade> trades(String gatewayId);
}
