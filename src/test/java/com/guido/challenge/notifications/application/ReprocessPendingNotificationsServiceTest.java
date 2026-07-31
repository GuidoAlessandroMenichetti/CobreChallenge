package com.guido.challenge.notifications.application;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.NotificationEvent;
import com.guido.challenge.common.domain.port.out.repository.NotificationEventRepositoryPort;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Pageable;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.isNull;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReprocessPendingNotificationsServiceTest {

	@Mock
	private NotificationEventRepositoryPort notificationEventRepositoryPort;

	@Mock
	private NotificationDispatcher notificationDispatcher;

	private ReprocessPendingNotificationsService service;

	@BeforeEach
	void setUp() {
		service = new ReprocessPendingNotificationsService(notificationEventRepositoryPort, notificationDispatcher);
		ReflectionTestUtils.setField(service, "staleAfter", Duration.ofMinutes(30));
	}

	@Test
	void shouldDoNothingWhenNoPendingNotificationsFound() {
		when(notificationEventRepositoryPort.findAll(eq(DeliveryStatus.PENDING), isNull(), any(Instant.class),
				any(Pageable.class)))
			.thenReturn(List.of());

		service.reprocessPending();

		verifyNoInteractions(notificationDispatcher);
	}

	@Test
	void shouldDispatchPendingNotificationsWhenFound() {
		List<NotificationEvent> pending = List.of(
				NotificationEvent.builder().id(UUID.randomUUID()).deliveryStatus(DeliveryStatus.PENDING).build(),
				NotificationEvent.builder().id(UUID.randomUUID()).deliveryStatus(DeliveryStatus.PENDING).build());
		when(notificationEventRepositoryPort.findAll(eq(DeliveryStatus.PENDING), isNull(), any(Instant.class),
				any(Pageable.class)))
			.thenReturn(pending);

		service.reprocessPending();

		verify(notificationDispatcher).dispatch(pending);
	}

	@Test
	void shouldQueryUsingConfiguredStaleAfterAndPagination() {
		when(notificationEventRepositoryPort.findAll(eq(DeliveryStatus.PENDING), isNull(), any(Instant.class),
				any(Pageable.class)))
			.thenReturn(List.of());

		Instant before = Instant.now().minus(Duration.ofMinutes(30));
		service.reprocessPending();
		Instant after = Instant.now().minus(Duration.ofMinutes(30));

		ArgumentCaptor<Instant> createdBeforeCaptor = ArgumentCaptor.forClass(Instant.class);
		ArgumentCaptor<Pageable> pageableCaptor = ArgumentCaptor.forClass(Pageable.class);
		verify(notificationEventRepositoryPort).findAll(eq(DeliveryStatus.PENDING), isNull(),
				createdBeforeCaptor.capture(), pageableCaptor.capture());

		assertThat(createdBeforeCaptor.getValue()).isBetween(before, after);
		assertThat(pageableCaptor.getValue().getPageSize()).isEqualTo(300);
		assertThat(pageableCaptor.getValue().getSort().getOrderFor("deliveryDate")).isNotNull();
		assertThat(pageableCaptor.getValue().getSort().getOrderFor("deliveryDate").isAscending()).isTrue();
	}

}
