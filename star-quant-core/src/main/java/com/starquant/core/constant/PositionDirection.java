package com.starquant.core.constant;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum PositionDirection {

    PD_Unknown("UNKNOWN"),   // 未知
    PD_Net("BOTH"),          // 净
    PD_Long("LONG"),         // 多
    PD_Short("SHORT"),       // 空
    ;

    public final String text;

    public static PositionDirection of(String text) {
        for (PositionDirection value : values()) {
            if (value.text.equals(text)) {
                return value;
            }
        }
        return PD_Unknown;
    }
}
