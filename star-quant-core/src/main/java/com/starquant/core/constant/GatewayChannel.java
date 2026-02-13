package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum GatewayChannel {

    CTP("CTP", true),

    BINANCE_FUTURES("币安合约", true),

    BINANCE_SPOT("币安现货", true),

    BINANCE_MARGIN("币安杠杆", false),
    ;

    public final String label;
    public final boolean market;
}
