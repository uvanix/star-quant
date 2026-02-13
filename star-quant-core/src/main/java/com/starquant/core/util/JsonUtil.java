package com.starquant.core.util;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.*;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.SneakyThrows;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.TreeSet;

@Slf4j
@UtilityClass
public class JsonUtil {

    private static final ObjectMapper OBJECT_MAPPER = new ObjectMapper();
    private static final String STANDARD_FORMAT = "yyyy-MM-dd HH:mm:ss";

    static {
        // 对象的所有字段全部列入
        OBJECT_MAPPER.setSerializationInclusion(JsonInclude.Include.ALWAYS);
        // 取消默认转换timestamps形式
        OBJECT_MAPPER.configure(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS, false);
        // 忽略空Bean转json的错误
        OBJECT_MAPPER.configure(SerializationFeature.FAIL_ON_EMPTY_BEANS, false);
        // 所有的日期格式都统一为以下的样式，即yyyy-MM-dd HH:mm:ss
        OBJECT_MAPPER.setDateFormat(new SimpleDateFormat(STANDARD_FORMAT));
        // 忽略 在json字符串中存在，但是在java对象中不存在对应属性的情况。防止错误
        OBJECT_MAPPER.configure(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES, false);
        OBJECT_MAPPER.registerModule(new JavaTimeModule());
    }

    @SneakyThrows
    public static JsonNode getJsonNode(String json) {
        return OBJECT_MAPPER.readTree(json);
    }

    public static String toString(Object obj) {
        if (null == obj) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Parse Object to String error : {}", e.getMessage());
            return null;
        }
    }

    public static String toStringPretty(Object obj) {
        if (null == obj) {
            return null;
        }
        try {
            return OBJECT_MAPPER.writerWithDefaultPrettyPrinter().writeValueAsString(obj);
        } catch (JsonProcessingException e) {
            log.error("Parse Object to String error : {}", e.getMessage());
            return null;
        }
    }

    public static <T> T toObject(String json, Class<T> clazz) {
        if (null == json || clazz == null) {
            return null;
        }
        if (clazz.isAssignableFrom(String.class)) {
            return (T) json;
        } else if (clazz.isPrimitive()) {
            return OBJECT_MAPPER.convertValue(json, clazz);
        }
        try {
            return OBJECT_MAPPER.readValue(json, clazz);
        } catch (JsonProcessingException e) {
            log.error("Parse String to Object error : {}", e.getMessage());
            return null;
        }
    }

    public static <T> T toObject(String json, TypeReference<T> typeReference) {
        if (null == json || typeReference == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, typeReference);
        } catch (JsonProcessingException e) {
            log.error("Parse String to Object error : {}", e.getMessage());
            return null;
        }
    }

    public static <T> T toObject(String json, JavaType javaType) {
        if (null == json || javaType == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, javaType);
        } catch (JsonProcessingException e) {
            log.error("Parse String to Object error : {}", e.getMessage());
            return null;
        }
    }

    public static <T> List<T> toList(String json, Class<T> clazz) {
        if (null == json || clazz == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, getConstructParametricType(ArrayList.class, clazz));
        } catch (JsonProcessingException e) {
            log.error("Parse String to Object error : {}", e.getMessage());
            return null;
        }
    }

    public static JavaType getConstructParametricType(Class<?> parametrized, Class<?>... parameterClasses) {
        return OBJECT_MAPPER.getTypeFactory().constructParametricType(parametrized, parameterClasses);
    }

    public static <T> HashSet<T> toHashSet(String json, Class<T> clazz) {
        if (null == json || clazz == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, getConstructParametricType(HashSet.class, clazz));
        } catch (JsonProcessingException e) {
            log.error("Parse String to Object error : {}", e.getMessage());
            return null;
        }
    }

    public static <T> TreeSet<T> toTreeSet(String json, Class<T> clazz) {
        if (null == json || clazz == null) {
            return null;
        }
        try {
            return OBJECT_MAPPER.readValue(json, getConstructParametricType(TreeSet.class, clazz));
        } catch (JsonProcessingException e) {
            log.error("Parse String to Object error : {}", e.getMessage());
            return null;
        }
    }
}
