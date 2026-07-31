package com.guido.challenge.selfservice.infrastructure.adapter.in.web.controllers;

import com.guido.challenge.common.domain.exception.ResourceNotFoundException;
import com.guido.challenge.common.infrastructure.adapter.in.web.dto.ErrorResponse;
import com.guido.challenge.selfservice.domain.port.in.FindNotificationEventByIdCommand;
import com.guido.challenge.selfservice.domain.port.in.FindNotificationEventsCommand;
import com.guido.challenge.selfservice.domain.port.in.ReplayNotificationEventCommand;
import com.guido.challenge.selfservice.domain.port.in.ReplayNotificationEventUseCase;
import com.guido.challenge.selfservice.domain.port.in.SelfServiceNotificationEventService;
import com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto.SelfServiceNotificationEventListResponse;
import com.guido.challenge.selfservice.infrastructure.adapter.in.web.dto.SelfServiceNotificationEventResponse;
import com.guido.challenge.selfservice.infrastructure.adapter.in.web.mappers.SelfServiceNotificationEventMapper;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/selfservice/notification_events")
@RequiredArgsConstructor
@Tag(name = "Self Service Notification Events",
		description = "Self-service read and replay operations for notification events")
public class SelfServiceNotificationEventController {

	private final SelfServiceNotificationEventService selfServiceNotificationEventService;

	private final ReplayNotificationEventUseCase replayNotificationEventUseCase;

	private final SelfServiceNotificationEventMapper mapper;

	@GetMapping
	@Operation(summary = "List notification events")
	@ApiResponses(@ApiResponse(responseCode = "200", description = "Notification events found",
			content = @Content(schema = @Schema(implementation = SelfServiceNotificationEventListResponse.class))))
	public SelfServiceNotificationEventListResponse findAll(
			@RequestParam(value = "delivery_status", required = false) String deliveryStatus,
			@RequestParam(value = "created_date_from",
					required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate createdDateFrom) {
		FindNotificationEventsCommand command = mapper.toCommand(deliveryStatus, createdDateFrom);
		return mapper.toListResponse(selfServiceNotificationEventService.findAll(command));
	}

	@GetMapping("/{notification_event_id}")
	@Operation(summary = "Get a notification event by id")
	@ApiResponses({
			@ApiResponse(responseCode = "200", description = "Notification event found",
					content = @Content(schema = @Schema(implementation = SelfServiceNotificationEventResponse.class))),
			@ApiResponse(responseCode = "404", description = "Notification event not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public SelfServiceNotificationEventResponse findById(
			@PathVariable("notification_event_id") UUID notificationEventId) {
		return selfServiceNotificationEventService.findById(new FindNotificationEventByIdCommand(notificationEventId))
			.map(mapper::toResponse)
			.orElseThrow(() -> new ResourceNotFoundException("NotificationEvent not found: " + notificationEventId));
	}

	@PostMapping("/{notification_event_id}/replay")
	@ResponseStatus(HttpStatus.ACCEPTED)
	@Operation(summary = "Replay a notification event by resending it through the existing notification pipeline")
	@ApiResponses({ @ApiResponse(responseCode = "202", description = "Notification event replay accepted"),
			@ApiResponse(responseCode = "404", description = "Notification event not found",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))),
			@ApiResponse(responseCode = "409",
					description = "Notification event delivery status is not FAILED and cannot be replayed",
					content = @Content(schema = @Schema(implementation = ErrorResponse.class))) })
	public void replay(@PathVariable("notification_event_id") UUID notificationEventId) {
		replayNotificationEventUseCase.replay(new ReplayNotificationEventCommand(notificationEventId));
	}

}
