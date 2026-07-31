package com.guido.challenge.common.infrastructure.adapter.out.persistence.repository;

import com.guido.challenge.common.infrastructure.adapter.out.persistence.entities.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ClientJpaRepository extends JpaRepository<ClientEntity, UUID> {

}
