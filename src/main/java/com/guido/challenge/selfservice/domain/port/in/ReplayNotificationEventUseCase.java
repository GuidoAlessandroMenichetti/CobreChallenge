package com.guido.challenge.selfservice.domain.port.in;

public interface ReplayNotificationEventUseCase {

	void replay(ReplayNotificationEventCommand command);

}
