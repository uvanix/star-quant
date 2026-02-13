package com.starquant.core.strategy.model;

import com.starquant.core.constant.PeriodUnit;
import com.starquant.core.constant.StrategyType;
import com.starquant.core.constant.StrategyUsage;
import lombok.Builder;
import org.slf4j.event.Level;

@Builder(toBuilder = true)
public record StrategyConfig(
    Level level,                // 日志级别
    String name,                // 策略名称
    StrategyType type,          // 策略类型
    StrategyUsage usage,        // 策略使用场景
    String[] unifiedSymbol,     // 绑定合约
    int barPeriod,              // K线周期
    PeriodUnit barUnit,         // K线周期单位
    int cacheBarCount,          // 缓存的Bar数据量
    int preparationDays,        // 数据预热天数
    double initBalance,         // 初始资金
    double orderVolume,         // 订单数量
    int intraBarPeriod,         // IntraBar周期
    PeriodUnit intraBarUnit,    // IntraBar周期单位
    PriceType priceType         // IntraBar价格类型
) {

    public Level level() {
        return level != null ? level : Level.INFO;
    }
}
