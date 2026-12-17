package com.retailanalytics.platform.repository;

import com.retailanalytics.platform.model.RetailEvent;

public interface RawEventRepository {

	void save(RetailEvent event);

}
