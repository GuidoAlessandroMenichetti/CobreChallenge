package com.guido.challenge.notifications.domain.port.in;

import com.guido.challenge.common.domain.model.NotificationEvent;

import java.util.List;

public interface SendNotificationUseCase {

	void sendNotifications(List<NotificationEvent> notifications);

}
