# Clothing Store Microservices

A Spring Boot microservices project for a clothing store with authentication and newsletter services.

## Services

### 1. Eureka Server (Port: 8761)
- Service discovery and registration
- Service health monitoring
- Load balancing support

### 2. API Gateway (Port: 8080)
- Single entry point for all client requests
- Request routing to appropriate microservices
- Load balancing and service discovery integration
- CORS configuration

### 3. Authentication Service (Port: 8081)
- User registration and login
- JWT token-based authentication
- Admin user management
- Role-based access control

### 4. Newsletter Service (Port: 8082)
- Newsletter subscription management
- Automated weekly/monthly newsletter sending
- Admin newsletter creation and management

## Features

### Authentication Service
- **POST** `/api/auth/signup` - User registration
- **POST** `/api/auth/signin` - User login (returns access token + refresh token)
- **POST** `/api/auth/refreshtoken` - Refresh access token using refresh token
- **GET** `/api/auth/users` - Get all users (Admin only)
- **PUT** `/api/auth/users/{id}/promote` - Promote user to admin (Admin only)
- **DELETE** `/api/auth/users/{id}` - Delete user (Admin only)

### Newsletter Service
- **POST** `/api/newsletter/subscribe` - Subscribe to newsletter
- **POST** `/api/newsletter/unsubscribe?email={email}` - Unsubscribe from newsletter
- **GET** `/api/newsletter/admin/subscriptions` - Get all subscriptions (Admin)
- **POST** `/api/newsletter/admin/newsletters` - Create newsletter (Admin)
- **GET** `/api/newsletter/admin/newsletters` - Get all newsletters (Admin)
- **POST** `/api/newsletter/admin/newsletters/{id}/send` - Send newsletter (Admin)

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.6+

### Running the Services

**Start services in this order:**

1. **Start Eureka Server:**
```bash
cd eureka-server && mvn spring-boot:run
```

2. **Start API Gateway:**
```bash
cd api-gateway && mvn spring-boot:run
```

3. **Start Authentication Service:**
```bash
cd auth-service && mvn spring-boot:run
```

4. **Start Newsletter Service:**
```bash
cd newsletter-service && mvn spring-boot:run
```

### Testing the APIs

**All requests now go through API Gateway (Port 8080):**

1. **Register a user:**
```bash
curl -X POST http://localhost:8080/api/auth/signup \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","email":"test@example.com","password":"password123"}'
```

2. **Login:**
```bash
curl -X POST http://localhost:8080/api/auth/signin \
  -H "Content-Type: application/json" \
  -d '{"username":"testuser","password":"password123"}'
```

3. **Subscribe to newsletter:**
```bash
curl -X POST http://localhost:8080/api/newsletter/subscribe \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","name":"Test User","frequency":"MONTHLY"}'
```

## Configuration

### Email Configuration
See "Email Configuration for Newsletter Service" section below for detailed setup.

### JWT Configuration
The authentication service uses JWT with refresh tokens. Update in `application.yml`:
```yaml
app:
  jwtSecret: your-secret-key
  jwtExpirationMs: 86400000      # Access token: 24 hours
  jwtRefreshExpirationMs: 604800000  # Refresh token: 7 days
```

## Security Features

- **JWT Authentication** with access tokens (24 hours) and refresh tokens (7 days)
- **Refresh Token Rotation** - secure token renewal without re-login
- **Role-based authorization** using Spring Security
- **Password encryption** with BCrypt
- **CORS configuration** for frontend integration
- **Method-level security** with @PreAuthorize

## Service Discovery
- **Eureka Dashboard:** http://localhost:8761/
- View all registered services and their health status

## Database
Both services use PostgreSQL database:
- **Database Server:** localhost:5432
- **Auth Database:** auth_db
- **Newsletter Database:** newsletter_db
- **Username:** localhost
- **Password:** admin
- **Auto-create:** Tables are created automatically via Hibernate DDL

## Monitoring
Health endpoints are available:
- **API Gateway:** http://localhost:8080/actuator/health
- **Eureka Server:** http://localhost:8761/actuator/health
- Auth Service: http://localhost:8081/actuator/health
- Newsletter Service: http://localhost:8082/actuator/health

## Scheduled Tasks
Newsletter service automatically sends:
- Weekly newsletters: Every Monday at 9 AM
- Monthly newsletters: First day of each month at 9 AM

## Testing Newsletter Functionality with Postman

### Step 1: Login as Admin to get JWT Token

**POST** `http://localhost:8080/api/auth/signin`
```json
{
  "username": "admin",
  "password": "admin123"
}
```
**Response:** Copy the `token` value from response.

### Step 2: Subscribe Users to Newsletter

**POST** `http://localhost:8080/api/newsletter/subscribe`
```json
{
  "email": "kshitij@example.com",
  "name": "Kshitij",
  "frequency": "WEEKLY"
}
```

**POST** `http://localhost:8080/api/newsletter/subscribe`
```json
{
  "email": "user2@example.com", 
  "name": "Test User",
  "frequency": "MONTHLY"
}
```

### Step 3: Create Newsletter (Admin Only)

**POST** `http://localhost:8080/api/newsletter/admin/newsletters`

**Headers:**
- `Authorization: Bearer YOUR_JWT_TOKEN_HERE`
- `Content-Type: application/json`

**Body:**
```json
{
  "title": "New Winter Collection 2024",
  "content": "Check out our amazing new winter collection with 30% off on all items! Visit our store today."
}
```

### Step 4: Send Newsletter (Admin Only)

**POST** `http://localhost:8080/api/newsletter/admin/newsletters/1/send`

**Headers:**
- `Authorization: Bearer YOUR_JWT_TOKEN_HERE`

### Step 5: View All Subscriptions (Admin Only)

**GET** `http://localhost:8080/api/newsletter/admin/subscriptions`

**Headers:**
- `Authorization: Bearer YOUR_JWT_TOKEN_HERE`

### Step 6: View All Newsletters (Admin Only)

**GET** `http://localhost:8080/api/newsletter/admin/newsletters`

**Headers:**
- `Authorization: Bearer YOUR_JWT_TOKEN_HERE`

## Email Configuration for Newsletter Service

Update `newsletter-service/src/main/resources/application.yml`:
```yaml
spring:
  mail:
    username: your-gmail@gmail.com
    password: your-app-password  # Gmail App Password
```

Or set environment variables:
- `MAIL_USERNAME=your-gmail@gmail.com`
- `MAIL_PASSWORD=your-app-password`

**Note:** For Gmail, you need to:
1. Enable 2-factor authentication
2. Generate an "App Password" 
3. Use the app password (not your regular Gmail password)

The admin user will receive emails when subscribed, and all subscribers get emails when newsletters are sent!