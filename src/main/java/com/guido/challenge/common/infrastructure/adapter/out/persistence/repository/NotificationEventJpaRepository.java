package com.guido.challenge.common.infrastructure.adapter.out.persistence.repository;

import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.NotificationEventEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.util.UUID;

public interface NotificationEventJpaRepository
		extends JpaRepository<NotificationEventEntity, UUID>, JpaSpecificationExecutor<NotificationEventEntity> {

}
