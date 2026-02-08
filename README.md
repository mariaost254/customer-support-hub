# Customer Support Hub

A Spring Boot REST API for managing customer support operations with role-based access control.

## Tech Stack

- Java 21
- Spring Boot 3.5.10
- Spring Data JPA
- Spring Security with JWT
- MySQL
- Maven

## Prerequisites

- Java 21
- Maven 3.6+
- Docker

### 1. Start MySQL

```bash
docker-compose up -d
```

### 2. Run the application

```bash
mvn spring-boot:run
```

The API will be available at `http://localhost:8080`

## Default Users

On first startup, the application creates the following test users:

| Role | Username | Password |
|------|----------|----------|
| ADMIN | `admin` | `admin123` |
| AGENT | `agent1` | `agent123` |
| CUSTOMER | `customer1` | `customer123` |

Note: `customer1` is assigned to `agent1`.

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Login with username/password, returns JWT token |

### Users

| Method | Endpoint | Role | Description |
|--------|----------|------|-------------|
| POST | `/api/users/customers` | AGENT | Create a new customer |
| GET | `/api/users/customers` | AGENT | Get all customers under the agent |
| GET | `/api/users/me` | Any | Get own profile |
| PUT | `/api/users/me` | Any | Update own profile |
| GET | `/api/users/agents` | ADMIN | Get all agents |
| GET | `/api/users/agents/{agentId}/customers` | ADMIN | Get customers of a specific agent |
| GET | `/api/users` | ADMIN | Get all users |
| GET | `/api/users/{id}` | ADMIN | Get user by ID |
| PUT | `/api/users/{id}` | ADMIN | Update any user |

### Tickets

| Method | Endpoint | Role           | Description |
|--------|----------|----------------|-------------|
| POST | `/api/tickets` | CUSTOMER, ADMIN | Create a new ticket |
| GET | `/api/tickets/my` | CUSTOMER, ADMIN| Get own tickets |
| GET | `/api/tickets/customers` | AGENT          | Get tickets from own customers |
| GET | `/api/tickets/tickets` | ADMIN          | Get all tickets |

## Usage Example

```bash
# Login
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username": "admin", "password": "admin123"}'

# Use the returned token
curl http://localhost:8080/api/users/me \
  -H "Authorization: Bearer <token>"
```

Attached postman collection -> Customer Support Hub.postman_collection.json