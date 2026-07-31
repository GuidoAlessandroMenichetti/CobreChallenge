package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "Request payload validation error")
public record ValidationErrorResponse(
		@Schema(description = "Error message", example = "Validation failed") @JsonProperty("message") String message,
		@Schema(description = "Per-field validation errors") @JsonProperty("errors") List<FieldValidationError> errors) {

	@Schema(description = "A single field validation error")
	public record FieldValidationError(
			@Schema(description = "Name of the invalid field, as sent in the JSON payload",
					example = "webhook_url") @JsonProperty("field") String field,
			@Schema(description = "Validation error message",
					example = "must not be blank") @JsonProperty("message") String message) {
	}
}
