package com.guido.challenge.common.infrastructure.adapter.in.web.controllers;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.Client;
import com.guido.challenge.common.domain.port.in.ClientService;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ClientListResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ClientResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.CreateClientRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.PatchClientRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ValidationErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.mappers.ClientMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/clients")
@RequiredArgsConstructor
@Tag(name = "Clients", description = "CRUD operations for clients")
public class ClientController {

	private final ClientService clientService;

	private final ClientMapper mapper;

	@GetMapping
	@Operation(summary = "List clients")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "Clients found",
			content = @Content(schema = @Schema(implementation = ClientListResponse.class))))
	public ClientListResponse findAll() {
		return mapper.toListResponse(clientService.findAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a client by id")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Client found",
					content = @Content(schema = @Schema(implementation = ClientResponse.class))),
			@ApiResponse(responseCode = "404", description = "Client not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public ClientResponse findById(@PathVariable UUID id) {
		return clientService.findById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("Client not found: " + id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a client")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Client created",
					content = @Content(schema = @Schema(implementation = ClientResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid payload",
					content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
			@ApiResponse(responseCode = "409", description = "A client with the same name already exists",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public ClientResponse create(@Valid @RequestBody CreateClientRequest request) {
		Client created = clientService.create(mapper.toCommand(request));
		return mapper.toResponse(created);
	}

	@PatchMapping("/{id}")
	@Operation(summary = "Partially update a client")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Client updated",
					content = @Content(schema = @Schema(implementation = ClientResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid payload",
					content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
			@ApiResponse(responseCode = "404", description = "Client not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "409", description = "A client with the same name already exists",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public ClientResponse patch(@PathVariable UUID id, @Valid @RequestBody PatchClientRequest request) {
		Client updated = clientService.patch(mapper.toCommand(id, request));
		return mapper.toResponse(updated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Delete a client by id")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Client deleted"),
			@ApiResponse(responseCode = "404", description = "Client not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public void delete(@PathVariable UUID id) {
		clientService.delete(id);
	}

}
