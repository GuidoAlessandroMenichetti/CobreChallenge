package com.guido.challenge.common.infrastructure.adapter.out.persistence.entities;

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

import java.util.UUID;

@Entity
@Table(name = "subscriptions", indexes = @Index(name = "idx_subscriptions_event_type", columnList = "event_type"))
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class SubscriptionEntity {

	@Id
	private UUID id;

	@Column(name = "webhook_url", nullable = false)
	private String webhookUrl;

	@Column(name = "api_key")
	private String apiKey;

	@Column(name = "api_key_header")
	private String apiKeyHeader;

	@ManyToOne(fetch = FetchType.LAZY)
	@JoinColumn(name = "client_id", nullable = false, foreignKey = @ForeignKey(name = "fk_subscriptions_client"))
	private ClientEntity client;

	@Column(name = "event_type", nullable = false)
	private EventType eventType;

}
