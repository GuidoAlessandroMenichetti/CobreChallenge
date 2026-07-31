package com.guido.challenge.common.infrastructure.config;

import io.micrometer.context.ContextSnapshot;
import io.micrometer.context.ContextSnapshotFactory;
import org.springframework.core.task.TaskDecorator;

public class TracingContextTaskDecorator implements TaskDecorator {

	private static final ContextSnapshotFactory SNAPSHOT_FACTORY = ContextSnapshotFactory.builder().build();

	@Override
	public Runnable decorate(Runnable runnable) {
		ContextSnapshot snapshot = SNAPSHOT_FACTORY.captureAll();
		return () -> {
			try (ContextSnapshot.Scope scope = snapshot.setThreadLocals()) {
				runnable.run();
			}
		};
	}

}
