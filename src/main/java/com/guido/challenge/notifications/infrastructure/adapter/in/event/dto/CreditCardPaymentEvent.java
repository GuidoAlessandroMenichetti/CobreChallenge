package com.guido.challenge.notifications.infrastructure.adapter.in.event.dto;

public record CreditCardPaymentEvent(String id, String from, String to, Float amount) {
}
