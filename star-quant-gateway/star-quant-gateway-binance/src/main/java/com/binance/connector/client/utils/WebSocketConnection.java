package com.binance.connector.client.utils;

import com.binance.connector.client.exception.BinanceConnectorException;
import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import okhttp3.*;

import java.io.EOFException;
import java.util.concurrent.atomic.AtomicInteger;

@Slf4j
public class WebSocketConnection extends WebSocketListener {

    private static final AtomicInteger connectionCounter = new AtomicInteger(0);
    private static final int NORMAL_CLOSURE_STATUS = 1000;

    private final OkHttpClient client;
    private final WebSocketCallback callback;
    private final Request request;
    private final String streamName;
    private final Object mutex;
    @Getter
    private final int connectionId;
    @Getter
    private boolean sessionStatus;
    private WebSocket webSocket;

    public WebSocketConnection(WebSocketCallback callback, Request request, OkHttpClient client) {
        this.client = client;
        this.callback = callback;
        this.request = request;
        this.connectionId = WebSocketConnection.connectionCounter.incrementAndGet();
        this.streamName = request.url().host() + request.url().encodedPath();
        this.mutex = new Object();
    }

    public void connect() {
        synchronized (mutex) {
            if (null == webSocket) {
                log.info("[Connection {}] Connecting to {}", connectionId, streamName);
            } else {
                log.info("[Connection {}] Reconnecting to {}", connectionId, streamName);
            }
            client.newWebSocket(request, this);
        }
    }

    public void close() {
        if (null != webSocket) {
            log.info("[Connection {}] Closing connection to {}", connectionId, streamName);
            webSocket.close(NORMAL_CLOSURE_STATUS, null);
        }
    }

    public void send(String message) {
        if (null == webSocket) {
            throw new BinanceConnectorException("Connection " + connectionId + " stream " + streamName + " not open...");
        }
        webSocket.send(message);
    }

    @Override
    public void onOpen(WebSocket ws, Response response) {
        log.info("[Connection {}] Connected to {}", connectionId, streamName);
        webSocket = ws;
        callback.onOpen();
    }

    @Override
    public void onClosing(WebSocket ws, int code, String reason) {
        log.info("[Connection {}] Closing {}, code={} reason={}", connectionId, streamName, code, reason);
        if (NORMAL_CLOSURE_STATUS != code) {
            this.close();
            this.connect();
        }
    }

    @Override
    public void onClosed(WebSocket ws, int code, String reason) {
        log.info("[Connection {}] Closed {}, code={} reason={}", connectionId, streamName, code, reason);
        callback.onClosed();
    }

    @Override
    public void onMessage(WebSocket ws, String text) {
        if (text.contains("authorizedSince")) {
            this.sessionStatus = JSONParser.read(text).path("result").path("authorizedSince").asBoolean();
        }
        callback.onMessage(text);
    }

    @Override
    public void onFailure(WebSocket ws, Throwable t, Response response) {
        log.error("[Connection {}] Failure {}", connectionId, streamName, t);
        if (t instanceof EOFException) {
            this.close();
            this.connect();
        } else {
            callback.onFailure();
        }
    }
}
