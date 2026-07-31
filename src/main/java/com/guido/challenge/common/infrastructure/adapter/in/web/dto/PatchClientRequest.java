package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

@Schema(description = "Partial update for a client; omitted fields are left unchanged")
public record PatchClientRequest(
		@Schema(description = "Client name", example = "Acme Corp") @JsonProperty("name") String name) {
}
