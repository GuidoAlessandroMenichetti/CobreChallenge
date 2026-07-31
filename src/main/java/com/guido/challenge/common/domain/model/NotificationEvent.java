package com.guido.challenge.common.domain.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Setter
@AllArgsConstructor
@Builder
public class NotificationEvent {

	private UUID id;

	private EventType eventType;

	private String content;

	private Instant deliveryDate;

	private DeliveryStatus deliveryStatus;

	private UUID subscriberId;

	private Subscription subscription;

	private Instant createdAt;

	public static NotificationEvent create(EventType eventType, String content, DeliveryStatus deliveryStatus,
			UUID subscriberId, Instant deliveryDate, Subscription subscription) {
		return new NotificationEvent(UUID.randomUUID(), eventType, content, deliveryDate, deliveryStatus, subscriberId,
				subscription, Instant.now());
	}

}
