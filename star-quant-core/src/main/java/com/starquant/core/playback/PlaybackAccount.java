package com.starquant.core.playback;

import com.starquant.core.IAccount;
import com.starquant.core.IQuote;
import com.starquant.core.TickAware;
import com.starquant.core.constant.OrderPriceType;
import com.starquant.core.constant.OrderStatus;
import com.starquant.core.constant.PriceSource;
import com.starquant.core.constant.TradeType;
import com.starquant.core.model.Order;
import com.starquant.core.model.Position;
import com.starquant.core.model.Tick;
import com.starquant.core.model.Trade;
import com.starquant.core.strategy.IStrategyContext;
import org.slf4j.Logger;

import java.time.LocalTime;
import java.util.*;

public class PlaybackAccount implements IAccount, TickAware {

    private final Map<String, Tick> tickMap = new LinkedHashMap<>();
    private final Map<String, Order> orderMap = new LinkedHashMap<>();
    private final Map<String, Trade> tradeMap = new LinkedHashMap<>();
    private final Logger log;
    private final IStrategyContext context;

    public PlaybackAccount(IStrategyContext context) {
        this.log = context.logger(getClass());
        this.context = context;
    }

    @Override
    public String accountId() {
        return context.name();
    }

    @Override
    public double balance() {
        return context.account().balance();
    }

    @Override
    public double margin() {
        return context.account().margin();
    }

    @Override
    public double profit() {
        return context.account().profit();
    }

    @Override
    public List<Position> positions() {
        return List.of();
    }

    @Override
    public List<Order> pendingOrders() {
        return List.of();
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
        Order o = doTrade(tickMap.get(order.unifiedSymbol()), order);
        orderMap.put(order.orderId(), o);
        return o;
    }

    @Override
    public Order cancelOrder(Order order) {
        Order o = orderMap.get(order.orderId());
        if (Objects.isNull(o) || o.orderStatus().done()) {
            return order;
        }
        long timeMillis = System.currentTimeMillis();
        o = order.toBuilder().orderStatus(OrderStatus.OS_Canceled)
            .cancelTime(LocalTime.now())
            .cancelTimestamp(timeMillis)
            .updateSystemTimestamp(timeMillis)
            .build();
        orderMap.put(order.orderId(), o);
        log.info("{} 合约 {} 报单 {} {} {} 手 价格 {} 剩余 {} 手 已撤单",
            o.orderId(), o.tradingSymbol(), o.direction(), o.offsetFlag(),
            o.volume(), o.price(), o.volumeTotal());
        context.onOrder(o);
        return o;
    }

    @Override
    public void onTick(Tick tick) {
        orderMap.forEach((k, v) -> {
            if (v.orderStatus().done()) {
                return;
            }
            if (v.unifiedSymbol().equals(tick.unifiedSymbol())) {
                orderMap.put(k, doTrade(tick, v));
            }
        });
        Iterator<Map.Entry<String, Trade>> it = tradeMap.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<String, Trade> next = it.next();
            Order order = orderMap.get(next.getKey());
            context.onOrder(order);
            if (Objects.nonNull(next.getValue())) {
                context.onTrade(next.getValue());
            }
            it.remove();
        }
        tickMap.put(tick.unifiedSymbol(), tick);
    }

    private Order doTrade(IQuote quote, Order order) {
        Order.OrderBuilder orderBuilder = order.toBuilder()
            .tradingDay(quote.tradingDay())
            .updateSystemTimestamp(quote.actionTimestamp());

        boolean isBuy = order.direction().isBuy();
        List<Double> priceList = isBuy ? quote.askPrice() : quote.bidPrice();
        int index = -1;
        double price, tradedPrice = 0, orderPrice = order.orderPriceType() == OrderPriceType.OPT_AnyPrice ? 0 : order.price();
        if (orderPrice == 0) {
            for (int i = 0, l = priceList.size(); i < l; i++) {
                price = priceList.get(i);
                if (price > 0) {
                    index = i;
                    tradedPrice = price;
                }
            }
        } else {
            for (int i = 0, l = priceList.size(); i < l; i++) {
                price = priceList.get(i);
                if (price <= 0) {
                    continue;
                }
                if (isBuy && orderPrice >= price) {
                    index = i;
                    tradedPrice = price;
                } else if (!isBuy && orderPrice <= price) {
                    index = i;
                    tradedPrice = price;
                }
            }
        }
        if (index == -1) {
            if (null == order.orderStatus()) {
                Order o = orderBuilder.orderStatus(OrderStatus.OS_Unknown).build();
                log.info("{} {} {} 合约 {} 报单 {} {} {} 手 {} 订单状态 {} 成交 {} 手 {} 剩余 {} 手",
                    o.orderId(), o.orderDate(), o.orderTime(),
                    o.tradingSymbol(), o.direction(), o.offsetFlag(), o.volume(), o.price(),
                    o.orderStatus(), o.tradedVolume(), o.tradedPrice(), o.volumeTotal());
                return o;
            } else if (OrderStatus.OS_Unknown == order.orderStatus()) {
                Order o = orderBuilder.orderStatus(OrderStatus.OS_NoTradeQueueing).build();
                log.info("{} {} {} 合约 {} 报单 {} {} {} 手 {} 订单状态 {} 成交 {} 手 {} 剩余 {} 手",
                    o.orderId(), o.orderDate(), o.orderTime(),
                    o.tradingSymbol(), o.direction(), o.offsetFlag(), o.volume(), o.price(),
                    o.orderStatus(), o.tradedVolume(), o.tradedPrice(), o.volumeTotal());
                return o;
            }
            return order;
        }
        List<Number> volumeList = isBuy ? quote.askVolume() : quote.bidVolume();
        double vol = 0;
        for (int i = 0; i <= index; i++) {
            vol += volumeList.get(i).doubleValue();
            if (vol >= order.volumeTotal()) {
                tradedPrice = priceList.get(i);
                break;
            }
        }
        if (orderPrice == 0 && vol < order.volumeTotal()) {
            vol = order.volumeTotal();
            tradedPrice = priceList.get(index);
        }
        if (orderPrice > 0 && orderPrice < quote.upperLimit() && orderPrice > quote.lowerLimit()) {
            tradedPrice = orderPrice;
        }
        double volumeTotal = Math.max(order.volumeTotal() - vol, 0);
        orderBuilder.tradedPrice(tradedPrice)
            .tradeDate(quote.actionDay())
            .tradeTime(quote.actionTime())
            .tradeTimestamp(quote.actionTimestamp())
            .volumeTotal(volumeTotal);
        if (volumeTotal == 0) {
            orderBuilder.orderStatus(OrderStatus.OS_AllTraded).tradedVolume(order.volume());
        } else {
            orderBuilder.orderStatus(OrderStatus.OS_PartTradedQueueing).tradedVolume(order.volume() - volumeTotal);
        }
        Order o = orderBuilder.build();
        Trade trade = Trade.builder()
            .gatewayId(o.gatewayId())
            .userId(o.userId())
            .orderId(o.orderId())
            .orderRef(o.orderRef())
            .orderSysId(o.orderSysId())
            .tradeId(o.orderId())
            .quoteSymbol(o.quoteSymbol())
            .tradingSymbol(o.tradingSymbol())
            .exchange(o.exchange())
            .productClass(o.productClass())
            .currency(o.currency())
            .direction(o.direction())
            .offsetFlag(o.offsetFlag())
            .price(o.tradedPrice())
            .volume(order.volumeTotal() - volumeTotal)
            .tradingDay(o.tradingDay())
            .tradeDate(o.tradeDate())
            .tradeTime(o.tradeTime())
            .tradeTimestamp(o.tradeTimestamp())
            .tradeSystemTimestamp(quote.actionTimestamp())
            .tradeType(TradeType.TT_Common)
            .priceSource(PriceSource.PSRC_LastPrice)
            .build();
        tradeMap.put(trade.orderId(), trade);
        log.info("{} {} {} 合约 {} 报单 {} {} {} 手 {} 订单状态 {} 成交 {} 手 {} 剩余 {} 手",
            o.orderId(), o.orderDate(), o.orderTime(),
            o.tradingSymbol(), o.direction(), o.offsetFlag(), o.volume(), o.price(),
            o.orderStatus(), o.tradedVolume(), o.tradedPrice(), o.volumeTotal());
        return o;
    }
}
