package com.starquant.admin.service.dto;

import com.starquant.core.constant.Exchange;
import com.starquant.core.constant.GatewayChannel;
import com.starquant.core.constant.ProductClass;

public record ProductQueryParams(
    String keyword,
    GatewayChannel gatewayChannel,
    Exchange exchange,
    ProductClass productClass,
    int page,
    int pageSize
) {
}
