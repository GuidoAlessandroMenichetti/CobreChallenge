package com.guido.challenge.notifications.infrastructure.adapter.out.web.dto;

import lombok.Builder;

import java.util.UUID;

@Builder
public record EventWebhookRequest(UUID id, String content) {
}
