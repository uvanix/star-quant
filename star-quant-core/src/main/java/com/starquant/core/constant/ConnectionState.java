package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ConnectionState {

    CONNECTING("连接中"),
    CONNECTED("已连接"),
    DISCONNECTING("断开中"),
    DISCONNECTED("已断开");

    public final String label;
}
