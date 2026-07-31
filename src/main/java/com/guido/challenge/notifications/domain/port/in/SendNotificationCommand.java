package com.guido.challenge.notifications.domain.port.in;

import lombok.Builder;

@Builder
public record SendNotificationCommand(String url, String apiKey, String apiKeyHeader, String content) {
}
