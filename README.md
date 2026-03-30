# ConciAIrge - AI-Powered Apartment Rental Platform

> A comprehensive Spring Boot backend application for apartment rentals with AI-powered features, payment processing, and booking management.

[![Java](https://img.shields.io/badge/Java-21-orange.svg)](https://www.oracle.com/java/)
[![Spring Boot](https://img.shields.io/badge/Spring%20Boot-3.2.3-brightgreen.svg)](https://spring.io/projects/spring-boot)
[![License](https://img.shields.io/badge/License-MIT-blue.svg)](LICENSE)

## 🚀 Features

### ✅ Implemented (5/9 Modules Complete)

#### 1. Authentication & Authorization
- JWT-based stateless authentication
- OAuth2 Google login integration
- Email verification with token expiry
- Refresh token rotation
- Role-based access control (Admin, Property Owner, Renter)
- Password encryption with BCrypt

#### 2. User Management
- Complete profile management
- Profile completion tracking
- Phone number and address validation
- Profile photo support

#### 3. Apartment Listings
- Create, update, delete apartment listings
- Multi-image support with ordering
- Advanced search with filters (price, bedrooms, amenities, location)
- Alert system for apartments
- View count tracking
- Status management

#### 4. Booking System
- Complete booking lifecycle (PENDING → APPROVED → PAID → IN_PROGRESS → COMPLETED)
- Date overlap validation
- Booking prolongation support
- Owner approval/rejection workflow
- Automated reminders and expirations
- Cancellation support

#### 5. Payment Processing
- PayPal integration (sandbox & production)
- Automatic retry logic (3 attempts with exponential backoff)
- Refund support
- Payment status tracking
- Webhook handling

### ⏳ Pending Modules
- AI Module (OpenAI integration, weather/location data)
- Notification System (Email templates, RabbitMQ)
- Web Scraper (StreetEasy integration)
- Admin Dashboard

## 🛠️ Technology Stack

### Core
- **Java 21** - Latest LTS version
- **Spring Boot 3.2.3** - Application framework
- **PostgreSQL 15** - Primary database
- **Maven** - Dependency management

### Spring Ecosystem
- Spring Data JPA - Database operations
- Spring Security - Authentication & authorization
- Spring OAuth2 Client - Google login
- Spring AMQP - RabbitMQ messaging
- Spring Cache - Caffeine caching
- Spring Actuator - Monitoring

### Libraries
- **JJWT 0.12.5** - JWT implementation
- **MapStruct 1.5.5** - Object mapping
- **Liquibase** - Database migrations
- **PayPal SDK 2.28.0** - Payment processing
- **Lombok** - Boilerplate reduction
- **Springdoc OpenAPI 2.3.0** - API documentation

### DevOps
- **Docker** - Containerization
- **Docker Compose** - Multi-container orchestration
- **Testcontainers** - Integration testing

## 📋 Prerequisites

- Java 21 or higher
- Maven 3.9+
- Docker & Docker Compose
- PostgreSQL 15 (or use Docker)
- RabbitMQ 3.12 (or use Docker)

## 🚀 Quick Start

### 1. Clone Repository
```bash
git clone <repository-url>
cd ConciAIrge
```

### 2. Set Environment Variables
Create `.env` file in project root:
```env
# Database
DB_USERNAME=postgres
DB_PASSWORD=your_password

# JWT
JWT_SECRET=your_base64_secret_min_256_bits
JWT_EXPIRATION=86400000
JWT_REFRESH_EXPIRATION=604800000

# OAuth2
OAUTH2_GOOGLE_CLIENT_ID=your_google_client_id
OAUTH2_GOOGLE_CLIENT_SECRET=your_google_secret

# PayPal
PAYPAL_CLIENT_ID=your_paypal_client_id
PAYPAL_CLIENT_SECRET=your_paypal_secret
PAYPAL_MODE=sandbox

# Email
MAIL_HOST=smtp.gmail.com
MAIL_PORT=587
MAIL_USERNAME=your_email
MAIL_PASSWORD=your_app_password

# Application
APP_BASE_URL=http://localhost:8080
FRONTEND_URL=http://localhost:3000
```

### 3. Start Dependencies with Docker
```bash
docker-compose up -d postgres rabbitmq
```

### 4. Build Application
```bash
mvn clean install
```

### 5. Run Application
```bash
mvn spring-boot:run
```

Application will start on `http://localhost:8080`

### 6. Access Swagger UI
Open browser: `http://localhost:8080/swagger-ui.html`

## 📁 Project Structure

```
src/main/java/com/example/concairge/
├── auth/                   # Authentication & JWT
│   ├── dto/
│   ├── entity/
│   ├── repository/
│   ├── security/
│   ├── service/
│   ├── controller/
│   └── mapper/
├── user/                   # User profiles
│   ├── entity/
│   ├── repository/
│   ├── dto/
│   ├── service/
│   ├── controller/
│   └── mapper/
├── apartment/              # Apartment listings
│   ├── entity/
│   ├── repository/
│   ├── dto/
│   ├── service/
│   ├── controller/
│   └── mapper/
├── booking/                # Booking management
│   ├── entity/
│   ├── repository/
│   ├── dto/
│   ├── service/
│   ├── scheduler/
│   ├── controller/
│   └── mapper/
├── payment/                # Payment processing
│   ├── entity/
│   ├── repository/
│   ├── dto/
│   ├── paypal/
│   ├── service/
│   ├── scheduler/
│   ├── controller/
│   └── mapper/
└── common/                 # Shared utilities
    ├── api/
    ├── audit/
    ├── config/
    ├── constants/
    ├── exception/
    └── util/
```

## 🔑 API Endpoints

### Authentication
```
POST   /api/v1/auth/register           - Register new user
POST   /api/v1/auth/login              - Login with credentials
POST   /api/v1/auth/refresh            - Refresh access token
POST   /api/v1/auth/logout             - Logout user
GET    /api/v1/auth/verify-email       - Verify email with token
```

### User Profile
```
GET    /api/v1/users/me                - Get my profile
PUT    /api/v1/users/me                - Update my profile
DELETE /api/v1/users/me                - Delete my profile
GET    /api/v1/users/{id}              - Get user summary
```

### Apartments
```
POST   /api/v1/apartments              - Create apartment (Owner)
PUT    /api/v1/apartments/{id}         - Update apartment (Owner)
DELETE /api/v1/apartments/{id}         - Delete apartment (Owner)
GET    /api/v1/apartments/{id}         - Get apartment details
GET    /api/v1/apartments              - List all apartments
GET    /api/v1/apartments/my           - My listings (Owner)
POST   /api/v1/apartments/search       - Search with filters
PATCH  /api/v1/apartments/{id}/status  - Update status (Owner)
```

### Bookings
```
POST   /api/v1/bookings                - Create booking (Renter)
GET    /api/v1/bookings/{id}           - Get booking details
GET    /api/v1/bookings/my/renter      - My bookings as renter
GET    /api/v1/bookings/my/owner       - My bookings as owner
POST   /api/v1/bookings/{id}/approve   - Approve booking (Owner)
POST   /api/v1/bookings/{id}/reject    - Reject booking (Owner)
POST   /api/v1/bookings/{id}/prolong   - Prolong booking (Renter)
POST   /api/v1/bookings/{id}/cancel    - Cancel booking (Renter)
```

### Payments
```
POST   /api/v1/payments/create/{bookingId}  - Create payment
GET    /api/v1/payments/success             - PayPal success callback
GET    /api/v1/payments/cancel              - PayPal cancel callback
POST   /api/v1/payments/webhook             - PayPal webhook
GET    /api/v1/payments/{id}/status         - Get payment status
GET    /api/v1/payments/my                  - My payments
POST   /api/v1/payments/{id}/retry          - Retry payment (Admin)
POST   /api/v1/payments/{id}/refund         - Refund payment (Admin)
```

## 🧪 Testing

### Run All Tests
```bash
mvn test
```

### Run Integration Tests
```bash
mvn verify -P integration-tests
```

### Test Coverage
```bash
mvn jacoco:report
```

## 📊 Monitoring

### Actuator Endpoints
- Health: `http://localhost:8080/actuator/health`
- Metrics: `http://localhost:8080/actuator/metrics`
- Info: `http://localhost:8080/actuator/info`

## 🐳 Docker Deployment

### Build Docker Image
```bash
docker build -t concairge:latest .
```

### Run with Docker Compose
```bash
docker-compose up
```

Services:
- Application: `http://localhost:8080`
- PostgreSQL: `localhost:5432`
- RabbitMQ Management: `http://localhost:15672`

## 📈 Database Schema

### Main Tables
- `users` - User accounts
- `user_profiles` - User profile information
- `refresh_tokens` - JWT refresh tokens
- `email_verification_tokens` - Email verification
- `apartments` - Apartment listings
- `apartment_images` - Apartment photos
- `apartment_alerts` - Apartment alerts
- `bookings` - Booking records
- `payments` - Payment transactions
- `audit_logs` - System audit trail

## 🔒 Security

- Stateless JWT authentication
- Password encryption with BCrypt (strength 10)
- OAuth2 integration with Google
- CORS configuration for frontend
- Method-level authorization (@PreAuthorize)
- Input validation on all endpoints
- SQL injection prevention (JPA/Hibernate)
- XSS protection (Spring Security)

## 📝 Documentation

Detailed documentation available in:
- `COMPLETE_FILE_SUMMARY.md` - All created files
- `IMPLEMENTATION_STATUS.md` - Module-by-module status
- `FINAL_DELIVERY_SUMMARY.md` - Complete delivery details

## 🤝 Contributing

1. Fork the repository
2. Create feature branch (`git checkout -b feature/AmazingFeature`)
3. Commit changes (`git commit -m 'Add AmazingFeature'`)
4. Push to branch (`git push origin feature/AmazingFeature`)
5. Open Pull Request

## 📄 License

This project is licensed under the MIT License.

## 👥 Authors

- Development Team - ConciAIrge

## 🙏 Acknowledgments

- Spring Boot team for excellent framework
- PayPal for payment API
- Google for OAuth2 services
- OpenAI for AI capabilities

---

**Status:** 🟡 In Development (55% Complete - 5/9 modules)
**Version:** 1.0.0-SNAPSHOT
**Last Updated:** January 2025
