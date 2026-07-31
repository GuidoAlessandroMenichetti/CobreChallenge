package com.guido.challenge.notifications.application;

import com.guido.challenge.notifications.domain.exception.RetryableWebhookException;
import com.guido.challenge.notifications.domain.model.WebhookData;
import com.guido.challenge.notifications.domain.model.WebhookResult;
import com.guido.challenge.notifications.domain.port.out.SendWebhookPort;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class WebhookNotificationSenderTest {

	@Mock
	private SendWebhookPort sendWebhookPort;

	@Test
	void shouldDelegateToSendWebhookPortAndReturnItsResult() {
		WebhookNotificationSender sender = new WebhookNotificationSender(sendWebhookPort);
		WebhookData data = WebhookData.builder()
			.eventId(UUID.randomUUID())
			.url("https://webhook.test/notify")
			.content("payload")
			.apiKey("api-key")
			.apiKeyHeader("X-Api-Key")
			.build();
		WebhookResult expected = new WebhookResult(200);
		when(sendWebhookPort.sendWebhook(data)).thenReturn(expected);

		WebhookResult result = sender.send(data);

		assertThat(result).isEqualTo(expected);
		verify(sendWebhookPort).sendWebhook(data);
	}

	@Test
	void shouldPropagateExceptionsFromSendWebhookPort() {
		WebhookNotificationSender sender = new WebhookNotificationSender(sendWebhookPort);
		WebhookData data = WebhookData.builder()
			.eventId(UUID.randomUUID())
			.url("https://webhook.test/notify")
			.content("payload")
			.apiKey("api-key")
			.apiKeyHeader("X-Api-Key")
			.build();
		when(sendWebhookPort.sendWebhook(data)).thenThrow(new RetryableWebhookException(503));

		assertThatThrownBy(() -> sender.send(data)).isInstanceOf(RetryableWebhookException.class);
	}

}
