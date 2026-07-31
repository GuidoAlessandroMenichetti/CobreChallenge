package com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.guido.challenge.common.domain.model.EventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Notification event summary")
public record SelfServiceNotificationEventSummaryResponse(
		@Schema(description = "Notification event id") @JsonProperty("id") UUID id,
		@Schema(description = "Event type this notification belongs to") @JsonProperty("event_type") EventType eventType) {
}
