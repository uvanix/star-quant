package com.starquant.core.contract;

import com.google.common.collect.HashBasedTable;
import com.google.common.collect.Table;
import com.starquant.core.IContract;
import com.starquant.core.constant.ContractType;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.model.Contract;
import lombok.experimental.UtilityClass;
import lombok.extern.slf4j.Slf4j;

import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.stream.Stream;

@Slf4j
@UtilityClass
public class ContractManager {

    private final Table<String, GatewayChannel, IContract> contractTable = HashBasedTable.create();

    public Stream<IContract> all() {
        return contractTable.values().stream();
    }

    public IContract add(Contract contract) {
        IContract c = switch (contract.type()) {
            case INDEX -> new IndexContract(contract);
            case PRIMARY -> new PrimaryContract(contract);
            case SECONDARY -> new SecondaryContract(contract);
            case OPTION_CHAIN -> new OptionChainContract(contract);
            default -> new GatewayContract(contract);
        };
        contractTable.put(c.symbol(), c.gatewayChannel(), c);
        return c;
    }

    public Optional<IContract> getOptional(String symbol, GatewayChannel channel) {
        return Optional.ofNullable(contractTable.get(symbol, channel));
    }

    public IContract get(String symbol, GatewayChannel channel) {
        return getOptional(symbol, channel)
            .orElseThrow(() -> new NoSuchElementException("未找到合约 " + symbol + "@" + channel));
    }

    public void addContractComposite(IContract contract) {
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
}
