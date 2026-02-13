package com.starquant.core.constant;

public enum StrategyUsage {

    PLAYBACK,            // 回测
    SIMULATION,          // 模拟
    REAL,                // 实盘
    ;

    public boolean playback() {
        return this == PLAYBACK;
    }
}
