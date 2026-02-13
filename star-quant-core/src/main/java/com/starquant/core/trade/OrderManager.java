package com.starquant.core.trade;

import com.starquant.core.TransactionAware;
import com.starquant.core.constant.Direction;
import com.starquant.core.model.Order;
import com.starquant.core.model.Trade;

import java.util.*;

public class OrderManager implements TransactionAware {

    private final Map<String, Order> orderRefMap = new HashMap<>();
    private final Map<String, OrderTrade> orderTradeMap = new HashMap<>();
    private final Map<String, List<OrderTrade>> orderTradeListMap = new HashMap<>();

    public void init(List<OrderTrade> list) {
        for (OrderTrade orderTrade : list) {
            for (Order order : orderTrade.openOrder()) {
                orderRefMap.put(order.orderRef(), order);
            }
            for (Order order : orderTrade.closeOrder()) {
                orderRefMap.put(order.orderRef(), order);
            }
            orderTradeMap.put(orderTrade.id(), orderTrade);
            orderTradeListMap.computeIfAbsent(orderTrade.name(), k -> new ArrayList<>()).add(orderTrade);
        }
    }

    public List<OrderTrade> orderTrades(String... name) {
        List<OrderTrade> list = new ArrayList<>();
        if (Objects.isNull(name)) {
            orderTradeListMap.values().forEach(list::addAll);
        } else {
            for (String s : name) {
                Optional.ofNullable(orderTradeListMap.get(s)).ifPresent(list::addAll);
            }
        }
        return list;
    }

    public void openOrder(String id, String name, long actionTimestamp,
                          Direction direction, Order open) {
        if (open.isClose()) {
            return;
        }
        Order order = Objects.isNull(open.trades()) ? open.toBuilder().trades(new HashMap<>()).build() : open;
        orderRefMap.put(order.orderRef(), order);
        List<Order> openOrder = new ArrayList<>();
        openOrder.add(order);
        OrderTrade orderTrade = OrderTrade.builder()
            .id(id)
            .name(name)
            .systemTimestamp(System.currentTimeMillis())
            .actionTimestamp(actionTimestamp)
            .direction(direction)
            .openOrder(openOrder)
            .closeOrder(new ArrayList<>())
            .build();
        orderTradeMap.put(id, orderTrade);
        orderTradeListMap.computeIfAbsent(name, k -> new ArrayList<>()).add(orderTrade);
    }

    public void closeOrder(String id, Order open, Order close) {
        if (close.isOpen()) {
            return;
        }
        Order order = close.toBuilder()
            .openOrderRef(open.orderRef())
            .trades(new HashMap<>())
            .build();
        orderRefMap.put(order.orderRef(), order);
        OrderTrade orderTrade = orderTradeMap.get(id);
        if (Objects.isNull(orderTrade)) {
            throw new NullPointerException("Not found id " + id);
        }
        orderTrade.closeOrder().add(order);
    }

    @Override
    public void onOrder(Order order) {
        Order o = orderRefMap.getOrDefault(order.orderRef(), order);
        o.update(order);
        orderRefMap.put(order.orderRef(), order);

        OrderTrade orderTrade = orderTradeMap.get(o.orderId());
        if (Objects.isNull(orderTrade)) {
            return;
        }
        if (o.isOpen()) {
            orderTrade.openOrder().add(o);
        } else {
            orderTrade.closeOrder().add(o);
        }
    }

    @Override
    public void onTrade(Trade trade) {
        if (Objects.isNull(trade.orderRef())) {
            return;
        }
        Order order = orderRefMap.get(trade.orderRef());
        if (Objects.isNull(order)) {
            return;
        }
        order.trades().put(trade.tradeId(), trade);
    }
}
