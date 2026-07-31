package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Error response")
public record ErrorResponse(@Schema(description = "Error message",
		example = "Resource not found") @JsonProperty("message") String message) {
}
