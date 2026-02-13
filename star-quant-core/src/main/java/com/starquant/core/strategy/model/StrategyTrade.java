package com.starquant.core.strategy.model;

import java.time.LocalDate;

public record StrategyTrade(
    String orderId,
    String contractName,
    LocalDate openDate,
    LocalDate closeDate,
    long tradeTimestamp,
    double volume,
    double profit,
    double commission
) {
}
