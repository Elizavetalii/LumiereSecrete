package com.example.LumiereSecrete.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;
import org.springframework.context.annotation.Configuration;

@OpenAPIDefinition(
        info = @Info(
                title = "Lumière Secrète API",
                version = "v1",
                description = "REST API для каталога, вариантов товаров и т.п."
        )
)
@Configuration
public class OpenApiConfig {}
