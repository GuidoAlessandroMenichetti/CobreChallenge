package com.guido.challenge.common.infrastructure.adapter.in.web.controllers;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.Subscription;
import com.guido.challenge.common.domain.port.in.SubscriptionService;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.CreateSubscriptionRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.PatchSubscriptionRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.SubscriptionListResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.SubscriptionResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ValidationErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.mappers.SubscriptionMapper;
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
@RequestMapping("/api/v1/subscriptions")
@RequiredArgsConstructor
@Tag(name = "Subscriptions", description = "CRUD operations for webhook subscriptions")
public class SubscriptionController {

	private final SubscriptionService subscriptionService;

	private final SubscriptionMapper mapper;

	@GetMapping
	@Operation(summary = "List subscriptions")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "Subscriptions found",
			content = @Content(schema = @Schema(implementation = SubscriptionListResponse.class))))
	public SubscriptionListResponse findAll() {
		return mapper.toListResponse(subscriptionService.findAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a subscription by id")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Subscription found",
					content = @Content(schema = @Schema(implementation = SubscriptionResponse.class))),
			@ApiResponse(responseCode = "404", description = "Subscription not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public SubscriptionResponse findById(@PathVariable UUID id) {
		return subscriptionService.findById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("Subscription not found: " + id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a subscription")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Subscription created",
					content = @Content(schema = @Schema(implementation = SubscriptionResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid payload",
					content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
			@ApiResponse(responseCode = "404", description = "The referenced client or event type does not exist",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public SubscriptionResponse create(@Valid @RequestBody CreateSubscriptionRequest request) {
		Subscription created = subscriptionService.create(mapper.toCommand(request));
		return mapper.toResponse(created);
	}

	@PatchMapping("/{id}")
	@Operation(summary = "Partially update a subscription")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Subscription updated",
					content = @Content(schema = @Schema(implementation = SubscriptionResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid payload",
					content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
			@ApiResponse(responseCode = "404",
					description = "Subscription not found, or the referenced client/event type does not exist",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public SubscriptionResponse patch(@PathVariable UUID id, @Valid @RequestBody PatchSubscriptionRequest request) {
		Subscription updated = subscriptionService.patch(mapper.toCommand(id, request));
		return mapper.toResponse(updated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Delete a subscription by id")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Subscription deleted"),
			@ApiResponse(responseCode = "404", description = "Subscription not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public void delete(@PathVariable UUID id) {
		subscriptionService.delete(id);
	}

}
