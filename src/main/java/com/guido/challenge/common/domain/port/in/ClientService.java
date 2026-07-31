package com.guido.challenge.common.domain.port.in;

import com.guido.challenge.common.domain.model.Client;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ClientService {

	Client create(CreateClientCommand command);

	List<Client> findAll();

	Optional<Client> findById(UUID id);

	Client patch(PatchClientCommand command);

	void delete(UUID id);

}
