package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.UUID;

@Schema(description = "Client")
public record ClientResponse(@Schema(description = "Client id") @JsonProperty("id") UUID id,
		@Schema(description = "Client name", example = "Acme Corp") @JsonProperty("name") String name) {
}
