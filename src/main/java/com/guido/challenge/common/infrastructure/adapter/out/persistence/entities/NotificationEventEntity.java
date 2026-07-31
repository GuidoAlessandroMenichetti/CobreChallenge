package com.guido.challenge.common.infrastructure.adapter.out.persistence.entities;

import com.guido.challenge.common.domain.model.DeliveryStatus;
import com.guido.challenge.common.domain.model.EventType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.ForeignKey;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "notification_events",
		indexes = { @Index(name = "idx_notification_events_subscriber_id", columnList = "subscriber_id"),
				@Index(name = "idx_notification_events_delivery_status", columnList = "delivery_status") })
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class NotificationEventEntity {

	@Id
	private UUID id;

	@Column(name = "event_type", nullable = false)
	private EventType eventType;

	@Column(nullable = false)
	private String content;

	@Column(name = "delivery_date")
	private Instant deliveryDate;

	@Column(name = "delivery_status", nullable = false)
	private DeliveryStatus deliveryStatus;

	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name = "subscriber_id", nullable = false,
			foreignKey = @ForeignKey(name = "fk_notifications_events_subscriber"))
	private SubscriptionEntity subscriber;

	@Column(name = "created_at", nullable = false, updatable = false)
	private Instant createdAt;

}
