package com.guido.challenge.common.infrastructure.adapter.in.web.mappers;

import com.guido.challenge.common.domain.model.Client;
import com.guido.challenge.common.domain.port.in.CreateClientCommand;
import com.guido.challenge.common.domain.port.in.PatchClientCommand;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ClientListResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ClientResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.CreateClientRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.PatchClientRequest;
import org.mapstruct.Mapper;

import java.util.List;
import java.util.UUID;

@Mapper(componentModel = "spring")
public interface ClientMapper {

	default CreateClientCommand toCommand(CreateClientRequest request) {
		return new CreateClientCommand(request.name());
	}

	default PatchClientCommand toCommand(UUID id, PatchClientRequest request) {
		return new PatchClientCommand(id, request.name());
	}

	ClientResponse toResponse(Client client);

	default ClientListResponse toListResponse(List<Client> clients) {
		return new ClientListResponse(clients.stream().map(this::toResponse).toList());
	}

}
