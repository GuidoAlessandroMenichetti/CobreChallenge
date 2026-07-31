package com.guido.challenge.common.domain.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public enum DeliveryStatus {

	DELIVERED("delivered"), PENDING("pending"), FAILED("failed");

	private static final Map<String, DeliveryStatus> BY_VALUE = Stream.of(values())
		.collect(Collectors.toMap(DeliveryStatus::getValue, status -> status));

	private final String value;

	DeliveryStatus(String value) {
		this.value = value;
	}

	@JsonValue
	public String getValue() {
		return value;
	}

	@JsonCreator
	public static DeliveryStatus fromValue(String value) {
		DeliveryStatus status = BY_VALUE.get(value);
		if (status == null) {
			throw new IllegalArgumentException("Unknown DeliveryStatus value: " + value);
		}
		return status;
	}

}
