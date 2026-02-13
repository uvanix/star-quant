package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ContractType {

    GATEWAY("", ""),
    INDEX("0000", "指数"),
    PRIMARY("9999", "主连"),
    SECONDARY("9998", "次主连"),
    SWAP("", "永续"),
    DELIVER("_", "交割"),
    SPREAD("-", "价差"),
    OPTION_CHAIN("OCC#", "期权链"),
    ;

    public final String code;
    public final String label;
}
