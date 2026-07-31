package com.guido.challenge.common.domain.port.in;

import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.Subscription;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SubscriptionService {

	Subscription create(CreateSubscriptionCommand command);

	List<Subscription> findAll();

	Optional<Subscription> findById(UUID id);

	List<Subscription> findByEventType(EventType eventType);

	Subscription patch(PatchSubscriptionCommand command);

	void delete(UUID id);

}
