package com.guido.challenge.common.domain.port.in;

import com.guido.challenge.common.domain.model.EventType;

import java.util.UUID;

public record PatchSubscriptionCommand(UUID id, String webhookUrl, String apiKey, String apiKeyHeader, UUID clientId,
		EventType eventType) {
}
