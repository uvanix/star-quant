package com.starquant.admin.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;
import org.springframework.http.HttpHeaders;

@Profile({"default", "dev", "develop"})
@Configuration
public class SpringDocConfig {

    @Value("${spring.application.name}")
    private String applicationName;
    @Value("${info.app.description:}")
    private String description;
    @Value("${info.app.version:1.0}")
    private String version;

    @Bean
    public OpenAPI openAPI() {
        return new OpenAPI().info(info())
            .addSecurityItem(new SecurityRequirement().addList(HttpHeaders.AUTHORIZATION))
            .components(new Components()
                .addSecuritySchemes(HttpHeaders.AUTHORIZATION, new SecurityScheme()
                    .name(HttpHeaders.AUTHORIZATION).type(SecurityScheme.Type.HTTP)
                    .scheme("bearer").bearerFormat("JWT"))
            );
    }

    private Info info() {
        return new Info()
            .title(applicationName)
            .description(description)
            .version(version)
            .contact(new Contact());
    }
}
