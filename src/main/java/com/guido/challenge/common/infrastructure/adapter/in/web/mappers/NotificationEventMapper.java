package com.guido.challenge.common.infrastructure.adapter.in.web.mappers;

import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.in.CreateNotificationEventCommand;
import com.guido.challenge.common.domain.port.in.PatchNotificationEventCommand;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.CreateNotificationEventRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.NotificationEventListResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.NotificationEventResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.PatchNotificationEventRequest;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface NotificationEventMapper {

	default CreateNotificationEventCommand toCommand(CreateNotificationEventRequest request) {
		return new CreateNotificationEventCommand(request.eventType(), request.content(), request.deliveryStatus(),
				request.subscriberId(), request.deliveryDate());
	}

	default PatchNotificationEventCommand toCommand(UUID id, PatchNotificationEventRequest request) {
		return new PatchNotificationEventCommand(id, request.eventType(), request.content(), request.deliveryStatus(),
				request.subscriberId(), request.deliveryDate());
	}

	NotificationEventResponse toResponse(NotificationEvent notificationEvent);

	default NotificationEventListResponse toListResponse(List<NotificationEvent> notificationEvents) {
		return new NotificationEventListResponse(notificationEvents.stream().map(this::toResponse).toList());
	}

}
