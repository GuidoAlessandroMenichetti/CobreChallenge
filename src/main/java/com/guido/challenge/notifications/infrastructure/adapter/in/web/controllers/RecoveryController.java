package com.guido.challenge.notifications.infrastructure.adapter.in.web.controllers;

import com.guido.challenge.notifications.domain.port.in.ReprocessPendingNotificationsUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test/recovery")
@RequiredArgsConstructor
@Tag(name = "Recovery", description = "Test endpoint to manually trigger reprocessing of pending notification events")
public class RecoveryController {

	private final ReprocessPendingNotificationsUseCase reprocessPendingNotificationsUseCase;

	@PostMapping
	@ResponseStatus(HttpStatus.ACCEPTED)
	@Operation(summary = "Manually trigger reprocessing of pending notification events")
	@ApiResponses(@ApiResponse(responseCode = "202", description = "Recovery triggered"))
	public void recover() {
		reprocessPendingNotificationsUseCase.reprocessPending();
	}

}
