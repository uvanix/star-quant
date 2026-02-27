package com.starquant.gateway.ctp;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.starquant.core.contract.ProductProvider;
import com.starquant.gateway.ctp.x64v6v3v15v.CtpGatewayFactory;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Slf4j
@Configuration
public class CtpGatewayConfig {

    static {
        log.info("=====================================================");
        log.info("                  加载 gateway-ctp                    ");
        log.info("=====================================================");

        for (CtpFuturesProduct product : CtpFuturesProduct.values()) {
            ProductProvider.add(product.toProduct());
        }
    }

    @Bean
    public CtpGatewayFactory ctpGatewayFactory(ObjectMapper objectMapper) {
        return new CtpGatewayFactory(objectMapper);
    }
}
