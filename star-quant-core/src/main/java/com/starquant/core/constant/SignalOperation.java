package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum SignalOperation {

    BUY_OPEN("多开", Direction.D_Buy),
    SELL_OPEN("空开", Direction.D_Sell),
    BUY_CLOSE("多平", Direction.D_Buy),
    SELL_CLOSE("空平", Direction.D_Sell),
    ;

    private final String label;
    private final Direction direction;
}
