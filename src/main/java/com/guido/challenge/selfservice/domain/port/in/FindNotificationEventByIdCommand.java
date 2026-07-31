package com.guido.challenge.selfservice.domain.port.in;

import java.util.UUID;

public record FindNotificationEventByIdCommand(UUID id) {
}
