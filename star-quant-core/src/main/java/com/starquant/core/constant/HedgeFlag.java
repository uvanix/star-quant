package com.starquant.core.constant;

public enum HedgeFlag {

    HF_Unknown, // 未知
    HF_Speculation, // 投机
    HF_Arbitrage, // 套利
    HF_Hedge, // 套保
    HF_MarketMaker, // 做市商
    HF_SpecHedge, // 第一腿投机第二腿套保 大商所专用
    HF_HedgeSpec, // 第一腿套保第二腿投机  大商所专用
    ;
}
