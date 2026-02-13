package com.starquant.admin.service.dto;

import com.fasterxml.jackson.annotation.JsonIgnore;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;
import org.springframework.util.Assert;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Schema(description = "结果集")
@Accessors(chain = true)
@Data
public class RSet {

    @Schema(description = "字段名")
    private String[] fields;

    @Schema(description = "数据集")
    private String[][] items;

    public int size() {
        return items.length;
    }

    @JsonIgnore
    public List<Map<String, Object>> toMapList() {
        List<Map<String, Object>> list = new ArrayList<>(size());
        for (int i = 0; i < size(); i++) {
            Map<String, Object> json = new HashMap<>();
            for (String field : getFields()) {
                json.put(field, fieldValue(field, i));
            }
            list.add(json);
        }
        return list;
    }

    private String fieldValue(String fieldName, int row) {
        int idx = fieldIndex(fieldName);
        return items[row][idx];
    }

    private int fieldIndex(String fieldName) {
        Assert.hasText(fieldName, "字段名不能为空");
        for (int i = 0; i < fields.length; i++) {
            if (fieldName.equals(fields[i]))
                return i;
        }
        throw new IllegalArgumentException("找不到字段：" + fieldName);
    }
}
