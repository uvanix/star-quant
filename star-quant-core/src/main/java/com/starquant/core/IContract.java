package com.starquant.core;

import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;
import com.starquant.core.market.KLine;
import com.starquant.core.model.Contract;

public interface IContract {

    Contract contract();

    boolean subscribe(String gatewayId);

    boolean unsubscribe(String gatewayId);

    KLine minuteKLine();

    default String name() {
        return contract().name();
    }

    default String symbol() {
        return contract().quoteSymbol();
    }

    default Exchange exchange() {
        return contract().exchange();
    }

    default ProductClass productClass() {
        return contract().productClass();
    }

    default String productId() {
        return contract().productId();
    }

    default String unifiedSymbol() {
        return contract().unifiedSymbol();
    }

    default GatewayChannel gatewayChannel() {
        return contract().gatewayChannel();
    }
}
