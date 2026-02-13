package com.starquant.gateway.binance;

import com.starquant.core.IGateway;
import com.starquant.core.constant.ConnectionState;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Gateway;
import com.starquant.core.model.Tick;
import lombok.Getter;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
public abstract class BinanceGatewayAbstract implements IGateway {

    protected final Gateway gateway;
    protected final BinanceGatewaySettings settings;

    protected final Map<String, Contract> contractMap = new ConcurrentHashMap<>();
    protected final Map<String, Tick> lastTickMap = new ConcurrentHashMap<>();

    protected String gatewayId;
    protected String logInfo;

    @Setter
    @Getter
    protected ConnectionState state = ConnectionState.DISCONNECTED;

    protected BinanceGatewayAbstract(Gateway gateway) {
        this.gateway = gateway;
        this.settings = (BinanceGatewaySettings) gateway.getSettings();
        this.gatewayId = gateway.getName();
        this.logInfo = gateway.getUsage().label + "网关-[" + gatewayId + "] [→] ";
        log.info(logInfo + "开始初始化");
    }

    @Override
    public Gateway gateway() {
        return gateway.setState(state);
    }
}
