package com.retailanalytics.platform.config;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Configuration
@EnableConfigurationProperties({MysqlProperties.class, RedshiftProperties.class, S3Properties.class})
public class StorageConfiguration {
}
