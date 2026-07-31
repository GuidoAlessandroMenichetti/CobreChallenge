package com.guido.challenge.common.application.service;

import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.in.CreateNotificationEventCommand;
import com.guido.challenge.common.domain.port.in.NotificationEventService;
import com.guido.challenge.common.domain.port.in.PatchNotificationEventCommand;
import com.guido.challenge.common.domain.port.out.repository.NotificationEventRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class NotificationEventServiceImpl implements NotificationEventService {

	private final NotificationEventRepositoryPort repositoryPort;

	@Override
	public NotificationEvent create(CreateNotificationEventCommand command) {
		NotificationEvent notificationEvent = NotificationEvent.create(command.eventType(), command.content(),
				command.deliveryStatus(), command.subscriberId(), command.deliveryDate(), null);
		return repositoryPort.create(notificationEvent);
	}

	@Override
	public List<NotificationEvent> createAll(List<NotificationEvent> notificationEvents) {
		List<NotificationEvent> withIds = notificationEvents.stream()
			.map(notificationEvent -> notificationEvent.getId() != null ? notificationEvent
					: new NotificationEvent(UUID.randomUUID(), notificationEvent.getEventType(),
							notificationEvent.getContent(), notificationEvent.getDeliveryDate(),
							notificationEvent.getDeliveryStatus(), notificationEvent.getSubscriberId(), null,
							notificationEvent.getCreatedAt()))
			.toList();

		return repositoryPort.createAll(withIds);
	}

	@Override
	public List<NotificationEvent> findAll() {
		return repositoryPort.findAll();
	}

	@Override
	public Optional<NotificationEvent> findById(UUID id) {
		return repositoryPort.findById(id);
	}

	@Override
	public NotificationEvent patch(PatchNotificationEventCommand command) {
		NotificationEvent changes = new NotificationEvent(null, command.eventType(), command.content(),
				command.deliveryDate(), command.deliveryStatus(), command.subscriberId(), null, null);
		return repositoryPort.patch(command.id(), changes);
	}

	@Override
	public NotificationEvent update(NotificationEvent notificationEvent) {
		return repositoryPort.update(notificationEvent);
	}

	@Override
	public void delete(UUID id) {
		repositoryPort.deleteById(id);
	}

}
