package com.playstore.app.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI appServiceOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("App Service API")
                        .description("Microservice managing Play Store applications, versions, and downloads")
                        .version("1.0.0"));
    }
}
