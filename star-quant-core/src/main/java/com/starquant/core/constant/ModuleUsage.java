package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum ModuleUsage {

    PLAYBACK("回测"),
    SIMULATION("模拟"),
    REAL("实盘"),
    ;

    public final String label;
}
