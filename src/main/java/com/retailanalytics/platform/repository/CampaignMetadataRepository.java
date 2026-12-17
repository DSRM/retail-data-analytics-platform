package com.retailanalytics.platform.repository;

public interface CampaignMetadataRepository {

	boolean exists(String tenantId, String campaignId);

}
