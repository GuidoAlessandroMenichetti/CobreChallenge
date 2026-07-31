package com.guido.challenge.notifications.infrastructure.adapter.out.web;

import com.guido.challenge.notifications.domain.exception.RetryableWebhookException;
import com.guido.challenge.notifications.domain.model.WebhookData;
import com.guido.challenge.notifications.domain.model.WebhookResult;
import com.guido.challenge.notifications.domain.port.out.SendWebhookPort;
import com.guido.challenge.notifications.infrastructure.adapter.out.web.dto.EventWebhookRequest;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;
import tools.jackson.databind.ObjectMapper;

import java.util.Set;

@Component
@Slf4j
public class RestClientWebhookAdapter implements SendWebhookPort {

	private static final Set<Integer> RETRYABLE_STATUS_CODES = Set.of(429, 500, 502, 503, 504);

	private static final String REQUEST_ID_HEADER = "X-Request-Id";

	private static final String REQUEST_ID_MDC_KEY = "request_id";

	private final RestClient restClient;

	private final ObjectMapper objectMapper;

	public RestClientWebhookAdapter(RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
		this.restClient = restClientBuilder.build();
		this.objectMapper = objectMapper;
	}

	@Override
	public WebhookResult sendWebhook(WebhookData data) {
		RestClient.RequestBodySpec request = restClient.post().uri(data.url()).contentType(MediaType.APPLICATION_JSON);

		if (data.apiKey() != null && data.apiKeyHeader() != null) {
			request = request.header(data.apiKeyHeader(), data.apiKey());
		}

		String requestId = MDC.get(REQUEST_ID_MDC_KEY);
		if (requestId != null) {
			request = request.header(REQUEST_ID_HEADER, requestId);
		}

		EventWebhookRequest requestBody = EventWebhookRequest.builder()
			.id(data.eventId())
			.content(data.content())
			.build();
		log.info("Sending message {} to {}", objectMapper.writeValueAsString(requestBody), data.url());

		WebhookResult result = request.body(data)
			.exchange((clientRequest, response) -> new WebhookResult(response.getStatusCode().value()));

		if (RETRYABLE_STATUS_CODES.contains(result.statusCode())) {
			throw new RetryableWebhookException(result.statusCode());
		}

		return result;
	}

}
