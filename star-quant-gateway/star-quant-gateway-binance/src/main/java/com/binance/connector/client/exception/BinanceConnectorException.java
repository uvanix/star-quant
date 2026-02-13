package com.binance.connector.client.exception;

import java.io.Serial;

public class BinanceConnectorException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;

    public BinanceConnectorException(String fullErrMsg) {
        super(fullErrMsg);
    }

    public BinanceConnectorException(String fullErrMsg, Throwable cause) {
        super(fullErrMsg, cause);
    }
}
