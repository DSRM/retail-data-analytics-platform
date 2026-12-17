package com.retailanalytics.platform.repository;

import java.time.Instant;

public interface HistoricalMetricsRepository {

	long count(String tenantId, String campaignId, String metric, Instant from, Instant to);

}
