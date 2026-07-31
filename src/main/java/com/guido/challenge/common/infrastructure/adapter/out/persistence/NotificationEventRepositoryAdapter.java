package com.guido.challenge.common.infrastructure.adapter.out.persistence;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.out.repository.NotificationEventRepositoryPort;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.NotificationEventEntity;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.SubscriptionEntity;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.repository.NotificationEventJpaRepository;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.repository.SubscriptionJpaRepository;
import jakarta.persistence.criteria.JoinType;
import jakarta.persistence.criteria.Predicate;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationEventRepositoryAdapter implements NotificationEventRepositoryPort {

	private static final String CACHE_NAME = "notification_events";

	private final NotificationEventJpaRepository jpaRepository;

	private final SubscriptionJpaRepository subscriptionJpaRepository;

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public NotificationEvent create(NotificationEvent notificationEvent) {
		SubscriptionEntity subscriber = findSubscriber(notificationEvent.getSubscriberId());

		NotificationEventEntity entity = new NotificationEventEntity(notificationEvent.getId(),
				notificationEvent.getEventType(), notificationEvent.getContent(), notificationEvent.getDeliveryDate(),
				notificationEvent.getDeliveryStatus(), subscriber, notificationEvent.getCreatedAt());

		return toDomain(jpaRepository.save(entity));
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public List<NotificationEvent> createAll(List<NotificationEvent> notificationEvents) {
		List<NotificationEventEntity> entities = notificationEvents.stream().map(notificationEvent -> {
			SubscriptionEntity subscriber = findSubscriber(notificationEvent.getSubscriberId());

			return new NotificationEventEntity(notificationEvent.getId(), notificationEvent.getEventType(),
					notificationEvent.getContent(), notificationEvent.getDeliveryDate(),
					notificationEvent.getDeliveryStatus(), subscriber, notificationEvent.getCreatedAt());
		}).toList();

		return jpaRepository.saveAll(entities).stream().map(this::toDomain).toList();
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "'all'")
	public List<NotificationEvent> findAll() {
		return jpaRepository.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	public List<NotificationEvent> findAll(DeliveryStatus deliveryStatus, Instant createdDateFrom) {
		return findAll(deliveryStatus, createdDateFrom, null, null);
	}

	@Override
	public List<NotificationEvent> findAll(DeliveryStatus deliveryStatus, Instant createdDateFrom,
			Instant createdBefore, Pageable pageable) {
		Specification<NotificationEventEntity> specification = (root, query, criteriaBuilder) -> {
			if (!Long.class.equals(query.getResultType())) {
				root.fetch("subscriber", JoinType.INNER);
			}

			List<Predicate> predicates = new ArrayList<>();
			if (deliveryStatus != null) {
				predicates.add(criteriaBuilder.equal(root.get("deliveryStatus"), deliveryStatus));
			}
			if (createdDateFrom != null) {
				predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("createdAt"), createdDateFrom));
			}
			if (createdBefore != null) {
				predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("createdAt"), createdBefore));
			}

			return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
		};

		if (pageable != null) {
			return jpaRepository.findAll(specification, pageable).getContent().stream().map(this::toDomain).toList();
		}
		return jpaRepository.findAll(specification).stream().map(this::toDomain).toList();
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "#id")
	public Optional<NotificationEvent> findById(UUID id) {
		return jpaRepository.findById(id).map(this::toDomain);
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public NotificationEvent patch(UUID id, NotificationEvent changes) {
		NotificationEventEntity entity = jpaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("NotificationEvent not found: " + id));

		EventType eventType = changes.getEventType() != null ? changes.getEventType() : entity.getEventType();
		String content = changes.getContent() != null ? changes.getContent() : entity.getContent();
		DeliveryStatus deliveryStatus = changes.getDeliveryStatus() != null ? changes.getDeliveryStatus()
				: entity.getDeliveryStatus();
		SubscriptionEntity subscriber = changes.getSubscriberId() != null ? findSubscriber(changes.getSubscriberId())
				: entity.getSubscriber();
		Instant deliveryDate = changes.getDeliveryDate() != null ? changes.getDeliveryDate() : entity.getDeliveryDate();

		NotificationEventEntity updated = new NotificationEventEntity(entity.getId(), eventType, content, deliveryDate,
				deliveryStatus, subscriber, entity.getCreatedAt());

		return toDomain(jpaRepository.save(updated));
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public NotificationEvent update(NotificationEvent notificationEvent) {
		if (!jpaRepository.existsById(notificationEvent.getId())) {
			throw new ResourceNotFoundException("NotificationEvent not found: " + notificationEvent.getId());
		}

		SubscriptionEntity subscriber = findSubscriber(notificationEvent.getSubscriberId());

		NotificationEventEntity entity = new NotificationEventEntity(notificationEvent.getId(),
				notificationEvent.getEventType(), notificationEvent.getContent(), notificationEvent.getDeliveryDate(),
				notificationEvent.getDeliveryStatus(), subscriber, notificationEvent.getCreatedAt());

		return toDomain(jpaRepository.save(entity));
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public void deleteById(UUID id) {
		if (!jpaRepository.existsById(id)) {
			throw new ResourceNotFoundException("NotificationEvent not found: " + id);
		}
		jpaRepository.deleteById(id);
	}

	private SubscriptionEntity findSubscriber(UUID id) {
		return subscriptionJpaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + id));
	}

	private NotificationEvent toDomain(NotificationEventEntity entity) {
		return new NotificationEvent(entity.getId(), entity.getEventType(), entity.getContent(),
				entity.getDeliveryDate(), entity.getDeliveryStatus(), entity.getSubscriber().getId(),
				toDomain(entity.getSubscriber()), entity.getCreatedAt());
	}

	private Subscription toDomain(SubscriptionEntity entity) {
		return new Subscription(entity.getId(), entity.getWebhookUrl(), entity.getApiKey(), entity.getApiKeyHeader(),
				entity.getClient().getId(), entity.getEventType());
	}

}
