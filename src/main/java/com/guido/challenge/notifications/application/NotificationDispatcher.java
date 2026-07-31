package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.notifications.domain.port.in.SendNotificationUseCase;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class NotificationDispatcher {

	private final SendNotificationUseCase sendNotificationUseCase;

	@Async
	public void dispatch(List<NotificationEvent> notifications) {
		sendNotificationUseCase.sendNotifications(notifications);
	}

}
