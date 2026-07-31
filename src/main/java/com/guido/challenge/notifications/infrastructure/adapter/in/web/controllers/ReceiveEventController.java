package com.guido.challenge.notifications.infrastructure.adapter.in.web.controllers;

import com.guido.challenge.common.infrastructure.adapter.out.messaging.SqsProducer;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/test/events")
@RequiredArgsConstructor
@Tag(name = "Events", description = "Test endpoint to publish arbitrary payloads onto an SQS queue")
public class ReceiveEventController {

	private final SqsProducer sqsProducer;

	@PostMapping("/{queue_name}")
	@ResponseStatus(HttpStatus.ACCEPTED)
	@Operation(summary = "Publish an arbitrary payload to the given SQS queue")
	@ApiResponses(@ApiResponse(responseCode = "202", description = "Message accepted for publishing"))
	public void receiveEvent(@PathVariable("queue_name") String queueName, @RequestBody String body) {
		sqsProducer.send(queueName, body);
	}

}
