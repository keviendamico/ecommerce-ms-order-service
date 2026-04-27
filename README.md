# ecommerce-ms-order-service

REST entry point of the ecommerce event-driven pipeline. Accepts order creation requests, builds an `OrderCreated` Avro event, and publishes it to Kafka. Pure producer — consumes no topics.

## Pipeline

```
order-service
    └──[OrderCreated]──► inventory-service
                              ├──[StockReserved]──► payment-service
                              │                         ├──[PaymentConfirmed]──► notification-service
                              │                         └──[PaymentFailed]──► notification-service
                              └──[StockFailed]──► notification-service
```

## API

| Method | Path | Response | Description |
|--------|------|----------|-------------|
| POST | `/api/v1/orders` | `202 Accepted` | Create a new order |

### Request body

```json
{
  "customerId": "customer-123",
  "items": [
    {
      "productId": "product-456",
      "quantity": 2,
      "unitPrice": 29.99
    }
  ]
}
```

### Response body

```json
{
  "orderId": "550e8400-e29b-41d4-a716-446655440000"
}
```

## Architecture

- **Serialization**: Confluent `KafkaAvroSerializer` + Schema Registry (no JSON serializer)
- **Configuration**: loaded from Spring Cloud Config Server at startup — only bootstrap config lives locally
- **Topic**: `order.created` — 3 partitions, 3 replicas
- **Avro schema**: provided by `ecommerce-ms-shared-events`

## Configuration

`application.yml` contains only the bootstrap minimum:

```yaml
spring:
  application:
    name: order-service
  config:
    import: "configserver:http://localhost:8888"
```

All other properties (Kafka brokers, serializers, Schema Registry URL, topic name) are provided by the Config Server.

## Local development

Requires the following infrastructure (provided by `ecommerce-ms-local-dev`):

| Service | Docker | Host |
|---------|--------|------|
| Kafka | `kafka-1:19092`, `kafka-2:19092`, `kafka-3:19092` | `localhost:9092`, `localhost:9093`, `localhost:9094` |
| Schema Registry | `schema-registry:8081` | `localhost:8082` |
| Config Server | `config-server:8888` | `localhost:8888` |

## Build

```bash
mvn clean package
```

## Related repositories

| Repository | Role |
|---|---|
| `ecommerce-ms-local-dev` | Docker Compose for local infrastructure |
| `ecommerce-ms-config-server` | Centralized Spring Cloud Config Server |
| `ecommerce-ms-shared-events` | Avro schemas — shared library |
| `ecommerce-ms-inventory-service` | Consumes `OrderCreated`, produces `Stock*` events |
| `ecommerce-ms-payment-service` | Consumes `StockReserved`, produces `Payment*` events |
| `ecommerce-ms-notification-service` | Pure consumer — pipeline terminal |