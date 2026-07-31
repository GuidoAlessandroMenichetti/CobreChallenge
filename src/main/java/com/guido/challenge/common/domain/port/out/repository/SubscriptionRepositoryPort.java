package com.guido.challenge.common.domain.port.out.repository;

import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.Subscription;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionRepositoryPort {

	Subscription create(Subscription subscription);

	List<Subscription> findAll();

	Optional<Subscription> findById(UUID id);

	List<Subscription> findByEventType(EventType eventType);

	Subscription patch(UUID id, Subscription changes);

	void deleteById(UUID id);

}
