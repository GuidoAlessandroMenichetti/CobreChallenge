package com.guido.challenge.common.infrastructure.config;

import org.springframework.aop.interceptor.AsyncUncaughtExceptionHandler;
import org.springframework.aop.interceptor.SimpleAsyncUncaughtExceptionHandler;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.AsyncConfigurer;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;

import java.util.concurrent.Executor;

@Configuration
public class AsyncConfig implements AsyncConfigurer {

	@Bean(name = "asyncTaskExecutor")
	public Executor asyncTaskExecutor() {
		ThreadPoolTaskExecutor executor = new ThreadPoolTaskExecutor();
		executor.setCorePoolSize(4);
		executor.setMaxPoolSize(16);
		executor.setQueueCapacity(100);
		executor.setThreadNamePrefix("async-task-");

		MdcTaskDecorator mdcTaskDecorator = new MdcTaskDecorator();
		TracingContextTaskDecorator tracingContextTaskDecorator = new TracingContextTaskDecorator();
		executor
			.setTaskDecorator(runnable -> mdcTaskDecorator.decorate(tracingContextTaskDecorator.decorate(runnable)));

		executor.initialize();
		return executor;
	}

	@Override
	public Executor getAsyncExecutor() {
		return asyncTaskExecutor();
	}

	@Override
	public AsyncUncaughtExceptionHandler getAsyncUncaughtExceptionHandler() {
		return new SimpleAsyncUncaughtExceptionHandler();
	}

}
