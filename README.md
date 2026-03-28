# Fintech Backend API

A secure backend system simulating user onboarding and transaction flow for a fintech application.

## Features

-  User Registration with OTP Verification
-  JWT-based Authentication
-  Money Transfer between Users
-  Transaction History
-  Account Auto-creation (Balance: 1000)
-  Global Exception Handling
-  Input Validation
-  Docker Support

##  Technology Stack

| Technology  | Version                 |
|-------------|-------------------------|
| Java        | 17                      |
| Spring Boot | 3.1.5                   |
| Database    | PostgreSQL 18           |
| Security    | JWT + Spring Security   |
| Build Tool  | Maven                   |
| Container   | Docker & Docker Compose |


## Quick Start

### Option 1: Run with Docker (Recommended)

```bash
# Clone repository
git clone <your-repo-url>
cd fintech-app

# Build JAR file
mvn clean package -DskipTests

# Start all services
docker compose up --build -d

# Stop services
docker compose down
``` 

## Access Swagger UI
http://localhost:8080/swagger-ui.html

### Option 2: Run Locally
Start PostgreSQL (ensure it's running on port 5432)
 Update application.properties with your DB credentials

## Build and run
```bash
mvn clean install

mvn spring-boot:run
```

## Access Swagger UI
http://localhost:8080/swagger-ui.html

# API Documentation
##Swagger UI
- http://localhost:8080/swagger-ui.html
- http://localhost:8080/swagger-ui/index.html
### OpenAPI Specification
- http://localhost:8080/api-docs
- http://localhost:8080/v3/api-docs
# API Endpoints
## Authentication
- Register User
    ```bash
   postman request POST 'http://localhost:8080/api/register' \
  --header 'Content-Type: application/json' \
  --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
  --body '{
    "name": "Akas Doe",
    "email": "Akas@example.com",
    "mobile": "9876543211",
    "password": "password123"
  }'
  ```
- Verify OTP
  ```bash
  postman request POST 'http://localhost:8080/api/verify-otp' \
  --header 'Content-Type: application/json' \
  --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
  --body '{
    "mobile": "9876542211",
    "otp": "350793"
  }'```
- Login
    ```bash
    - postman request POST 'http://localhost:8080/api/login' \
      --header 'Content-Type: application/json' \
      --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
      --body '{
        
        "identifier": "9876543211",
        "password": "password123"
      }'```

## Transactions
All transaction endpoints require JWT authentication. Add this header to your requests:
```bash
    Authorization: Bearer <your-jwt-token>
```

- Transfer Money
    ```bash
  postman request POST 'http://localhost:8080/api/transfer' \
  --header 'Content-Type: application/json' \
  --header 'Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJha2FzQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY5NzE5LCJ1c2VySWQiOjQsImlhdCI6MTc3NDY4MzMxOX0.0lfSkrU11YPeZOoa6rnSBVIGb9-iJT0u0vj6ltrJwXrKVunXvhvRM90v3CHMM4caDWs0Ci82fuNKReLxYz1lOg' \
  --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
  --body '{
    "receiverId": 3,
    "amount": 200.00
  }' \
  --auth-bearer-token 'eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJha2FzQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY5NzE5LCJ1c2VySWQiOjQsImlhdCI6MTc3NDY4MzMxOX0.0lfSkrU11YPeZOoa6rnSBVIGb9-iJT0u0vj6ltrJwXrKVunXvhvRM90v3CHMM4caDWs0Ci82fuNKReLxYz1lOg' ```
  
- Get Transaction History (Authenticated User)
    ```bash
  postman request 'http://localhost:8080/api/transactions' \
  --header 'Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY3MDI2LCJ1c2VySWQiOjMsImlhdCI6MTc3NDY4MDYyNn0.ZwxlrJX3FuYNn44rwSZTubydSazbsPPnKuNviY3Qwl-rgO9B121iVzNWUHI-KU4gQNnJ6KXc5cff_1RD4XUqEA' \
  --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
  --auth-bearer-token 'eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJqb2huQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY3MDI2LCJ1c2VySWQiOjMsImlhdCI6MTc3NDY4MDYyNn0.ZwxlrJX3FuYNn44rwSZTubydSazbsPPnKuNviY3Qwl-rgO9B121iVzNWUHI-KU4gQNnJ6KXc5cff_1RD4XUqEA'```
- Get Transaction History (Specific User)
    ```bash
  postman request 'http://localhost:8080/api/transactions/4' \
  --header 'Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJha2FzQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY5NzE5LCJ1c2VySWQiOjQsImlhdCI6MTc3NDY4MzMxOX0.0lfSkrU11YPeZOoa6rnSBVIGb9-iJT0u0vj6ltrJwXrKVunXvhvRM90v3CHMM4caDWs0Ci82fuNKReLxYz1lOg' \
  --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
  --auth-bearer-token 'eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJha2FzQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY5NzE5LCJ1c2VySWQiOjQsImlhdCI6MTc3NDY4MzMxOX0.0lfSkrU11YPeZOoa6rnSBVIGb9-iJT0u0vj6ltrJwXrKVunXvhvRM90v3CHMM4caDWs0Ci82fuNKReLxYz1lOg' ```
- Get Account Balance
    ```bash
  postman request 'http://localhost:8080/api/balance' \
  --header 'Authorization: Bearer eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJha2FzQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY5NzE5LCJ1c2VySWQiOjQsImlhdCI6MTc3NDY4MzMxOX0.0lfSkrU11YPeZOoa6rnSBVIGb9-iJT0u0vj6ltrJwXrKVunXvhvRM90v3CHMM4caDWs0Ci82fuNKReLxYz1lOg' \
  --header 'Cookie: JSESSIONID=CF6F7874918C540A522A8A6C800B4E91' \
  --auth-bearer-token 'eyJhbGciOiJIUzUxMiJ9.eyJzdWIiOiJha2FzQGV4YW1wbGUuY29tIiwiZXhwIjoxNzc0NzY5NzE5LCJ1c2VySWQiOjQsImlhdCI6MTc3NDY4MzMxOX0.0lfSkrU11YPeZOoa6rnSBVIGb9-iJT0u0vj6ltrJwXrKVunXvhvRM90v3CHMM4caDWs0Ci82fuNKReLxYz1lOg'```
  
### Error Response Format
All error responses follow a consistent structure:
```json
{
  "status": "ERROR",
  "message": "Descriptive error message",
  "data": null,
  "timestamp": "2026-03-28T10:30:00",
  "statusCode": 400
}
```

###  Success Response Format
```json
{
  "status": "SUCCESS",
  "message": "Transaction history retrieved",
  "data": [
    {
      "id": 1,
      "senderId": 1,
      "receiverId": 2,
      "amount": 200.00,
      "timestamp": "2026-03-28T10:15:00",
      "status": "SUCCESS"
    }
  ],
  "timestamp": "2026-03-28T10:20:00",
  "statusCode": 200
}
```


