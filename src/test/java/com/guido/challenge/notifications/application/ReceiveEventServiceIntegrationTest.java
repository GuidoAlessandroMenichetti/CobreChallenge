package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.Client;
import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.ClientService;
import com.guido.challenge.common.domain.port.in.CreateClientCommand;
import com.guido.challenge.common.domain.port.in.CreateSubscriptionCommand;
import com.guido.challenge.common.domain.port.in.SubscriptionService;
import com.guido.challenge.common.infrastructure.adapter.out.messaging.SqsProducer;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.NotificationEventEntity;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.repository.NotificationEventJpaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.cache.CacheManager;
import org.springframework.test.context.ActiveProfiles;

import java.time.Duration;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;

@SpringBootTest
@ActiveProfiles("test")
@Tag("integration")
class ReceiveEventServiceIntegrationTest {

	private static final String QUEUE_NAME = "credit_card_payment-queue";

	private static final String[] CACHE_NAMES = { "clients", "subscriptions", "notification_events",
			"processed_events" };

	@Autowired
	private ClientService clientService;

	@Autowired
	private SubscriptionService subscriptionService;

	@Autowired
	private SqsProducer sqsProducer;

	@Autowired
	private NotificationEventJpaRepository notificationEventJpaRepository;

	@Autowired
	private CacheManager cacheManager;

	@BeforeEach
	void clearCaches() {
		for (String cacheName : CACHE_NAMES) {
			var cache = cacheManager.getCache(cacheName);
			if (cache != null) {
				cache.clear();
			}
		}
	}

	@Test
	void shouldDeliverToSuccessfulSubscriberAndFailTheFailingOneOnCreditCardPaymentEvent() {
		Client clientOk = clientService.create(new CreateClientCommand("client-200"));
		Client clientFailing = clientService.create(new CreateClientCommand("client-500"));

		Subscription subscriptionOk = subscriptionService.create(new CreateSubscriptionCommand(
				"http://localhost:8089/webhook/200", null, null, clientOk.getId(), EventType.CREDIT_CARD_PAYMENT));
		Subscription subscriptionFailing = subscriptionService.create(new CreateSubscriptionCommand(
				"http://localhost:8089/webhook/500", null, null, clientFailing.getId(), EventType.CREDIT_CARD_PAYMENT));

		String eventId = UUID.randomUUID().toString();
		String payload = """
				{"id":"%s","from":"acc-sender","to":"acc-receiver","amount":150.75}
				""".formatted(eventId).strip();

		sqsProducer.send(QUEUE_NAME, payload);

		await().atMost(Duration.ofSeconds(30)).pollInterval(Duration.ofMillis(500)).untilAsserted(() -> {
			List<NotificationEventEntity> events = eventsFor(subscriptionOk, subscriptionFailing);
			assertThat(events).hasSize(2);
			assertThat(events).noneMatch(event -> event.getDeliveryStatus() == DeliveryStatus.PENDING);
		});

		List<NotificationEventEntity> events = eventsFor(subscriptionOk, subscriptionFailing);

		NotificationEventEntity deliveredEvent = eventFor(events, subscriptionOk);
		assertThat(deliveredEvent.getDeliveryStatus()).isEqualTo(DeliveryStatus.DELIVERED);
		assertThat(deliveredEvent.getEventType()).isEqualTo(EventType.CREDIT_CARD_PAYMENT);
		assertThat(deliveredEvent.getDeliveryDate()).isNotNull();

		NotificationEventEntity failedEvent = eventFor(events, subscriptionFailing);
		assertThat(failedEvent.getDeliveryStatus()).isEqualTo(DeliveryStatus.FAILED);
		assertThat(failedEvent.getEventType()).isEqualTo(EventType.CREDIT_CARD_PAYMENT);
		assertThat(failedEvent.getDeliveryDate()).isNotNull();
	}

	private List<NotificationEventEntity> eventsFor(Subscription... subscriptions) {
		List<UUID> subscriptionIds = List.of(subscriptions[0].getId(), subscriptions[1].getId());
		return notificationEventJpaRepository.findAll()
			.stream()
			.filter(event -> subscriptionIds.contains(event.getSubscriber().getId()))
			.toList();
	}

	private NotificationEventEntity eventFor(List<NotificationEventEntity> events, Subscription subscription) {
		return events.stream()
			.filter(event -> event.getSubscriber().getId().equals(subscription.getId()))
			.findFirst()
			.orElseThrow(
					() -> new AssertionError("No notification event found for subscription " + subscription.getId()));
	}

}
