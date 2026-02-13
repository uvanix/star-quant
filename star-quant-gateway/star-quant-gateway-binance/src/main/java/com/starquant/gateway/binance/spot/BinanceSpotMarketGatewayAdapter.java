package com.starquant.gateway.binance.spot;

import com.binance.connector.client.SpotWebsocketClient;
import com.binance.connector.client.enums.DefaultUrls;
import com.binance.connector.client.impl.SpotWebsocketClientImpl;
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
import okhttp3.OkHttpClient;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.TimeUnit;

@Slf4j
public class BinanceSpotMarketGatewayAdapter extends BinanceGatewayAbstract implements MarketGateway {

    private final SpotWebsocketClient client;
    private final List<Integer> streamIdList = new ArrayList<>();
    private volatile long lastUpdateTickTime = System.currentTimeMillis();

    public BinanceSpotMarketGatewayAdapter(Gateway gateway) {
        super(gateway);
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
        log.info("{} 现货连接中...", logInfo);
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
        log.info("{} 现货断开连接...", logInfo);
        setState(ConnectionState.DISCONNECTING);
        client.closeAllConnections();
        setState(ConnectionState.DISCONNECTED);
    }

    @Override
    public boolean subscribe(String symbol) {
        int tickerStreamId = getSymbolStreams(symbol.toLowerCase());
        streamIdList.add(tickerStreamId);
        log.info("{} {} 现货合约订阅成功", logInfo, symbol);
        return true;
    }

    @Override
    public boolean unsubscribe(String symbol) {
        Iterator<Integer> iterator = streamIdList.iterator();
        while (iterator.hasNext()) {
            client.closeConnection(iterator.next());
            iterator.remove();
            log.info("{} {} 现货合约退订成功", logInfo, symbol);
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
        // 逐笔交易推送每一笔成交的信息
        String trade = String.format("%s@trade", symbol);
        streams.add(trade);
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
                setState(ConnectionState.CONNECTED);
            }

            @Override
            public void onClosed() {
                setState(ConnectionState.DISCONNECTED);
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
                    if (trade.equals(stream)) {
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
                            .productClass(ProductClass.SPOT)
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
                        lastTickMap.put(pair, tick);
                    } else if (depth.equals(stream)) {
                        bidPrice.clear();
                        bidVolume.clear();
                        for (JsonNode node : data.path("bids")) {
                            bidPrice.add(node.path(0).asDouble());
                            bidVolume.add(node.path(1).asDouble());
                        }
                        askPrice.clear();
                        askVolume.clear();
                        for (JsonNode node : data.path("asks")) {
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
