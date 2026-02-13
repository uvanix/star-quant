package com.starquant.core.constant;

public enum OffsetFlag {

    OF_Unknown, // 未知
    OF_Open, // 开仓
    OF_Close, // 平仓
    OF_ForceClose, // 强平
    OF_CloseToday, // 平今
    OF_CloseYesterday, // 平昨
    OF_ForceOff, // 强减
    OF_LocalForceClose, // 本地强平
    ;

    public boolean isOpen() {
        return this == OF_Open;
    }

    public boolean isClose() {
        return this != OF_Unknown && this != OF_Open;
    }
}
