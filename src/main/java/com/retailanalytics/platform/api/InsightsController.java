package com.retailanalytics.platform.api;

import java.time.Duration;
import java.time.Instant;
import java.time.format.DateTimeParseException;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import com.retailanalytics.platform.model.MetricResponse;
import com.retailanalytics.platform.service.CampaignMetricsService;

@RestController
@RequestMapping("/ad/{campaignId}")
public class InsightsController {

	private static final Duration MAX_RANGE = Duration.ofDays(90);

	private final CampaignMetricsService metricsService;

	public InsightsController(CampaignMetricsService metricsService) {
		this.metricsService = metricsService;
	}

	// The header stands in for the caller's identity. Production should take the tenant from the authenticated token.
	@GetMapping("/clicks")
	public MetricResponse clicks(@PathVariable String campaignId,
			@RequestHeader("X-Tenant-Id") String tenantId,
			@RequestParam(required = false) String from,
			@RequestParam(required = false) String to) {
		String tenant = requireTenant(tenantId);
		TimeRange range = timeRange(from, to);
		long count = metricsService.clicks(tenant, campaignId, range.from, range.to);
		return new MetricResponse(tenant, campaignId, "CLICKS", count, range.from, range.to);
	}

	@GetMapping("/impressions")
	public MetricResponse impressions(@PathVariable String campaignId,
			@RequestHeader("X-Tenant-Id") String tenantId,
			@RequestParam(required = false) String from,
			@RequestParam(required = false) String to) {
		String tenant = requireTenant(tenantId);
		TimeRange range = timeRange(from, to);
		long count = metricsService.impressions(tenant, campaignId, range.from, range.to);
		return new MetricResponse(tenant, campaignId, "IMPRESSIONS", count, range.from, range.to);
	}

	@GetMapping("/clickToBasket")
	public MetricResponse clickToBasket(@PathVariable String campaignId,
			@RequestHeader("X-Tenant-Id") String tenantId,
			@RequestParam(required = false) String from,
			@RequestParam(required = false) String to) {
		String tenant = requireTenant(tenantId);
		TimeRange range = timeRange(from, to);
		long count = metricsService.clickToBasket(tenant, campaignId, range.from, range.to);
		return new MetricResponse(tenant, campaignId, "CLICK_TO_BASKET", count, range.from, range.to);
	}

	private static TimeRange timeRange(String fromText, String toText) {
		Instant from = parseTime(fromText, "from");
		Instant to = parseTime(toText, "to");
		if (from == null && to == null) {
			return new TimeRange(null, null);
		}
		if (from == null || to == null) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "from and to must both be set");
		}
		if (to.isBefore(from)) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "to is before from");
		}
		if (Duration.between(from, to).compareTo(MAX_RANGE) > 0) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "date range is longer than 90 days");
		}
		return new TimeRange(from, to);
	}

	private static Instant parseTime(String value, String name) {
		if (value == null || value.isBlank()) {
			return null;
		}
		try {
			return Instant.parse(value);
		} catch (DateTimeParseException ex) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, name + " must be an ISO-8601 timestamp");
		}
	}

	private static String requireTenant(String tenantId) {
		if (tenantId == null || tenantId.isBlank()) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "X-Tenant-Id is required");
		}
		return tenantId.trim();
	}

	private record TimeRange(Instant from, Instant to) {
	}

}
