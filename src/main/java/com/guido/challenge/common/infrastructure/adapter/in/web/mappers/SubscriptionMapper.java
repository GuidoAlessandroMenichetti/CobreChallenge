package com.guido.challenge.common.infrastructure.adapter.in.web.mappers;

import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.CreateSubscriptionCommand;
import com.guido.challenge.common.domain.port.in.PatchSubscriptionCommand;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.CreateSubscriptionRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.PatchSubscriptionRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.SubscriptionListResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.SubscriptionResponse;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface SubscriptionMapper {

	default CreateSubscriptionCommand toCommand(CreateSubscriptionRequest request) {
		return new CreateSubscriptionCommand(request.webhookUrl(), request.apiKey(), request.apiKeyHeader(),
				request.clientId(), request.eventType());
	}

	default PatchSubscriptionCommand toCommand(UUID id, PatchSubscriptionRequest request) {
		return new PatchSubscriptionCommand(id, request.webhookUrl(), request.apiKey(), request.apiKeyHeader(),
				request.clientId(), request.eventType());
	}

	SubscriptionResponse toResponse(Subscription subscription);

	default SubscriptionListResponse toListResponse(List<Subscription> subscriptions) {
		return new SubscriptionListResponse(subscriptions.stream().map(this::toResponse).toList());
	}

}
