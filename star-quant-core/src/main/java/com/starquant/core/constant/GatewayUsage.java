package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum GatewayUsage {

    MARKET("行情"),
    TRADE("交易"),
    ;

    public final String label;
}
