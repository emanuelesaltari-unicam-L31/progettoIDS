package com.github.emanuelesaltari_unicam_L31.progettoIDS.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI hackHubOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("HackHub API")
                        .description("API REST per la gestione degli hackathon")
                        .version("1.0.0"));
    }
}
