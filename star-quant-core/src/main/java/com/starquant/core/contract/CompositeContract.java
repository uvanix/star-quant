package com.starquant.core.contract;

import com.starquant.core.BarAware;
import com.starquant.core.IContract;
import com.starquant.core.TickAware;
import com.starquant.core.constant.ContractType;
import com.starquant.core.model.Contract;

import java.time.LocalDate;
import java.util.List;

public interface CompositeContract extends IContract, TickAware, BarAware {

    default Contract buildContract(ContractType type, Contract contract, boolean trading) {
        String quoteSymbol = contract.quoteSymbol().replaceAll("\\d+$", type.code);
        String name = contract.name().replaceAll("\\d+$", type.label);
        return contract.toBuilder()
            .quoteSymbol(quoteSymbol)
            .trading(trading)
            .type(type)
            .name(name)
            .lastTradeDate(LocalDate.MAX)
            .build();
    }

    List<IContract> members();

    default void add(IContract contract) {
        members().add(contract);
    }

    @Override
    default boolean subscribe(String gatewayId) {
        boolean success = false;
        for (IContract c : members()) {
            success = c.subscribe(gatewayId);
        }
        return success;
    }

    @Override
    default boolean unsubscribe(String gatewayId) {
        boolean success = false;
        for (IContract c : members()) {
            success = c.unsubscribe(gatewayId);
        }
        return success;
    }
}
