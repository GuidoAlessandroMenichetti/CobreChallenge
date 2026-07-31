package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Payload to create a new client")
public record CreateClientRequest(
		@Schema(description = "Client name", example = "Acme Corp") @JsonProperty("name") @NotBlank String name) {
}
