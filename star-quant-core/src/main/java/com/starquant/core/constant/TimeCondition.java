package com.starquant.core.constant;

public enum TimeCondition {

    TC_Unknown, // 未知
    TC_IOC, // 立即完成，否则撤销
    TC_GFS, // 本节有效
    TC_GFD, // 当日有效
    TC_GTD, // 指定日期前有效
    TC_GTC, // 撤销前有效
    TC_GFA, // 集合竞价有效
    ;
}
