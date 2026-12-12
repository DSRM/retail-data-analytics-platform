package com.retailanalytics.platform.model;

public record IngestResponse(String status, String eventId) {

	public static IngestResponse accepted(String eventId) {
		return new IngestResponse("ACCEPTED", eventId);
	}

	public static IngestResponse duplicate(String eventId) {
		return new IngestResponse("DUPLICATE", eventId);
	}

}
