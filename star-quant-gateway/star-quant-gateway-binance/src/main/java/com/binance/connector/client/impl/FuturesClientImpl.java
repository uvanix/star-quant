package com.binance.connector.client.impl;

import com.binance.connector.client.FuturesClient;
import lombok.Getter;

@Getter
public abstract class FuturesClientImpl implements FuturesClient {

    protected final String apiKey;
    protected final String secretKey;
    protected final String baseUrl;
    protected final String productUrl;
    protected final boolean showLimitUsage;

    public FuturesClientImpl(String baseUrl, String product) {
        this(null, null, baseUrl, product);
    }

    public FuturesClientImpl(String baseUrl, String product, boolean showLimitUsage) {
        this(null, null, baseUrl, product, showLimitUsage);
    }

    public FuturesClientImpl(String apiKey, String secretKey, String baseUrl, String product) {
        this(apiKey, secretKey, baseUrl, product, true);
    }

    public FuturesClientImpl(String apiKey, String secretKey, String baseUrl, String product, boolean showLimitUsage) {
        this.apiKey = apiKey;
        this.secretKey = secretKey;
        this.baseUrl = baseUrl;
        this.productUrl = baseUrl + product;
        this.showLimitUsage = showLimitUsage;
    }
}
