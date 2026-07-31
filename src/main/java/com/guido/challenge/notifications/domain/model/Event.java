package com.guido.challenge.notifications.domain.model;

import com.guido.challenge.common.domain.model.EventType;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class Event {

	private EventType eventType;

	private String content;

}
