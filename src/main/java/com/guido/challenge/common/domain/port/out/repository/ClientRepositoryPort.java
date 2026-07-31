package com.guido.challenge.common.domain.port.out.repository;

import com.guido.challenge.common.domain.model.Client;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientRepositoryPort {

	Client create(Client client);

	List<Client> findAll();

	Optional<Client> findById(UUID id);

	Client patch(UUID id, Client changes);

	void deleteById(UUID id);

}
