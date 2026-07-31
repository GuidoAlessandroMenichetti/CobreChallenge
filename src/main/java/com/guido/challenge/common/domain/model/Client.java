package com.guido.challenge.common.domain.model;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.util.UUID;

@Getter
@AllArgsConstructor
public class Client {

	private final UUID id;

	private final String name;

	public static Client create(String name) {
		return new Client(UUID.randomUUID(), name);
	}

}
