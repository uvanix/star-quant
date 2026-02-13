package com.binance.connector.client;

import com.binance.connector.client.impl.spot.*;

public interface SpotClient {

    AutoInvest createAutoInvest();

    C2C createC2C();

    Convert createConvert();

    CryptoLoans createCryptoLoans();

    Fiat createFiat();

    GiftCard createGiftCard();

    Market createMarket();

    Margin createMargin();

    Mining createMining();

    NFT createNFT();

    Pay createPay();

    PortfolioMargin createPortfolioMargin();

    Rebate createRebate();

    SimpleEarn createSimpleEarn();

    SpotAlgo createSpotAlgo();

    Staking createStaking();

    SubAccount createSubAccount();

    Trade createTrade();

    UserData createUserData();

    VIPLoans createVIPLoans();
}
