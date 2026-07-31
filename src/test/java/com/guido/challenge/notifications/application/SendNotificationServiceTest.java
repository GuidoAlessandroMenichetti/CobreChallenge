package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.NotificationEventService;
import com.guido.challenge.notifications.domain.model.WebhookData;
import com.guido.challenge.notifications.domain.model.WebhookResult;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.simple.SimpleMeterRegistry;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executor;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.lenient;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SendNotificationServiceTest {

	@Mock
	private WebhookNotificationSender webhookNotificationSender;

	@Mock
	private NotificationEventService notificationEventService;

	@Mock
	private Executor asyncTaskExecutor;

	private final MeterRegistry meterRegistry = new SimpleMeterRegistry();

	private SendNotificationService service;

	@BeforeEach
	void setUp() {
		service = new SendNotificationService(webhookNotificationSender, notificationEventService, asyncTaskExecutor,
				meterRegistry);
		lenient().doAnswer(invocation -> {
			Runnable task = invocation.getArgument(0);
			task.run();
			return null;
		}).when(asyncTaskExecutor).execute(any(Runnable.class));
	}

	private NotificationEvent pendingNotification() {
		Subscription subscription = Subscription.create("https://webhook.test/notify", "api-key", "X-Api-Key",
				UUID.randomUUID(), EventType.CREDIT_CARD_PAYMENT);
		return NotificationEvent.builder()
			.id(UUID.randomUUID())
			.eventType(EventType.CREDIT_CARD_PAYMENT)
			.content("payload")
			.deliveryStatus(DeliveryStatus.PENDING)
			.subscription(subscription)
			.build();
	}

	@Test
	void shouldMarkNotificationAsDeliveredWhenWebhookSucceeds() {
		NotificationEvent notification = pendingNotification();
		when(webhookNotificationSender.send(any(WebhookData.class))).thenReturn(new WebhookResult(200));

		service.sendNotifications(List.of(notification));

		assertThat(notification.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
		assertThat(notification.getDeliveryDate()).isNotNull();

		ArgumentCaptor<WebhookData> captor = ArgumentCaptor.forClass(WebhookData.class);
		verify(webhookNotificationSender).send(captor.capture());
		WebhookData sentData = captor.getValue();
		assertThat(sentData.eventId()).isEqualTo(notification.getId());
		assertThat(sentData.url()).isEqualTo(notification.getSubscription().getWebhookUrl());
		assertThat(sentData.content()).isEqualTo(notification.getContent());
		assertThat(sentData.apiKey()).isEqualTo(notification.getSubscription().getApiKey());
		assertThat(sentData.apiKeyHeader()).isEqualTo(notification.getSubscription().getApiKeyHeader());

		verify(notificationEventService).update(notification);
	}

	@Test
	void shouldMarkNotificationAsFailedWhenWebhookThrows() {
		NotificationEvent notification = pendingNotification();
		when(webhookNotificationSender.send(any(WebhookData.class))).thenThrow(new RuntimeException("boom"));

		service.sendNotifications(List.of(notification));

		assertThat(notification.getDeliveryStatus()).isEqualTo(DeliveryStatus.FAILED);
		verify(notificationEventService).update(notification);
	}

	@Test
	void shouldProcessEveryNotificationInTheList() {
		NotificationEvent first = pendingNotification();
		NotificationEvent second = pendingNotification();
		when(webhookNotificationSender.send(any(WebhookData.class))).thenReturn(new WebhookResult(200));

		service.sendNotifications(List.of(first, second));

		verify(webhookNotificationSender, times(2)).send(any(WebhookData.class));
		verify(notificationEventService).update(first);
		verify(notificationEventService).update(second);
		assertThat(first.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
		assertThat(second.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
	}

	@Test
	void shouldDoNothingWhenNotificationListIsEmpty() {
		service.sendNotifications(List.of());

		verify(webhookNotificationSender, times(0)).send(any(WebhookData.class));
		verify(notificationEventService, times(0)).update(any(NotificationEvent.class));
	}

}
