package com.guido.challenge.common.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class Subscription {

	private final UUID id;

	private final String webhookUrl;

	private final String apiKey;

	private final String apiKeyHeader;

	private final UUID clientId;

	private final EventType eventType;

	public static Subscription create(String webhookUrl, String apiKey, String apiKeyHeader, UUID clientId,
			EventType eventType) {
		return new Subscription(UUID.randomUUID(), webhookUrl, apiKey, apiKeyHeader, clientId, eventType);
	}

}
