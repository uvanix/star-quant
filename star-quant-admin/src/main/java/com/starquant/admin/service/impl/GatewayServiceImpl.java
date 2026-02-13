package com.starquant.admin.service.impl;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starquant.admin.repository.GatewayEntityRepository;
import com.starquant.admin.repository.entity.GatewayEntity;
import com.starquant.admin.service.GatewayService;
import com.starquant.core.IGateway;
import com.starquant.core.constant.ConnectionState;
import com.starquant.core.constant.GatewayUsage;
import com.starquant.core.gateway.GatewayFactory;
import com.starquant.core.gateway.GatewayManager;
import com.starquant.core.model.Gateway;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.util.Arrays;
import java.util.List;
import java.util.Objects;

@Slf4j
@Service
@RequiredArgsConstructor
public class GatewayServiceImpl implements GatewayService {

    private final ObjectMapper objectMapper;
    private final GatewayEntityRepository repository;
    private final ObjectProvider<GatewayFactory> objectProvider;

    @Override
    public List<Gateway> list(GatewayUsage usage) {
        return GatewayManager.gateways().filter(p -> p.usage() == usage).map(IGateway::gateway).toList();
    }

    @Override
    public boolean create(Gateway gateway) {
        log.info("创建网关 {}-{}-{}", gateway.getName(), gateway.getChannel(), gateway.getUsage());
        if (null == gateway.getSettings()) {
            throw new IllegalArgumentException("网关设置不能为空");
        }
        if (repository.existsById(gateway.getName())) {
            throw new IllegalStateException("已存在同名网关，不能重复创建");
        }
        GatewayEntity gatewayEntity = convertTo(gateway);
        gateway.setSettings(gatewayEntity.getSettings());
        GatewayManager.create(gateway);
        repository.save(gatewayEntity);
        return true;
    }

    @Override
    public boolean update(Gateway gateway) {
        log.info("更新网关(先删除在创建) {}-{}-{}", gateway.getName(), gateway.getChannel(), gateway.getUsage());
        if (GatewayManager.remove(gateway.getName())) {
            repository.deleteById(gateway.getName());
        }
        return create(gateway);
    }

    @Override
    public boolean delete(String gatewayId) {
        IGateway gate = GatewayManager.get(gatewayId);
        if (ConnectionState.CONNECTED == gate.getState()) {
            throw new IllegalStateException("非断开状态的网关不能删除");
        }
        Gateway gateway = gate.gateway();
        log.info("删除网关 {}-{}-{}", gateway.getName(), gateway.getChannel(), gateway.getUsage());
        if (GatewayUsage.MARKET == gateway.getUsage()) {
            for (Gateway g : GatewayManager.tradeGateways()) {
                if (Objects.isNull(g.getMarketGatewayId())) {
                    continue;
                }
                if (gatewayId.equals(g.getMarketGatewayId())) {
                    throw new IllegalStateException("仍有账户网关与本行情网关存在绑定关系，请先解除绑定！");
                }
            }
        } else {
            // TODO 策略绑定的交易账户存在绑定关系
        }
        if (GatewayManager.remove(gatewayId)) {
            repository.deleteById(gatewayId);
            return true;
        }
        return false;
    }

    @Override
    public void connect(String gatewayId) {
        log.info("连接网关 {}", gatewayId);
        GatewayManager.get(gatewayId).connect();
    }

    @Override
    public void disconnect(String gatewayId) {
        log.info("断开网关 {}", gatewayId);
        GatewayManager.get(gatewayId).disconnect();
    }

    @Override
    public boolean subscribe(String gatewayId, String symbol) {
        return GatewayManager.getMarketGateway(gatewayId).subscribe(symbol);
    }

    @Override
    public boolean unsubscribe(String gatewayId, String symbol) {
        return GatewayManager.getMarketGateway(gatewayId).unsubscribe(symbol);
    }

    @SneakyThrows
    public GatewayEntity convertTo(Gateway gateway) {
        return new GatewayEntity()
            .setName(gateway.getName())
            .setDesc(gateway.getDesc())
            .setChannel(gateway.getChannel())
            .setUsage(gateway.getUsage())
            .setAutoConnect(gateway.isAutoConnect())
            .setMarketGatewayId(gateway.getMarketGatewayId())
            .setSubscribedContracts(String.join(",", gateway.getSubscribedContracts()))
            .setSettings(objectMapper.writeValueAsString(gateway.getSettings()));
    }

    @SneakyThrows
    public Gateway convertTo(GatewayEntity gateway) {
        return new Gateway()
            .setName(gateway.getName())
            .setDesc(gateway.getDesc())
            .setChannel(gateway.getChannel())
            .setUsage(gateway.getUsage())
            .setAutoConnect(gateway.isAutoConnect())
            .setMarketGatewayId(gateway.getMarketGatewayId())
            .setSubscribedContracts(Arrays.stream(gateway.getSubscribedContracts().split(","))
                .filter(StringUtils::hasText)
                .toList()
            )
            .setSettings(gateway.getSettings());
    }

    @PostConstruct
    public void loadGateway() {
        for (GatewayFactory factory : objectProvider) {
            GatewayManager.addFactory(factory.channel(), factory);
        }
        List<GatewayEntity> list = repository.findAll();
        log.info("开始加载行情网关...");
        for (GatewayEntity gateway : list) {
            if (GatewayUsage.MARKET == gateway.getUsage()) {
                GatewayManager.create(convertTo(gateway));
            }
        }
        log.info("开始加载交易网关...");
        for (GatewayEntity gateway : list) {
            if (GatewayUsage.TRADE == gateway.getUsage()) {
                GatewayManager.create(convertTo(gateway));
            }
        }
    }
}
