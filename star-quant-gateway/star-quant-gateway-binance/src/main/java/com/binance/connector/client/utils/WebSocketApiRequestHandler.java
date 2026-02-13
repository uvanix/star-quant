package com.binance.connector.client.utils;

import com.binance.connector.client.enums.RequestType;
import com.binance.connector.client.exception.BinanceConnectorException;
import com.binance.connector.client.utils.signature.SignatureGenerator;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.util.Map;
import java.util.UUID;

public class WebSocketApiRequestHandler {

    private final WebSocketConnection connection;
    private final String apiKey;
    private final SignatureGenerator signatureGenerator;

    public WebSocketApiRequestHandler(WebSocketConnection connection, String apiKey, SignatureGenerator signatureGenerator) {
        if (connection == null) {
            throw new BinanceConnectorException("[WebSocketApiRequestHandler] WebSocketConnection cannot be null");
        }
        this.connection = connection;
        this.apiKey = apiKey;
        this.signatureGenerator = signatureGenerator;
    }

    public void publicRequest(String method) {
        this.request(RequestType.PUBLIC, method, null);
    }

    public void publicRequest(String method, ObjectNode parameters) {
        this.request(RequestType.PUBLIC, method, parameters);
    }

    public void apiRequest(String method, ObjectNode parameters) {
        RequestType requestType = connection.isSessionStatus() ? RequestType.PUBLIC : RequestType.WITH_API_KEY;
        this.request(requestType, method, parameters);
    }

    public void signedRequest(String method, ObjectNode parameters) {
        RequestType requestType = connection.isSessionStatus() ? RequestType.PUBLIC : RequestType.SIGNED;
        this.request(requestType, method, parameters);
    }

    public void request(RequestType requestType, String method, ObjectNode objectNode) {
        if (null == method || method.isEmpty()) {
            throw new BinanceConnectorException("[WebSocketApiRequestHandler] method cannot be null or empty!");
        }
        objectNode = (objectNode == null) ? JSONParser.mapper().createObjectNode() : objectNode;
        switch (requestType) {
            case PUBLIC:
                connection.send(buildJSONString(method, objectNode));
                break;
            case WITH_API_KEY:
                if (null == apiKey || apiKey.isEmpty()) {
                    throw new BinanceConnectorException("[WebSocketApiRequestHandler] API key cannot be null or empty!");
                }
                objectNode.put("apiKey", apiKey);
                connection.send(buildJSONString(method, objectNode));
                break;
            case SIGNED:
                if (null == apiKey || apiKey.isEmpty()) {
                    throw new BinanceConnectorException("[WebSocketApiRequestHandler] API key cannot be null or empty!");
                }
                objectNode.put("apiKey", apiKey);
                if (!objectNode.has("timestamp")) {
                    objectNode.put("timestamp", UrlBuilder.buildTimestamp());
                }
                // signature
                if (null == signatureGenerator) {
                    throw new BinanceConnectorException("[WebSocketApiRequestHandler] SignatureGenerator cannot be null!");
                }
                Map<String, Object> parameters = JSONParser.mapper().convertValue(objectNode, new TypeReference<>() {
                });
                String payload = UrlBuilder.joinQueryParameters(parameters);
                String signature = signatureGenerator.getSignature(payload);
                objectNode.put("signature", signature);
                connection.send(buildJSONString(method, objectNode));
                break;
            default:
                throw new BinanceConnectorException("[WebSocketApiRequestHandler] Invalid request type: " + requestType);
        }
    }

    private String buildJSONString(String method, JsonNode jsonNode) {
        ObjectNode objectNode = JSONParser.mapper().createObjectNode();
        objectNode.put("id", UUID.randomUUID().toString());
        objectNode.put("method", method);
        objectNode.set("params", jsonNode);
        return objectNode.toString();
    }
}
