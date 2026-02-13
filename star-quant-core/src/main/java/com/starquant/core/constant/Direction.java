package com.starquant.core.constant;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum Direction {

    D_Unknown("", 0, PositionDirection.PD_Unknown),      // 未知
    D_Buy("BUY", 1, PositionDirection.PD_Long),             // 买
    D_Sell("SELL", -1, PositionDirection.PD_Short),          // 卖
    ;

    public final String label;
    public final int factor;
    public final PositionDirection positionDirection;

    public boolean isBuy() {
        return this == D_Buy;
    }

    public boolean isSell() {
        return this == D_Sell;
    }
}
