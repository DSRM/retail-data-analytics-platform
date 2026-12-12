package com.retailanalytics.platform.model;

import java.time.Instant;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record MetricResponse(
		String tenantId,
		String campaignId,
		String metric,
		long count,
		Instant from,
		Instant to
) {
}
