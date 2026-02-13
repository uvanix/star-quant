package com.starquant.core.model;

import com.starquant.core.constant.PeriodUnit;
import org.springframework.util.StringUtils;

public record BarPeriod(
    int period,
    PeriodUnit unit
) {

    public static BarPeriod parse(String symbol) {
        if (StringUtils.hasText(symbol)) {
            for (PeriodUnit periodUnit : PeriodUnit.values()) {
                if (symbol.endsWith(periodUnit.symbol)) {
                    int p = Integer.parseInt(symbol.substring(0, symbol.length() - 1));
                    return new BarPeriod(p, periodUnit);
                }
            }
        }
        return new BarPeriod(0, PeriodUnit.TICK);
    }
}
