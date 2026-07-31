package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.out.repository.NotificationEventRepositoryPort;
import com.guido.challenge.notifications.domain.port.in.ReprocessPendingNotificationsUseCase;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ReprocessPendingNotificationsService implements ReprocessPendingNotificationsUseCase {

	private static final int MAX_RESULTS = 300;

	private final NotificationEventRepositoryPort notificationEventRepositoryPort;

	private final NotificationDispatcher notificationDispatcher;

	@Value("${notifications.recovery.stale-after:30m}")
	private Duration staleAfter;

	@Override
	public void reprocessPending() {
		log.info("Starting Reprocess job");
		Instant createdBefore = Instant.now().minus(staleAfter);
		Pageable pageable = PageRequest.of(0, MAX_RESULTS, Sort.by("deliveryDate").ascending());
		List<NotificationEvent> pending = notificationEventRepositoryPort.findAll(DeliveryStatus.PENDING, null,
				createdBefore, pageable);
		if (pending.isEmpty()) {
			log.info("No notifications pending to reprocess");
			return;
		}

		log.info("Reprocessing {} pending notifications", pending.size());
		notificationDispatcher.dispatch(pending);
	}

}
