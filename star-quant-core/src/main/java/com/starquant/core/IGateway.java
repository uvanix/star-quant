package com.starquant.core;

import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ConnectionState;
import com.starquant.core.constant.GatewayUsage;
import com.starquant.core.model.Gateway;

public interface IGateway {

    /**
     * 网关配置
     */
    Gateway gateway();

    /**
     * 网关ID
     */
    default String gatewayId() {
        return gateway().getName();
    }

    /**
     * 网关渠道
     */
    default GatewayChannel channel() {
        return gateway().getChannel();
    }

    /**
     * 网关用途
     */
    default GatewayUsage usage() {
        return gateway().getUsage();
    }

    /**
     * 连接
     */
    void connect();

    /**
     * 断开
     */
    void disconnect();

    /**
     * 状态
     */
    ConnectionState getState();
}
