package com.starquant.gateway.binance.spot;

import com.binance.connector.client.SpotClient;
import com.binance.connector.client.SpotWebsocketClient;
import com.binance.connector.client.enums.DefaultUrls;
import com.binance.connector.client.impl.SpotClientImpl;
import com.binance.connector.client.impl.SpotWebsocketClientImpl;
import com.binance.connector.client.impl.spot.Market;
import com.binance.connector.client.impl.spot.UserData;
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
import okhttp3.OkHttpClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;

@Slf4j
public class BinanceSpotTradeGatewayAdapter extends BinanceGatewayAbstract implements TradeGateway {

    private Timer accountInfoTimer;
    private Timer listenKeyTimer;

    private final Market market;
    private final UserData userData;
    private final com.binance.connector.client.impl.spot.Trade spotTrade;
    private final SpotWebsocketClient client;

    public BinanceSpotTradeGatewayAdapter(Gateway gateway) {
        super(gateway);
        SpotClient spotClient = new SpotClientImpl(
            settings.getApiKey(),
            settings.getSecretKey(),
            settings.isReal() ? DefaultUrls.PROD_URL : DefaultUrls.TESTNET_URL
        );
        this.market = spotClient.createMarket();
        this.userData = spotClient.createUserData();
        this.spotTrade = spotClient.createTrade();
        this.client = new SpotWebsocketClientImpl(
            new OkHttpClient.Builder()
                .pingInterval(15, TimeUnit.SECONDS)
                .retryOnConnectionFailure(true)
                .readTimeout(0, TimeUnit.MILLISECONDS)
                .build(),
            settings.isReal() ? DefaultUrls.WS_URL : DefaultUrls.TESTNET_WS_URL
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
        String listen = userData.createListenKey();
        String listenKey = JSONParser.read(listen).path("data").path("listenKey").asText();
        client.listenUserStream(listenKey, event -> {
            if (log.isTraceEnabled()) {
                log.trace("{} 账户信息推送 \n{}", logInfo, event);
            }
            JsonNode jsonNode = JSONParser.read(event);
            switch (jsonNode.path("e").asText()) {
                case "executionReport" -> orderTradeUpdate(jsonNode);
                case "outboundAccountPosition" -> log.info("{} 账户更新 \n{}", logInfo, jsonNode);
                case "balanceUpdate" -> log.info("{} 余额更新 \n{}", logInfo, jsonNode);
                default -> log.info("{} 未知事件 \n {}", logInfo, jsonNode);
            }
        });
        setState(ConnectionState.CONNECTED);
        doTimer(listenKey);
        CompletableFuture.runAsync(() -> log.info("{} 已连接", logInfo),
            CompletableFuture.delayedExecutor(3, TimeUnit.SECONDS));
    }

    private void doTimer(String listenKey) {
        listenKeyTimer = new Timer("Binance-Spot-ListenKeyTimer", true);
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("listenKey", listenKey);
        listenKeyTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                //延长listenKey有效期,有效期延长至本次调用后60分钟
                userData.extendListenKey(parameters);
            }
        }, 5000, 3000000);
        accountInfoTimer = new Timer("Binance-Spot-AccountInfoTimer", true);
        accountInfoTimer.scheduleAtFixedRate(new TimerTask() {
            @Override
            public void run() {
                try {
                    Map<String, Object> parameters = new HashMap<>();
                    parameters.put("omitZeroBalances", true); // 将隐藏所有零余额
                    String account = spotTrade.account(parameters);
                    if (log.isTraceEnabled()) {
                        log.trace("{} 账户信息 \n{}", logInfo, account);
                    }
                    JsonNode jsonNode = JSONParser.read(account).path("data");
                    long updateTime = jsonNode.path("updateTime").asLong();
                    for (JsonNode node : jsonNode) {
                        String asset = node.path("asset").asText();
                        double free = node.path("free").asDouble();
                        double locked = node.path("locked").asDouble();
                        Position pos = Position.builder()
                            .updateTimestamp(updateTime)
                            .gatewayChannel(channel())
                            .gatewayId(gatewayId)
                            .quoteSymbol(asset)
                            .tradingSymbol(asset)
                            .exchange(Exchange.BINANCE)
                            .productClass(ProductClass.SPOT)
                            .currency(asset)
                            .positionDirection(PositionDirection.PD_Long)
                            .position(free)
                            .frozen(locked)
                            .tdPosition(free)
                            .tdFrozen(locked)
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
        Map<String, Object> parameters = new HashMap<>();
        parameters.put("symbol", order.tradingSymbol());
        parameters.put("side", order.direction().label);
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
            String res = spotTrade.newOrder(parameters);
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
        Map<String, Object> parameters = new HashMap<>();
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
            String res = spotTrade.cancelOrder(parameters);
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
        String result = market.exchangeInfo(new HashMap<>());
        log.info("{} 查询交易规范信息 \n{}", logInfo, result);
        JsonNode jsonNode = JSONParser.read(result).path("data").path("symbols");
        for (JsonNode node : jsonNode) {
            String symbol = node.path("symbol").asText();
            Product.ProductBuilder builder = Product.builder()
                .productId(symbol)
                .productName(symbol)
                .exchange(Exchange.BINANCE)
                .productClass(ProductClass.SPOT)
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
            Contract contract = Contract.builder()
                .name(symbol)
                .quoteSymbol(symbol)
                .tradingSymbol(symbol)
                .productName(product.productName())
                .productClass(product.productClass())
                .exchange(product.exchange())
                .currency(product.currency())
                .type(ContractType.GATEWAY)
                .trading("TRADING".equals(node.path("status").asText()))
                .priceTick(product.priceTick())
                .volumeMultiple(product.volumeMultiple())
                .underlyingMultiple(product.underlyingMultiple())
                .underlyingSymbol(node.path("baseAsset").asText())
                .openDate(LocalDate.MIN)
                .lastTradeDate(LocalDate.MAX)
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
        }
    }

    private void currentAllOpenOrders() {
        String result = spotTrade.getOpenOrders(new HashMap<>());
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
                .productClass(ProductClass.SPOT)
                .currency(Currency.USDT.name());
            if ("LIMIT".equals(node.path("type").asText())) {
                builder.orderPriceType(OrderPriceType.OPT_LimitPrice);
            } else {
                builder.orderPriceType(OrderPriceType.OPT_AnyPrice);
            }
            if ("BUY".equals(node.path("side").asText())) {
                builder.direction(Direction.D_Buy).offsetFlag(OffsetFlag.OF_Open);
            } else {
                builder.direction(Direction.D_Sell).offsetFlag(OffsetFlag.OF_Close);
            }
            if ("IOC".equals(node.path("timeInForce").asText())) {
                builder.timeCondition(TimeCondition.TC_IOC);
            } else {
                builder.timeCondition(TimeCondition.TC_GTC);
            }
            builder.price(node.path("price").asDouble());
            builder.stopPrice(node.path("stopPrice").asDouble());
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
        String symbol = jsonNode.path("s").asText();
        long E = jsonNode.path("E").asLong();
        // 事件时间
        LocalDateTime eventTime = Instant.ofEpochMilli(E).atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 创建时间
        long O = jsonNode.path("O").asLong();
        LocalDateTime orderTime = Instant.ofEpochMilli(O).atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 成交时间
        long T = jsonNode.path("T").asLong();
        LocalDateTime tradeTime = Instant.ofEpochMilli(T).atZone(ZoneId.systemDefault()).toLocalDateTime();
        // 订单原始数量
        double q = jsonNode.path("q").asDouble();
        // 订单累计已成交量
        double z = jsonNode.path("z").asDouble();
        // 剩余数量
        double volumeTotal = q - z;
        // 订单末次成交价格
        double L = jsonNode.path("L").asDouble();
        Direction direction = "BUY".equals(jsonNode.path("S").asText()) ? Direction.D_Buy : Direction.D_Sell;
        Order.OrderBuilder builder = Order.builder()
            .gatewayChannel(channel())
            .gatewayId(gatewayId)
            .orderId(jsonNode.path("c").asText())
            .orderSysId(jsonNode.path("i").asText())
            .quoteSymbol(symbol)
            .tradingSymbol(symbol)
            .exchange(Exchange.BINANCE)
            .productClass(ProductClass.SPOT)
            .currency(Currency.USDT.name())
            .orderPriceType("LIMIT".equals(jsonNode.path("o").asText()) ? OrderPriceType.OPT_LimitPrice : OrderPriceType.OPT_AnyPrice)
            .direction(direction)
            .offsetFlag(direction.isBuy() ? OffsetFlag.OF_Open : OffsetFlag.OF_Close)
            .timeCondition("IOC".equals(jsonNode.path("f").asText()) ? TimeCondition.TC_IOC : TimeCondition.TC_GTC)
            .price(jsonNode.path("p").asDouble())
            .tradedPrice(L)
            .stopPrice(jsonNode.path("P").asDouble())
            .volume(q)
            .tradedVolume(z)
            .volumeTotal(volumeTotal)
            .tradingDay(orderTime.toLocalDate())
            .orderDate(orderTime.toLocalDate())
            .orderTime(orderTime.toLocalTime())
            .tradeDate(tradeTime.toLocalDate())
            .tradeTime(tradeTime.toLocalTime())
            .tradeTimestamp(T)
            .updateSystemTimestamp(E);
        //订单当前状态
        String X = jsonNode.path("X").asText();
        if (X.equals("NEW")) {
            builder.orderStatusMsg("该订单被交易引擎接受").orderStatus(OrderStatus.OS_Unknown);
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
            builder.orderStatusMsg(jsonNode.path("r").asText()).orderStatus(OrderStatus.OS_Rejected);
        }
        Order order = builder.build();
        log.info("{} 订单更新 \n{}", logInfo, order);
        //订单末次成交量
        double l = jsonNode.path("l").asDouble();
        if (l > 0) {
            Trade trade = Trade.builder()
                .gatewayChannel(order.gatewayChannel())
                .gatewayId(order.gatewayId())
                .orderId(order.orderId())
                .orderSysId(order.orderSysId())
                .tradeId(jsonNode.path("t").asText())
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
