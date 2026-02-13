package com.binance.connector.client;

import com.binance.connector.client.impl.wallet.Wallet;

public interface WalletClient {

    Wallet createWallet();
}
