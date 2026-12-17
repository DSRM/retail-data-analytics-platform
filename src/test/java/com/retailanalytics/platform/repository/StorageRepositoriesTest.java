package com.retailanalytics.platform.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.retailanalytics.platform.config.MysqlProperties;
import com.retailanalytics.platform.config.RedshiftProperties;
import com.retailanalytics.platform.config.S3Properties;
import com.retailanalytics.platform.model.EventType;
import com.retailanalytics.platform.model.RetailEvent;

@SpringBootTest
class StorageRepositoriesTest {

	@Autowired
	private MysqlProperties mysql;

	@Autowired
	private RedshiftProperties redshift;

	@Autowired
	private S3Properties s3;

	@Autowired
	private CampaignMetadataRepository campaigns;

	@Autowired
	private HistoricalMetricsRepository history;

	@Autowired
	private RawEventRepository events;

	@Test
	void propertiesBindAndStoresStayOff() {
		assertEquals("jdbc:mysql://localhost:3306/retail_analytics", mysql.getUrl());
		assertEquals("analytics", redshift.getSchema());
		assertEquals("raw/events", s3.getRawPrefix());

		assertThrows(IllegalStateException.class, () -> campaigns.exists("retailer-1", "camp-1"));
		assertThrows(IllegalStateException.class,
				() -> history.count("retailer-1", "camp-1", "CLICKS", Instant.EPOCH, Instant.EPOCH));
		assertThrows(IllegalStateException.class, () -> events.save(new RetailEvent(
				"evt-1", "retailer-1", "camp-1", "cust-1", "sess-1", EventType.CLICK, "sku-1", null)));
	}

}
