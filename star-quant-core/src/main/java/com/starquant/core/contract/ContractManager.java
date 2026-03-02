package com.starquant.core.contract;

import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.constant.ContractType;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.HashMap;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

@Slf4j
@UtilityClass
public class ContractManager {

    private final Map<String, IContract> contractMap = new HashMap<>(8192);

    public Stream<IContract> all() {
        return contractMap.values().stream();
    }

    public IContract add(Contract contract) {
        IContract c = switch (contract.type()) {
            case INDEX -> new IndexContract(contract);
            case PRIMARY -> new PrimaryContract(contract);
            case SECONDARY -> new SecondaryContract(contract);
            case OPTION_CHAIN -> new OptionChainContract(contract);
            default -> new GatewayContract(contract);
        };
        contractMap.put(contract.unifiedSymbol(), c);
        return c;
    }

    public Optional<IContract> getOptional(String unifiedSymbol) {
        return Optional.ofNullable(contractMap.get(unifiedSymbol));
    }

    public Optional<IContract> getOptional(String symbol, GatewayChannel channel) {
        return all().filter(p -> p.gatewayChannel() == channel && p.symbol().equals(symbol)).findFirst();
    }

    public IContract get(String symbol, GatewayChannel channel) {
        return getOptional(symbol, channel).orElseThrow(() -> new NoSuchElementException("未找到合约" + symbol + "@" + channel));
    }

    public void loadContractGroup(IContract contract) {
        if (ProductClass.FUTURES == contract.productClass()) {
            // 聚合期货指数合约
            String indexSymbol = ContractType.INDEX.symbol(contract.productId());
            getOptional(indexSymbol, contract.gatewayChannel())
                .filter(p -> p instanceof IndexContract)
                .map(IndexContract.class::cast)
                .ifPresent(p -> p.add(contract));
            // 聚合期货主连合约
            String primarySymbol = ContractType.PRIMARY.symbol(contract.productId());
            getOptional(primarySymbol, contract.gatewayChannel())
                .filter(p -> p instanceof PrimaryContract)
                .map(PrimaryContract.class::cast)
                .ifPresent(p -> p.add(contract));
            // 聚合期货次主连合约
            String secondarySymbol = ContractType.SECONDARY.symbol(contract.productId());
            getOptional(secondarySymbol, contract.gatewayChannel())
                .filter(p -> p instanceof SecondaryContract)
                .map(SecondaryContract.class::cast)
                .ifPresent(p -> p.add(contract));
        } else if (ProductClass.FUTURES == contract.productClass()) {
            // 聚合期权合约
            String optionSymbol = ContractType.OPTION_CHAIN.symbol(contract.productId());
            getOptional(optionSymbol, contract.gatewayChannel())
                .filter(p -> p instanceof OptionChainContract)
                .map(OptionChainContract.class::cast)
                .ifPresent(p -> p.add(contract));
        }
    }

    public void onTick(Tick tick) {
        getOptional(tick.unifiedSymbol()).ifPresent(c -> {
            if (c instanceof TickAware tickAware) {
                tickAware.onTick(tick);
            }
        });
    }
}
