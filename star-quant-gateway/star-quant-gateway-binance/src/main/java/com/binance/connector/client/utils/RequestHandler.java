package com.binance.connector.client.utils;

import com.binance.connector.client.enums.HttpMethod;
import com.binance.connector.client.exception.BinanceConnectorException;
import com.binance.connector.client.utils.signature.Ed25519SignatureGenerator;
import com.binance.connector.client.utils.signature.HmacSignatureGenerator;
import com.binance.connector.client.utils.signature.RsaSignatureGenerator;
import com.binance.connector.client.utils.signature.SignatureGenerator;

import java.util.HashMap;
import java.util.Map;

public class RequestHandler {

    private final String apiKey;
    private final SignatureGenerator signatureGenerator;

    public RequestHandler(String apiKey) {
        this(apiKey, (SignatureGenerator) null);
    }

    public RequestHandler(String apiKey, String secretKey) {
        this(apiKey, new HmacSignatureGenerator(secretKey));
    }

    public RequestHandler(String apiKey, SignatureGenerator signatureGenerator) {
        this.apiKey = apiKey;
        this.signatureGenerator = signatureGenerator;
    }

    public String sendPublicRequest(String baseUrl, String urlPath, Map<String, Object> parameters,
                                    HttpMethod httpMethod, boolean showLimitUsage) {
        String fullUrl = UrlBuilder.buildFullUrl(baseUrl, urlPath, parameters);
        return ResponseHandler.handleResponse(RequestBuilder.buildPublicRequest(fullUrl, httpMethod), showLimitUsage);
    }

    public String sendApiRequest(String baseUrl, String urlPath, Map<String, Object> parameters,
                                 HttpMethod httpMethod, boolean showLimitUsage) {
        if (null == apiKey || apiKey.isEmpty()) {
            throw new BinanceConnectorException("[RequestHandler] API key cannot be null or empty!");
        }
        String fullUrl = UrlBuilder.buildFullUrl(baseUrl, urlPath, parameters);
        return ResponseHandler.handleResponse(RequestBuilder.buildApiKeyRequest(fullUrl, httpMethod, apiKey), showLimitUsage);
    }

    public String sendSignedRequest(String baseUrl, String urlPath, Map<String, Object> parameters,
                                    HttpMethod httpMethod, boolean showLimitUsage) {
        if (null == apiKey || apiKey.isEmpty()) {
            if (HmacSignatureGenerator.class == signatureGenerator.getClass()) {
                throw new BinanceConnectorException("[RequestHandler] Secret key/API key cannot be null or empty!");
            } else if (RsaSignatureGenerator.class == signatureGenerator.getClass()
                || Ed25519SignatureGenerator.class == signatureGenerator.getClass()) {
                throw new BinanceConnectorException("[RequestHandler] Private key/API key cannot be null or empty!");
            } else {
                throw new BinanceConnectorException("[RequestHandler] API key cannot be null or empty!");
            }
        }
        parameters = (parameters == null) ? new HashMap<>() : parameters;
        parameters.putIfAbsent("timestamp", UrlBuilder.buildTimestamp());
        parameters.put("signature", signatureGenerator.getSignature(UrlBuilder.joinQueryParameters(parameters)));

        String fullUrl = UrlBuilder.buildFullUrl(baseUrl, urlPath, parameters);
        return ResponseHandler.handleResponse(RequestBuilder.buildApiKeyRequest(fullUrl, httpMethod, apiKey), showLimitUsage);
    }
}
