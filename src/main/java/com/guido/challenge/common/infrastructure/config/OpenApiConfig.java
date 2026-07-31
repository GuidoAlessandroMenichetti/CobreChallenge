package com.guido.challenge.common.infrastructure.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

	@Bean
	public OpenAPI challengeOpenApi() {
		return new OpenAPI().info(new Info().title("Challenge API")
			.description("CRUD endpoints for clients, subscriptions and notification events")
			.version("v1"));
	}

}
