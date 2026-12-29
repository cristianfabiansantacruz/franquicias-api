package com.franquicias.api.infrastructure.web.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
@OpenAPIDefinition(info = @Info(title = "API de Franquicias", version = "1.0.0",
		description = "Administra franquicias, sus sucursales y los productos de cada sucursal."))
class OpenApiConfiguration {
}
