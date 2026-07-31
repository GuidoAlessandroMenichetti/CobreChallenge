package com.guido.challenge.notifications.domain.port.in;

public record ReceiveEventCommand(String id, String eventName, String content) {
}
