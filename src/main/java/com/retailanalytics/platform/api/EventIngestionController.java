package com.retailanalytics.platform.api;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import com.retailanalytics.platform.model.IngestResponse;
import com.retailanalytics.platform.model.RetailEvent;
import com.retailanalytics.platform.service.CampaignMetricsService;

import jakarta.validation.Valid;

@RestController
public class EventIngestionController {

	private final CampaignMetricsService metricsService;

	public EventIngestionController(CampaignMetricsService metricsService) {
		this.metricsService = metricsService;
	}

	@PostMapping("/events")
	public ResponseEntity<IngestResponse> ingest(@Valid @RequestBody RetailEvent event) {
		boolean accepted = metricsService.ingest(event);
		if (!accepted) {
			return ResponseEntity.ok(IngestResponse.duplicate(event.eventId()));
		}
		return ResponseEntity.status(HttpStatus.ACCEPTED).body(IngestResponse.accepted(event.eventId()));
	}

}
