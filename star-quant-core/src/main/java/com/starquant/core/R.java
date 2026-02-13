package com.starquant.core;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.experimental.Accessors;

import java.io.Serial;
import java.io.Serializable;

@Schema(description = "响应结果")
@Accessors(chain = true)
@Data
public class R<T> implements Serializable {

    @Serial
    private static final long serialVersionUID = 1L;

    @Schema(description = "错误码")
    private int code;

    @Schema(description = "错误消息")
    private String msg;

    @Schema(description = "响应数据")
    private T data;

    public static <T> R<T> of(T data) {
        return new R<T>().setData(data);
    }

    public static <T> R<T> empty() {
        return new R<>();
    }
}
