package com.guido.challenge.common.infrastructure.adapter.in.web.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import io.swagger.v3.oas.annotations.media.Schema;

import java.util.List;

@Schema(description = "List of clients")
public record ClientListResponse(
		@Schema(description = "Clients") @JsonProperty("clients") List<ClientResponse> clients) {
}
