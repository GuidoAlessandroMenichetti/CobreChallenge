package com.guido.challenge.notifications.infrastructure.adapter.in.event.listeners;

import com.guido.challenge.common.domain.model.EventType;
import com.guido.challenge.notifications.domain.port.in.ReceiveEventCommand;
import com.guido.challenge.notifications.infrastructure.adapter.in.event.dto.CreditCardPaymentEvent;
import com.guido.challenge.notifications.domain.port.in.ReceiveEventUseCase;
import io.awspring.cloud.sqs.annotation.SqsListener;
import lombok.AllArgsConstructor;
import org.slf4j.MDC;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@AllArgsConstructor
public class CreditCardPaymentListenerAdapter {

	private static final String REQUEST_ID_MDC_KEY = "request_id";

	private ReceiveEventUseCase receiveEventUseCase;

	@SqsListener("${sqs.queues.credit-card-payment}")
	public void receiveMessage(CreditCardPaymentEvent event) {
		try {
			MDC.put(REQUEST_ID_MDC_KEY, UUID.randomUUID().toString());

			String content = String.format("%s payed %s an amount of %.2f", event.from(), event.to(), event.amount());

			receiveEventUseCase
				.receiveEvent(new ReceiveEventCommand(event.id(), EventType.CREDIT_CARD_PAYMENT.getValue(), content));
		}
		finally {
			MDC.remove(REQUEST_ID_MDC_KEY);
		}
	}

}
