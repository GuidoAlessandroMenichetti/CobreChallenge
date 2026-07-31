package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of notification events")
public record NotificationEventListResponse(@Schema(
		description = "Notification events") @JsonProperty("notification_events") List<NotificationEventResponse> notificationEvents) {
}
