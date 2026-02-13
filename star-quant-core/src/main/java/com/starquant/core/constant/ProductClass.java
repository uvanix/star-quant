package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ProductClass {

    UNKNOWN("未知"),
    EQUITY("股票"),
    FUTURES("期货"),
    OPTION("期货期权"),
    INDEX("指数"),
    COMBINATION("组合"),
    BOND("债券"),
    FOREX("外汇"),
    DEFER("展期"),
    ETF("ETF"),
    WARRANTS("权证"),
    SPREAD("价差"),
    FUND("基金"),
    EFP("期转现"),
    SPOT("现货"),
    SPOT_OPTION("现货期权"),
    MARGIN("币币杠杆"),
    SWAP("永续合约"),
    ;

    public final String label;
}
