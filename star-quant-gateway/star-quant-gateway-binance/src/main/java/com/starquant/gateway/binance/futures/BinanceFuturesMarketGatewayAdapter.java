package com.starquant.gateway.binance.futures;

import com.binance.connector.client.enums.DefaultUrls;
import com.binance.connector.client.impl.UMFuturesWebsocketClientImpl;
import com.binance.connector.client.utils.JSONParser;
import com.binance.connector.client.utils.WebSocketCallback;
import com.fasterxml.jackson.databind.JsonNode;
import com.starquant.core.constant.ConnectionState;
import com.starquant.core.constant.Currency;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.gateway.MarketGateway;
import com.starquant.core.model.Gateway;
import com.starquant.core.model.Tick;
import com.starquant.gateway.binance.BinanceGatewayAbstract;
import lombok.extern.slf4j.Slf4j;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.*;

@Slf4j
public class BinanceFuturesMarketGatewayAdapter extends BinanceGatewayAbstract implements MarketGateway {

    private final UMFuturesWebsocketClientImpl client;
    private final Map<String, Integer> steamsMap = new HashMap<>();
    private volatile long lastUpdateTickTime = System.currentTimeMillis();

    public BinanceFuturesMarketGatewayAdapter(Gateway gateway) {
        super(gateway);
        this.client = new UMFuturesWebsocketClientImpl(
            settings.isReal() ? DefaultUrls.USDM_WS_URL : DefaultUrls.USDM_UAT_WSS_URL
        );
    }

    @Override
    public void connect() {
        log.info("{} 期货连接中...", logInfo);
        if (state == ConnectionState.CONNECTED) {
            return;
        }
        setState(ConnectionState.CONNECTING);
        for (String symbol : gateway.getSubscribedContracts()) {
            subscribe(symbol);
        }
        setState(ConnectionState.CONNECTED);
    }

    @Override
    public void disconnect() {
        log.info("{} 期货断开连接...", logInfo);
        setState(ConnectionState.DISCONNECTING);
        client.closeAllConnections();
        setState(ConnectionState.DISCONNECTED);
    }

    @Override
    public boolean subscribe(String symbol) {
        int tickerStreamId = getSymbolStreams(symbol);
        steamsMap.put(symbol, tickerStreamId);
        log.info("{} {} 期货合约订阅成功", logInfo, symbol);
        return true;
    }

    @Override
    public boolean unsubscribe(String symbol) {
        Iterator<Map.Entry<String, Integer>> iterator = steamsMap.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<String, Integer> next = iterator.next();
            if (next.getKey().equals(symbol)) {
                client.closeConnection(next.getValue());
                iterator.remove();
                log.info("{} {} 期货合约退订成功", logInfo, next.getKey());
            }
        }
        return true;
    }

    @Override
    public boolean isActive() {
        return System.currentTimeMillis() - lastUpdateTickTime < 3000;
    }

    @Override
    public Optional<Tick> lastTick(String symbol) {
        return Optional.ofNullable(lastTickMap.get(symbol));
    }

    private int getSymbolStreams(String symbol) {
        List<String> streams = new ArrayList<>();
        // 同一价格、同一方向、同一时间(100ms计算)的trade会被聚合为一条
        String aggTrade = String.format("%s@aggTrade", symbol);
        streams.add(aggTrade);
        // 有限档深度信息
        String depth = String.format("%s@depth5@100ms", symbol);
        streams.add(depth);

        List<Double> bidPrice = new ArrayList<>();
        List<Double> askPrice = new ArrayList<>();
        List<Number> bidVolume = new ArrayList<>();
        List<Number> askVolume = new ArrayList<>();

        return client.combineStreams(streams, new WebSocketCallback() {
            @Override
            public void onOpen() {
                state = ConnectionState.CONNECTED;
            }

            @Override
            public void onClosed() {
                state = ConnectionState.DISCONNECTED;
            }

            @Override
            public void onMessage(String event) {
                lastUpdateTickTime = System.currentTimeMillis();
                if (log.isTraceEnabled()) {
                    log.trace("{} 合约事件推送 \n{}", logInfo, event);
                }
                try {
                    JsonNode jsonNode = JSONParser.read(event);
                    String stream = jsonNode.path("stream").asText();
                    JsonNode data = jsonNode.path("data");
                    if (aggTrade.equals(stream)) {
                        long actionTimestamp = data.path("T").asLong();
                        LocalDateTime actionTime = Instant.ofEpochMilli(actionTimestamp)
                            .atZone(ZoneId.systemDefault())
                            .toLocalDateTime();
                        String pair = data.path("s").asText();
                        double price = data.path("p").asDouble();
                        double volume = data.path("q").asDouble();
                        Tick tick = Tick.builder()
                            .gatewayId(gatewayId)
                            .gatewayChannel(channel())
                            .quoteSymbol(pair)
                            .tradingSymbol(pair)
                            .exchange(Exchange.BINANCE)
                            .productClass(ProductClass.FUTURES)
                            .currency(Currency.USDT.name())
                            .systemTimestamp(lastUpdateTickTime)
                            .actionTimestamp(actionTimestamp)
                            .actionTime(actionTime.toLocalTime())
                            .actionDay(actionTime.toLocalDate())
                            .tradingDay(actionTime.toLocalDate())
                            .lastTradeDate(LocalDate.MAX)
                            .openDate(LocalDate.MIN.atTime(Exchange.BINANCE.openTime))
                            .priceTick(Double.NaN)
                            .lastPrice(price)
                            .volume(volume)
                            .volumeDelta(volume)
                            .bidPrice(bidPrice)
                            .bidVolume(bidVolume)
                            .askPrice(askPrice)
                            .askVolume(askVolume)
                            .build();
                        log.info("{} 行情数据转Tick {}", logInfo, tick);
                        lastTickMap.put(pair, tick);
                    } else if (depth.equals(stream)) {
                        bidPrice.clear();
                        bidVolume.clear();
                        for (JsonNode node : data.path("b")) {
                            bidPrice.add(node.path(0).asDouble());
                            bidVolume.add(node.path(1).asDouble());
                        }
                        askPrice.clear();
                        askVolume.clear();
                        for (JsonNode node : data.path("a")) {
                            askPrice.add(node.path(0).asDouble());
                            askVolume.add(node.path(1).asDouble());
                        }
                    }
                } catch (Exception e) {
                    log.error("{} ws订阅异常", logInfo, e);
                }
            }
        });
    }
}
