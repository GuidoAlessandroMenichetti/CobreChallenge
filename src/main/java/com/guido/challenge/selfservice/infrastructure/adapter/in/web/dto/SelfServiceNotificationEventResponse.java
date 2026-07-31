package com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Notification event")
public record SelfServiceNotificationEventResponse(
		@Schema(description = "Notification event id") @JsonProperty("id") UUID id,
		@Schema(description = "Event type this notification belongs to") @JsonProperty("event_type") EventType eventType,
		@Schema(description = "Notification content/body",
				example = "Your order has shipped") @JsonProperty("content") String content,
		@Schema(description = "Timestamp the notification was created/delivered") @JsonProperty("delivery_date") Instant deliveryDate,
		@Schema(description = "Delivery status of this notification") @JsonProperty("delivery_status") DeliveryStatus deliveryStatus,
		@Schema(description = "Id of the subscription that triggered this notification") @JsonProperty("subscriber_id") UUID subscriberId,
		@Schema(description = "Timestamp the notification event was created") @JsonProperty("created_at") Instant createdAt) {
}
