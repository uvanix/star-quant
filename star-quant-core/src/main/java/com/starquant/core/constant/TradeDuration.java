package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

import java.time.LocalTime;

@RequiredArgsConstructor
public enum TradeDuration {

    T_NULL(null, null),
    T_ALL(LocalTime.MIN, LocalTime.MAX),

    T2100_2300(LocalTime.of(21, 0), LocalTime.of(23, 0)),
    T2100_0100(LocalTime.of(21, 0), LocalTime.of(1, 0)),
    T2100_0230(LocalTime.of(21, 0), LocalTime.of(2, 30)),

    T0900_1500(LocalTime.of(9, 0), LocalTime.of(15, 0)),
    T0930_1500(LocalTime.of(9, 30), LocalTime.of(15, 0)),
    T0930_1515(LocalTime.of(9, 30), LocalTime.of(15, 15)),
    ;

    public final LocalTime start;
    public final LocalTime end;
}
