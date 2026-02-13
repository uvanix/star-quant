package com.starquant.admin.service;

import com.starquant.core.constant.GatewayUsage;
import com.starquant.core.model.Gateway;

import java.util.List;

public interface GatewayService {

    List<Gateway> list(GatewayUsage usage);

    boolean create(Gateway gateway);

    boolean update(Gateway gateway);

    boolean delete(String gatewayId);

    void connect(String gatewayId);

    void disconnect(String gatewayId);

    boolean subscribe(String gatewayId, String symbol);

    boolean unsubscribe(String gatewayId, String symbol);
}
