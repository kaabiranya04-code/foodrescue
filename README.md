# FoodRescue

**A Distributed Food Donation Management System**

FoodRescue is a distributed application designed to facilitate the donation of surplus food from restaurants to charitable associations. It helps manage food batches, coordinate donations, match available food with suitable associations, and track the social and environmental impact of completed donations.

The project was developed as part of the **SOA and Web Services** course.

---

## 1. Project Architecture

FoodRescue follows a microservices architecture composed of three business services and one API Gateway.

### Main components

| Component | Responsibility | Port |
|---|---|---:|
| API Gateway | Routes client requests to backend services | 8000 |
| Food Donation Service | Manages restaurants, food batches, donations and impact | 8081 |
| Distribution Matching Service | Finds suitable associations for donations | 8082 |
| Charity Partner Service | Validates associations and manages donation registration and receipts | 8083 |
| Donation Database | Stores donation-related data | Internal |
| Matching Database | Stores matching-related data | Internal |
| Charity Database | Stores association-related data | Internal |

Each business microservice has its own PostgreSQL database.

### Architecture diagram

```text
              React Frontend
                    |
                    v
             API Gateway
                :8000
                    |
                    v
          Food Donation Service
                :8081
             /           \
            /             \
        gRPC               SOAP
         /                   \
        v                     v
Distribution Matching    Charity Partner
     Service                Service
       :8082                  :8083
        |                      |
        v                      v
   Matching DB             Charity DB

          Food Donation DB
                 |
                 v
           PostgreSQL
```

---

## 2. Technologies Used

**Backend**
- Java 17
- Spring Boot 3.3.13
- Spring Web
- Spring Data JPA
- Spring Cloud Gateway
- gRPC
- SOAP Web Services
- PostgreSQL
- Resilience4j

**Frontend**
- React
- JavaScript
- Vite
- CSS

**DevOps and Tools**
- Docker
- Docker Compose
- Maven
- Git and GitHub
- Swagger / OpenAPI

---

## 3. Communication Between Services

FoodRescue uses three communication approaches.

### REST

REST is used for communication between the frontend and the backend through the API Gateway.

The API follows versioned URLs under:

`/api/v1/`

### gRPC

The Food Donation Service communicates with the Distribution Matching Service using gRPC.

The contract is defined in:

`distribution-matching-service/src/main/proto/matching.proto`

The contract contains:
- `FindBestMatch`: Unary RPC used to find the best association.
- `StreamMatchingUpdates`: Server-streaming RPC used to send matching progress updates.

The gRPC client uses a configurable deadline.

### SOAP

The Food Donation Service communicates with the Charity Partner Service using SOAP.

The contract-first schema is located at:

`charity-partner-service/src/main/resources/xsd/charity.xsd`

The service exposes operations for:
- Verifying a charity.
- Registering a donation.
- Issuing a receipt.

WSDL:

`http://localhost:8083/ws/charity.wsdl`

---

## 4. Main Functionalities

### Restaurant management
- Retrieve restaurant information.
- Create and manage food batches.
- View available food batches.
- Create donations from available batches.
- View donation history.

### Association management
- View donations assigned to an association.
- Consult donation details.
- Track donation status.
- View completed donation receipts.

### Donation matching
The matching service evaluates potential associations using criteria such as:
- Food type compatibility.
- Geographic region.
- Available capacity.
- Donation urgency.

A matching score is calculated to select a suitable candidate.

The Charity Partner Service then performs the final charity approval and donation validation.

### Impact tracking

The system provides impact indicators, including:
- Total kilograms of food saved.
- Number of completed donations.
- Estimated meals served.
- Estimated CO₂ emissions avoided.

The default estimation coefficients are configurable in the backend.

---

## 5. Donation Lifecycle

A donation follows this general process:

1. A restaurant creates a food batch.
2. The restaurant submits a donation request.
3. The Food Donation Service checks the batch availability and reserves it.
4. The Matching Service searches for a suitable association through gRPC.
5. The Charity Partner Service validates the selected association through SOAP.
6. If validation succeeds, the donation is marked `COMPLETED` and a receipt is issued.
7. If validation fails or no suitable association is found, the donation is marked `FAILED`.
8. If the charity service is temporarily unavailable, the donation can remain `PENDING_VALIDATION` for later revalidation.

### Donation statuses

| Status | Meaning |
|---|---|
| COMPLETED | Donation successfully validated and registered |
| PENDING_VALIDATION | Waiting for charity validation |
| FAILED | Donation could not be completed |

---

## 6. Project Structure

```text
foodrescue/
│
├── api-gateway/
│   ├── Dockerfile
│   └── src/
│
├── food-donation-service/
│   ├── Dockerfile
│   ├── src/
│   │   ├── main/
│   │   │   ├── java/
│   │   │   └── proto/
│   │   └── test/
│
├── distribution-matching-service/
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   └── proto/
│       └── test/
│
├── charity-partner-service/
│   ├── Dockerfile
│   └── src/
│       ├── main/
│       │   ├── java/
│       │   └── resources/
│       │       └── xsd/
│       └── test/
│
├── frontend/
│   └── src/
│
├── docker-compose.yml
├── .env.example
├── .gitignore
└── README.md
```

---

## 7. Prerequisites

Before running the project, install:

- Docker Desktop
- Docker Compose
- Node.js and npm
- Git

Java and Maven are required if you want to run or build the backend services outside Docker.

---

## 8. Configuration

The project uses environment variables for database configuration.

Create a local `.env` file from the example:

**Windows CMD:**

```cmd
copy .env.example .env
```

Edit `.env` and configure the PostgreSQL credentials.

Example:

```env
POSTGRES_USER=foodrescue
POSTGRES_PASSWORD=change_me
```

Do not commit the real `.env` file to GitHub. It is excluded through `.gitignore`.

---

## 9. Running the Backend with Docker

Open a terminal in the project root directory.

Build and start all services:

```bash
docker compose up --build -d
```

Check the running containers:

```bash
docker compose ps
```

View logs:

```bash
docker compose logs -f
```

Stop the services:

```bash
docker compose down
```

To stop the services without deleting persistent database volumes, use the command above.

**Important:** Do not use `docker compose down -v` unless you intentionally want to delete the database volumes and their stored data.

---

## 10. Running the Frontend

Open another terminal:

```cmd
cd frontend
```

Install dependencies:

```cmd
npm install
```

Start the development server:

```cmd
npm run dev
```

Open the frontend in your browser:

`http://localhost:5173/`

The frontend communicates with the backend through the API Gateway.

---

## 11. API Endpoints

The REST API is accessible through the API Gateway at:

`http://localhost:8000`

### Restaurants

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/restaurants` | Retrieve restaurants |
| POST | `/api/v1/restaurants` | Create a restaurant |
| GET | `/api/v1/restaurants/{id}` | Retrieve a restaurant by ID |

### Food batches

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/food-batches` | Retrieve food batches |
| POST | `/api/v1/food-batches` | Create a food batch |
| GET | `/api/v1/food-batches/{id}` | Retrieve a food batch by ID |

### Donations

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/donations` | Retrieve donations |
| POST | `/api/v1/donations` | Create a donation |
| GET | `/api/v1/donations/{id}` | Retrieve a donation by ID |
| POST | `/api/v1/donations/{id}/revalidate` | Revalidate a pending donation |

### Impact

| Method | Endpoint | Description |
|---|---|---|
| GET | `/api/v1/impact` | Retrieve impact statistics |

### Example donation request

```http
POST /api/v1/donations
Content-Type: application/json
```

```json
{
  "batchId": "YOUR_BATCH_ID"
}
```

Replace `YOUR_BATCH_ID` with the ID of an existing available food batch.

---

## 12. API Documentation and Health Checks

**Swagger UI:**

`http://localhost:8081/swagger-ui.html`

**OpenAPI JSON:**

`http://localhost:8081/v3/api-docs`

**API Gateway health:**

`http://localhost:8000/actuator/health`

**SOAP WSDL:**

`http://localhost:8083/ws/charity.wsdl`

---

## 13. Docker and Resilience

The backend services are containerized using multi-stage Dockerfiles.

Docker Compose provides:
- A dedicated network named `foodrescue-net`.
- Separate PostgreSQL databases.
- Persistent database volumes.
- Health checks for services and databases.
- Startup dependencies based on service health.
- Internal service communication using Docker DNS.

Resilience mechanisms include configured timeouts and a circuit breaker for external service communication.

---

## 14. Testing

The project contains test sources for the backend services.

Tests can be executed from the individual Maven service directories using:

```bash
mvn test
```

The Docker image build configuration skips test execution during image packaging, so running the Maven test command separately is recommended when validating the test suite.

---

## 15. Current Limitations and Future Improvements

Possible future improvements include:

- Implementing secure authentication and authorization using JWT or OAuth2.
- Replacing the demonstration login flow with a complete account-management system.
- Adding automated integration testing with Testcontainers.
- Adding distributed tracing and centralized monitoring.
- Introducing message-based communication using Kafka or RabbitMQ.
- Deploying the application to a cloud or Kubernetes environment.

---

## 16. Conclusion

FoodRescue demonstrates the integration of multiple service-oriented communication technologies within a distributed application.

By combining REST, gRPC and SOAP, the project illustrates how independent microservices can collaborate to manage food donations, match restaurants with charitable associations, validate donations and measure their impact.

The use of Docker Compose, PostgreSQL and resilience mechanisms provides a foundation for a modular and extensible distributed system.

**Repository:** https://github.com/kaabiranya04-code/foodrescue