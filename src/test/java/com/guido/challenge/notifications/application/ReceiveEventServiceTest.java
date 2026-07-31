package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.NotificationEventService;
import com.guido.challenge.common.domain.port.in.SubscriptionService;
import com.guido.challenge.notifications.domain.port.in.ReceiveEventCommand;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReceiveEventServiceTest {

	private static final String PROCESSED_EVENTS_CACHE = "processed_events";

	@Mock
	private NotificationDispatcher notificationDispatcher;

	@Mock
	private NotificationEventService notificationEventService;

	@Mock
	private SubscriptionService subscriptionService;

	@Mock
	private CacheManager cacheManager;

	@Mock
	private Cache cache;

	private ReceiveEventService service;

	@BeforeEach
	void setUp() {
		service = new ReceiveEventService(notificationDispatcher, notificationEventService, subscriptionService,
				cacheManager);
		when(cacheManager.getCache(PROCESSED_EVENTS_CACHE)).thenReturn(cache);
	}

	@Test
	void shouldReturnEmptyWhenEventAlreadyProcessed() {
		when(cache.putIfAbsent(anyString(), eq(true))).thenReturn(mock(Cache.ValueWrapper.class));
		ReceiveEventCommand command = new ReceiveEventCommand("evt-1", "credit_card_payment", "content");

		Optional<List<NotificationEvent>> result = service.receiveEvent(command);

		assertThat(result).isEmpty();
		verifyNoInteractions(subscriptionService, notificationEventService, notificationDispatcher);
	}

	@Test
	void shouldReturnEmptyWhenEventTypeNotMapped() {
		when(cache.putIfAbsent(anyString(), eq(true))).thenReturn(null);
		ReceiveEventCommand command = new ReceiveEventCommand("evt-2", "not_a_real_event", "content");

		Optional<List<NotificationEvent>> result = service.receiveEvent(command);

		assertThat(result).isEmpty();
		verifyNoInteractions(subscriptionService, notificationEventService, notificationDispatcher);
	}

	@Test
	void shouldReturnEmptyWhenNoSubscribersForEventType() {
		when(cache.putIfAbsent(anyString(), eq(true))).thenReturn(null);
		when(subscriptionService.findByEventType(EventType.CREDIT_CARD_PAYMENT)).thenReturn(List.of());
		ReceiveEventCommand command = new ReceiveEventCommand("evt-3", "credit_card_payment", "content");

		Optional<List<NotificationEvent>> result = service.receiveEvent(command);

		assertThat(result).isEmpty();
		verifyNoInteractions(notificationEventService, notificationDispatcher);
	}

	@Test
	void shouldCreateNotificationsAndDispatchWhenSubscribersExist() {
		when(cache.putIfAbsent(anyString(), eq(true))).thenReturn(null);
		Subscription subscriberOne = Subscription.create("https://a.test/webhook", "api-key-1", "X-Api-Key",
				UUID.randomUUID(), EventType.CREDIT_CARD_PAYMENT);
		Subscription subscriberTwo = Subscription.create("https://b.test/webhook", "api-key-2", "X-Api-Key",
				UUID.randomUUID(), EventType.CREDIT_CARD_PAYMENT);
		when(subscriptionService.findByEventType(EventType.CREDIT_CARD_PAYMENT))
			.thenReturn(List.of(subscriberOne, subscriberTwo));

		List<NotificationEvent> created = List.of(NotificationEvent.builder().id(UUID.randomUUID()).build(),
				NotificationEvent.builder().id(UUID.randomUUID()).build());
		when(notificationEventService.createAll(any())).thenReturn(created);

		ReceiveEventCommand command = new ReceiveEventCommand("evt-4", "credit_card_payment", "payload");

		Optional<List<NotificationEvent>> result = service.receiveEvent(command);

		assertThat(result).contains(created);

		ArgumentCaptor<List<NotificationEvent>> captor = ArgumentCaptor.forClass(List.class);
		verify(notificationEventService).createAll(captor.capture());
		List<NotificationEvent> toCreate = captor.getValue();
		assertThat(toCreate).hasSize(2);
		assertThat(toCreate).allSatisfy(event -> {
			assertThat(event.getDeliveryStatus()).isEqualTo(DeliveryStatus.PENDING);
			assertThat(event.getEventType()).isEqualTo(EventType.CREDIT_CARD_PAYMENT);
			assertThat(event.getContent()).isEqualTo("payload");
			assertThat(event.getCreatedAt()).isNotNull();
		});
		assertThat(toCreate.get(0).getSubscriberId()).isEqualTo(subscriberOne.getId());
		assertThat(toCreate.get(0).getSubscription()).isEqualTo(subscriberOne);
		assertThat(toCreate.get(1).getSubscriberId()).isEqualTo(subscriberTwo.getId());
		assertThat(toCreate.get(1).getSubscription()).isEqualTo(subscriberTwo);

		verify(notificationDispatcher).dispatch(created);
	}

	@Test
	void shouldMarkEventAsProcessedBeforeLookingUpEventType() {
		when(cache.putIfAbsent(anyString(), eq(true))).thenReturn(null);
		ReceiveEventCommand command = new ReceiveEventCommand("evt-5", "not_mapped", "content");

		service.receiveEvent(command);

		verify(cache).putIfAbsent("event_evt-5", true);
		verify(notificationDispatcher, never()).dispatch(any());
	}

}
