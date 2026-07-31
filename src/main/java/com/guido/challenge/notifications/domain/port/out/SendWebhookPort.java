package com.guido.challenge.notifications.domain.port.out;

import com.guido.challenge.notifications.domain.model.WebhookData;
import com.guido.challenge.notifications.domain.model.WebhookResult;

public interface SendWebhookPort {

	WebhookResult sendWebhook(WebhookData data);

}
