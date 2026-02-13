package com.binance.connector.client.impl;

import com.binance.connector.client.WalletClient;
import com.binance.connector.client.impl.wallet.Wallet;

public class WalletClientImpl implements WalletClient {

    private final String apiKey;
    private final String secretKey;
    private final String baseUrl;
    private final boolean showLimitUsage;

    public WalletClientImpl(String apiKey, String secretKey, String baseUrl, boolean showLimitUsage) {
        this.apiKey = apiKey;
        this.secretKey = secretKey;
        this.baseUrl = baseUrl;
        this.showLimitUsage = showLimitUsage;
    }

    public WalletClientImpl(String apiKey, String secretKey, String baseUrl) {
        this(apiKey, secretKey, baseUrl, true);
    }

    @Override
    public Wallet createWallet() {
        return new Wallet(baseUrl, apiKey, secretKey, showLimitUsage);
    }
}
