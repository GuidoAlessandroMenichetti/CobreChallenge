package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "Payload to create a new notification event")
public record CreateNotificationEventRequest(@Schema(
		description = "Event type this notification belongs to") @JsonProperty("event_type") @NotNull EventType eventType,
		@Schema(description = "Notification content/body",
				example = "Your order has shipped") @JsonProperty("content") @NotBlank String content,
		@Schema(description = "Delivery status of this notification") @JsonProperty("delivery_status") @NotNull DeliveryStatus deliveryStatus,
		@Schema(description = "Id of the subscription that triggered this notification") @JsonProperty("subscriber_id") @NotNull UUID subscriberId,
		@Schema(description = "Timestamp the notification was delivered; omit if it hasn't been delivered yet") @JsonProperty("delivery_date") Instant deliveryDate) {
}
