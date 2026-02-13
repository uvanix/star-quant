package com.starquant.core.strategy.model;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum PriceType {

    OPEN("开盘价"),
    CLOSE("收盘价"),
    HIGH("最高价"),
    LOW("最低价"),
    HL2("(H+L)/2"),
    HLC3("(H+L+C)/3"),
    HLCC4("(H+L+C+C)/4"),
    OHLC4("(O+H+L+C)/4"),
    OHLC("Bar价格轮询");

    public final String text;
}
