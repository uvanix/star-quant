package com.starquant.core.strategy;

import com.starquant.core.constant.*;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import org.slf4j.LoggerFactory;

import java.time.*;
import java.util.List;
import java.util.stream.Stream;

class ManualTradingStrategyTest {

    public static void main(String[] args) {
        Contract contract = Contract.builder()
            .name("黄金")
            .quoteSymbol("au")
            .tradingSymbol("au")
            .exchange(Exchange.SHFE)
            .productClass(ProductClass.FUTURES)
            .currency(Currency.CNY.name())
            .type(ContractType.GATEWAY)
            .build();

        StrategyContext strategyContext = new StrategyContext(
            LoggerFactory.getILoggerFactory(), "手工交易",
            StrategyUsage.SIMULATION,
            1, PeriodUnit.MINUTE, 100,
            1000000, LocalDate.now(), null,
            List.of(contract)
        );
        ManualTradingStrategy strategy = new ManualTradingStrategy(strategyContext);
        strategyContext.setStrategy(strategy);

        // 模拟Tick数据
        Instant baseTime = LocalDateTime.of(LocalDate.now(), LocalTime.of(9, 0))
            .atZone(ZoneId.systemDefault()).toInstant();

        Stream.iterate(baseTime,
            t -> t.atZone(ZoneId.systemDefault()).toLocalTime().isBefore(LocalTime.of(10, 15, 1)),
            t -> t.plusMillis(500)
        ).forEach(t -> {
                LocalDateTime time = t.atZone(ZoneId.systemDefault()).toLocalDateTime();
                strategyContext.onTick(Tick.builder().actionTimestamp(t.toEpochMilli())
                    .actionTime(time.toLocalTime())
                    .actionDay(time.toLocalDate())
                    .tradingDay(time.toLocalDate())
                    .quoteSymbol(contract.quoteSymbol())
                    .tradingSymbol(contract.tradingSymbol())
                    .exchange(contract.exchange())
                    .productClass(contract.productClass())
                    .currency(contract.currency())
                    .lastPrice(100.0 + Math.random())
                    .volumeDelta(100)
                    .build()
                );
            }
        );
    }
}
