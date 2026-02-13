package com.binance.connector.client;

import com.binance.connector.client.impl.spot.*;
import com.binance.connector.client.utils.WebSocketCallback;

public interface SpotWebsocketApiClient {
    void connect(WebSocketCallback callback);

    void close();

    WebSocketApiAccount account();

    WebSocketApiAuth auth();

    WebSocketApiGeneral general();

    WebSocketApiMarket market();

    WebSocketApiTrade trade();

    WebSocketApiUserDataStream userDataStream();
}
