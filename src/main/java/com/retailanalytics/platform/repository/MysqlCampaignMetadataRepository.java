package com.retailanalytics.platform.repository;

import org.springframework.stereotype.Repository;

import com.retailanalytics.platform.config.MysqlProperties;

@Repository
public class MysqlCampaignMetadataRepository implements CampaignMetadataRepository {

	private final MysqlProperties mysql;

	public MysqlCampaignMetadataRepository(MysqlProperties mysql) {
		this.mysql = mysql;
	}

	@Override
	public boolean exists(String tenantId, String campaignId) {
		if (!mysql.isEnabled()) {
			throw new IllegalStateException("retail.mysql.enabled is false");
		}
		throw new UnsupportedOperationException("MySQL lookup for " + tenantId + "/" + campaignId);
	}

}
