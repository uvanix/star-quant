package com.starquant.core.constant;

import lombok.AllArgsConstructor;

import java.time.temporal.ChronoUnit;

@AllArgsConstructor
public enum PeriodUnit {
    /**
     * Tick/Trade
     */
    TICK("t", ChronoUnit.MILLIS),
    /**
     * 秒
     */
    SECOND("s", ChronoUnit.SECONDS),
    /**
     * 分钟
     */
    MINUTE("m", ChronoUnit.MINUTES),
    /**
     * 小时
     */
    HOUR("h", ChronoUnit.HOURS),
    /**
     * 天
     */
    DAY("D", ChronoUnit.DAYS),
    /**
     * 周
     */
    WEEK("W", ChronoUnit.WEEKS),
    /**
     * 月
     */
    MONTH("M", ChronoUnit.MONTHS),
    /**
     * 年
     */
    YEAR("Y", ChronoUnit.YEARS);

    public final String symbol;
    public final ChronoUnit unit;
}
