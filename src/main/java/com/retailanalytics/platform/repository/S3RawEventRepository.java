package com.retailanalytics.platform.repository;

import org.springframework.stereotype.Repository;

import com.retailanalytics.platform.config.S3Properties;
import com.retailanalytics.platform.model.RetailEvent;

@Repository
public class S3RawEventRepository implements RawEventRepository {

	private final S3Properties s3;

	public S3RawEventRepository(S3Properties s3) {
		this.s3 = s3;
	}

	@Override
	public void save(RetailEvent event) {
		if (!s3.isEnabled()) {
			throw new IllegalStateException("retail.s3.enabled is false");
		}
		String key = s3.getRawPrefix() + "/" + event.tenantId() + "/" + event.eventId();
		throw new UnsupportedOperationException(s3.getBucket() + "/" + key);
	}

}
