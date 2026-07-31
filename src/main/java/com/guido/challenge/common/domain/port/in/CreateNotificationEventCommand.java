package com.guido.challenge.common.domain.port.in;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;

import java.time.Instant;
import java.util.UUID;

public record CreateNotificationEventCommand(EventType eventType, String content, DeliveryStatus deliveryStatus,
		UUID subscriberId, Instant deliveryDate) {
}
