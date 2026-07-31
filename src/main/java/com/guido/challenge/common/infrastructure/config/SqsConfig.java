package com.guido.challenge.common.infrastructure.config;

import io.awspring.cloud.sqs.config.SqsMessageListenerContainerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.sqs.SqsAsyncClient;
import software.amazon.awssdk.services.sqs.SqsClient;

import java.net.URI;

@Configuration
public class SqsConfig {

	@Bean
	public SqsClient sqsClient(@Value("${aws.region}") String region, @Value("${aws.access-key-id}") String accessKeyId,
			@Value("${aws.secret-access-key}") String secretAccessKey, @Value("${aws.sqs.endpoint}") String endpoint) {
		return SqsClient.builder()
			.region(Region.of(region))
			.endpointOverride(URI.create(endpoint))
			.credentialsProvider(
					StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
			.build();
	}

	@Bean
	public SqsAsyncClient sqsAsyncClient(@Value("${aws.region}") String region,
			@Value("${aws.access-key-id}") String accessKeyId,
			@Value("${aws.secret-access-key}") String secretAccessKey, @Value("${aws.sqs.endpoint}") String endpoint) {
		return SqsAsyncClient.builder()
			.region(Region.of(region))
			.endpointOverride(URI.create(endpoint))
			.credentialsProvider(
					StaticCredentialsProvider.create(AwsBasicCredentials.create(accessKeyId, secretAccessKey)))
			.build();
	}

	@Bean
	public SqsMessageListenerContainerFactory<Object> defaultSqsListenerContainerFactory(
			SqsAsyncClient sqsAsyncClient) {
		return SqsMessageListenerContainerFactory.builder().sqsAsyncClient(sqsAsyncClient).build();
	}

}
