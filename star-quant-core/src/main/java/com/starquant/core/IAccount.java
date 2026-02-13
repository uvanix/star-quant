package com.starquant.core;

import com.starquant.core.model.Order;
import com.starquant.core.model.Position;
import com.starquant.core.model.Trade;

import java.util.List;

public interface IAccount {

    String accountId();

    double balance();

    double margin();

    double profit();

    default double available() {
        return balance() - margin();
    }

    List<Position> positions();

    List<Order> pendingOrders();

    List<Order> orders();

    List<Trade> trades();

    Order submitOrder(Order order);

    Order cancelOrder(Order order);
}
