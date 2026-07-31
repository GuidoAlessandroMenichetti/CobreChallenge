package com.guido.challenge.common.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum EventType {

	CREDIT_CARD_PAYMENT("credit_card_payment"), DEBIT_CARD_WITHDRAWAL("debit_card_withdrawal"),
	CREDIT_TRANSFER("credit_transfer"), DEBIT_AUTOMATIC_PAYMENT("debit_automatic_payment"),
	CREDIT_REFUND("credit_refund"), DEBIT_TRANSFER("debit_transfer"), CREDIT_DEPOSIT("credit_deposit"),
	DEBIT_PURCHASE("debit_purchase"), CREDIT_CASHBACK("credit_cashback"), DEBIT_SUBSCRIPTION("debit_subscription");

	private static final Map<String, EventType> BY_VALUE = Stream.of(values())
		.collect(Collectors.toMap(EventType::getValue, type -> type));

	private final String value;

	EventType(String value) {
		this.value = value;
	}

	@JsonValue
	public String getValue() {
		return value;
	}

	@JsonCreator
	public static EventType fromValue(String value) {
		EventType type = BY_VALUE.get(value);
		if (type == null) {
			throw new IllegalArgumentException("Unknown EventType value: " + value);
		}
		return type;
	}

	public static Optional<EventType> find(String value) {
		return Optional.ofNullable(BY_VALUE.get(value));
	}

}
