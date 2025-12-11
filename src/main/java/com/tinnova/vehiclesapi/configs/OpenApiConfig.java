package com.tinnova.vehiclesapi.configs;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI vehiclesOpenAPI() {
        return new OpenAPI()
            .info(new Info()
            .title("Vehicles API")
            .description("API REST para gerenciamento de veículos")
            .version("1.0"))
            .components(new io.swagger.v3.oas.models.Components()
                .addSecuritySchemes(
                        "basicAuth",
                        new SecurityScheme()
                            .type(SecurityScheme.Type.HTTP)
                            .scheme("basic")
                            .description("Usuário: admin, Senha: admin")
                    )
            );
    }
}
