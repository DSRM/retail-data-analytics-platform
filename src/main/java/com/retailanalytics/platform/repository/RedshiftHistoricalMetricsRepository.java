package com.retailanalytics.platform.repository;

import java.time.Instant;

import org.springframework.stereotype.Repository;

import com.retailanalytics.platform.config.RedshiftProperties;

@Repository
public class RedshiftHistoricalMetricsRepository implements HistoricalMetricsRepository {

	private final RedshiftProperties redshift;

	public RedshiftHistoricalMetricsRepository(RedshiftProperties redshift) {
		this.redshift = redshift;
	}

	@Override
	public long count(String tenantId, String campaignId, String metric, Instant from, Instant to) {
		if (!redshift.isEnabled()) {
			throw new IllegalStateException("retail.redshift.enabled is false");
		}
		throw new UnsupportedOperationException(redshift.getSchema() + " " + metric + " " + tenantId + "/" + campaignId);
	}

}
