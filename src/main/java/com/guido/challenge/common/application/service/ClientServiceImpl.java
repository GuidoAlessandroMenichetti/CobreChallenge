package com.guido.challenge.common.application.service;

import com.guido.challenge.common.domain.model.Client;
import com.guido.challenge.common.domain.port.in.ClientService;
import com.guido.challenge.common.domain.port.in.CreateClientCommand;
import com.guido.challenge.common.domain.port.in.PatchClientCommand;
import com.guido.challenge.common.domain.port.out.repository.ClientRepositoryPort;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class ClientServiceImpl implements ClientService {

	private final ClientRepositoryPort repositoryPort;

	@Override
	public Client create(CreateClientCommand command) {
		Client client = Client.create(command.name());
		return repositoryPort.create(client);
	}

	@Override
	public List<Client> findAll() {
		return repositoryPort.findAll();
	}

	@Override
	public Optional<Client> findById(UUID id) {
		return repositoryPort.findById(id);
	}

	@Override
	public Client patch(PatchClientCommand command) {
		Client changes = new Client(null, command.name());
		return repositoryPort.patch(command.id(), changes);
	}

	@Override
	public void delete(UUID id) {
		repositoryPort.deleteById(id);
	}

}
