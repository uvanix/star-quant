package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

import java.time.LocalTime;
import java.util.List;

@RequiredArgsConstructor
public enum TradeDuration {

    T_ALL(LocalTime.MIN, LocalTime.MAX),

    T2100_2300(LocalTime.of(21, 0), LocalTime.of(23, 0)),
    T2100_0100(LocalTime.of(21, 0), LocalTime.of(1, 0)),
    T2100_0230(LocalTime.of(21, 0), LocalTime.of(2, 30)),

    T0900_1015(LocalTime.of(9, 0), LocalTime.of(10, 15)),
    T1030_1130(LocalTime.of(10, 30), LocalTime.of(11, 30)),
    T0900_1130(LocalTime.of(9, 0), LocalTime.of(11, 30)),
    T0930_1130(LocalTime.of(9, 30), LocalTime.of(11, 30)),

    T1300_1500(LocalTime.of(13, 0), LocalTime.of(15, 0)),
    T1300_1515(LocalTime.of(13, 0), LocalTime.of(15, 15)),
    T1330_1500(LocalTime.of(13, 30), LocalTime.of(15, 0)),
    ;

    public final LocalTime start;
    public final LocalTime end;

    public static final List<TradeDuration> ALL_TIME = List.of(T_ALL);

    // 商品期货日盘
    public static final List<TradeDuration> DAY_TIME_1 = List.of(T0900_1015, T1030_1130, T1330_1500);
    // 股指期货日盘
    public static final List<TradeDuration> DAY_TIME_2 = List.of(T0930_1130, T1300_1500);
    // 国债期货日盘
    public static final List<TradeDuration> DAY_TIME_3 = List.of(T0930_1130, T1300_1515);
    // 广期所日盘
    public static final List<TradeDuration> DAY_TIME_4 = List.of(T0900_1130, T1330_1500);

    // 夜盘一
    public static final List<TradeDuration> NIGHT_TIME_1 = List.of(T2100_2300);
    // 夜盘二
    public static final List<TradeDuration> NIGHT_TIME_2 = List.of(T2100_0100);
    // 夜盘三
    public static final List<TradeDuration> NIGHT_TIME_3 = List.of(T2100_0230);
}
