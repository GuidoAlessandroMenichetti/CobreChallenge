package com.guido.challenge.selfservice.domain.port.in;

import com.guido.challenge.common.domain.model.NotificationEvent;

import java.util.List;
import java.util.Optional;

public interface SelfServiceNotificationEventService {

	List<NotificationEvent> findAll(FindNotificationEventsCommand command);

	Optional<NotificationEvent> findById(FindNotificationEventByIdCommand command);

}
