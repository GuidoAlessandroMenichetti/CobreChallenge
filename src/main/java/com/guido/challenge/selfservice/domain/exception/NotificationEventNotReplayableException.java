package com.guido.challenge.selfservice.domain.exception;

import com.guido.challenge.common.domain.exception.ConflictException;

public class NotificationEventNotReplayableException extends ConflictException {

	public NotificationEventNotReplayableException(String message) {
		super(message);
	}

}
