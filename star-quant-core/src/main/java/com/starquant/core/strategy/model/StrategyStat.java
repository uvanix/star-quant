package com.starquant.core.strategy.model;

import lombok.Builder;

import java.time.LocalDate;

@Builder(toBuilder = true)
public record StrategyStat(
    double initBalance,                   // 初始余额
    double holdingMargin,                 // 持仓保证金
    double holdingProfit,                 // 持仓盈亏
    double availableAmount,               // 可用余额
    double accCloseProfit,                // 累计平仓盈亏
    double accCommission,                 // 累计手续费
    double maxProfit,                     // 最大盈利
    double maxDrawback,                   // 最大回撤
    double accDealVolume,                 // 累计开平仓手数（开平仓一手算1）
    double accWinCount,                   // 累计盈利次数
    double accLossCount,                  // 累计亏损次数
    double accWinAmount,                  // 累计盈利/毛利润
    double accLossAmount,                 // 累计亏损/毛亏损
    double winningRatio,                  // 胜率
    double earningPerLoss,                // 盈亏比
    double avgEarning,                    // 平均盈亏
    double annualizedRateOfReturn,        // 年化收益率
    double sharpRate,                     // 夏普比率
    double sortinoRatio,                  // 索提诺比率
    LocalDate firstOpenDay,               // 首次开仓日
    LocalDate lastCloseDay                // 末次平仓日
) {
}
