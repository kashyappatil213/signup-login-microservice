# Signup & Login Microservice

A Spring Boot microservice that provides secure customer registration and authentication using email-based OTP verification and JSON Web Tokens (JWT).

## Features

- **OTP-Based User Registration**: Secure registration process requiring users to verify their email address via a one-time password (OTP) sent through email.
- **Passwordless OTP Login**: A secure authentication method where users request a login OTP via email and submit it to authenticate.
- **JWT Authorization**: Returns a signed JSON Web Token (JWT) upon successful login validation to authenticate subsequent API requests.
- **Role-Based Security**: Utilizes Spring Security for endpoint authorization.
- **Transactional Emails**: Integrates Spring Mail (JavaMailSender) using SMTP configuration to dispatch OTP messages.
- **Database Persistence**: Leverages Spring Data JPA and PostgreSQL to manage users and OTP states securely.
- **Input Validation**: Uses Jakarta validation constraints on DTO payloads.
- **Global Exception Handling**: Features custom exceptions and structured JSON responses for API error states.

---

## Tech Stack

- **Java**: 17
- **Framework**: Spring Boot 3.5.13 (Web, Security, Data JPA, Validation, Mail)
- **Database**: PostgreSQL
- **Security**: JWT (JJWT 0.12.6), Spring Security (BCrypt)
- **Utility**: Lombok
- **Build Tool**: Maven

---

## Project Structure

```
src/main/java/com/bank/authservice/
├── config/                  # Security settings & filter configuration
│   ├── JwtAuthenticationFilter.java
│   └── SecurityConfig.java
├── controller/              # REST controllers
│   ├── AuthController.java
│   └── TestController.java
├── dto/                     # Data Transfer Objects
│   ├── ApiResponse.java
│   ├── AuthResponse.java
│   ├── RegisterRequest.java
│   ├── SendOtpRequest.java
│   └── VerifyOtpRequest.java
├── entity/                  # Database entity models
│   ├── Otp.java
│   └── User.java
├── enums/                   # Enumerations
│   ├── OtpPurpose.java
│   └── RoleType.java
├── exception/               # Custom exceptions & global handler
│   ├── GlobalExceptionHandler.java
│   ├── InvalidOtpException.java
│   ├── ResourceNotFoundException.java
│   └── UserAlreadyExistsException.java
├── repository/              # Spring Data JPA repositories
│   ├── OtpRepository.java
│   └── UserRepository.java
├── security/                # JWT utilities and User Details implementations
│   ├── CustomUserDetails.java
│   ├── CustomUserDetailsService.java
│   └── JwtService.java
├── service/                 # Core business logic services
│   ├── AuthService.java
│   ├── EmailService.java
│   └── OtpService.java
└── util/                    # Helper utility classes
    └── OtpGenerator.java
```

---

## Configuration

Before running the application, configure your credentials in `src/main/resources/application.properties`:

```properties
# Server Configuration
server.port=8080

# PostgreSQL Configuration
spring.datasource.url=jdbc:postgresql://localhost:5432/bank_auth_db
spring.datasource.username=YOUR_DB_USERNAME
spring.datasource.password=YOUR_DB_PASSWORD
spring.datasource.driver-class-name=org.postgresql.Driver

# JPA / Hibernate settings
spring.jpa.hibernate.ddl-auto=update
spring.jpa.show-sql=true
spring.jpa.properties.hibernate.format_sql=true
spring.jpa.database-platform=org.hibernate.dialect.PostgreSQLDialect

# JWT Configuration
app.jwt.secret=YOUR_JWT_SECRET_KEY_MUST_BE_MIN_256_BITS_LONG
app.jwt.expiration=86400000

# SMTP Mail Configuration
spring.mail.host=smtp.gmail.com
spring.mail.port=587
spring.mail.username=YOUR_SMTP_EMAIL@gmail.com
spring.mail.password=YOUR_SMTP_APP_PASSWORD
spring.mail.properties.mail.smtp.auth=true
spring.mail.properties.mail.smtp.starttls.enable=true
```

---

## API Endpoints

All auth-related endpoints are under `/auth` and do not require prior authorization.

### 1. Register User
Initiates user registration and sends a verification OTP to the user's email.
- **URL**: `POST /auth/register`
- **Payload**:
```json
{
  "fullName": "John Doe",
  "email": "johndoe@example.com",
  "customerId": "CUST12345"
}
```
- **Response**:
```json
{
  "message": "User registered successfully. OTP sent to email."
}
```

### 2. Verify Registration OTP
Verifies the user's email address using the registration OTP.
- **URL**: `POST /auth/verify-registration-otp`
- **Payload**:
```json
{
  "email": "johndoe@example.com",
  "otp": "123456"
}
```
- **Response**:
```json
{
  "message": "Email verified successfully"
}
```

### 3. Send Login OTP
Generates and mails a new OTP for logging in.
- **URL**: `POST /auth/send-otp`
- **Payload**:
```json
{
  "email": "johndoe@example.com"
}
```
- **Response**:
```json
{
  "message": "OTP sent successfully to email"
}
```

### 4. Verify Login OTP (Login)
Validates the login OTP and returns a JWT bearer token.
- **URL**: `POST /auth/verify-otp`
- **Payload**:
```json
{
  "email": "johndoe@example.com",
  "otp": "123456"
}
```
- **Response**:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "tokenType": "Bearer",
  "email": "johndoe@example.com",
  "role": "CUSTOMER"
}
```

### 5. Secure Endpoint (Test)
A test dashboard endpoint that requires a valid JWT token in the `Authorization` header.
- **URL**: `GET /customer/dashboard`
- **Headers**: `Authorization: Bearer <your_jwt_token>`
- **Response**:
```
Welcome customer: johndoe@example.com
```

---

## Getting Started

1. **Clone the repository**:
   ```bash
   git clone https://github.com/kashyappatil213/signup-login-microservice.git
   cd signup-login-microservice
   ```
2. **Setup Database**:
   - Create a PostgreSQL database named `bank_auth_db`.
3. **Configure Environment**:
   - Populate database and SMTP email configurations in `application.properties`.
4. **Build and Run**:
   - Compile and build using Maven:
     ```bash
     ./mvnw clean install
     ```
   - Start the service:
     ```bash
     ./mvnw spring-boot:run
     ```
