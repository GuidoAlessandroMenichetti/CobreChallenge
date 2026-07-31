package com.guido.challenge.common.domain.port.in;

import java.util.UUID;

public record PatchClientCommand(UUID id, String name) {
}
