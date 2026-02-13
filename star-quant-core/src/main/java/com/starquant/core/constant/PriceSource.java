package com.starquant.core.constant;

public enum PriceSource {

    PSRC_Unknown,      // 未知
    PSRC_LastPrice,    // 前成交价
    PSRC_Buy,          // 买委托价
    PSRC_Sell,         // 卖委托价
    PSRC_OTC,          // 场外成交价
}
