package com.guido.challenge.selfservice.application;

import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.out.repository.NotificationEventRepositoryPort;
import com.guido.challenge.selfservice.domain.port.in.FindNotificationEventByIdCommand;
import com.guido.challenge.selfservice.domain.port.in.FindNotificationEventsCommand;
import com.guido.challenge.selfservice.domain.port.in.SelfServiceNotificationEventService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class SelfServiceNotificationEventServiceImpl implements SelfServiceNotificationEventService {

	private final NotificationEventRepositoryPort notificationEventRepositoryPort;

	@Override
	public List<NotificationEvent> findAll(FindNotificationEventsCommand command) {
		return notificationEventRepositoryPort.findAll(command.deliveryStatus(), command.createdDateFrom());
	}

	@Override
	public Optional<NotificationEvent> findById(FindNotificationEventByIdCommand command) {
		return notificationEventRepositoryPort.findById(command.id());
	}

}
