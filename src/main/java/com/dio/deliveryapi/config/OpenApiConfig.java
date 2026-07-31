package com.dio.deliveryapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI deliveryApiOpenApi() {
        return new OpenAPI()
                .info(new Info()
                        .title("Delivery Order API")
                        .description("Sistema de pedidos de delivery construido para o desafio de "
                                + "Padroes de Projeto da DIO. Cada endpoint exercita um ou mais padroes "
                                + "GoF (Builder, Decorator, Strategy, Factory Method, Observer, Chain of "
                                + "Responsibility, Adapter e Facade) - veja o README do repositorio para "
                                + "o mapeamento completo.")
                        .version("v1"));
    }
}
