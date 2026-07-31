package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.in.NotificationEventService;
import com.guido.challenge.common.domain.port.in.PatchNotificationEventCommand;
import com.guido.challenge.notifications.domain.exception.RetryableWebhookException;
import com.guido.challenge.notifications.domain.model.WebhookData;
import com.guido.challenge.notifications.domain.port.in.SendNotificationUseCase;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.AllArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

@Service
@Slf4j
@AllArgsConstructor
public class SendNotificationService implements SendNotificationUseCase {

	private static final String WEBHOOK_HIT_METRIC = "webhook_hit";

	private final WebhookNotificationSender webhookNotificationSender;

	private final NotificationEventService notificationEventService;

	@Qualifier("asyncTaskExecutor")
	private final Executor asyncTaskExecutor;

	private final MeterRegistry meterRegistry;

	@Override
	public void sendNotifications(List<NotificationEvent> notifications) {
		log.info("Sending {} notifications", notifications.size());

		notifications.forEach(notification -> {
			WebhookData webhookData = WebhookData.builder()
				.eventId(notification.getId())
				.url(notification.getSubscription().getWebhookUrl())
				.content(notification.getContent())
				.apiKey(notification.getSubscription().getApiKey())
				.apiKeyHeader(notification.getSubscription().getApiKeyHeader())
				.build();

			notification.setDeliveryDate(Instant.now());

			Timer.Sample sample = Timer.start(meterRegistry);

			CompletableFuture.supplyAsync(() -> webhookNotificationSender.send(webhookData), asyncTaskExecutor)
				.whenComplete((result, ex) -> {
					DeliveryStatus status = DeliveryStatus.FAILED;
					String statusTag;
					if (ex != null) {
						log.error("Failed to send webhook notification for event {}", webhookData.eventId(), ex);
						statusTag = resolveStatusTag(ex);
					}
					else {
						status = DeliveryStatus.DELIVERED;
						statusTag = String.valueOf(result.statusCode());
					}
					notification.setDeliveryStatus(status);
					notificationEventService.update(notification);

					sample.stop(Timer.builder(WEBHOOK_HIT_METRIC)
						.tag("status", statusTag)
						.tag("webhook_url", webhookData.url())
						.register(meterRegistry));
				});
		});
	}

	private String resolveStatusTag(Throwable ex) {
		Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
		if (cause instanceof RetryableWebhookException retryableWebhookException) {
			return String.valueOf(retryableWebhookException.getStatusCode());
		}
		return cause.getClass().getSimpleName();
	}

}
