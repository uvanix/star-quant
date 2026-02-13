package com.starquant.core.model;

import lombok.Builder;

@Builder(toBuilder = true)
public record Account(
    long updateTimestamp,         // 更新时间戳
    String gatewayId,             // 网关id
    String accountId,             // 投资者帐号
    String currency,              // 币种
    double balance,               // 期货结算准备金
    double available,             // 可用资金
    double currMargin,            // 当前保证金总额
    double commission,            // 手续费
    double closeProfit,           // 平仓盈亏
    double positionProfit,        // 持仓盈亏
    double deposit,               // 入金金额
    double withdraw,              // 出金金额
    double frozenMargin,          // 冻结的保证金
    double frozenCash,            // 冻结的资金
    double frozenCommission,      // 冻结的手续费
    double preDeposit,            // 上次存款额
    double preBalance,            // 上次结算准备金
    double preMargin              // 上次占用的保证金
) {
}
