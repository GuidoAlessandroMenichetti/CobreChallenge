package com.guido.challenge.common.infrastructure.adapter.in.web.controllers;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.in.NotificationEventService;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.CreateNotificationEventRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.NotificationEventListResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.NotificationEventResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.PatchNotificationEventRequest;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ValidationErrorResponse;
import com.guido.challenge.common.infrastructure.adapter.in.web.mappers.NotificationEventMapper;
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
@RequestMapping("/api/v1/notification_events")
@RequiredArgsConstructor
@Tag(name = "Notification Events", description = "CRUD operations for notification events")
public class NotificationEventController {

	private final NotificationEventService notificationEventService;

	private final NotificationEventMapper mapper;

	@GetMapping
	@Operation(summary = "List notification events")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "Notification events found",
			content = @Content(schema = @Schema(implementation = NotificationEventListResponse.class))))
	public NotificationEventListResponse findAll() {
		return mapper.toListResponse(notificationEventService.findAll());
	}

	@GetMapping("/{id}")
	@Operation(summary = "Get a notification event by id")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Notification event found",
					content = @Content(schema = @Schema(implementation = NotificationEventResponse.class))),
			@ApiResponse(responseCode = "404", description = "Notification event not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public NotificationEventResponse findById(@PathVariable UUID id) {
		return notificationEventService.findById(id)
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("NotificationEvent not found: " + id));
	}

	@PostMapping
	@ResponseStatus(HttpStatus.CREATED)
	@Operation(summary = "Create a notification event")
	@ApiResponses({
			@ApiResponse(responseCode = "201", description = "Notification event created",
					content = @Content(schema = @Schema(implementation = NotificationEventResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid payload",
					content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
			@ApiResponse(responseCode = "404", description = "The referenced event type or client does not exist",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public NotificationEventResponse create(@Valid @RequestBody CreateNotificationEventRequest request) {
		NotificationEvent created = notificationEventService.create(mapper.toCommand(request));
		return mapper.toResponse(created);
	}

	@PatchMapping("/{id}")
	@Operation(summary = "Partially update a notification event")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Notification event updated",
					content = @Content(schema = @Schema(implementation = NotificationEventResponse.class))),
			@ApiResponse(responseCode = "400", description = "Invalid payload",
					content = @Content(schema = @Schema(implementation = ValidationErrorResponse.class))),
			@ApiResponse(responseCode = "404",
					description = "Notification event not found, or the referenced event type/client does not exist",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public NotificationEventResponse patch(@PathVariable UUID id,
			@Valid @RequestBody PatchNotificationEventRequest request) {
		NotificationEvent updated = notificationEventService.patch(mapper.toCommand(id, request));
		return mapper.toResponse(updated);
	}

	@DeleteMapping("/{id}")
	@ResponseStatus(HttpStatus.NO_CONTENT)
	@Operation(summary = "Delete a notification event by id")
	@ApiResponses({ @ApiResponse(responseCode = "204", description = "Notification event deleted"),
			@ApiResponse(responseCode = "404", description = "Notification event not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public void delete(@PathVariable UUID id) {
		notificationEventService.delete(id);
	}

}
