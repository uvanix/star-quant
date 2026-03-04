package com.starquant.core.contract;

import com.starquant.core.BarAware;
import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.constant.PeriodUnit;
import com.starquant.core.gateway.GatewayManager;
import com.starquant.core.market.KLine;
import com.starquant.core.model.Bar;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import lombok.extern.slf4j.Slf4j;

import java.util.List;
import java.util.Objects;

@Slf4j
public class GatewayContract implements IContract, TickAware, BarAware {

    private final Contract contract;
    private final KLine minueKLine;

    public GatewayContract(Contract contract) {
        this.contract = contract;
        this.minueKLine = new KLine(1, PeriodUnit.MINUTE, 120, this::onBar);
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

    @Override
    public Contract contract() {
        return contract;
    }

    @Override
    public List<IContract> members() {
        return List.of(this);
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
    public KLine minuteKLine() {
        return minueKLine;
    }

    @Override
    public void onTick(Tick tick) {
        minueKLine.onTick(tick);
    }

    @Override
    public void onBar(Bar bar) {
        log.info("Bar合成 {}", bar);
    }
}
