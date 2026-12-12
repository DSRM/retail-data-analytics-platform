
# Real-Time Retail Data Analytics Platform

## 1. Overview

This project presents the design and a basic implementation of a real-time analytics platform for a retail data.

Retailers today use their websites and mobile applications to display advertisements and promote products to customers. Every interaction, such as viewing an advertisement, clicking on it, viewing a product or adding it to a shopping cart, generates valuable data.

The objective of this platform is to capture these events, process them in near real time and make meaningful campaign performance insights available to retailers and advertisers through APIs.

The platform is designed to support high event volumes, multiple retailers (tenants), independent data consumers and both real-time and historical analytics.

## 2. Problem Statement

The platform needs to handle a continuous flow of customer and advertising events generated across multiple retailer websites.

The key challenge is to process these events reliably and efficiently while providing accurate and timely campaign metrics.

For example, advertisers should be able to understand:

- How many times their advertisements were displayed.
- How many customers clicked on an advertisement.
- How many customers added the advertised product to their basket after clicking the advertisement.
- How campaign performance changes over time.

The solution should also support historical reporting, tenant-level data isolation, scalability and recovery from processing failures.

## 3. Key Requirements

The proposed solution addresses the following requirements:

- **Event ingestion:** Capture high volumes of events such as impressions, clicks, product views and add-to-cart activities.
- **Real-time processing:** Process incoming events with low latency and calculate campaign-level metrics.
- **Event correlation:** Connect related customer activities across a session to identify click-to-basket conversions.
- **Data storage:** Maintain raw events for historical analysis and aggregated data for faster reporting.
- **Insights APIs:** Provide campaign performance metrics through REST APIs.
- **Scalability:** Support traffic spikes through horizontal scaling and distributed processing.
- **Multi-tenancy:** Support multiple retailers while maintaining strict tenant-level data isolation.
- **Reliability:** Handle duplicate events, retries, processing failures and recovery.
- **Observability:** Monitor application health, processing delays, throughput, errors and infrastructure performance.

## 4. Proposed Architecture

The solution follows an event-driven architecture using Apache Kafka as the central event streaming platform.

The high-level data flow is:

1. A JavaScript tracking SDK or retailer application captures customer interactions.
2. Events are sent to the Event Ingestion Service through REST APIs.
3. The ingestion service validates incoming events and publishes them to Amazon MSK (Kafka).
4. Apache Flink consumes the events and performs validation, deduplication, event correlation and real-time aggregation.
5. Redis maintains frequently accessed campaign metrics for low-latency queries.
6. Raw events are archived in Amazon S3 for historical analysis and reprocessing.
7. Amazon Redshift supports analytical queries on historical and aggregated data.
8. Spring Boot Insights APIs expose campaign metrics to advertisers and retailers.

Amazon RDS MySQL is used for transactional information such as retailer configurations, campaign metadata and tenant-related information.

## 5. Technology Stack

| Area | Technology |
|---|---|
| Backend development | Java 21, Spring Boot |
| Event ingestion | REST APIs |
| Event streaming | Apache Kafka (Amazon MSK) |
| Stream processing | Apache Flink |
| Transactional database | Amazon RDS MySQL |
| Real-time metrics | Amazon ElastiCache for Redis |
| Raw event storage | Amazon S3 |
| Analytical warehouse | Amazon Redshift |
| Containerization | Docker |
| Orchestration | Amazon EKS / Kubernetes |
| Monitoring | Amazon CloudWatch, Prometheus, Grafana |
| Distributed tracing | OpenTelemetry |
| Security | OAuth 2.0, JWT, AWS IAM, TLS |
| API documentation | OpenAPI / Swagger |

## 6. Insights APIs

The platform exposes the following campaign-level APIs:

| Method | Endpoint | Purpose |
|---|---|---|
| GET | `/ad/{campaignID}/clicks` | Customers who clicked the ad |
| GET | `/ad/{campaignID}/impressions` | Customers who viewed the ad |
| GET | `/ad/{campaignID}/clickToBasket` | Customers who added a product after clicking the ad |

All three return the same shape: `tenantId`, `campaignId`, `metric`, `count`, and, when a window was requested, `from` and `to`.

Leave `from` and `to` off to read the running aggregate. Pass both as ISO-8601 timestamps, for example `2026-12-01T00:00:00Z`, to count only what falls in that window. The window can be at most 90 days, and both ends are inclusive.

Each endpoint counts customers, not raw events. A second click or impression from the same customer does not increase the count. Click-to-basket counts a customer once, and only when an add-to-cart arrives after a click in the same session. A basket with no earlier click is ignored.

The sample reads the retailer from `X-Tenant-Id`. A deployed API should take that from the authenticated caller, not from a header the client can set.

## 7. Key Design Considerations

The architecture considers the following aspects:

- **Scalability:** Distributed event processing, Kafka partitioning and Kubernetes horizontal pod autoscaling.
- **Reliability:** At-least-once event delivery, idempotent processing, retries and dead-letter queues.
- **Data consistency:** Handling duplicate and late-arriving events and reconciling real-time aggregates with historical analytics.
- **Multi-tenancy:** Tenant-aware event processing, access controls and data isolation.
- **Security:** Authentication, authorization, encryption and secure management of application credentials.
- **Observability:** Centralized logging, metrics, distributed tracing and alerting.
- **Cost optimization:** Separating real-time query workloads from long-term storage and historical analytics.

## 8. Repository Structure

The runnable application uses the standard Maven layout:

```
retail-data-analytics-platform/
├── pom.xml
├── src/main/java/com/retailanalytics/platform/
│   ├── RetailDataAnalyticsPlatformApplication.java
│   ├── api/
│   ├── model/
│   └── service/
├── src/main/resources/application.properties
└── src/test/java/com/retailanalytics/platform/
```

Further design material can sit alongside the application:

- `docs/` – Architecture, detailed design, technology decisions and technical documentation.
- `diagrams/` – High-level architecture, event flow and deployment diagrams.
- `infrastructure/` – Docker, Kafka and Kubernetes configuration.
- `sample-data/` – Sample event payloads and API responses.

## 9. Scope and Implementation Approach

This repository contains the proposed solution architecture along with a working basic implementation of selected components.

The initial implementation focuses on event ingestion and campaign insights APIs. Kafka integration, stream-processing logic and infrastructure components will be developed incrementally to demonstrate the core concepts.

The architecture also documents production considerations such as high availability, large-scale deployment, monitoring, security, disaster recovery and multi-tenant isolation.

The objective is to demonstrate the complete solution design while keeping the implementation focused on the most important business and technical requirements.

## 10. Running the Project

Prerequisites: Java 21 and Maven 3.9 or newer.

```bash
mvn spring-boot:run
```

The application listens on http://localhost:8080. This slice stores campaign counters in memory, so they reset when the process stops. Kafka, Flink, Redis and the warehouse described above are not required to start it.

### Ingest an event

```bash
curl -s -X POST http://localhost:8080/events \
  -H 'Content-Type: application/json' \
  -d '{"eventId":"evt-1","tenantId":"retailer-1","campaignId":"camp-1","customerId":"cust-1","sessionId":"sess-1","eventType":"CLICK","productId":"sku-1"}'
```

`eventType` is one of `IMPRESSION`, `CLICK`, `PRODUCT_VIEW` or `ADD_TO_CART`. Optional `occurredAt` is an ISO-8601 timestamp. When it is missing, the server uses the time it accepted the event. A repeated `eventId` for the same tenant is not counted again.

### Read campaign metrics

```bash
curl -s -H 'X-Tenant-Id: retailer-1' http://localhost:8080/ad/camp-1/clicks
curl -s -H 'X-Tenant-Id: retailer-1' http://localhost:8080/ad/camp-1/impressions
curl -s -H 'X-Tenant-Id: retailer-1' http://localhost:8080/ad/camp-1/clickToBasket
```

A windowed click count:

```bash
curl -s -H 'X-Tenant-Id: retailer-1' \
  'http://localhost:8080/ad/camp-1/clicks?from=2026-12-01T00:00:00Z&to=2026-12-12T00:00:00Z'
```

### Tests

```bash
mvn test
```

---

**Note:** Traffic volumes, latency targets, availability objectives and retention periods will be finalized as design assumptions and documented separately. They are not treated as fixed requirements unless specified by the business.
