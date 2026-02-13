package com.starquant.core.gateway;

import com.starquant.core.IGateway;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.model.Gateway;

public interface GatewayFactory {

    GatewayChannel channel();

    IGateway newInstance(Gateway gateway);
}
