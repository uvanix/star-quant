package com.binance.connector.client;

import com.binance.connector.client.utils.WebSocketCallback;

import java.util.List;

public interface FuturesWebsocketClient {
    void closeConnection(int streamId);

    void closeAllConnections();

    int listenUserStream(String listenKey, WebSocketCallback callback);

    int combineStreams(List<String> streams, WebSocketCallback callback);

    int symbolTicker(String symbol, WebSocketCallback callback);

    int klineStream(String symbol, String interval, WebSocketCallback callback);

    int aggTradeStream(String symbol, WebSocketCallback callback);

    int miniTickerStream(String symbol, WebSocketCallback callback);

    int allTickerStream(WebSocketCallback callback);

    int allMiniTickerStream(WebSocketCallback callback);

    int bookTicker(String symbol, WebSocketCallback callback);

    int allBookTickerStream(WebSocketCallback callback);

    int partialDepthStream(String symbol, int levels, int speed, WebSocketCallback callback);

    int diffDepthStream(String symbol, int speed, WebSocketCallback callback);

    int markPriceStream(String symbol, int speed, WebSocketCallback callback);

    int continuousKlineStream(String pair, String interval, String contractType, WebSocketCallback callback);

    int forceOrderStream(String symbol, WebSocketCallback callback);

    int allForceOrderStream(WebSocketCallback callback);
}
