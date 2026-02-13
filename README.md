# Shipment Routing Service

## Getting Started

### Prerequisites

- Java 25
- Maven 3.6+
- MySQL 8+

### Database Setup (MySQL)

```
CREATE DATABASE shipmentservice;

```
## Configure Database Credentials

```
spring:
datasource:
url: jdbc:mysql://localhost:3306/shipment_routing_db
username: shipment_user
password: password
jpa:
hibernate:
ddl-auto: update
show-sql: true

```

### Running the Application

```bash
mvn spring-boot:run
```

The application will start on `http://localhost:8032`

## API Documentation

Open the application swagger UI

http://localhost:8032/swagger-ui.html


### Create Shipment

**Endpoint**: `POST /api/shipments`

**Request Body**:
```json
{
  "shipmentId": "SHP-001",
  "carrier": "UPS",
  "destination": "New York, NY 10001",
  "origin": "Los Angeles, CA 90001",
  "weight": 5.5,
  "customerName": "John Doe",
  "specialInstructions": "Handle with care"
}
```

**Response** (200 OK):
```json
{
  "shipmentId": "SHP-001",
  "carrier": "UPS",
  "status": "SUCCESS",
  "message": "Shipment processed successfully",
  "trackingNumber": "TRK-A1B2C3D4",
  "transformedContent": "{\"UPSShipment\":{...}}",
  "deliveryChannel": "REST"
}
```

### Get Supported Carriers

**Endpoint**: `GET /api/shipments/carriers`

**Response** (200 OK):
```json
{
  "supportedCarriers": ["UPS", "DHL", "POSTNL"],
  "count": 3
}
```

### Health Check

**Endpoint**: `GET /api/shipments/health`

**Response** (200 OK):
```json
{
  "status": "UP",
  "service": "Shipment Routing Service"
}
```

## Example Requests

### UPS Shipment (REST)

```bash
curl -X POST http://localhost:8080/api/shipments \
  -H "Content-Type: application/json" \
  -d '{
    "shipmentId": "SHP-UPS-001",
    "carrier": "UPS",
    "destination": "123 Main St, New York, NY 10001",
    "origin": "456 Oak Ave, Los Angeles, CA 90001",
    "weight": 5.5,
    "customerName": "John Doe",
    "specialInstructions": "Leave at front door"
  }'
```

### DHL Shipment (REST)

```bash
curl -X POST http://localhost:8080/api/shipments \
  -H "Content-Type: application/json" \
  -d '{
    "shipmentId": "SHP-DHL-001",
    "carrier": "DHL",
    "destination": "789 Pine St, Boston, MA 02101",
    "origin": "321 Elm St, Chicago, IL 60601",
    "weight": 3.2,
    "customerName": "Jane Smith"
  }'
```

### PostNL Shipment (SFTP)

```bash
curl -X POST http://localhost:8080/api/shipments \
  -H "Content-Type: application/json" \
  -d '{
    "shipmentId": "SHP-NL-001",
    "carrier": "POSTNL",
    "destination": "Keizersgracht 123, 1015 CJ Amsterdam",
    "origin": "Coolsingel 40, 3011 AD Rotterdam",
    "weight": 2.0,
    "customerName": "Jan de Vries",
    "specialInstructions": "Ring doorbell twice"
  }'
```
