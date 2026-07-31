package com.guido.challenge.common.domain.port.in;

import com.guido.challenge.common.domain.model.NotificationEvent;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationEventService {

	NotificationEvent create(CreateNotificationEventCommand command);

	List<NotificationEvent> createAll(List<NotificationEvent> notificationEvents);

	List<NotificationEvent> findAll();

	Optional<NotificationEvent> findById(UUID id);

	NotificationEvent patch(PatchNotificationEventCommand command);

	NotificationEvent update(NotificationEvent notificationEvent);

	void delete(UUID id);

}
