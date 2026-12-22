# MUSTANG OTP Microservice

![Java](https://img.shields.io/badge/Java-21-ED8B00?logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring_Boot-3.3.4-6DB33F?logo=springboot&logoColor=white)
![PostgreSQL](https://img.shields.io/badge/PostgreSQL-JPA_%2F_HikariCP-4169E1?logo=postgresql&logoColor=white)
![Heroku](https://img.shields.io/badge/Heroku-Ready-430098?logo=heroku&logoColor=white)

A Spring Boot and PostgreSQL REST microservice that generates, emails, and verifies single-use 6-digit One-Time Passwords (OTPs) for password recovery in the **MUSTANG (X-Pert Detailing) Car AutoSpa Booking Management System**.

## Features

- **6-Digit SecureRandom OTPs:** Generates numeric 6-digit codes via `java.security.SecureRandom` with a configurable TTL (`otp.expiration.minutes`, default `5`).
- **Single-Use Persistence:** Persists each code in PostgreSQL (`otp_records` via Spring Data JPA) with `created_at`, `expires_at`, `verified`, and `verified_at` timestamps so expired or previously redeemed codes are rejected.
- **SMTP Dispatch with Log Fallback:** Sends formatted reset emails via `JavaMailSender` (`smtp.gmail.com:587` by default) and logs codes safely to server output when SMTP credentials are left blank.
- **Heroku & Local DataSource Switching:** `DataSourceConfig` parses Heroku `DATABASE_URL` URIs (`postgres://` or `postgresql://`) with `sslmode=require`, falling back to standard `SPRING_DATASOURCE_*` JDBC properties locally.

## Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Framework** | Java 21, Spring Boot 3.3.4 (Web, Data JPA, Mail, Validation), Maven |
| **Database** | PostgreSQL (`org.postgresql.Driver`, HikariCP, Hibernate `ddl-auto=update`) |
| **Deployment** | Heroku (`Procfile`, `system.properties`) |

## Project Structure

```text
mustang-otp-service/
├── src/main/java/com/mustang/otp/
│   ├── OtpServiceApplication.java          # Spring Boot entry point
│   ├── config/DataSourceConfig.java        # Heroku DATABASE_URL / local PostgreSQL DataSource resolver
│   ├── controller/
│   │   ├── HealthController.java           # GET / service info & endpoint list
│   │   └── OtpController.java              # /api/otp/create, /api/otp/verify, /api/otp/health
│   ├── dto/                                # CreateOtpRequest, VerifyOtpRequest, OtpResponse
│   ├── entity/OtpRecord.java               # JPA entity mapped to otp_records
│   ├── repository/OtpRepository.java       # Lookup latest unverified OTP by user, role & code
│   └── service/
│       ├── OtpService.java                 # Code generation, expiry checks & single-use verification
│       └── EmailService.java               # SMTP dispatch with console fallback
├── src/main/resources/
│   └── application.properties              # Server port, JPA, PostgreSQL, SMTP & OTP TTL defaults
├── src/test/java/com/mustang/otp/
│   └── OtpServiceApplicationTests.java     # Spring Boot test suite
├── Procfile                                # Heroku web process entry
├── system.properties                       # Heroku Java 21 runtime pin
└── pom.xml                                 # Maven build (finalName: mustang-otp-service)
```

## API Reference

All `/api/otp/*` endpoints return JSON shaped as `{ "success": boolean, "message": string }` (`200 OK` on success, `400 Bad Request` for validation/expired/invalid codes, `500 Internal Server Error` on unexpected failures).

### `GET /`
Returns service status, timestamp, and endpoint directory.

### `GET /api/otp/health`
```json
{
  "success": true,
  "message": "MUSTANG OTP Microservice is healthy and running"
}
```

### `POST /api/otp/create`
Generates a 6-digit OTP, stores it in `otp_records`, and sends it to the target email.

**Request (`application/json`):**
```json
{
  "userid": "C101",
  "userrole": "customer",
  "email": "user@example.com"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "OTP sent successfully to user@example.com"
}
```

### `POST /api/otp/verify`
Validates the latest unverified OTP for `(userid, userrole, otpCode)` (case-insensitive on ID and role) and marks it verified.

**Request (`application/json`):**
```json
{
  "userid": "C101",
  "userrole": "customer",
  "otpCode": "123456"
}
```

**Response (`200 OK`):**
```json
{
  "success": true,
  "message": "OTP verified successfully"
}
```

## Environment Variables

| Variable | Default | Description |
| :--- | :--- | :--- |
| `PORT` | `8081` | HTTP server port |
| `DATABASE_URL` | *(unset)* | Heroku PostgreSQL URI (takes precedence over `SPRING_DATASOURCE_URL`) |
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/mustang_otp` | Local PostgreSQL JDBC URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Database username |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Database password |
| `SPRING_MAIL_HOST` | `smtp.gmail.com` | SMTP server host |
| `SPRING_MAIL_PORT` | `587` | SMTP port (STARTTLS enabled) |
| `SPRING_MAIL_USERNAME` | *(empty)* | SMTP sender address (falls back to logs if blank) |
| `SPRING_MAIL_PASSWORD` | *(empty)* | SMTP password or app password |

OTP expiration defaults to `5` minutes via `otp.expiration.minutes` in `application.properties`.

## Getting Started

1. **Prerequisites:** Java JDK 21, Maven 3.9+, and a running PostgreSQL instance with a `mustang_otp` database (or a valid `DATABASE_URL`).
2. **Run locally:**
   ```bash
   mvn spring-boot:run
   ```
3. **Build and run the JAR:**
   ```bash
   mvn clean package
   java -jar target/mustang-otp-service.jar
   ```

## Related Repository

- Main Web Application: [M-MECH4/Car-Autospa-Booking-Management-System](https://github.com/M-MECH4/Car-Autospa-Booking-Management-System)
