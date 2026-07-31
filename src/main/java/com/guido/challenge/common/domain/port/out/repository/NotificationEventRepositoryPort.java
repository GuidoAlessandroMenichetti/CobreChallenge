package com.guido.challenge.common.domain.port.out.repository;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.NotificationEvent;
import org.springframework.data.domain.Pageable;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface NotificationEventRepositoryPort {

	NotificationEvent create(NotificationEvent notificationEvent);

	List<NotificationEvent> createAll(List<NotificationEvent> notificationEvents);

	List<NotificationEvent> findAll();

	List<NotificationEvent> findAll(DeliveryStatus deliveryStatus, Instant createdDateFrom);

	List<NotificationEvent> findAll(DeliveryStatus deliveryStatus, Instant createdDateFrom, Instant createdBefore,
			Pageable pageable);

	Optional<NotificationEvent> findById(UUID id);

	NotificationEvent patch(UUID id, NotificationEvent changes);

	NotificationEvent update(NotificationEvent notificationEvent);

	void deleteById(UUID id);

}
