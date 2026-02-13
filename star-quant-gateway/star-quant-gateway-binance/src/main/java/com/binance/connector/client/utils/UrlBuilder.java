package com.binance.connector.client.utils;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

public final class UrlBuilder {

    private static final int DIFF_TILL_POSITION_INDEX = 1;
    private static final int MAX_DECIMAL_DIGITS = 30;
    private static DecimalFormat df;

    private UrlBuilder() {
    }

    private static DecimalFormat getFormatter() {
        if (null == df) {
            // Overrides the default Locale
            DecimalFormatSymbols symbols = new DecimalFormatSymbols(Locale.ENGLISH);
            df = new DecimalFormat("#,##0.###", symbols);
            df.setMaximumFractionDigits(MAX_DECIMAL_DIGITS);
            df.setGroupingUsed(false);
        }
        return df;
    }

    public static String buildFullUrl(String baseUrl, String urlPath,
                                      Map<String, Object> parameters) {
        StringBuilder sb = new StringBuilder(baseUrl).append(urlPath);
        if (parameters != null && !parameters.isEmpty()) {
            sb.append("?");
            sb.append(joinQueryParameters(parameters));
        }
        return sb.toString();
    }

    public static String joinQueryParameters(Map<String, Object> params) {
        return joinQueryParameters(new StringBuilder(), params).toString();
    }

    public static StringBuilder joinQueryParameters(StringBuilder sb, Map<String, Object> params) {
        if (params != null && !params.isEmpty()) {
            params.keySet().forEach(key -> {
                sb.append(key);
                sb.append("=");
                String value;
                if (params.get(key) instanceof Double) {
                    value = getFormatter().format(params.get(key));
                } else if (params.get(key) instanceof List<?> list) {
                    value = list.stream().map(Object::toString).collect(Collectors.joining(","));
                } else {
                    value = params.get(key).toString();
                }
                sb.append(URLEncoder.encode(value, StandardCharsets.UTF_8));
                sb.append("&");
            });
            sb.deleteCharAt(sb.length() - DIFF_TILL_POSITION_INDEX);
        }
        return sb;
    }

    public static String buildStreamUrl(String baseUrl, List<String> streams) {
        StringBuilder sb = new StringBuilder(baseUrl).append("/stream");
        if (streams != null && !streams.isEmpty()) {
            sb.append("?streams=");
            sb.append(joinStreamUrls(streams));
        }
        return sb.toString();
    }

    public static String joinStreamUrls(List<String> streams) {
        return joinStreamUrls(new StringBuilder(), streams).toString();
    }

    public static StringBuilder joinStreamUrls(StringBuilder sb, List<String> streams) {
        if (streams != null && !streams.isEmpty()) {
            for (String stream : streams) {
                sb.append(stream);
                sb.append("/");
            }
            sb.deleteCharAt(sb.length() - DIFF_TILL_POSITION_INDEX);
        }
        return sb;
    }

    public static String buildTimestamp() {
        return String.valueOf(System.currentTimeMillis());
    }
}
