package com.starquant.core.constant;

public enum ForceCloseReason {

    FCR_Unknown, // 未知
    FCR_NotForceClose, // 非强平
    FCR_LackDeposit, // 资金不足
    FCR_ClientOverPositionLimit, // 客户超仓
    FCR_MemberOverPositionLimit, // 会员超仓
    FCR_NotMultiple, // 持仓非整数倍
    FCR_Violation, // 违规
    FCR_Other, // 其它
    FCR_PersonDeliver, // 自然人临近交割
    ;
}
