package com.starquant.core;

import com.fasterxml.jackson.annotation.JsonGetter;
import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;

public interface Instrument {

    String quoteSymbol();

    String tradingSymbol();

    Exchange exchange();

    ProductClass productClass();

    String currency();

    GatewayChannel gatewayChannel();

    @JsonGetter
    default String unifiedSymbol() {
        return quoteSymbol() + "@" + exchange().name()
            + "@" + productClass().name()
            + "@" + gatewayChannel().name();
    }
}
