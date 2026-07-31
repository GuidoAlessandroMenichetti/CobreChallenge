package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.notifications.domain.port.in.SendNotificationUseCase;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;

@ExtendWith(MockitoExtension.class)
class NotificationDispatcherTest {

	@Mock
	private SendNotificationUseCase sendNotificationUseCase;

	@Test
	void shouldDelegateNotificationsToSendNotificationUseCase() {
		NotificationDispatcher dispatcher = new NotificationDispatcher(sendNotificationUseCase);
		NotificationEvent notification = NotificationEvent.builder()
			.id(UUID.randomUUID())
			.eventType(EventType.CREDIT_CARD_PAYMENT)
			.content("payload")
			.deliveryStatus(DeliveryStatus.PENDING)
			.createdAt(Instant.now())
			.build();
		List<NotificationEvent> notifications = List.of(notification);

		dispatcher.dispatch(notifications);

		verify(sendNotificationUseCase).sendNotifications(notifications);
		verifyNoMoreInteractions(sendNotificationUseCase);
	}

}
