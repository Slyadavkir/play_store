package com.playstore.owner.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI ownerServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Owner Service API")
                        .description("Microservice managing application developers and store publishers")
                        .version("1.0.0"));
    }
}
