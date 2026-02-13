package com.binance.connector.client.enums;

public interface DefaultUrls {
    String MARKET_URL = "https://data-api.binance.vision";
    String MARKET_WS_URL = "wss://data-stream.binance.vision";

    //Spot
    String PROD_URL = "https://api.binance.com";
    String WS_URL = "wss://stream.binance.com:9443";
    String WS_API_URL = "wss://ws-api.binance.com:443/ws-api/v3";
    String TESTNET_URL = "https://testnet.binance.vision";
    String TESTNET_WS_URL = "wss://stream.testnet.binance.vision";
    String TESTNET_WS_API_URL = "wss://ws-api.testnet.binance.vision/ws-api/v3";

    //USD-M Futures Testnet
    String USDM_UAT_URL = "https://testnet.binancefuture.com";
    String USDM_UAT_WSS_URL = "wss://stream.binancefuture.com";
    //USD-M Futures
    String USDM_PROD_URL = "https://fapi.binance.com";
    String USDM_WS_URL = "wss://fstream.binance.com";
    //COIN-M Futures
    String COINM_PROD_URL = "https://dapi.binance.com";
    String COINM_WS_URL = "wss://dstream.binance.com";
}
