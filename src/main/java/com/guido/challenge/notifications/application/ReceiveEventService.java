package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.NotificationEventService;
import com.guido.challenge.common.domain.port.in.SubscriptionService;
import com.guido.challenge.notifications.domain.port.in.ReceiveEventCommand;
import com.guido.challenge.notifications.domain.port.in.ReceiveEventUseCase;
import com.guido.challenge.notifications.domain.port.in.SendNotificationCommand;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.Cache;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Service
@Slf4j
public class ReceiveEventService implements ReceiveEventUseCase {

	private static final String PROCESSED_EVENTS_CACHE = "processed_events";

	private final NotificationDispatcher notificationDispatcher;

	private final NotificationEventService notificationEventService;

	private final SubscriptionService subscriptionService;

	private final CacheManager cacheManager;

	public ReceiveEventService(NotificationDispatcher notificationDispatcher,
			NotificationEventService notificationEventService, SubscriptionService subscriptionService,
			CacheManager cacheManager) {
		this.notificationDispatcher = notificationDispatcher;
		this.notificationEventService = notificationEventService;
		this.subscriptionService = subscriptionService;
		this.cacheManager = cacheManager;
	}

	@Override
	public Optional<List<NotificationEvent>> receiveEvent(ReceiveEventCommand command) {
		if (alreadyProcessed(command.id())) {
			log.info("Event {} already processed, skipping", command.id());
			return Optional.empty();
		}

		EventType eventType = EventType.find(command.eventName()).orElse(null);
		if (eventType == null) {
			log.warn("Event type {} not mapped", command.eventName());
			return Optional.empty();
		}

		List<Subscription> subscribers = subscriptionService.findByEventType(eventType);
		if (subscribers.isEmpty()) {
			log.warn("No subscribers for event {}", command.eventName());
			return Optional.empty();
		}

		List<NotificationEvent> notificationEvents = subscribers.stream()
			.map(subscriber -> NotificationEvent.builder()
				.deliveryStatus(DeliveryStatus.PENDING)
				.eventType(eventType)
				.subscriberId(subscriber.getId())
				.subscription(subscriber)
				.content(command.content())
				.createdAt(Instant.now())
				.build())
			.toList();

		List<NotificationEvent> result = notificationEventService.createAll(notificationEvents);
		notificationDispatcher.dispatch(result);
		return Optional.of(result);
	}

	private boolean alreadyProcessed(String eventId) {
		Cache cache = cacheManager.getCache(PROCESSED_EVENTS_CACHE);
		String key = "event_" + eventId;
		return cache.putIfAbsent(key, true) != null;
	}

}
