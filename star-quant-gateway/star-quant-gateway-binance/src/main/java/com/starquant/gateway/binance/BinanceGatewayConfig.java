package com.starquant.gateway.binance;

import com.starquant.gateway.binance.futures.BinanceFuturesGatewayFactory;
import com.starquant.gateway.binance.margin.BinanceMarginGatewayFactory;
import com.starquant.gateway.binance.spot.BinanceSpotGatewayFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class BinanceGatewayConfig {

    static {
        log.info("=====================================================");
        log.info("                加载 gateway-binance                  ");
        log.info("=====================================================");
    }

    @Bean
    public BinanceSpotGatewayFactory binanceSpotGatewayFactory() {
        return new BinanceSpotGatewayFactory();
    }

    @Bean
    public BinanceMarginGatewayFactory binanceMarginGatewayFactory() {
        return new BinanceMarginGatewayFactory();
    }

    @Bean
    public BinanceFuturesGatewayFactory binanceFuturesGatewayFactory() {
        return new BinanceFuturesGatewayFactory();
    }
}
