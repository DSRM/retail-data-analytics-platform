package com.retailanalytics.platform.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "retail.s3")
public class S3Properties {

	private boolean enabled;
	private String region;
	private String bucket;
	private String rawPrefix;
	private String processedPrefix;
	private String endpoint;

	public boolean isEnabled() {
		return enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public String getRegion() {
		return region;
	}

	public void setRegion(String region) {
		this.region = region;
	}

	public String getBucket() {
		return bucket;
	}

	public void setBucket(String bucket) {
		this.bucket = bucket;
	}

	public String getRawPrefix() {
		return rawPrefix;
	}

	public void setRawPrefix(String rawPrefix) {
		this.rawPrefix = rawPrefix;
	}

	public String getProcessedPrefix() {
		return processedPrefix;
	}

	public void setProcessedPrefix(String processedPrefix) {
		this.processedPrefix = processedPrefix;
	}

	public String getEndpoint() {
		return endpoint;
	}

	public void setEndpoint(String endpoint) {
		this.endpoint = endpoint;
	}

}
