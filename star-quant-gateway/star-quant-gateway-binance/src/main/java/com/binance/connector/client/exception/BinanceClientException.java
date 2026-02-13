package com.binance.connector.client.exception;

import lombok.Getter;

import java.io.Serial;

@Getter
public class BinanceClientException extends RuntimeException {

    @Serial
    private static final long serialVersionUID = 1L;
    private final int httpStatusCode;
    private final int errorCode;
    private String errMsg;

    public BinanceClientException(String fullErrMsg, int httpStatusCode) {
        super(fullErrMsg);
        this.httpStatusCode = httpStatusCode;
        this.errorCode = 0;
    }

    public BinanceClientException(String fullErrMsg, String errMsg,
                                  int httpStatusCode, int errorCode) {
        super(fullErrMsg);
        this.httpStatusCode = httpStatusCode;
        this.errorCode = errorCode;
        this.errMsg = errMsg;
    }
}
