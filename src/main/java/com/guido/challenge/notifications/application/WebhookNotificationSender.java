package com.guido.challenge.notifications.application;

import com.guido.challenge.notifications.domain.model.WebhookData;
import com.guido.challenge.notifications.domain.model.WebhookResult;
import com.guido.challenge.notifications.domain.port.out.SendWebhookPort;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class WebhookNotificationSender {

	private final SendWebhookPort sendWebhookPort;

	@Retry(name = "sendWebhook")
	public WebhookResult send(WebhookData data) {
		return sendWebhookPort.sendWebhook(data);
	}

}
