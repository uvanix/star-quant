package com.starquant.gateway.binance.margin;

import com.binance.connector.client.utils.JSONParser;
import com.starquant.core.IGateway;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.gateway.GatewayFactory;
import com.starquant.core.model.Gateway;
import com.starquant.gateway.binance.BinanceGatewaySettings;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class BinanceMarginGatewayFactory implements GatewayFactory {

    @Override
    public GatewayChannel channel() {
        return GatewayChannel.BINANCE_MARGIN;
    }

    @Override
    public IGateway newInstance(Gateway gateway) {
        BinanceGatewaySettings settings = JSONParser.toObject(
            gateway.getSettings().toString(),
            BinanceGatewaySettings.class
        );
        gateway.setSettings(settings);
        return new BinanceMarginTradeGatewayAdapter(gateway);
    }
}
