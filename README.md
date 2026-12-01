# MUSTANG OTP Microservice

A Spring Boot & PostgreSQL REST microservice for One-Time Password (OTP) generation, email delivery, and verification, powering password recovery for the **MUSTANG (X-Pert Detailing) Car AutoSpa Booking Management System**.

---

## ✨ Features

- **Secure 6-Digit OTP Generation**: Uses `java.security.SecureRandom` to generate 6-digit numeric OTP codes with configurable expiration (defaults to 5 minutes).
- **Single-Use Verification**: Tracks `verified`, `verifiedAt`, and `expiresAt` timestamps in PostgreSQL via Spring Data JPA so expired or already-used OTPs are rejected.
- **SMTP Email Delivery with Log Fallback**: Sends formatted password-reset emails via `JavaMailSender` (`smtp.gmail.com:587` by default) and safely falls back to server logs if mail credentials are not configured.
- **Heroku-Ready PostgreSQL Configuration**: Custom `DataSourceConfig` automatically parses Heroku's `DATABASE_URL` (`postgres://` or `postgresql://`) with `sslmode=require`, or falls back to standard `SPRING_DATASOURCE_*` settings for local development.

---

## 🛠️ Tech Stack

| Layer | Technologies |
| :--- | :--- |
| **Language & Framework** | Java 21, Spring Boot 3.3.4 (Web, Data JPA, Mail, Validation) |
| **Database** | PostgreSQL (`org.postgresql.Driver`, HikariCP) |
| **Deployment** | Heroku (`Procfile`, `system.properties`) |

---

## 📁 Project Structure

```text
mustang-otp-service/
├── src/main/java/com/mustang/otp/
│   ├── OtpServiceApplication.java          # Spring Boot entry point
│   ├── config/
│   │   └── DataSourceConfig.java           # Dynamic Heroku DATABASE_URL / local PostgreSQL DataSource
│   ├── controller/
│   │   ├── HealthController.java           # GET / service status & endpoint directory
│   │   └── OtpController.java              # POST /api/otp/create, POST /api/otp/verify, GET /api/otp/health
│   ├── dto/                                # CreateOtpRequest, VerifyOtpRequest, OtpResponse
│   ├── entity/
│   │   └── OtpRecord.java                  # JPA entity storing OTP codes & verification state
│   ├── repository/
│   │   └── OtpRepository.java              # Spring Data JPA repository
│   └── service/
│       ├── OtpService.java                 # OTP generation, expiration & verification logic
│       └── EmailService.java               # SMTP dispatch with console/log fallback
├── src/main/resources/
│   └── application.properties              # Port, JPA, PostgreSQL, SMTP & OTP TTL configuration
├── Procfile                                # Heroku web process command
├── system.properties                       # Heroku Java 21 runtime pin
└── pom.xml                                 # Maven build configuration
```

---

## 📡 API Endpoints

### 1. Service Root
`GET /`
Returns service status, timestamp, and available endpoints.

### 2. Health Check
`GET /api/otp/health`
```json
{
  "success": true,
  "message": "MUSTANG OTP Microservice is healthy and running"
}
```

### 3. Create & Send OTP
`POST /api/otp/create` (`Content-Type: application/json`)

**Request:**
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

### 4. Verify OTP
`POST /api/otp/verify` (`Content-Type: application/json`)

**Request:**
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

---

## 🚀 Running Locally

1. **Prerequisites**
   - Java JDK 21
   - Maven 3.9+
   - PostgreSQL running locally (default database: `mustang_otp`)

2. **Environment Variables**
   | Variable | Default | Description |
   | :--- | :--- | :--- |
   | `PORT` | `8081` | HTTP server port |
   | `DATABASE_URL` | *(unset)* | Heroku-style PostgreSQL URI (takes precedence if set) |
   | `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/mustang_otp` | Local JDBC URL |
   | `SPRING_DATASOURCE_USERNAME` | `postgres` | Database username |
   | `SPRING_DATASOURCE_PASSWORD` | `postgres` | Database password |
   | `SPRING_MAIL_HOST` | `smtp.gmail.com` | SMTP host |
   | `SPRING_MAIL_PORT` | `587` | SMTP port |
   | `SPRING_MAIL_USERNAME` | *(empty)* | SMTP sender email (console fallback if blank) |
   | `SPRING_MAIL_PASSWORD` | *(empty)* | SMTP password / app password |

3. **Start the Service**
   ```bash
   mvn spring-boot:run
   ```

4. **Build Runnable JAR**
   ```bash
   mvn clean package
   java -jar target/mustang-otp-service.jar
   ```

---

## 🔗 Related Repository

- Main Web Application: [M-MECH4/Car-Autospa-Booking-Management-System](https://github.com/M-MECH4/Car-Autospa-Booking-Management-System)
