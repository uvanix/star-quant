package com.starquant.gateway.ctp.x64v6v3v15v;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starquant.core.IGateway;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.gateway.GatewayFactory;
import com.starquant.core.model.Gateway;
import com.starquant.gateway.ctp.CtpGatewaySettings;
import lombok.RequiredArgsConstructor;
import lombok.SneakyThrows;

@RequiredArgsConstructor
public class CtpGatewayFactory implements GatewayFactory {

    private final ObjectMapper objectMapper;

    @Override
    public GatewayChannel channel() {
        return GatewayChannel.CTP;
    }

    @SneakyThrows
    @Override
    public IGateway newInstance(Gateway gateway) {
        CtpGatewaySettings settings = objectMapper.readValue(
            gateway.getSettings().toString(),
            CtpGatewaySettings.class
        );
        gateway.setSettings(settings);
        return new CtpGatewayAdapter(gateway);
    }
}
