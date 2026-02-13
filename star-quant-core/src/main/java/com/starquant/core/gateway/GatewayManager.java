package com.starquant.core.gateway;

import com.starquant.core.IGateway;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.GatewayUsage;
import com.starquant.core.model.Gateway;
import com.starquant.core.model.form.FormField;
import com.starquant.core.model.form.FormParameter;
import com.starquant.core.trade.TradeAccount;
import com.starquant.core.trade.TradeManager;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.*;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Stream;

@Slf4j
@UtilityClass
public class GatewayManager {

    private static final Map<GatewayChannel, Object> settingsMap = new EnumMap<>(GatewayChannel.class);
    private static final Map<GatewayChannel, GatewayFactory> factoryMap = new EnumMap<>(GatewayChannel.class);
    private static final Map<String, IGateway> gatewayMap = new ConcurrentHashMap<>();

    public void addFactory(GatewayChannel channel, GatewayFactory factory) {
        log.info("注册 {} 网关工厂", channel);
        factoryMap.put(channel, factory);
    }

    public GatewayFactory getFactory(GatewayChannel channel) {
        return Optional.ofNullable(factoryMap.get(channel))
            .orElseThrow(() -> new IllegalStateException("没有该渠道的网关类型: " + channel));
    }

    public List<FormField> getSettings(GatewayChannel channel) {
        Object settings = settingsMap.get(channel);
        if (Objects.nonNull(settings) && settings instanceof FormParameter form) {
            return new ArrayList<>(form.getFormField().values());
        }
        return List.of();
    }

    public IGateway create(Gateway gateway) {
        log.info("{}-{}-{} 开始加载...", gateway.getName(), gateway.getChannel(), gateway.getUsage());
        settingsMap.put(gateway.getChannel(), gateway.getSettings());
        GatewayFactory factory = getFactory(gateway.getChannel());
        IGateway gate = factory.newInstance(gateway);
        gatewayMap.put(gateway.getName(), gate);
        if (gate instanceof TradeGateway tradeGateway) {
            TradeAccount account = new TradeAccount(tradeGateway);
            TradeManager.add(account);
        }
        if (gateway.isAutoConnect()) {
            log.info("{}-{}-{} 自动连接...", gateway.getName(), gateway.getChannel(), gateway.getUsage());
            gate.connect();
        }
        return gate;
    }

    public boolean remove(String gatewayId) {
        IGateway gate = gatewayMap.remove(gatewayId);
        return Objects.nonNull(gate);
    }

    public IGateway get(String gatewayId) {
        return Optional.ofNullable(gatewayMap.get(gatewayId))
            .orElseThrow(() -> new NoSuchElementException("网关不存在: " + gatewayId));
    }

    public MarketGateway getMarketGateway(String gatewayId) {
        return Optional.ofNullable(gatewayMap.get(gatewayId))
            .filter(MarketGateway.class::isInstance)
            .map(MarketGateway.class::cast)
            .orElseThrow(() -> new NoSuchElementException("行情网关不存在: " + gatewayId));
    }

    public TradeGateway getTradeGateway(String gatewayId) {
        return Optional.ofNullable(gatewayMap.get(gatewayId))
            .filter(TradeGateway.class::isInstance)
            .map(TradeGateway.class::cast)
            .orElseThrow(() -> new NoSuchElementException("交易网关不存在: " + gatewayId));
    }

    public Stream<IGateway> gateways() {
        return gatewayMap.values().stream();
    }

    public List<Gateway> tradeGateways() {
        return gateways().filter(p -> p.usage() == GatewayUsage.TRADE).map(IGateway::gateway).toList();
    }
}
