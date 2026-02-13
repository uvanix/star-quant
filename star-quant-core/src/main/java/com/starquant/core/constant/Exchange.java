package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

import java.time.LocalTime;

@RequiredArgsConstructor
public enum Exchange {

    CZCE("郑商所", LocalTime.of(9, 0)),        // 郑州商品交易所
    DCE("大商所", LocalTime.of(9, 0)),         // 大连商品交易所
    SHFE("上期所", LocalTime.of(9, 0)),        // 上海期货交易所
    INE("上期能源", LocalTime.of(9, 0)),       // 上海国际能源交易中心
    CFFEX("中金所", LocalTime.of(9, 30)),      // 中国金融期货交易所
    GFEX("广期所", LocalTime.of(9, 0)),        // 广州期货交易所

    BINANCE("币安", LocalTime.of(8, 0)),
    OKX("欧易", LocalTime.of(8, 0)),
    ;

    public final String label;
    public final LocalTime openTime;

    public static Exchange of(String id) {
        for (Exchange value : values()) {
            if (value.name().equals(id)) {
                return value;
            }
        }
        throw new IllegalArgumentException("not found " + id);
    }
}
