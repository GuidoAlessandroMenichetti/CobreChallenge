package com.guido.challenge.common.infrastructure.adapter.out.persistence;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.out.repository.SubscriptionRepositoryPort;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.ClientEntity;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.SubscriptionEntity;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.repository.ClientJpaRepository;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.repository.SubscriptionJpaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class SubscriptionRepositoryAdapter implements SubscriptionRepositoryPort {

	private static final String CACHE_NAME = "subscriptions";

	private final SubscriptionJpaRepository jpaRepository;

	private final ClientJpaRepository clientJpaRepository;

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public Subscription create(Subscription subscription) {
		ClientEntity client = findClient(subscription.getClientId());

		SubscriptionEntity entity = new SubscriptionEntity(subscription.getId(), subscription.getWebhookUrl(),
				subscription.getApiKey(), subscription.getApiKeyHeader(), client, subscription.getEventType());

		return toDomain(jpaRepository.save(entity));
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "'all'")
	public List<Subscription> findAll() {
		return jpaRepository.findAll().stream().map(this::toDomain).toList();
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "#id")
	public Optional<Subscription> findById(UUID id) {
		return jpaRepository.findById(id).map(this::toDomain);
	}

	@Override
	@Cacheable(cacheNames = CACHE_NAME, key = "'byEventType:' + #eventType")
	public List<Subscription> findByEventType(EventType eventType) {
		return jpaRepository.findByEventType(eventType).stream().map(this::toDomain).toList();
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public Subscription patch(UUID id, Subscription changes) {
		SubscriptionEntity entity = jpaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + id));

		String webhookUrl = changes.getWebhookUrl() != null ? changes.getWebhookUrl() : entity.getWebhookUrl();
		String apiKey = changes.getApiKey() != null ? changes.getApiKey() : entity.getApiKey();
		String apiKeyHeader = changes.getApiKeyHeader() != null ? changes.getApiKeyHeader() : entity.getApiKeyHeader();
		ClientEntity client = changes.getClientId() != null ? findClient(changes.getClientId()) : entity.getClient();
		EventType eventType = changes.getEventType() != null ? changes.getEventType() : entity.getEventType();

		SubscriptionEntity updated = new SubscriptionEntity(entity.getId(), webhookUrl, apiKey, apiKeyHeader, client,
				eventType);

		return toDomain(jpaRepository.save(updated));
	}

	@Override
	@CacheEvict(cacheNames = CACHE_NAME, allEntries = true)
	public void deleteById(UUID id) {
		if (!jpaRepository.existsById(id)) {
			throw new ResourceNotFoundException("Subscription not found: " + id);
		}
		jpaRepository.deleteById(id);
	}

	private ClientEntity findClient(UUID id) {
		return clientJpaRepository.findById(id)
			.orElseThrow(() -> new ResourceNotFoundException("Client not found: " + id));
	}

	private Subscription toDomain(SubscriptionEntity entity) {
		return new Subscription(entity.getId(), entity.getWebhookUrl(), entity.getApiKey(), entity.getApiKeyHeader(),
				entity.getClient().getId(), entity.getEventType());
	}

}
