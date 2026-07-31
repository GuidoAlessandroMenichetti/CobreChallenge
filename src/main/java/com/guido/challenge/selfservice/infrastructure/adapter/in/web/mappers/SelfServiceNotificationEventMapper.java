package com.guido.challenge.selfservice.infrastructure.adapter.in.web.mappers;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.selfservice.domain.port.in.FindNotificationEventsCommand;
import com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto.SelfServiceNotificationEventListResponse;
import com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto.SelfServiceNotificationEventResponse;
import com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto.SelfServiceNotificationEventSummaryResponse;
import org.mapstruct.Mapper;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Mapper(componentModel = "spring")
public interface SelfServiceNotificationEventMapper {

	SelfServiceNotificationEventResponse toResponse(NotificationEvent notificationEvent);

	SelfServiceNotificationEventSummaryResponse toSummaryResponse(NotificationEvent notificationEvent);

	default SelfServiceNotificationEventListResponse toListResponse(List<NotificationEvent> notificationEvents) {
		return new SelfServiceNotificationEventListResponse(
				notificationEvents.stream().map(this::toSummaryResponse).toList());
	}

	default FindNotificationEventsCommand toCommand(String deliveryStatus, LocalDate createdDateFrom) {
		DeliveryStatus status = deliveryStatus != null ? DeliveryStatus.fromValue(deliveryStatus) : null;
		Instant createdDateFromInstant = createdDateFrom != null
				? createdDateFrom.atStartOfDay(ZoneOffset.UTC).toInstant() : null;
		return new FindNotificationEventsCommand(status, createdDateFromInstant);
	}

}
