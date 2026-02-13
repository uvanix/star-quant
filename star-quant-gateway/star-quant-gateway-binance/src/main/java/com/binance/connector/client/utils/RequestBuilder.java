package com.binance.connector.client.utils;

import com.binance.connector.client.enums.HttpMethod;
import com.binance.connector.client.exception.BinanceConnectorException;
import lombok.experimental.UtilityClass;
import okhttp3.MediaType;
import okhttp3.Request;
import okhttp3.RequestBody;

@UtilityClass
public class RequestBuilder {

    private static final MediaType JSON_TYPE = MediaType.parse("application/json; charset=utf-8");
    private static final String USER_AGENT = "binance-connector-java/3.4.1";
    private static final String CONTENT_TYPE = "application/x-www-form-urlencoded";

    public Request.Builder requestBuilder(String fullUrl, HttpMethod httpMethod) {
        Request.Builder builder = new Request.Builder().url(fullUrl);
        return switch (httpMethod) {
            case GET -> builder.get();
            case POST -> builder.post(RequestBody.create("", JSON_TYPE));
            case PUT -> builder.put(RequestBody.create("", JSON_TYPE));
            case DELETE -> builder.delete();
            default -> throw new BinanceConnectorException("Invalid HTTP method: " + httpMethod);
        };
    }

    public Request buildPublicRequest(String fullUrl, HttpMethod httpMethod) {
        return requestBuilder(fullUrl, httpMethod)
            .addHeader("User-Agent", USER_AGENT)
            .addHeader("Content-Type", CONTENT_TYPE)
            .build();
    }

    public Request buildApiKeyRequest(String fullUrl, HttpMethod httpMethod, String apiKey) {
        return requestBuilder(fullUrl, httpMethod)
            .addHeader("User-Agent", USER_AGENT)
            .addHeader("Content-Type", CONTENT_TYPE)
            .addHeader("X-MBX-APIKEY", apiKey)
            .build();
    }

    public Request buildWebsocketRequest(String fullUrl) {
        return new Request.Builder().url(fullUrl).build();
    }
}
