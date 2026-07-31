package com.guido.challenge.notifications.domain.exception;

public class RetryableWebhookException extends RuntimeException {

	private final int statusCode;

	public RetryableWebhookException(int statusCode) {
		super("Webhook call failed with retryable status " + statusCode);
		this.statusCode = statusCode;
	}

	public int getStatusCode() {
		return statusCode;
	}

}
