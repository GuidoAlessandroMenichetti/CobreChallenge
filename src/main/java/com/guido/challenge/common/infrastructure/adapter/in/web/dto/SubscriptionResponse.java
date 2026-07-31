package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.guido.challenge.common.domain.model.EventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Subscription")
public record SubscriptionResponse(@Schema(description = "Subscription id") @JsonProperty("id") UUID id,
		@Schema(description = "URL that will receive the webhook notifications",
				example = "https://example.com/webhook") @JsonProperty("webhook_url") String webhookUrl,
		@Schema(description = "API key sent with each webhook call, if required by the receiver") @JsonProperty("api_key") String apiKey,
		@Schema(description = "Header name used to send the API key",
				example = "X-Api-Key") @JsonProperty("api_key_header") String apiKeyHeader,
		@Schema(description = "Id of the client that owns this subscription") @JsonProperty("client_id") UUID clientId,
		@Schema(description = "Event type this subscription listens to") @JsonProperty("event_type") EventType eventType) {
}
