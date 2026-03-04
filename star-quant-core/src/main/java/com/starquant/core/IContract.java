package com.starquant.core;

import com.starquant.core.constant.ContractType;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.market.KLine;
import com.starquant.core.model.Contract;
import com.starquant.core.model.Tick;

import java.time.LocalDate;
import java.util.List;

public interface IContract extends TickAware {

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

    Contract contract();

    default List<IContract> members() {
        throw new UnsupportedOperationException();
    }

    default void add(IContract contract) {
        members().add(contract);
    }

    default boolean subscribe(String gatewayId) {
        boolean success = false;
        for (IContract c : members()) {
            success = c.subscribe(gatewayId);
        }
        return success;
    }

    default boolean unsubscribe(String gatewayId) {
        boolean success = false;
        for (IContract c : members()) {
            success = c.unsubscribe(gatewayId);
        }
        return success;
    }

    KLine minuteKLine();

    @Override
    default void onTick(Tick tick) {
        if (contract().tradingSymbol().equals(tick.tradingSymbol())) {
            minuteKLine().onTick(tick);
        }
    }

    default String name() {
        return contract().name();
    }

    default String symbol() {
        return contract().quoteSymbol();
    }

    default ProductClass productClass() {
        return contract().productClass();
    }

    default String productId() {
        return contract().productId();
    }

    default Exchange exchange() {
        return contract().exchange();
    }

    default GatewayChannel gatewayChannel() {
        return contract().gatewayChannel();
    }

    default String unifiedSymbol() {
        return contract().unifiedSymbol();
    }
}
