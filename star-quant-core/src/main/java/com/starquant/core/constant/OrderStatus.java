package com.starquant.core.constant;

public enum OrderStatus {

    OS_Unknown,// 未知(柜台已收到)
    OS_AllTraded,// 全部成交(最终状态)
    OS_PartTradedQueueing,// 部分成交还在队列中
    OS_PartTradedNotQueueing,// 部分成交不在队列中(最终状态,历史产物目前不存在)
    OS_NoTradeQueueing,// 未成交还在队列中
    OS_NoTradeNotQueueing,// 未成交不在队列中(最终状态,历史产物目前不存在)
    OS_Canceled,// 撤单(最终状态)
    OS_NotTouched,// 尚未触发
    OS_Touched,// 已触发(最终状态)
    OS_Rejected,// 已拒绝(最终状态)
    OS_Local_UnSubmit,// 本地未提交
    OS_Local_Submitted,// 本地已提交
    OS_Local_UnCancel,// 本地未撤单
    OS_Local_Canceled,// 本地已撤单
    ;

    public boolean done() {
        return OS_Rejected == this || OS_Canceled == this || OS_AllTraded == this;
    }

    public boolean pending() {
        return OS_Unknown == this || OS_NoTradeQueueing == this || OS_PartTradedQueueing == this;
    }
}
