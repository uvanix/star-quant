package com.starquant.core.strategy;

import com.starquant.core.IAccount;
import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.TransactionAware;
import com.starquant.core.constant.Direction;
import com.starquant.core.contract.ContractManager;
import com.starquant.core.model.*;
import com.starquant.core.strategy.model.StrategyStat;
import org.slf4j.Logger;

import java.time.LocalDate;
import java.util.*;
import java.util.function.BiConsumer;

public class StrategyAccount implements IAccount, TickAware, TransactionAware {

    private final Map<String, Order> orderMap = new LinkedHashMap<>();
    private final Map<String, Trade> tradeMap = new LinkedHashMap<>();
    private final Map<String, StrategyPosition> buyPositionMap = new HashMap<>();
    private final Map<String, StrategyPosition> sellPositionMap = new HashMap<>();
    private final Logger log;
    private final IAccount account;
    private final double initBalance;
    private final LocalDate startDate;
    private LocalDate endDate;
    private LocalDate tradingDay;
    private double accCloseProfit;
    private double accCommission;

    public StrategyAccount(Logger log, IAccount account, List<Contract> contracts,
                           double initBalance, LocalDate startDate, LocalDate endDate) {
        this.log = log;
        this.account = account;
        BiConsumer<Trade, Trade> onDealCallback = (open, close) -> log.info("TODO...");
        for (Contract contract : contracts) {
            StrategyPosition buyPosition = new StrategyPosition(log, Direction.D_Buy, contract, onDealCallback);
            StrategyPosition sellPosition = new StrategyPosition(log, Direction.D_Sell, contract, onDealCallback);
            buyPositionMap.put(contract.unifiedSymbol(), buyPosition);
            sellPositionMap.put(contract.unifiedSymbol(), sellPosition);
        }
        this.initBalance = initBalance;
        this.startDate = startDate;
        this.endDate = endDate;
    }

    @Override
    public void onTick(Tick tick) {
        if (Objects.isNull(tradingDay) || !tradingDay.isEqual(tick.tradingDay())) {
            tradingDay = tick.tradingDay();
        }
        buyPositionMap.get(tick.unifiedSymbol()).onTick(tick);
        sellPositionMap.get(tick.unifiedSymbol()).onTick(tick);
    }

    @Override
    public void onOrder(Order order) {
        orderMap.put(order.orderId(), order);
        if (order.direction().isBuy()) {
            if (order.isOpen()) {
                buyPositionMap.get(order.unifiedSymbol()).onOrder(order);
            } else {
                sellPositionMap.get(order.unifiedSymbol()).onOrder(order);
            }
        } else {
            if (order.isOpen()) {
                sellPositionMap.get(order.unifiedSymbol()).onOrder(order);
            } else {
                buyPositionMap.get(order.unifiedSymbol()).onOrder(order);
            }
        }
    }

    @Override
    public void onTrade(Trade trade) {
        tradeMap.put(trade.tradeId(), trade);
        if (trade.direction().isBuy()) {
            if (trade.isOpen()) {
                buyPositionMap.get(trade.unifiedSymbol()).onTrade(trade);
            } else {
                sellPositionMap.get(trade.unifiedSymbol()).onTrade(trade);
            }
        } else {
            if (trade.isOpen()) {
                sellPositionMap.get(trade.unifiedSymbol()).onTrade(trade);
            } else {
                buyPositionMap.get(trade.unifiedSymbol()).onTrade(trade);
            }
        }
    }

    @Override
    public String accountId() {
        return account.accountId();
    }

    @Override
    public double balance() {
        return initBalance + accCloseProfit - accCommission + profit();
    }

    @Override
    public double margin() {
        double buyMargin = buyPositionMap.values().stream().mapToDouble(p -> p.position().useMargin()).sum();
        double sellMargin = sellPositionMap.values().stream().mapToDouble(p -> p.position().useMargin()).sum();
        return buyMargin + sellMargin;
    }

    @Override
    public double profit() {
        double profit = 0;
        for (StrategyPosition p : buyPositionMap.values()) {
            profit += p.position().positionProfit();
        }
        for (StrategyPosition p : sellPositionMap.values()) {
            profit += p.position().positionProfit();
        }
        return profit;
    }

    @Override
    public List<Position> positions() {
        List<Position> list = new ArrayList<>();
        for (StrategyPosition position : buyPositionMap.values()) {
            list.add(position.position());
        }
        for (StrategyPosition position : sellPositionMap.values()) {
            list.add(position.position());
        }
        return list;
    }

    @Override
    public List<Order> pendingOrders() {
        List<Order> list = new ArrayList<>();
        for (StrategyPosition position : buyPositionMap.values()) {
            list.addAll(position.pendingOrders());
        }
        for (StrategyPosition position : sellPositionMap.values()) {
            list.addAll(position.pendingOrders());
        }
        return list;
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
        if (order.isOpen()) {
            Contract contract = ContractManager.get(order.tradingSymbol(), order.gatewayChannel())
                .map(IContract::contract)
                .orElseThrow(() -> new NoSuchElementException("未找到合约" + order.unifiedSymbol()));
            double margin = switch (order.direction()) {
                case D_Buy -> contract.longMarginRatio();
                case D_Sell -> contract.shortMarginRatio();
                default -> throw new IllegalStateException("开仓方向不合法");
            };
            double cost = order.price() * order.volume() * contract.volumeMultiple() * margin;
            double available = available();
            log.info("{} 模组账户开仓 合约 {} 方向 {} 开仓成本 {} 可用资金 {} 下单价 {} 数量 {} 合约乘数 {} 保证金比例 {}",
                order.orderId(), order.unifiedSymbol(), order.direction(), cost, available,
                order.price(), order.volume(), contract.volumeMultiple(), margin);
            if (available < cost) {
                throw new IllegalStateException("可用资金不足无法开仓");
            }
        } else {
            Position position = position(order.unifiedSymbol(), order.direction());
            double available = position.position() - position.frozen();
            log.info("{} 模组账户平仓 合约 {} 方向 {} 委托手数 {} 可用仓位 {}",
                order.orderId(), order.unifiedSymbol(), order.direction(), order.volume(), available);
            if (available < order.volume()) {
                throw new IllegalStateException("可用持仓不足无法平仓");
            }
        }
        return account.submitOrder(order);
    }

    public Position position(String unifiedSymbol, Direction direction) {
        if (direction.isBuy()) {
            return sellPositionMap.get(unifiedSymbol).position();
        } else {
            return buyPositionMap.get(unifiedSymbol).position();
        }
    }

    @Override
    public Order cancelOrder(Order order) {
        return account.cancelOrder(order);
    }

    public List<Trade> openTrades() {
        List<Trade> list = new ArrayList<>();
        for (StrategyPosition position : buyPositionMap.values()) {
            list.addAll(position.openTrades());
        }
        for (StrategyPosition position : sellPositionMap.values()) {
            list.addAll(position.openTrades());
        }
        return list;
    }

    public StrategyStat stat() {
        StrategyStat.StrategyStatBuilder stat = StrategyStat.builder();
        return stat.initBalance(initBalance)
            .holdingMargin(margin())
            .holdingProfit(profit())
            .availableAmount(available())
            .accCloseProfit(accCloseProfit)
            .accCommission(accCommission)
            .build();
    }
}
