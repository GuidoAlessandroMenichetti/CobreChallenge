package com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of notification events")
public record SelfServiceNotificationEventListResponse(@Schema(
		description = "Notification events") @JsonProperty("events") List<SelfServiceNotificationEventSummaryResponse> notificationEvents) {
}
