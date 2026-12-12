package com.retailanalytics.platform.model;

import java.time.Instant;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record RetailEvent(
		@NotBlank String eventId,
		@NotBlank String tenantId,
		@NotBlank String campaignId,
		@NotBlank String customerId,
		@NotBlank String sessionId,
		@NotNull EventType eventType,
		String productId,
		Instant occurredAt
) {
}
