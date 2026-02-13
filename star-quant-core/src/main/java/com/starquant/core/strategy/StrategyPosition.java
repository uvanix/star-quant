package com.starquant.core.strategy;

import com.starquant.core.TickAware;
import com.starquant.core.TransactionAware;
import com.starquant.core.constant.Direction;
import com.starquant.core.model.*;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.*;
import java.util.function.BiConsumer;

public class StrategyPosition implements TickAware, TransactionAware {

    private final LinkedHashMap<String, Order> orderPendingMap = new LinkedHashMap<>();
    private final LinkedHashMap<String, LinkedHashMap<String, Trade>> orderOpenTradeMap = new LinkedHashMap<>();
    private final Logger log;
    private final Direction direction;
    private final Contract contract;
    private final BiConsumer<Trade, Trade> onDealCallback;

    private LocalDate tradingDay;
    private Tick lastTick;

    public StrategyPosition(Logger log, Direction direction, Contract contract, BiConsumer<Trade, Trade> onDealCallback) {
        this.log = log;
        this.contract = contract;
        this.direction = direction;
        this.onDealCallback = onDealCallback;
    }

    @Override
    public void onTick(Tick tick) {
        if (Objects.isNull(tradingDay) || !tradingDay.equals(tick.tradingDay())) {
            orderPendingMap.clear();
            tradingDay = tick.tradingDay();
        }
        lastTick = tick;
    }

    @Override
    public void onOrder(Order order) {
        if (order.isOpen() && direction != order.direction()) { // 开仓方向要一致
            return;
        }
        if (order.isClose() && direction == order.direction()) { // 平仓方向相反
            return;
        }
        if (order.orderStatus().done()) {
            orderPendingMap.remove(order.orderId());
        } else {
            orderPendingMap.put(order.orderId(), order);
        }
    }

    @Override
    public void onTrade(Trade trade) {
        if (trade.isOpen() && direction == trade.direction()) {
            LinkedHashMap<String, Trade> orderOpenTrade = orderOpenTradeMap.get(trade.orderId());
            if (Objects.isNull(orderOpenTrade)) {
                orderOpenTrade = new LinkedHashMap<>();
            }
            orderOpenTrade.putLast(trade.tradeId(), trade);
            return;
        }
        if (trade.isClose() && direction != trade.direction()) {
            closingOpenTrade(trade);
        }
    }

    private void closingOpenTrade(Trade closeTrade) {
        LinkedHashMap<String, Trade> openOrderTrade = orderOpenTradeMap.get(closeTrade.orderId());
        if (Objects.isNull(openOrderTrade)) {
            log.error("{} 找不到对应的开仓 {} 单 {}", closeTrade.unifiedSymbol(), closeTrade.direction(), closeTrade.orderId());
            return;
        }
        double restVol = closeTrade.volume(); // 这里只处理开平相同手数的订单
        while (restVol > 0 && !openOrderTrade.isEmpty()) {
            Trade openTrade = openOrderTrade.pollFirstEntry().getValue();
            if (openTrade.volume() > restVol) {
                openOrderTrade.putFirst(openTrade.tradeId(), openTrade.toBuilder().volume(openTrade.volume() - restVol).build());
                restVol = 0;
                Trade partOfOpenTrade = openTrade.toBuilder().volume(closeTrade.volume()).build();
                onDealCallback.accept(partOfOpenTrade, closeTrade);
            } else {
                restVol -= openTrade.volume();
                onDealCallback.accept(openTrade, closeTrade.toBuilder().volume(openTrade.volume()).build());
            }
        }
        if (openOrderTrade.isEmpty()) {
            orderOpenTradeMap.remove(closeTrade.orderId());
        }
    }

    public List<Order> pendingOrders() {
        return new ArrayList<>(orderPendingMap.values());
    }

    public List<Trade> openTrades() {
        List<Trade> openTrades = new ArrayList<>();
        orderOpenTradeMap.values().forEach(p -> openTrades.addAll(p.values()));
        return openTrades;
    }

    public Position position() {
        Position.PositionBuilder builder = Position.builder()
            .updateTimestamp(System.currentTimeMillis())
            .gatewayChannel(contract.gatewayChannel())
            .gatewayId(contract.gatewayId())
            .quoteSymbol(contract.quoteSymbol())
            .tradingSymbol(contract.tradingSymbol())
            .exchange(contract.exchange())
            .productClass(contract.productClass())
            .currency(contract.currency())
            .positionDirection(direction.positionDirection);

        double totalFrozen = 0, tdFrozen = 0, ydFrozen = 0;
        for (Order order : orderPendingMap.values()) {
            if (order.isClose()) {
                totalFrozen += order.volume();
                if (order.tradingDay().equals(tradingDay)) {
                    tdFrozen += order.volume();
                } else {
                    ydFrozen += order.volume();
                }
            }
        }
        builder.frozen(totalFrozen).tdFrozen(tdFrozen).ydFrozen(ydFrozen);

        double totalPrice = 0, totalVolume = 0, todayVolume = 0, yesterdayVolume = 0;
        for (Map.Entry<String, LinkedHashMap<String, Trade>> entry : orderOpenTradeMap.entrySet()) {
            for (Map.Entry<String, Trade> e : entry.getValue().entrySet()) {
                totalPrice += e.getValue().price() * e.getValue().volume();
                totalVolume += e.getValue().volume();
                if (e.getValue().tradingDay().equals(tradingDay)) {
                    todayVolume += e.getValue().volume();
                } else {
                    yesterdayVolume += e.getValue().volume();
                }
            }
        }
        builder.position(totalVolume).tdPosition(todayVolume).ydPosition(yesterdayVolume);

        double avgOpenPrice = totalVolume == 0 ? 0 : totalPrice / totalVolume;
        double priceDiff = lastTick == null ? 0 : (direction.isBuy() ? 1 : -1) * (lastTick.lastPrice() - avgOpenPrice);
        double profit = lastTick == null ? 0 : priceDiff * totalVolume * contract.volumeMultiple();
        double totalMargin = totalPrice * contract.volumeMultiple()
            * (direction.isBuy() ? contract.longMarginRatio() : contract.shortMarginRatio());
        builder.openPrice(avgOpenPrice).openPriceDiff(priceDiff)
            .useMargin(totalMargin).exchangeMargin(totalMargin)
            .positionProfit(profit);
        return builder.lastTick(lastTick).build();
    }
}
