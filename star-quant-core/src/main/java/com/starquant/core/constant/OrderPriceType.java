package com.starquant.core.constant;

public enum OrderPriceType {

    OPT_Unknown, // 未知
    OPT_AnyPrice, // 任意价
    OPT_LimitPrice, // 限价
    OPT_BestPrice, // 最优价
    OPT_LastPrice, // 最新价
    OPT_LastPricePlusOneTicks, // 最新价浮动上浮1个ticks
    OPT_LastPricePlusTwoTicks, // 最新价浮动上浮2个ticks
    OPT_LastPricePlusThreeTicks, // 最新价浮动上浮3个ticks
    OPT_AskPrice1, // 卖一价
    OPT_AskPrice1PlusOneTicks, // 卖一价浮动上浮1个ticks
    OPT_AskPrice1PlusTwoTicks, // 卖一价浮动上浮2个ticks
    OPT_AskPrice1PlusThreeTicks, //  卖一价浮动上浮3个ticks
    OPT_BidPrice1, // 买一价
    OPT_BidPrice1PlusOneTicks, // 买一价浮动上浮1个ticks
    OPT_BidPrice1PlusTwoTicks, // 买一价浮动上浮2个ticks
    OPT_BidPrice1PlusThreeTicks, // 买一价浮动上浮3个ticks
    OPT_FiveLevelPrice, // 五档价
    ;
}
