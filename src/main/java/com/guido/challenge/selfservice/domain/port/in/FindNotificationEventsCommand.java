package com.guido.challenge.selfservice.domain.port.in;

import com.guido.challenge.common.domain.model.DeliveryStatus;

import java.time.Instant;

public record FindNotificationEventsCommand(DeliveryStatus deliveryStatus, Instant createdDateFrom) {
}
