package com.guido.challenge.common.infrastructure.adapter.out.messaging;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.services.sqs.SqsClient;
import software.amazon.awssdk.services.sqs.model.GetQueueUrlRequest;
import software.amazon.awssdk.services.sqs.model.SendMessageRequest;

@Component
@RequiredArgsConstructor
public class SqsProducer {

	private final SqsClient sqsClient;

	public void send(String queueName, String messageBody) {
		String queueUrl = sqsClient.getQueueUrl(GetQueueUrlRequest.builder().queueName(queueName).build()).queueUrl();

		sqsClient.sendMessage(SendMessageRequest.builder().queueUrl(queueUrl).messageBody(messageBody).build());
	}

}
