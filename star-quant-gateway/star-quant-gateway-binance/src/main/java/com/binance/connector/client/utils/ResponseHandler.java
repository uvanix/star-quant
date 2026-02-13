package com.binance.connector.client.utils;

import com.binance.connector.client.exception.BinanceClientException;
import com.binance.connector.client.exception.BinanceConnectorException;
import com.binance.connector.client.exception.BinanceServerException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import lombok.experimental.UtilityClass;
import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

@UtilityClass
public class ResponseHandler {

    private static final int HTTP_STATUS_CODE_400 = 400;
    private static final int HTTP_STATUS_CODE_499 = 499;
    private static final int HTTP_STATUS_CODE_500 = 500;
    private static final OkHttpClient client = new OkHttpClient.Builder()
        .pingInterval(15, TimeUnit.SECONDS)
        .retryOnConnectionFailure(true)
        .readTimeout(0, TimeUnit.MILLISECONDS)
        .build();

    public String handleResponse(Request request, boolean showLimitUsage) {
        try (Response response = client.newCall(request).execute()) {
            String responseAsString = getResponseBodyAsString(response.body());
            if (response.code() >= HTTP_STATUS_CODE_400 && response.code() <= HTTP_STATUS_CODE_499) {
                throw handleErrorResponse(responseAsString, response.code());
            } else if (response.code() >= HTTP_STATUS_CODE_500) {
                throw new BinanceServerException(responseAsString, response.code());
            }
            if (showLimitUsage) {
                return getLimitUsage(response, responseAsString);
            } else {
                return responseAsString;
            }
        } catch (IOException e) {
            throw new BinanceConnectorException("[ResponseHandler] OKHTTP Error: " + e.getMessage(), e);
        }
    }

    private String getResponseBodyAsString(ResponseBody body) throws IOException {
        if (null != body) {
            return body.string();
        } else {
            return "";
        }
    }

    private BinanceClientException handleErrorResponse(String responseBody, int responseCode) {
        JsonNode jsonNode = JSONParser.read(responseBody);
        int errorCode = jsonNode.path("code").asInt();
        String errorMsg = jsonNode.path("msg").asText();
        return new BinanceClientException(responseBody, errorMsg, responseCode, errorCode);
    }

    private String getLimitUsage(Response response, String resposeBodyAsString) {
        ObjectNode json = JSONParser.mapper().createObjectNode();
        json.put("x-sapi-used-ip-weight-1m", response.header("X-SAPI-USED-IP-WEIGHT-1M"));
        json.put("x-sapi-used-uid-weight-1m", response.header("X-SAPI-USED-UID-WEIGHT-1M"));
        json.put("x-mbx-used-weight", response.header("x-mbx-used-weight"));
        json.put("x-mbx-used-weight-1m", response.header("x-mbx-used-weight-1m"));
        json.set("data", JSONParser.read(resposeBodyAsString));
        return json.toString();
    }
}
