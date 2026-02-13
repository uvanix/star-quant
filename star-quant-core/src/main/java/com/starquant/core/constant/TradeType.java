package com.starquant.core.constant;

public enum TradeType {

    TT_Unknown,              // 未知
    TT_SplitCombination,     // 组合持仓拆分为单一持仓,初始化不应包含该类型的持仓
    TT_Common,               // 普通成交
    TT_OptionsExecution,     // 期权执行
    TT_OTC,                  // OTC成交
    TT_EFPDerived,           // 期转现衍生成交
    TT_CombinationDerived,   // 组合衍生成交
    TT_BlockTrade,           // 大宗交易成交
}
