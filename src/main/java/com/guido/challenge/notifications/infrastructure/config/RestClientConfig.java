package com.guido.challenge.notifications.infrastructure.config;

import org.springframework.boot.restclient.RestClientCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.JdkClientHttpRequestFactory;

import java.net.http.HttpClient;
import java.time.Duration;

@Configuration
public class RestClientConfig {

	private static final Duration WEBHOOK_TIMEOUT = Duration.ofSeconds(30);

	@Bean
	public RestClientCustomizer webhookTimeoutCustomizer() {
		return restClientBuilder -> {
			HttpClient httpClient = HttpClient.newBuilder()
				.version(HttpClient.Version.HTTP_1_1)
				.connectTimeout(WEBHOOK_TIMEOUT)
				.build();

			JdkClientHttpRequestFactory requestFactory = new JdkClientHttpRequestFactory(httpClient);
			requestFactory.setReadTimeout(WEBHOOK_TIMEOUT);

			restClientBuilder.requestFactory(requestFactory);
		};
	}

}
