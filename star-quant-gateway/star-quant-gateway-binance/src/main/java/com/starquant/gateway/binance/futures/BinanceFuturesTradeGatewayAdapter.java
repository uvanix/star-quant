package com.starquant.gateway.binance.futures;

import com.binance.connector.client.enums.DefaultUrls;
import com.binance.connector.client.impl.UMFuturesClientImpl;
import com.binance.connector.client.impl.UMFuturesWebsocketClientImpl;
import com.binance.connector.client.impl.futures.um_futures.UMAccount;
import com.binance.connector.client.impl.futures.um_futures.UMMarket;
import com.binance.connector.client.impl.futures.um_futures.UMUserData;
import com.binance.connector.client.utils.JSONParser;
import com.fasterxml.jackson.databind.JsonNode;
import com.starquant.core.constant.Currency;
import com.starquant.core.constant.*;
import com.starquant.core.contract.ContractManager;
import com.starquant.core.contract.ProductManager;
import com.starquant.core.gateway.TradeGateway;
import com.starquant.core.model.*;
import com.starquant.gateway.binance.BinanceGatewayAbstract;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
public class BinanceFuturesTradeGatewayAdapter extends BinanceGatewayAbstract implements TradeGateway {

    private Timer accountInfoTimer;
    private Timer listenKeyTimer;

    private final UMMarket umMarket;
    private final UMAccount umAccount;
    private final UMUserData umUserData;
    private final UMFuturesWebsocketClientImpl client;

    public BinanceFuturesTradeGatewayAdapter(Gateway gateway) {
        super(gateway);
        UMFuturesClientImpl futuresClient = new UMFuturesClientImpl(
            settings.getApiKey(),
            settings.getSecretKey(),
            settings.isReal() ? DefaultUrls.USDM_PROD_URL : DefaultUrls.USDM_UAT_URL
        );
        this.umMarket = futuresClient.market();
        this.umUserData = futuresClient.userData();
        this.umAccount = futuresClient.account();
        this.client = new UMFuturesWebsocketClientImpl(
            settings.isReal() ? DefaultUrls.USDM_WS_URL : DefaultUrls.USDM_UAT_WSS_URL
        );
    }

    @Override
    public void connect() {
        log.info("{} 连接...", logInfo);
        setState(ConnectionState.CONNECTING);
        // 查询交易规范信息
        loadExchangeInfo();
        // 查询全部挂单
        currentAllOpenOrders();
        // 生成listenKey
        String listen = umUserData.createListenKey();
        String listenKey = JSONParser.read(listen).path("data").path("listenKey").asText();
        client.listenUserStream(listenKey, event -> {
            if (log.isTraceEnabled()) {
                log.trace("{} 账户信息推送 \n{}", logInfo, event);
            }
            JsonNode jsonNode = JSONParser.read(event);
            switch (jsonNode.path("e").asText()) {
                case "ORDER_TRADE_UPDATE" -> orderTradeUpdate(jsonNode);
                case "MARGIN_CALL" -> log.info("{} 追加保证金通知 \n{}", logInfo, jsonNode);
                case "ACCOUNT_UPDATE" -> log.info("{} 账户更新 \n{}", logInfo, jsonNode);
                default -> log.info("{} 未知事件 \n {}", logInfo, jsonNode);
            }
        });
        setState(ConnectionState.CONNECTED);
        doTimer(listenKey);
        CompletableFuture.runAsync(() -> log.info("{} 已连接", logInfo),
            CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS));
    }

    private void doTimer(String listenKey) {
        listenKeyTimer = new Timer("Binance-Futures-ListenKeyTimer", true);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("listenKey", listenKey);
        listenKeyTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                //延长listenKey有效期,有效期延长至本次调用后60分钟
                umUserData.extendListenKey(parameters);
            }
        }, 5000, 3000000);
        accountInfoTimer = new Timer("Binance-Futures-AccountInfoTimer", true);
        accountInfoTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    String accountInformation = umAccount.accountInformation(new LinkedHashMap<>());
                    if (log.isTraceEnabled()) {
                        log.trace("{} 账户信息 \n{}", logInfo, accountInformation);
                    }
                    JsonNode jsonNode = JSONParser.read(accountInformation).path("data");
                    long updateTime = jsonNode.path("updateTime").asLong();
                    Account account = Account.builder()
                        .updateTimestamp(updateTime)
                        .gatewayId(gatewayId)
                        .accountId(gatewayId)
                        .currency(Currency.USDT.name())
                        .balance(jsonNode.path("totalWalletBalance").asDouble())
                        .available(jsonNode.path("availableBalance").asDouble())
                        .currMargin(jsonNode.path("totalInitialMargin").asDouble())
                        .positionProfit(jsonNode.path("totalUnrealizedProfit").asDouble())
                        .build();
                    if (log.isTraceEnabled()) {
                        log.trace("{} 账户信息 \n{}", logInfo, account);
                    }
                    for (JsonNode node : jsonNode.path("positions")) {
                        String symbol = node.path("symbol").asText();
                        PositionDirection pd = PositionDirection.of(node.path("positionSide").asText());
                        double positionAmt = node.path("positionAmt").asDouble();
                        double entryPrice = node.path("entryPrice").asDouble();
                        double positionCost = entryPrice * Math.abs(positionAmt);
                        double unrealizedProfit = node.path("unrealizedProfit").asDouble();
                        double positionInitialMargin = node.path("positionInitialMargin").asDouble();
                        Position pos = Position.builder()
                            .updateTimestamp(updateTime)
                            .gatewayChannel(channel())
                            .gatewayId(gatewayId)
                            .quoteSymbol(symbol)
                            .tradingSymbol(symbol)
                            .exchange(Exchange.BINANCE)
                            .productClass(ProductClass.FUTURES)
                            .currency(Currency.USDT.name())
                            .positionDirection(pd)
                            .position(positionAmt)
                            .positionCost(positionCost)
                            .positionProfit(unrealizedProfit)
                            .useMargin(positionInitialMargin)
                            .openPrice(entryPrice)
                            .build();
                        if (log.isTraceEnabled()) {
                            log.trace("{} 合成持仓对象 \n{}", logInfo, pos);
                        }
                    }
                } catch (Exception e) {
                    log.error("{} 账户事件-持仓时事件异常", logInfo, e);
                }
            }
        }, 0, 1000);
    }

    @Override
    public void disconnect() {
        log.info("{} 断开连接...", logInfo);
        setState(ConnectionState.DISCONNECTING);

        client.closeAllConnections();
        if (accountInfoTimer != null) {
            accountInfoTimer.cancel();
        }
        if (listenKeyTimer != null) {
            listenKeyTimer.cancel();
        }

        setState(ConnectionState.DISCONNECTED);
    }

    @Override
    public Order submitOrder(Order order) {
        log.info("{} 下单请求 {}", logInfo, order);
        if (!(ConnectionState.CONNECTED == state)) {
            throw new IllegalStateException(logInfo + "未连线");
        }
        LinkedHashMap<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("symbol", order.tradingSymbol());
        parameters.put("side", order.direction().label);
        PositionDirection positionDirection;
        if (order.offsetFlag().isOpen()) {
            positionDirection = order.direction().isBuy() ? PositionDirection.PD_Long : PositionDirection.PD_Short;
        } else {
            positionDirection = order.direction().isBuy() ? PositionDirection.PD_Short : PositionDirection.PD_Long;
        }
        parameters.put("positionSide", positionDirection.text);
        if (OrderPriceType.OPT_LimitPrice == order.orderPriceType()) {
            parameters.put("type", "LIMIT");
            String timeInForce = TimeCondition.TC_IOC == order.timeCondition() ? "IOC" : "GTC";
            parameters.put("timeInForce", timeInForce);
            parameters.put("price", order.price());
        } else {
            parameters.put("type", "MARKET");
        }
        parameters.put("quantity", order.volume());
        parameters.put("newClientOrderId", order.orderId());
        parameters.put("newOrderRespType", "ACK");
        long systemTimestamp = System.currentTimeMillis();
        parameters.put("timestamp", systemTimestamp);
        try {
            String res = umAccount.newOrder(parameters);
            log.info("{} 下单完成, 参数: {}, 结果: {}", logInfo, parameters, res);
            return order.toBuilder().gatewayId(gatewayId).submitSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_Submitted).build();
        } catch (Exception e) {
            log.warn("{} 下单失败, 参数: {}", logInfo, parameters, e);
            return order.toBuilder().gatewayId(gatewayId).submitSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_UnSubmit).orderStatusMsg("交易API调用失败").build();
        }
    }

    @Override
    public Order cancelOrder(Order order) {
        log.info("{} {} 撤单", logInfo, order);
        if (!(ConnectionState.CONNECTED == state)) {
            throw new IllegalStateException(logInfo + "未连线");
        }
        LinkedHashMap<String, Object> parameters = new LinkedHashMap<>();
        parameters.put("symbol", order.tradingSymbol());
        if (Objects.nonNull(order.orderSysId())) {
            parameters.put("orderId", order.orderSysId());
        } else {
            parameters.put("origClientOrderId", order.orderId());
        }
        parameters.put("newClientOrderId", order.orderId() + "_Cancel");
        long systemTimestamp = System.currentTimeMillis();
        parameters.put("timestamp", systemTimestamp);
        try {
            String res = umAccount.cancelOrder(parameters);
            log.info("{} 撤单完成, 参数: {}, 结果: {}", logInfo, parameters, res);
            return order.toBuilder().gatewayId(gatewayId).updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_Canceled).build();
        } catch (Exception e) {
            log.warn("{} 撤单失败, 参数: {}", logInfo, parameters, e);
            return order.toBuilder().gatewayId(gatewayId).updateSystemTimestamp(systemTimestamp)
                .orderStatus(OrderStatus.OS_Local_UnCancel).orderStatusMsg("交易API调用失败").build();
        }
    }

    private void loadExchangeInfo() {
        String result = umMarket.exchangeInfo();
        log.debug("{} 获取交易规则和交易对 \n{}", logInfo, result);
        JsonNode jsonNode = JSONParser.read(result).path("data").path("symbols");
        int i = 0;
        for (JsonNode node : jsonNode) {
            String symbol = node.path("symbol").asText();
            ProductClass productClass = "PERPETUAL".equals(node.path("contractType").asText())
                ? ProductClass.SWAP : ProductClass.FUTURES;
            Product.ProductBuilder builder = Product.builder()
                .productId(symbol)
                .productName(symbol)
                .exchange(Exchange.BINANCE)
                .productClass(productClass)
                .gatewayChannel(channel())
                .volumeMultiple(1)
                .underlyingMultiple(Double.NaN)
                .currency(node.path("quoteAsset").asText())
                .dayTimeStart(TradeDuration.T_ALL.start)
                .dayTimeEnd(TradeDuration.T_ALL.end)
                .nightTimeStart(TradeDuration.T_ALL.start)
                .nightTimeEnd(TradeDuration.T_ALL.end);
            for (JsonNode filter : node.path("filters")) {
                String filterType = filter.path("filterType").asText();
                if ("PRICE_FILTER".equals(filterType)) {
                    double tickSize = filter.path("tickSize").asDouble();
                    builder.priceTick(tickSize);
                } else if ("MARKET_LOT_SIZE".equals(filterType)) {
                    double maxQty = filter.path("maxQty").asDouble();
                    double minQty = filter.path("minQty").asDouble();
                    builder.maxMarketOrderVolume(maxQty).minMarketOrderVolume(minQty);
                } else if ("LOT_SIZE".equals(filterType)) {
                    double maxQty = filter.path("maxQty").asDouble();
                    double minQty = filter.path("minQty").asDouble();
                    builder.maxLimitOrderVolume(maxQty).minLimitOrderVolume(minQty);
                } else if ("NOTIONAL".equals(filterType)) {
                    double minNotional = filter.path("minNotional").asDouble();
                    builder.minNotional(minNotional);
                }
            }
            Product product = builder.build();
            ProductManager.add(product);
            long onboardDate = node.path("onboardDate").asLong();
            LocalDate openDate = Instant.ofEpochMilli(onboardDate).atZone(ZoneId.systemDefault()).toLocalDate();
            long deliveryDate = node.path("deliveryDate").asLong();
            LocalDate lastTradeDate = Instant.ofEpochMilli(deliveryDate).atZone(ZoneId.systemDefault()).toLocalDate();
            Contract contract = Contract.builder()
                .name(symbol)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .productName(product.productName())
                .productClass(product.productClass())
                .exchange(product.exchange())
                .currency(product.currency())
                .type(ContractType.GATEWAY)
                .trading(true)
                .priceTick(product.priceTick())
                .volumeMultiple(product.volumeMultiple())
                .underlyingMultiple(product.underlyingMultiple())
                .underlyingSymbol(node.path("baseAsset").asText())
                .openDate(openDate)
                .lastTradeDate(lastTradeDate)
                .maxMarketOrderVolume(product.maxMarketOrderVolume())
                .minMarketOrderVolume(product.minMarketOrderVolume())
                .maxLimitOrderVolume(product.maxLimitOrderVolume())
                .minLimitOrderVolume(product.minLimitOrderVolume())
                .longMarginRatio(1)
                .shortMarginRatio(1)
                .minNotional(product.minNotional())
                .gatewayChannel(channel())
                .gatewayId(gatewayId)
                .build();
            contractMap.put(symbol, contract);
            ContractManager.add(contract);
            i++;
            if (i % 100 == 0) {
                log.info("{} 合约信息获取中... 第{}条", logInfo, i);
            }
        }
    }

    private void currentAllOpenOrders() {
        String result = umAccount.currentAllOpenOrders(new LinkedHashMap<>());
        log.info("{} 查询全部挂单 \n{}", logInfo, result);
        JsonNode data = JSONParser.read(result).path("data");
        for (JsonNode node : data) {
            String symbol = node.path("symbol").asText();
            String orderId = node.path("clientOrderId").asText();
            String orderSysId = node.path("orderId").asText();
            Order.OrderBuilder builder = Order.builder()
                .gatewayChannel(channel())
                .gatewayId(gatewayId)
                .orderId(orderId)
                .orderSysId(orderSysId)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .exchange(Exchange.BINANCE)
                .productClass(ProductClass.FUTURES)
                .currency(Currency.USDT.name());
            if ("LIMIT".equals(node.path("type").asText())) {
                builder.orderPriceType(OrderPriceType.OPT_LimitPrice);
            } else {
                builder.orderPriceType(OrderPriceType.OPT_AnyPrice);
            }
            Direction direction = "BUY".equals(node.path("side").asText()) ? Direction.D_Buy : Direction.D_Sell;
            builder.direction(direction);
            OffsetFlag offsetFlag;
            if (PositionDirection.PD_Long.text.equals(node.path("positionSide").asText())) {
                offsetFlag = direction.isBuy() ? OffsetFlag.OF_Open : OffsetFlag.OF_Close;
            } else {
                offsetFlag = direction.isBuy() ? OffsetFlag.OF_Close : OffsetFlag.OF_Open;
            }
            builder.offsetFlag(offsetFlag);
            if ("IOC".equals(node.path("timeInForce").asText())) {
                builder.timeCondition(TimeCondition.TC_IOC);
            } else {
                builder.timeCondition(TimeCondition.TC_GTC);
            }
            builder.price(node.path("price").asDouble());
            builder.stopPrice(node.path("stopPrice").asDouble());
            builder.tradedPrice(node.path("cumQuote").asDouble());
            double volume = node.path("origQty").asDouble();
            double tradedVolume = node.path("executedQty").asDouble();
            builder.volume(volume);
            builder.tradedVolume(volume - tradedVolume);

            long time = node.path("time").asLong();
            LocalDateTime orderTime = Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDateTime();
            builder.tradingDay(orderTime.toLocalDate());
            builder.orderDate(orderTime.toLocalDate());
            builder.orderTime(orderTime.toLocalTime());
            builder.orderStatusMsg(node.path("status").asText());
            builder.orderStatus(OrderStatus.OS_NoTradeQueueing);
            if (log.isTraceEnabled()) {
                log.trace("{} 挂单信息 \n{}", logInfo, builder.build());
            }
        }
    }

    private void orderTradeUpdate(JsonNode jsonNode) {
        log.info("{} 订单更新 \n{}", logInfo, jsonNode);
        long E = jsonNode.path("E").asLong();
        // 事件时间
        LocalDateTime eventTime = Instant.ofEpochMilli(E).atZone(ZoneId.systemDefault()).toLocalDateTime();
        JsonNode o = jsonNode.path("o");

        String symbol = o.path("s").asText();
        // 成交时间
        long T = o.path("T").asLong();
        LocalDateTime tradeTime = Instant.ofEpochMilli(T).atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 订单原始数量
        double q = o.path("q").asDouble();
        // 订单累计已成交量
        double z = o.path("z").asDouble();
        // 剩余数量
        double volumeTotal = q - z;
        // 订单末次成交价格
        double L = o.path("L").asDouble();
        Direction direction = "BUY".equals(o.path("S").asText()) ? Direction.D_Buy : Direction.D_Sell;
        OffsetFlag offsetFlag;
        if (PositionDirection.PD_Long.text.equals(o.path("ps").asText())) {
            offsetFlag = direction.isBuy() ? OffsetFlag.OF_Open : OffsetFlag.OF_Close;
        } else {
            offsetFlag = direction.isBuy() ? OffsetFlag.OF_Close : OffsetFlag.OF_Open;
        }
        Order.OrderBuilder builder = Order.builder()
            .gatewayChannel(channel())
            .gatewayId(gatewayId)
            .orderId(o.path("c").asText())
            .orderSysId(o.path("i").asText())
            .quoteSymbol(symbol)
            .tradingSymbol(symbol)
            .exchange(Exchange.BINANCE)
            .productClass(ProductClass.FUTURES)
            .currency(Currency.USDT.name())
            .orderPriceType("LIMIT".equals(o.path("o").asText()) ? OrderPriceType.OPT_LimitPrice : OrderPriceType.OPT_AnyPrice)
            .direction(direction)
            .offsetFlag(offsetFlag)
            .timeCondition("IOC".equals(o.path("f").asText()) ? TimeCondition.TC_IOC : TimeCondition.TC_GTC)
            .price(o.path("p").asDouble())
            .tradedPrice(L)
            .volume(q)
            .tradedVolume(z)
            .volumeTotal(volumeTotal)
            .tradeDate(tradeTime.toLocalDate())
            .tradeTime(tradeTime.toLocalTime())
            .tradeTimestamp(T)
            .updateSystemTimestamp(E);
        //订单当前状态
        String X = o.path("X").asText();
        if (X.equals("NEW")) {
            builder.tradingDay(eventTime.toLocalDate())
                .orderDate(eventTime.toLocalDate())
                .orderTime(eventTime.toLocalTime())
                .orderStatusMsg("该订单被交易引擎接受").orderStatus(OrderStatus.OS_Unknown);
        } else if (X.equals("PENDING_NEW")) {
            builder.orderStatusMsg("该订单处于待处理 (PENDING) 阶段，直到其所属订单组（order list） 中的 working order 完全成交")
                .orderStatus(OrderStatus.OS_NoTradeQueueing);
        } else if (X.equals("PARTIALLY_FILLED")) {
            builder.tradeDate(tradeTime.toLocalDate()).tradeTime(tradeTime.toLocalTime()).tradeTimestamp(T);
            builder.orderStatusMsg("部分订单已被成交").orderStatus(OrderStatus.OS_PartTradedQueueing);
        } else if (X.equals("FILLED")) {
            builder.tradeDate(tradeTime.toLocalDate()).tradeTime(tradeTime.toLocalTime()).tradeTimestamp(T);
            builder.orderStatusMsg("订单已完全成交").orderStatus(OrderStatus.OS_AllTraded);
        } else if (X.equals("CANCELED")) {
            builder.cancelTime(eventTime.toLocalTime()).cancelTimestamp(E);
            builder.orderStatusMsg("用户撤销了订单").orderStatus(OrderStatus.OS_Canceled);
        } else if (X.equals("REJECTED")) {
            builder.orderStatusMsg("订单没有被交易引擎接受，也没被处理").orderStatus(OrderStatus.OS_Rejected);
        }
        Order order = builder.build();
        log.info("{} 订单更新 \n{}", logInfo, order);
        //订单末次成交量
        double l = o.path("l").asDouble();
        if (l > 0) {
            Trade trade = Trade.builder()
                .gatewayChannel(order.gatewayChannel())
                .gatewayId(order.gatewayId())
                .orderId(order.orderId())
                .orderSysId(order.orderSysId())
                .tradeId(o.path("t").asText())
                .quoteSymbol(order.quoteSymbol())
                .tradingSymbol(order.tradingSymbol())
                .exchange(order.exchange())
                .productClass(order.productClass())
                .currency(order.currency())
                .direction(order.direction())
                .offsetFlag(order.offsetFlag())
                .price(L)
                .volume(l)
                .tradingDay(order.tradingDay())
                .tradeDate(tradeTime.toLocalDate())
                .tradeTime(tradeTime.toLocalTime())
                .tradeTimestamp(T)
                .tradeSystemTimestamp(E)
                .build();
            log.info("{} 成交记录 \n{}", logInfo, trade);
        }
    }
}
