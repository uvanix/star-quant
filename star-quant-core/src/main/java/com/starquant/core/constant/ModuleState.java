package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ModuleState {

    EMPTY("空仓"),
    HOLDING_LONG("多仓"),
    HOLDING_SHORT("空仓"),
    EMPTY_HEDGE("对冲锁仓"),              // 合约相同，持仓数量相等，方向相反
    HOLDING_HEDGE("套利持仓"),            // 合约不同，持仓数量相等，方向相反
    PLACING_ORDER("下单中"),
    PENDING_ORDER("挂单中"),
    CANCEL_ORDER("撤单中"),
    ;

    public final String label;

    public boolean isHolding() {
        return this == HOLDING_LONG || this == HOLDING_SHORT || this == HOLDING_HEDGE;
    }

    public boolean isWaiting() {
        return this == PENDING_ORDER || this == CANCEL_ORDER;
    }

    public boolean isOrdering() {
        return this == PLACING_ORDER || isWaiting();
    }

    public boolean isEmpty() {
        return this == EMPTY || this == EMPTY_HEDGE;
    }
}
