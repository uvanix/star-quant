package com.starquant.core.util;

import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;

class DateTimeUtilTest {

    @Test
    public void test() {
        LocalDateTime openTime = LocalDate.MIN.atTime(9, 0);
        LocalDateTime dateTime = LocalDateTime.of(2025, 2, 10, 9, 0, 0, 0);
        long time, mills, start = dateTime.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli();
        for (int i = 0; i < 20000; i++) {
            mills = start + i * ChronoUnit.HOURS.getDuration().toMillis();
            time = DateTimeUtil.calBarStart(mills, 2, ChronoUnit.DAYS, openTime);

            System.out.println(
                mills + "\t"
                    + Instant.ofEpochMilli(mills).atZone(ZoneId.systemDefault()).toLocalDateTime()
                    + "\t\t"
                    + Instant.ofEpochMilli(time).atZone(ZoneId.systemDefault()).toLocalDateTime()
            );
        }
    }
}
