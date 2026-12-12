package com.retailanalytics.platform.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClient;

import com.retailanalytics.platform.model.IngestResponse;
import com.retailanalytics.platform.model.MetricResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class CampaignInsightsApiTest {

	@LocalServerPort
	private int port;

	@Test
	void clicksAndImpressionsCountCustomers() {
		RestClient client = client();
		String campaign = UUID.randomUUID().toString();

		assertEquals(HttpStatus.ACCEPTED, post(client, event(campaign, "e1", "CLICK", "cust-1", "sess-1", null)).getStatusCode());
		assertEquals(HttpStatus.ACCEPTED, post(client, event(campaign, "e2", "CLICK", "cust-1", "sess-1", null)).getStatusCode());
		assertEquals(HttpStatus.ACCEPTED, post(client, event(campaign, "e3", "CLICK", "cust-2", "sess-2", null)).getStatusCode());
		assertEquals(HttpStatus.ACCEPTED, post(client, event(campaign, "e4", "IMPRESSION", "cust-1", "sess-1", null)).getStatusCode());
		assertEquals(HttpStatus.ACCEPTED, post(client, event(campaign, "e5", "IMPRESSION", "cust-1", "sess-1", null)).getStatusCode());
		assertEquals(HttpStatus.ACCEPTED, post(client, event(campaign, "e6", "PRODUCT_VIEW", "cust-1", "sess-1", null)).getStatusCode());

		ResponseEntity<IngestResponse> duplicate = post(client, event(campaign, "e1", "CLICK", "cust-1", "sess-1", null));
		assertEquals(HttpStatus.OK, duplicate.getStatusCode());
		assertEquals("DUPLICATE", duplicate.getBody().status());

		MetricResponse clicks = metric(client, "retailer-1", "/ad/" + campaign + "/clicks");
		assertEquals("CLICKS", clicks.metric());
		assertEquals(2L, clicks.count());
		assertNull(clicks.from());
		assertEquals(1L, metric(client, "retailer-1", "/ad/" + campaign + "/impressions").count());
		assertEquals(0L, metric(client, "retailer-2", "/ad/" + campaign + "/clicks").count());
	}

	@Test
	void clickToBasketCountsACustomerOnceAfterAClickInTheSameSession() {
		RestClient client = client();
		String campaign = UUID.randomUUID().toString();

		post(client, event(campaign, "e1", "ADD_TO_CART", "cust-1", "sess-1", null));
		post(client, event(campaign, "e2", "CLICK", "cust-1", "sess-1", null));
		post(client, event(campaign, "e3", "ADD_TO_CART", "cust-1", "sess-1", null));
		post(client, event(campaign, "e4", "ADD_TO_CART", "cust-1", "sess-1", null));
		post(client, event(campaign, "e5", "CLICK", "cust-2", "sess-2", null));
		post(client, event(campaign, "e6", "ADD_TO_CART", "cust-2", "sess-2", null));
		post(client, event(campaign, "e7", "ADD_TO_CART", "cust-3", "sess-3", null));

		MetricResponse conversions = metric(client, "retailer-1", "/ad/" + campaign + "/clickToBasket");
		assertEquals("CLICK_TO_BASKET", conversions.metric());
		assertEquals(2L, conversions.count());
	}

	@Test
	void datedQueryCountsCustomersInsideTheWindow() {
		RestClient client = client();
		String campaign = UUID.randomUUID().toString();
		Instant inside = Instant.parse("2026-12-05T10:00:00Z");
		Instant outside = Instant.parse("2026-11-01T10:00:00Z");

		post(client, event(campaign, "e1", "CLICK", "cust-1", "sess-1", inside));
		post(client, event(campaign, "e2", "CLICK", "cust-2", "sess-2", outside));
		post(client, event(campaign, "e3", "CLICK", "cust-1", "sess-1", inside));
		post(client, event(campaign, "e4", "ADD_TO_CART", "cust-1", "sess-1", inside));

		String from = "2026-12-01T00:00:00Z";
		String to = "2026-12-12T00:00:00Z";
		MetricResponse clicks = metric(client, "retailer-1", "/ad/" + campaign + "/clicks", from, to);
		assertEquals(1L, clicks.count());
		assertEquals(Instant.parse(from), clicks.from());
		assertEquals(Instant.parse(to), clicks.to());
		assertEquals(1L, metric(client, "retailer-1", "/ad/" + campaign + "/clickToBasket", from, to).count());
		assertEquals(2L, metric(client, "retailer-1", "/ad/" + campaign + "/clicks").count());
	}

	@Test
	void rejectsAPartialDateRange() {
		RestClient client = client();
		ResponseEntity<String> response = client.get()
				.uri("/ad/camp-1/clicks?from=2026-12-01T00:00:00Z")
				.header("X-Tenant-Id", "retailer-1")
				.retrieve()
				.onStatus(status -> status.is4xxClientError(), (request, clientResponse) -> {
				})
				.toEntity(String.class);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
	}

	@Test
	void rejectsEventMissingRequiredFields() {
		RestClient client = client();
		String body = """
				{"tenantId":"retailer-1","campaignId":"camp-1","sessionId":"sess-1","eventType":"CLICK"}
				""";

		ResponseEntity<String> response = client.post()
				.uri("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.retrieve()
				.onStatus(status -> status.is4xxClientError(), (request, clientResponse) -> {
				})
				.toEntity(String.class);

		assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
	}

	private ResponseEntity<IngestResponse> post(RestClient client, String body) {
		return client.post()
				.uri("/events")
				.contentType(MediaType.APPLICATION_JSON)
				.body(body)
				.retrieve()
				.toEntity(IngestResponse.class);
	}

	private MetricResponse metric(RestClient client, String tenantId, String path) {
		return client.get()
				.uri(path)
				.header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
				.header("X-Tenant-Id", tenantId)
				.retrieve()
				.body(MetricResponse.class);
	}

	private MetricResponse metric(RestClient client, String tenantId, String path, String from, String to) {
		return client.get()
				.uri(path + "?from=" + from + "&to=" + to)
				.header("X-Tenant-Id", tenantId)
				.retrieve()
				.body(MetricResponse.class);
	}

	private RestClient client() {
		return RestClient.builder().baseUrl("http://localhost:" + port).build();
	}

	private static String event(String campaignId, String eventId, String eventType, String customerId, String sessionId, Instant occurredAt) {
		String when = occurredAt == null ? "" : ",\"occurredAt\":\"" + occurredAt + "\"";
		return """
				{"eventId":"%s","tenantId":"retailer-1","campaignId":"%s","customerId":"%s","sessionId":"%s","eventType":"%s","productId":"sku-1"%s}
				""".formatted(campaignId + "-" + eventId, campaignId, customerId, sessionId, eventType, when);
	}

}
