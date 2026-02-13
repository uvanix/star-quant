package com.starquant.core.constant;

public enum ContingentCondition {
    CC_Unknown, // 未知
    CC_Immediately, // 立即
    CC_Touch, // 止损
    CC_TouchProfit, // 止赢
    CC_ParkedOrder, // 预埋单
    CC_LastPriceGreaterThanStopPrice, // 最新价大于条件价
    CC_LastPriceGreaterEqualStopPrice, // 最新价大于等于条件价
    CC_LastPriceLesserThanStopPrice, // 最新价小于条件价
    CC_LastPriceLesserEqualStopPrice, // 最新价小于等于条件价
    CC_AskPriceGreaterThanStopPrice, // 卖一价大于条件价
    CC_AskPriceGreaterEqualStopPrice, // 卖一价大于等于条件价
    CC_AskPriceLesserThanStopPrice, // 卖一价小于条件价
    CC_AskPriceLesserEqualStopPrice, // 卖一价小于等于条件价
    CC_BidPriceGreaterThanStopPrice, // 买一价大于条件价
    CC_BidPriceGreaterEqualStopPrice, // 买一价大于等于条件价
    CC_BidPriceLesserThanStopPrice, // 买一价小于条件价
    CC_BidPriceLesserEqualStopPrice, // 买一价小于等于条件价
    CC_LocalLastPriceLesserEqualStopPrice, // (本地)最新价小于等于条件价
    CC_LocalLastPriceGreaterEqualStopPrice, // (本地)最新价大于等于条件价
    ;
}
