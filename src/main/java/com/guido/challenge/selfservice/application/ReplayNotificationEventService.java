package com.guido.challenge.selfservice.application;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.out.repository.NotificationEventRepositoryPort;
import com.guido.challenge.notifications.domain.port.in.SendNotificationUseCase;
import com.guido.challenge.selfservice.domain.exception.NotificationEventNotReplayableException;
import com.guido.challenge.selfservice.domain.port.in.ReplayNotificationEventCommand;
import com.guido.challenge.selfservice.domain.port.in.ReplayNotificationEventUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReplayNotificationEventService implements ReplayNotificationEventUseCase {

	private final NotificationEventRepositoryPort notificationEventRepositoryPort;

	private final SendNotificationUseCase sendNotificationUseCase;

	@Override
	public void replay(ReplayNotificationEventCommand command) {
		NotificationEvent notificationEvent = notificationEventRepositoryPort.findById(command.id())
			.orElseThrow(() -> new ResourceNotFoundException("NotificationEvent not found: " + command.id()));

		if (notificationEvent.getDeliveryStatus() != DeliveryStatus.FAILED) {
			throw new NotificationEventNotReplayableException("NotificationEvent " + command.id()
					+ " cannot be replayed because its delivery status is "
					+ notificationEvent.getDeliveryStatus().getValue() + ", only FAILED notifications can be replayed");
		}

		sendNotificationUseCase.sendNotifications(List.of(notificationEvent));
	}

}
