package com.guido.challenge.notifications.domain.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record WebhookData(UUID eventId, String url, String content, String apiKey, String apiKeyHeader) {
}
