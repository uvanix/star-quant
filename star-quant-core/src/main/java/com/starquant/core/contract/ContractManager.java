package com.starquant.core.contract;

import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Stream;

@Slf4j
@UtilityClass
public class ContractManager {

    private final Map<String, IContract> contractMap = new HashMap<>(8192);

    public void onTick(Tick tick) {
        get(tick.unifiedSymbol()).ifPresent(c -> {
            if (c instanceof TickAware tickAware) {
                tickAware.onTick(tick);
            }
        });
    }

    public void add(Contract contract) {
        String unifiedSymbol = contract.unifiedSymbol();
        if (contractMap.containsKey(unifiedSymbol)) {
            return;
        }
        IContract c = new GatewayContract(contract);
        contractMap.put(unifiedSymbol, c);
    }

    public Optional<IContract> get(String unifiedSymbol) {
        return Optional.ofNullable(contractMap.get(unifiedSymbol));
    }

    public Optional<IContract> get(String symbol, GatewayChannel channel) {
        return all().filter(p -> p.gatewayChannel() == channel && p.symbol().equals(symbol)).findFirst();
    }

    public Stream<IContract> all() {
        return contractMap.values().stream();
    }

    public void loadContractGroup(GatewayChannel gatewayChannel) {
        // 聚合期货合约

        // 聚合期权合约
    }
}
