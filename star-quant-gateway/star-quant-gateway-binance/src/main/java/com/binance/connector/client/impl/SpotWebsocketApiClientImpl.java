package com.binance.connector.client.impl;

import com.binance.connector.client.SpotWebsocketApiClient;
import com.binance.connector.client.enums.Category;
import com.binance.connector.client.enums.DefaultUrls;
import com.binance.connector.client.exception.BinanceConnectorException;
import com.binance.connector.client.impl.spot.*;
import com.binance.connector.client.utils.RequestBuilder;
import com.binance.connector.client.utils.WebSocketApiRequestHandler;
import com.binance.connector.client.utils.WebSocketCallback;
import com.binance.connector.client.utils.WebSocketConnection;
import com.binance.connector.client.utils.signature.HmacSignatureGenerator;
import com.binance.connector.client.utils.signature.SignatureGenerator;
import okhttp3.OkHttpClient;
import okhttp3.Request;

import java.util.concurrent.TimeUnit;

public class SpotWebsocketApiClientImpl implements SpotWebsocketApiClient {

    private static final OkHttpClient client = new OkHttpClient.Builder()
        .pingInterval(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build();

    private final SignatureGenerator signatureGenerator;
    private final String apiKey;
    private final String baseUrl;
    private WebSocketConnection connection;
    private WebSocketApiRequestHandler requestHandler;

    public SpotWebsocketApiClientImpl(String apiKey, String secretKey, String baseUrl) {
        this(apiKey, new HmacSignatureGenerator(secretKey), baseUrl);
    }

    public SpotWebsocketApiClientImpl(String apiKey, SignatureGenerator signatureGenerator) {
        this(apiKey, signatureGenerator, DefaultUrls.WS_API_URL);
    }

    public SpotWebsocketApiClientImpl(String apiKey, SignatureGenerator signatureGenerator, String baseUrl) {
        this.apiKey = apiKey;
        this.signatureGenerator = signatureGenerator;
        this.baseUrl = baseUrl;
    }

    private void checkRequestHandler() {
        if (this.requestHandler == null) {
            throw new BinanceConnectorException("No WebSocket API connection to submit request. Please connect first.");
        }
    }

    @Override
    public void connect(WebSocketCallback callback) {
        Request request = RequestBuilder.buildWebsocketRequest(baseUrl);
        this.connection = new WebSocketConnection(callback, request, client);
        this.requestHandler = new WebSocketApiRequestHandler(this.connection, this.apiKey, this.signatureGenerator);
        this.connection.connect();
    }

    @Override
    public void close() {
        if (null != this.connection) {
            this.connection.close();
        }
    }

    @Override
    public WebSocketApiAccount account() {
        checkRequestHandler();
        return (WebSocketApiAccount) WebSocketApiModuleFactory.build(Category.ACCOUNT, this.requestHandler);
    }

    @Override
    public WebSocketApiAuth auth() {
        checkRequestHandler();
        return (WebSocketApiAuth) WebSocketApiModuleFactory.build(Category.AUTH, this.requestHandler);
    }

    @Override
    public WebSocketApiGeneral general() {
        checkRequestHandler();
        return (WebSocketApiGeneral) WebSocketApiModuleFactory.build(Category.GENERAL, this.requestHandler);
    }

    @Override
    public WebSocketApiMarket market() {
        checkRequestHandler();
        return (WebSocketApiMarket) WebSocketApiModuleFactory.build(Category.MARKET, this.requestHandler);
    }

    @Override
    public WebSocketApiTrade trade() {
        checkRequestHandler();
        return (WebSocketApiTrade) WebSocketApiModuleFactory.build(Category.TRADE, this.requestHandler);
    }

    @Override
    public WebSocketApiUserDataStream userDataStream() {
        checkRequestHandler();
        return (WebSocketApiUserDataStream) WebSocketApiModuleFactory.build(Category.USER_DATA_STREAM, this.requestHandler);
    }
}
