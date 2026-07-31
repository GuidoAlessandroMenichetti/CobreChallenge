package com.guido.challenge.common.infrastructure.adapter.out.persistence.repository;

import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.SubscriptionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface SubscriptionJpaRepository extends JpaRepository<SubscriptionEntity, UUID> {

	List<SubscriptionEntity> findByEventType(EventType eventType);

}
