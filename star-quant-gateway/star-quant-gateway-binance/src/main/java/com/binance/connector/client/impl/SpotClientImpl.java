package com.binance.connector.client.impl;

import com.binance.connector.client.SpotClient;
import com.binance.connector.client.enums.DefaultUrls;
import com.binance.connector.client.impl.spot.*;
import com.binance.connector.client.utils.signature.HmacSignatureGenerator;
import com.binance.connector.client.utils.signature.SignatureGenerator;

public class SpotClientImpl implements SpotClient {

    private final String apiKey;
    private final SignatureGenerator signatureGenerator;
    private final String baseUrl;
    private final boolean showLimitUsage;

    public SpotClientImpl() {
        this(null, (SignatureGenerator) null, DefaultUrls.PROD_URL, true);
    }

    public SpotClientImpl(String apiKey, String secretKey, String baseUrl) {
        this(apiKey, secretKey, baseUrl, true);
    }

    public SpotClientImpl(String apiKey, String secretKey, String baseUrl, boolean showLimitUsage) {
        this(apiKey, new HmacSignatureGenerator(secretKey), baseUrl, showLimitUsage);
    }

    public SpotClientImpl(String apiKey, SignatureGenerator signatureGenerator, String baseUrl, boolean showLimitUsage) {
        this.apiKey = apiKey;
        this.signatureGenerator = signatureGenerator;
        this.baseUrl = baseUrl;
        this.showLimitUsage = showLimitUsage;
    }

    @Override
    public AutoInvest createAutoInvest() {
        return new AutoInvest(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public C2C createC2C() {
        return new C2C(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Convert createConvert() {
        return new Convert(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public CryptoLoans createCryptoLoans() {
        return new CryptoLoans(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Fiat createFiat() {
        return new Fiat(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public GiftCard createGiftCard() {
        return new GiftCard(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Margin createMargin() {
        return new Margin(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Market createMarket() {
        return new Market(baseUrl, apiKey, showLimitUsage);
    }

    @Override
    public Mining createMining() {
        return new Mining(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public NFT createNFT() {
        return new NFT(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Pay createPay() {
        return new Pay(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public PortfolioMargin createPortfolioMargin() {
        return new PortfolioMargin(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Rebate createRebate() {
        return new Rebate(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public SimpleEarn createSimpleEarn() {
        return new SimpleEarn(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public SpotAlgo createSpotAlgo() {
        return new SpotAlgo(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Staking createStaking() {
        return new Staking(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public SubAccount createSubAccount() {
        return new SubAccount(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public Trade createTrade() {
        return new Trade(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }

    @Override
    public UserData createUserData() {
        return new UserData(baseUrl, apiKey, showLimitUsage);
    }

    @Override
    public VIPLoans createVIPLoans() {
        return new VIPLoans(baseUrl, apiKey, signatureGenerator, showLimitUsage);
    }
}
