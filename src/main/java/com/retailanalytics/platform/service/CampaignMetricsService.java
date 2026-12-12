package com.retailanalytics.platform.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Service;

import com.retailanalytics.platform.model.EventType;
import com.retailanalytics.platform.model.RetailEvent;

@Service
public class CampaignMetricsService {

	private final Set<String> seenEventIds = ConcurrentHashMap.newKeySet();
	private final ConcurrentHashMap<String, CampaignStats> campaigns = new ConcurrentHashMap<>();

	public boolean ingest(RetailEvent event) {
		if (!seenEventIds.add(key(event.tenantId(), event.eventId()))) {
			return false;
		}

		CampaignStats stats = campaigns.computeIfAbsent(key(event.tenantId(), event.campaignId()), id -> new CampaignStats());
		Instant at = event.occurredAt() != null ? event.occurredAt() : Instant.now();
		stats.record(event.eventType(), at, event.sessionId(), event.customerId());
		return true;
	}

	public long clicks(String tenantId, String campaignId, Instant from, Instant to) {
		CampaignStats stats = campaigns.get(key(tenantId, campaignId));
		return stats == null ? 0 : stats.clicks(from, to);
	}

	public long impressions(String tenantId, String campaignId, Instant from, Instant to) {
		CampaignStats stats = campaigns.get(key(tenantId, campaignId));
		return stats == null ? 0 : stats.impressions(from, to);
	}

	public long clickToBasket(String tenantId, String campaignId, Instant from, Instant to) {
		CampaignStats stats = campaigns.get(key(tenantId, campaignId));
		return stats == null ? 0 : stats.clickToBasket(from, to);
	}

	private static String key(String tenantId, String id) {
		return tenantId + "|" + id;
	}

	private static final class CampaignStats {

		private final Map<String, List<Instant>> clicks = new HashMap<>();
		private final Map<String, List<Instant>> impressions = new HashMap<>();
		private final Set<String> clickedSessions = new HashSet<>();
		private final Map<String, Instant> conversions = new HashMap<>();

		synchronized void record(EventType type, Instant at, String sessionId, String customerId) {
			if (type == EventType.IMPRESSION) {
				impressions.computeIfAbsent(customerId, id -> new ArrayList<>()).add(at);
			} else if (type == EventType.CLICK) {
				clicks.computeIfAbsent(customerId, id -> new ArrayList<>()).add(at);
				clickedSessions.add(sessionId);
			} else if (type == EventType.ADD_TO_CART && clickedSessions.contains(sessionId)) {
				conversions.putIfAbsent(customerId, at);
			}
		}

		synchronized long clicks(Instant from, Instant to) {
			return customersInWindow(clicks, from, to);
		}

		synchronized long impressions(Instant from, Instant to) {
			return customersInWindow(impressions, from, to);
		}

		synchronized long clickToBasket(Instant from, Instant to) {
			if (from == null) {
				return conversions.size();
			}
			long total = 0;
			for (Instant at : conversions.values()) {
				if (inWindow(at, from, to)) {
					total++;
				}
			}
			return total;
		}

		private static long customersInWindow(Map<String, List<Instant>> customers, Instant from, Instant to) {
			if (from == null) {
				return customers.size();
			}
			long total = 0;
			for (List<Instant> times : customers.values()) {
				for (Instant at : times) {
					if (inWindow(at, from, to)) {
						total++;
						break;
					}
				}
			}
			return total;
		}

		private static boolean inWindow(Instant at, Instant from, Instant to) {
			return !at.isBefore(from) && !at.isAfter(to);
		}
	}

}
