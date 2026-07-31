package com.guido.challenge.common.application.service;

import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.CreateSubscriptionCommand;
import com.guido.challenge.common.domain.port.in.PatchSubscriptionCommand;
import com.guido.challenge.common.domain.port.in.SubscriptionService;
import com.guido.challenge.common.domain.port.out.repository.SubscriptionRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class SubscriptionServiceImpl implements SubscriptionService {

	private final SubscriptionRepositoryPort repositoryPort;

	@Override
	public Subscription create(CreateSubscriptionCommand command) {
		Subscription subscription = Subscription.create(command.webhookUrl(), command.apiKey(), command.apiKeyHeader(),
				command.clientId(), command.eventType());
		return repositoryPort.create(subscription);
	}

	@Override
	public List<Subscription> findAll() {
		return repositoryPort.findAll();
	}

	@Override
	public Optional<Subscription> findById(UUID id) {
		return repositoryPort.findById(id);
	}

	@Override
	public List<Subscription> findByEventType(EventType eventType) {
		return repositoryPort.findByEventType(eventType);
	}

	@Override
	public Subscription patch(PatchSubscriptionCommand command) {
		Subscription changes = new Subscription(null, command.webhookUrl(), command.apiKey(), command.apiKeyHeader(),
				command.clientId(), command.eventType());
		return repositoryPort.patch(command.id(), changes);
	}

	@Override
	public void delete(UUID id) {
		repositoryPort.deleteById(id);
	}

}
