package com.starquant.core.constant;

import java.time.format.DateTimeFormatter;

public interface DateTimeConstant {
    String DT_FORMAT_WITH_MS = "yyyy-MM-dd HH:mm:ss.SSS";
    String DT_FORMAT_WITH_MS_INT = "yyyyMMddHHmmssSSS";
    String DT_FORMAT = "yyyy-MM-dd HH:mm:ss";
    String DT_FORMAT_INT = "yyyyMMddHHmmss";

    String T_FORMAT_WITH_MS_INT = "HHmmssSSS";
    String T_FORMAT_WITH_MS = "HH:mm:ss.SSS";
    String T_FORMAT_INT = "HHmmss";
    String T_FORMAT = "HH:mm:ss";
    String D_FORMAT_INT = "yyyyMMdd";
    String D_FORMAT = "yyyy-MM-dd";
    String YMD_FORMAT_INT = "yyMMdd";

    DateTimeFormatter DT_FORMAT_WITH_MS_FORMATTER = DateTimeFormatter.ofPattern(DT_FORMAT_WITH_MS);
    DateTimeFormatter DT_FORMAT_WITH_MS_INT_FORMATTER = DateTimeFormatter.ofPattern(DT_FORMAT_WITH_MS_INT);
    DateTimeFormatter DT_FORMAT_FORMATTER = DateTimeFormatter.ofPattern(DT_FORMAT);
    DateTimeFormatter DT_FORMAT_INT_FORMATTER = DateTimeFormatter.ofPattern(DT_FORMAT_INT);

    DateTimeFormatter T_FORMAT_WITH_MS_INT_FORMATTER = DateTimeFormatter.ofPattern(T_FORMAT_WITH_MS_INT);
    DateTimeFormatter T_FORMAT_WITH_MS_FORMATTER = DateTimeFormatter.ofPattern(T_FORMAT_WITH_MS);
    DateTimeFormatter T_FORMAT_INT_FORMATTER = DateTimeFormatter.ofPattern(T_FORMAT_INT);
    DateTimeFormatter T_FORMAT_FORMATTER = DateTimeFormatter.ofPattern(T_FORMAT);
    DateTimeFormatter D_FORMAT_INT_FORMATTER = DateTimeFormatter.ofPattern(D_FORMAT_INT);
    DateTimeFormatter D_FORMAT_FORMATTER = DateTimeFormatter.ofPattern(D_FORMAT);

    DateTimeFormatter YMD_FORMAT_INT_FORMATTER = DateTimeFormatter.ofPattern(YMD_FORMAT_INT);
}
