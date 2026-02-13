package com.starquant.core.trade;

import com.starquant.core.IAccount;
import com.starquant.core.TransactionAware;
import com.starquant.core.constant.Direction;
import com.starquant.core.gateway.TradeGateway;
import com.starquant.core.model.Account;
import com.starquant.core.model.Order;
import com.starquant.core.model.Position;
import com.starquant.core.model.Trade;
import org.springframework.util.ObjectUtils;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;

public class TradeAccount implements IAccount, TransactionAware {

    private final LinkedHashMap<String, Position> buyPositionMap = new LinkedHashMap<>();
    private final LinkedHashMap<String, Position> sellPositionMap = new LinkedHashMap<>();
    private final LinkedHashMap<String, Order> pendingOrderMap = new LinkedHashMap<>();
    private final LinkedHashMap<String, Order> orderMap = new LinkedHashMap<>();
    private final LinkedHashMap<String, Trade> tradeMap = new LinkedHashMap<>();

    private final TradeGateway tradeGateway;
    private Account account;

    public TradeAccount(TradeGateway tradeGateway) {
        this.tradeGateway = tradeGateway;
    }

    public void onAccount(Account account) {
        this.account = account;
    }

    public void onPosition(Position position) {
        if (Direction.D_Buy.positionDirection == position.positionDirection()) {
            buyPositionMap.put(position.quoteSymbol(), position);
        } else {
            sellPositionMap.put(position.quoteSymbol(), position);
        }
    }

    @Override
    public void onOrder(Order order) {
        if (ObjectUtils.isEmpty(order.orderSysId())) {
            return;
        }
        orderMap.put(order.orderSysId(), order);
        if (order.orderStatus().done()) {
            pendingOrderMap.remove(order.orderSysId());
        } else {
            pendingOrderMap.put(order.orderSysId(), order);
        }
    }

    @Override
    public void onTrade(Trade trade) {
        tradeMap.put(trade.tradeId(), trade);
    }

    @Override
    public String accountId() {
        return tradeGateway.gatewayId();
    }

    @Override
    public double balance() {
        return account.balance();
    }

    @Override
    public double margin() {
        return account.currMargin();
    }

    @Override
    public double profit() {
        return account.positionProfit();
    }

    @Override
    public double available() {
        return account.available();
    }

    @Override
    public List<Position> positions() {
        List<Position> list = new ArrayList<>();
        list.addAll(buyPositionMap.values());
        list.addAll(sellPositionMap.values());
        return list;
    }

    @Override
    public List<Order> pendingOrders() {
        return new ArrayList<>(pendingOrderMap.values());
    }

    @Override
    public List<Order> orders() {
        return new ArrayList<>(orderMap.values());
    }

    @Override
    public List<Trade> trades() {
        return new ArrayList<>(tradeMap.values());
    }

    @Override
    public Order submitOrder(Order order) {
        // TODO 风控(报单数量、资金仓位等检查)
        return tradeGateway.submitOrder(order);
    }

    @Override
    public Order cancelOrder(Order order) {
        return tradeGateway.cancelOrder(order);
    }

    public void clear() {
        // TODO 清理挂单及仓位
    }
}
