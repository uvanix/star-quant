package com.starquant.core.contract;

import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.gateway.GatewayManager;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import lombok.extern.slf4j.Slf4j;

import java.util.Objects;

@Slf4j
public record GatewayContract(Contract contract) implements IContract, TickAware {

    @Override
    public void onTick(Tick tick) {
        log.trace("{} 合约收到数据：{}", contract.unifiedSymbol(), tick);
    }

    @Override
    public boolean subscribe(String gatewayId) {
        log.info("网关 {} 合约订阅 {}", gatewayId, unifiedSymbol());
        return GatewayManager.getMarketGateway(gatewayId).subscribe(contract.tradingSymbol());
    }

    @Override
    public boolean unsubscribe(String gatewayId) {
        log.info("网关 {} 合约退订 {}", gatewayChannel(), unifiedSymbol());
        return GatewayManager.getMarketGateway(gatewayId).unsubscribe(contract.tradingSymbol());
    }

    @Override
    public int hashCode() {
        return Objects.hash(unifiedSymbol());
    }

    @Override
    public boolean equals(Object obj) {
        if (this == obj)
            return true;
        if (obj == null)
            return false;
        if (getClass() != obj.getClass())
            return false;
        GatewayContract other = (GatewayContract) obj;
        return Objects.equals(unifiedSymbol(), other.unifiedSymbol());
    }
}
