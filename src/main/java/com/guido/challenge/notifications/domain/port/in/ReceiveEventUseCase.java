package com.guido.challenge.notifications.domain.port.in;

import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.notifications.domain.model.Event;

import java.util.List;
import java.util.Optional;

public interface ReceiveEventUseCase {

	public Optional<List<NotificationEvent>> receiveEvent(ReceiveEventCommand command);

}
