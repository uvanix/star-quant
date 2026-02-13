package com.binance.connector.client.utils;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;

import java.util.ArrayList;

@UtilityClass
public class JSONParser {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();

    static {
        // 对象的所有字段全部列入
        OBJECT_MAPPER.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        // 取消默认转换timestamps形式
        OBJECT_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        // 忽略空Bean转json的错误
        OBJECT_MAPPER.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 忽略 在json字符串中存在，但是在java对象中不存在对应属性的情况。防止错误
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
    }

    public static ObjectMapper mapper() {
        return OBJECT_MAPPER;
    }

    @SneakyThrows
    public static String toJson(Object obj) {
        if (null == obj) {
            return "{}";
        }
        return OBJECT_MAPPER.writeValueAsString(obj);
    }

    @SneakyThrows
    public static JsonNode read(String json) {
        return OBJECT_MAPPER.readTree(json);
    }

    public static String getJSONArray(ArrayList<?> symbols, String key) {
        try {
            return mapper().valueToTree(symbols).toString();
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException(String.format("[JSONParser] Failed to convert \"%s\" to JSON array", key));
        }
    }

    public static ObjectNode addKeyValue(ObjectNode parameters, String key, Object value) {
        if (parameters == null) {
            parameters = mapper().createObjectNode();
        }
        return parameters.set(key, mapper().valueToTree(value));
    }

    @SneakyThrows
    public static <T> T toObject(String json, Class<T> clazz) {
        if (null == json || clazz == null) {
            return null;
        }
        if (clazz.isAssignableFrom(String.class)) {
            return (T) json;
        } else if (clazz.isPrimitive()) {
            return OBJECT_MAPPER.convertValue(json, clazz);
        }
        return OBJECT_MAPPER.readValue(json, clazz);
    }
}
