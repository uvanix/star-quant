package com.starquant.core.util;

import lombok.experimental.UtilityClass;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.time.temporal.TemporalAdjusters;

@UtilityClass
public class DateTimeUtil {

    public static long calBarStart(long timestamp, int period, ChronoUnit unit, LocalDateTime openTime) {
        if (period <= 0) {
            return timestamp;
        }
        ZonedDateTime time = Instant.ofEpochMilli(timestamp).atZone(ZoneId.systemDefault());
        return switch (unit) {
            case SECONDS, MINUTES, HOURS -> {
                ZonedDateTime open = ZonedDateTime.of(
                    time.toLocalTime().isBefore(openTime.toLocalTime())
                        ? time.toLocalDate().minusDays(1)
                        : time.toLocalDate(),
                    openTime.toLocalTime(), ZoneId.systemDefault()
                );
                long openTimestamp = open.toInstant().toEpochMilli();
                long timeSinceOpen = timestamp - openTimestamp;
                long unitDuration = unit.getDuration().toMillis();
                long periods = timeSinceOpen / (unitDuration * period);
                yield openTimestamp + periods * unitDuration * period;
            }
            case DAYS -> openTime.toLocalDate()
                .plusDays(ChronoUnit.DAYS.between(openTime, time) / period * period)
                .atTime(openTime.toLocalTime())
                .atZone(ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
            case WEEKS -> {
                LocalDate base = openTime.toLocalDate().with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
                long diff = ChronoUnit.WEEKS.between(base.atTime(openTime.toLocalTime()), time);
                long offset = diff / period * period;
                yield base.plusWeeks(offset)
                    .atTime(openTime.toLocalTime())
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            }
            case MONTHS -> {
                LocalDate base = openTime.toLocalDate().with(TemporalAdjusters.firstDayOfMonth());
                long diff = ChronoUnit.MONTHS.between(base.atTime(openTime.toLocalTime()), time);
                long offset = diff / period * period;
                yield base.plusMonths(offset)
                    .atTime(openTime.toLocalTime())
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            }
            case YEARS -> {
                LocalDate base = openTime.toLocalDate().with(TemporalAdjusters.firstDayOfYear());
                long diff = ChronoUnit.YEARS.between(base.atTime(openTime.toLocalTime()), time);
                long offset = diff / period * period;
                yield base.plusYears(offset)
                    .atTime(openTime.toLocalTime())
                    .atZone(ZoneId.systemDefault())
                    .toInstant()
                    .toEpochMilli();
            }
            default -> timestamp;
        };
    }

    public static long calIntraDayBarStart(long timestamp, int period, ChronoUnit unit) {
        return calBarStart(timestamp, period, unit, LocalDateTime.MIN);
    }
}
