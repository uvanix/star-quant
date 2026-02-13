package com.starquant.core.gateway;

import com.starquant.core.IGateway;
import com.starquant.core.model.Tick;

import java.util.Optional;

public interface MarketGateway extends IGateway {

    /**
     * 订阅合约
     */
    boolean subscribe(String symbol);

    /**
     * 退订合约
     */
    boolean unsubscribe(String symbol);

    /**
     * 检测是否有行情数据
     */
    boolean isActive();

    /**
     * 合约最新Tick
     */
    Optional<Tick> lastTick(String symbol);
}
