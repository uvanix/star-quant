package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ContractType {

    GATEWAY("", "", false),
    INDEX("0000", "指数", true),
    PRIMARY("9999", "主连", true),
    SECONDARY("9998", "次主连", true),
    OPTION_CHAIN("_OCC#", "期权链", true),
    SWAP("", "永续", false),
    DELIVER("_", "交割", true),
    SPREAD("-", "价差", true),
    ;

    public final String code;
    public final String label;
    public final boolean composite;

    public String name(String name) {
        return name + label;
    }

    public String symbol(String symbol) {
        return symbol + code;
    }
}
