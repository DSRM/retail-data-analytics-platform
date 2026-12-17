# Real-Time Retail Media Analytics Platform

## 1. Overview

This project presents the architecture and implementation of selected components of a real-time analytics platform for retail media networks.

Retailer websites and mobile applications generate a continuous stream of customer interactions, including advertisement impressions, clicks, product views and add-to-cart events. The platform captures and processes these events to provide retailers and advertisers with meaningful insights into campaign performance.

The proposed architecture supports high event volumes, multiple retailers, real-time and historical analytics, and independent scaling of application components.

The repository includes a working Spring Boot implementation of event ingestion and campaign insights APIs, along with the proposed production architecture.

## 2. Problem Statement and Key Requirements

The objective is to process customer interaction events across multiple retailer platforms and provide accurate, timely campaign performance metrics.

The platform should address the following requirements:

- **Event ingestion:** Capture high volumes of customer and advertising events with minimal latency.
- **Stream processing:** Process events in near real time and calculate campaign-level metrics.
- **Stateful processing:** Track customer sessions and correlate clicks with subsequent add-to-cart events.
- **Data storage:** Store raw events for reprocessing and aggregated data for reporting.
- **Insights APIs:** Provide real-time and historical campaign metrics through REST APIs.
- **Scalability:** Handle traffic spikes through horizontal scaling and distributed processing.
- **Multi-tenancy:** Support multiple retailers while maintaining tenant-level data isolation.
- **Reliability:** Handle duplicate events, processing failures and recovery.
- **Observability:** Monitor application health, throughput, latency and infrastructure performance.
- **Cost efficiency:** Balance processing capacity, storage requirements and infrastructure costs.

## 3. Key Architectural Considerations

- **Scalability:** Kafka partitioning, Flink parallelism, load balancing and Kubernetes horizontal pod autoscaling.
- **State management:** Flink keyed state, state expiration and checkpointing for session tracking and event correlation.
- **Reliability:** At-least-once delivery, idempotent processing, retries, dead-letter topics and failure recovery.
- **Data consistency:** Event deduplication, event-time processing, watermarks and reconciliation of real-time and historical metrics.
- **Multi-tenancy:** Tenant-aware partitioning, database queries, cache keys, access controls and resource quotas.
- **High availability:** Multi-AZ deployments, Kafka replication, Redis failover and MySQL replication.
- **Disaster recovery:** Database backups, Flink checkpoints, event replay and defined RPO/RTO objectives.
- **Security:** OAuth 2.0, JWT, AWS IAM, encryption, private subnets, AWS WAF and secure credential management.
- **Observability:** Centralised logging, API latency, Kafka consumer lag, Flink backpressure, error rates and infrastructure monitoring.
- **Data retention:** Configurable retention policies across Kafka, Redis, S3 and Redshift based on access patterns and business requirements.
- **Cost optimisation:** Independent scaling, storage lifecycle policies, resource utilisation monitoring and tenant-level cost tracking.
- **Data accuracy:** Exact distinct counting where required, with approximate counting considered for large-scale analytics.
- **Extensibility:** Support for additional event types, campaign metrics, experimentation and A/B testing without major architectural changes.

## 4. Proposed Architecture

The platform follows an event-driven architecture, with Apache Kafka acting as the central event streaming layer.

### Application Architecture

The application is divided into event ingestion, stream processing, data storage and insights delivery components that can be developed and scaled independently.

![Application Architecture](diagrams/Application-Architectural-diagram.drawio.png)

### Data Flow Architecture

1. Retailer websites and mobile applications capture customer interaction events.
2. Amazon API Gateway forwards incoming requests to the Spring Boot Event Ingestion Service.
3. The ingestion service validates events and publishes accepted events to Amazon MSK (Kafka).
4. Apache Flink performs deduplication, session tracking, event correlation and campaign aggregation.
5. Amazon ElastiCache for Redis stores real-time campaign metrics.
6. Amazon S3 stores raw and processed events for historical analysis and reprocessing.
7. Amazon Redshift supports historical analytics and campaign reporting.
8. Amazon RDS for MySQL maintains tenant information, user data, retailer configurations and campaign metadata.
9. Spring Boot Insights APIs retrieve campaign metrics from Redis and Redshift.
10. Retailer and advertiser dashboards consume the Insights APIs.

![Data Flow Architecture](diagrams/Data-architecture-diagram.drawio.png)

### Deployment Architecture

The proposed deployment uses AWS-managed services and containerised Spring Boot applications running on Amazon EKS across multiple Availability Zones.

Application load balancing, horizontal scaling, network isolation, security controls and failure recovery are considered as part of the deployment design.

Application, data flow and deployment architecture diagrams are maintained separately in the repository.

![Deployment Architecture](diagrams/Deployment-Architectural-diagram.png)

## 5. Technology Stack

| Area | Technology |
|---|---|
| Backend development | Java 21, Spring Boot |
| API development | REST APIs |
| API management | Amazon API Gateway |
| Load balancing | AWS Application Load Balancer |
| Event streaming | Apache Kafka (Amazon MSK) |
| Stream processing | Apache Flink |
| Transactional database | Amazon RDS for MySQL |
| Real-time metrics | Amazon ElastiCache for Redis |
| Raw and processed event storage | Amazon S3 |
| Historical analytics | Amazon Redshift |
| Containerisation | Docker |
| Container orchestration | Amazon EKS / Kubernetes |
| Monitoring | Amazon CloudWatch, Prometheus, Grafana |
| Security | OAuth 2.0, JWT, AWS IAM, TLS, AWS WAF |
| API documentation | OpenAPI / Swagger |
| Build tool | Maven |

### Technology Selection

- **Kafka:** Durable event streaming with partitioning, replay and independent consumers.
- **Flink:** Low-latency, stateful stream processing and event correlation.
- **Redis:** Fast retrieval of real-time campaign aggregates.
- **S3:** Durable and cost-effective storage for historical events and reprocessing.
- **Redshift:** Analytical queries and historical campaign reporting.
- **MySQL:** Transactional storage for tenant, user and campaign metadata.
- **EKS:** Independent deployment and horizontal scaling of application services.

The current implementation uses Java, Spring Boot, Maven and in-memory storage. The remaining technologies form part of the proposed production architecture.

## 6. Insights APIs

The following APIs provide campaign-level performance metrics:

| Method | Endpoint | Description |
|---|---|---|
| GET | `/ad/{campaignID}/clicks` | Number of unique customers who clicked the advertisement |
| GET | `/ad/{campaignID}/impressions` | Number of unique customers who viewed the advertisement |
| GET | `/ad/{campaignID}/clickToBasket` | Number of unique customers who added a product to their basket after clicking the advertisement |

### Request Parameters

| Parameter | Location | Required | Description |
|---|---|---|---|
| campaignID | Path | Yes | Campaign identifier |
| X-Tenant-Id | Header | Yes | Tenant identifier |
| from | Query | No | Start of the requested time window |
| to | Query | No | End of the requested time window |

### Sample Response

```json
{
  "tenantId": "retailer-1",
  "campaignId": "camp-1",
  "metric": "clicks",
  "count": 125
}
```

### Business Rules

- Each metric counts unique customers rather than individual events.
- Repeated impressions or clicks by the same customer do not increase the respective count.
- Click-to-basket counts customers who add a product to their basket after a qualifying click within the same session.
- Add-to-cart events without a preceding qualifying click are excluded from click-to-basket metrics.
- Both `from` and `to` must be provided for time-windowed queries.
- Time windows use ISO-8601 timestamps, have inclusive boundaries and cannot exceed 90 days.
- Requests without a time window return the available running aggregate.
- All campaign metrics are scoped to the respective tenant.

In production, recent metrics would be retrieved from Redis and historical metrics from Redshift, with appropriate reconciliation to prevent double-counting customers.

Tenant identity would be derived from the authenticated caller rather than relying on a client-supplied header.

## 7. Event Ingestion

The reference implementation provides an endpoint for submitting customer interaction events.

| Method | Endpoint | Description |
|---|---|---|
| POST | `/events` | Submit a customer interaction event |

### Supported Event Types

- `IMPRESSION`
- `CLICK`
- `PRODUCT_VIEW`
- `ADD_TO_CART`

### Sample Event

```json
{
  "eventId": "evt-1",
  "tenantId": "retailer-1",
  "campaignId": "camp-1",
  "customerId": "cust-1",
  "sessionId": "sess-1",
  "eventType": "CLICK",
  "productId": "sku-1",
  "occurredAt": "2026-12-01T10:00:00Z"
}
```

The `occurredAt` field is optional and defaults to the event acceptance time when not provided.

Repeated event IDs within the same tenant are not counted again.

In the proposed production implementation, accepted events would be published to Kafka for asynchronous processing by downstream consumers.

## 8. Application Design and Repository Structure

The Spring Boot application follows a layered structure to separate API handling, business logic and data models.

```text
retail-data-analytics-platform/
├── pom.xml
├── README.md
├── src/
│   ├── main/
│   │   ├── java/com/retailanalytics/platform/
│   │   │   ├── RetailDataAnalyticsPlatformApplication.java
│   │   │   ├── api/
│   │   │   ├── model/
│   │   │   └── service/
│   │   └── resources/
│   │       └── application.properties
│   └── test/
│       └── java/com/retailanalytics/platform/
```

### Application Layers

- **API layer:** Handles HTTP requests, input validation and response construction.
- **Service layer:** Contains event processing, metric calculation and business rules.
- **Model layer:** Defines event structures and API response models.
- **Storage:** Maintains event and campaign metric state in memory.
- **Repository layer:** `MysqlCampaignMetadataRepository`, `RedshiftHistoricalMetricsRepository` and `S3RawEventRepository` read the MySQL, Redshift and S3 settings in `application.properties`. They stay disabled, so the in-memory APIs are unchanged.

### Design Principles

- Separation of concerns and single responsibility.
- Dependency injection and loose coupling.
- Reusable business logic and consistent API contracts.
- Maintainable, extensible and testable code.
- Tenant-aware event processing and metric calculation.

The production implementation would introduce storage interfaces and adapters for Kafka, Redis, Redshift and MySQL without changing the external API contracts.

## 9. Running the Project and Testing

### Prerequisites

- Java 21
- Maven 3.9 or newer

### Start the Application

```bash
mvn spring-boot:run
```

The application runs at `http://localhost:8080`.

No external infrastructure is required to run the current implementation.

### Ingest Sample Events

**Impression:**

```bash
curl -s -X POST http://localhost:8080/events \
  -H 'Content-Type: application/json' \
  -d '{"eventId":"evt-1","tenantId":"retailer-1","campaignId":"camp-1","customerId":"cust-1","sessionId":"sess-1","eventType":"IMPRESSION","productId":"sku-1","occurredAt":"2026-12-01T10:00:00Z"}'
```

**Click:**

```bash
curl -s -X POST http://localhost:8080/events \
  -H 'Content-Type: application/json' \
  -d '{"eventId":"evt-2","tenantId":"retailer-1","campaignId":"camp-1","customerId":"cust-1","sessionId":"sess-1","eventType":"CLICK","productId":"sku-1","occurredAt":"2026-12-01T10:01:00Z"}'
```

**Add to basket:**

```bash
curl -s -X POST http://localhost:8080/events \
  -H 'Content-Type: application/json' \
  -d '{"eventId":"evt-3","tenantId":"retailer-1","campaignId":"camp-1","customerId":"cust-1","sessionId":"sess-1","eventType":"ADD_TO_CART","productId":"sku-1","occurredAt":"2026-12-01T10:02:00Z"}'
```

### Retrieve Campaign Metrics

```bash
curl -s -H 'X-Tenant-Id: retailer-1' \
  http://localhost:8080/ad/camp-1/impressions

curl -s -H 'X-Tenant-Id: retailer-1' \
  http://localhost:8080/ad/camp-1/clicks

curl -s -H 'X-Tenant-Id: retailer-1' \
  http://localhost:8080/ad/camp-1/clickToBasket
```

For the above events, the expected count is 1 for each metric, assuming an initially empty application state.

### Retrieve Time-Windowed Metrics

```bash
curl -s -H 'X-Tenant-Id: retailer-1' \
  'http://localhost:8080/ad/camp-1/clicks?from=2026-12-01T00:00:00Z&to=2026-12-12T00:00:00Z'
```

### Run Tests

```bash
mvn test
```

Key scenarios to validate include:

- Event ingestion and input validation.
- Unique customer impression and click counting.
- Duplicate event handling.
- Click-to-basket attribution.
- Add-to-cart events without preceding clicks.
- Tenant and campaign-level data isolation.
- Time-windowed metric calculation.
- Concurrent event processing.

## 10. Implementation Scope, Limitations and Future Enhancements

The current implementation focuses on demonstrating the API design, business logic and code structure without requiring a distributed infrastructure setup.

### Current Implementation

- Spring Boot event ingestion and campaign insights APIs.
- Unique customer counting for impressions, clicks and click-to-basket metrics.
- Event deduplication and session-based event correlation.
- Tenant-scoped and time-windowed metric calculation.
- In-memory event and metric storage.

### Known Limitations

- Application data is lost when the process stops.
- Kafka, Flink and external database integrations are not implemented.
- Tenant identification through request headers is intended for demonstration purposes only.
- Production-grade authentication, authorization and distributed failure recovery are not included.
- Production-scale throughput, latency and availability have not been benchmarked.

### Future Enhancements

- Integrate Kafka and Flink for distributed event processing.
- Introduce Redis, Redshift, S3 and MySQL storage integrations.
- Implement production-grade authentication and tenant-level authorization.
- Define configurable attribution windows and product-level matching rules.
- Deploy application services on Amazon EKS with monitoring and autoscaling.
- Introduce performance testing, failure recovery and historical data reconciliation.
- Extend the platform to support A/B testing and additional campaign performance metrics.

### Design Assumptions

Traffic volumes, latency targets, availability objectives, attribution windows and data retention periods are treated as design assumptions and should be validated against actual business requirements.

The objective is to demonstrate a scalable architecture, maintainable code and clear API contracts while keeping the reference implementation focused on the core requirements of the assignment.
