package com.binance.connector.client.utils;

@FunctionalInterface
public interface WebSocketCallback {

    void onMessage(String data);

    default void onOpen() {
    }

    default void onClosed() {
    }

    default void onFailure() {
        onClosed();
    }
}
