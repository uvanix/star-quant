package com.starquant.admin.service.impl;

import com.starquant.admin.service.TradeService;
import com.starquant.core.model.Order;
import com.starquant.core.model.Position;
import com.starquant.core.model.Trade;
import com.starquant.core.trade.TradeAccount;
import com.starquant.core.trade.TradeManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

    @Override
    public Order submit(Order order) {
        log.info("报单 {}", order);
        TradeAccount account = TradeManager.get(order.gatewayId());
        return account.submitOrder(order);
    }

    @Override
    public Order cancel(Order order) {
        log.info("撤单 {}", order);
        TradeAccount account = TradeManager.get(order.gatewayId());
        return account.cancelOrder(order);
    }

    @Override
    public void clear(String gatewayId) {
        log.info("清仓 {}", gatewayId);
        TradeAccount account = TradeManager.get(gatewayId);
        account.clear();
    }

    @Override
    public List<Position> positions(String gatewayId) {
        return TradeManager.get(gatewayId).positions();
    }

    @Override
    public List<Order> orders(String gatewayId) {
        return TradeManager.get(gatewayId).orders();
    }

    @Override
    public List<Trade> trades(String gatewayId) {
        return TradeManager.get(gatewayId).trades();
    }
}
