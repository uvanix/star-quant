package com.binance.connector.client.utils.signature;

public interface SignatureGenerator {

    String getSignature(String payload);
}
