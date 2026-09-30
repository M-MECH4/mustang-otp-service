# MUSTANG OTP Microservice

A Spring Boot & PostgreSQL microservice for One-Time Password (OTP) generation and verification, designed for the **MUSTANG Car Autospa Booking Management System**.

## Tech Stack
- **Java 21**
- **Spring Boot 3.3.4**
- **Spring Data JPA & PostgreSQL**
- **Spring Mail** (with console fallback)

## API Endpoints

### 1. Create / Send OTP
- **URL**: `POST /api/otp/create`
- **Headers**: `Content-Type: application/json`
- **Request Body**:
  ```json
  {
    "userid": "C101",
    "userrole": "customer",
    "email": "user@example.com"
  }
  ```
- **Response**:
  ```json
  {
    "success": true,
    "message": "OTP sent successfully to user@example.com"
  }
  ```

### 2. Verify OTP
- **URL**: `POST /api/otp/verify`
- **Headers**: `Content-Type: application/json`
- **Request Body**:
  ```json
  {
    "userid": "C101",
    "userrole": "customer",
    "otpCode": "123456"
  }
  ```
- **Response**:
  ```json
  {
    "success": true,
    "message": "OTP verified successfully"
  }
  ```

### 3. Health Check
- **URL**: `GET /api/otp/health`
- **Response**:
  ```json
  {
    "success": true,
    "message": "MUSTANG OTP Microservice is healthy and running"
  }
  ```

## Heroku Deployment
The project includes:
- `system.properties` (`java.runtime.version=21`)
- `Procfile` (`web: java -Dserver.port=$PORT -jar target/mustang-otp-service.jar`)
- Dynamic PostgreSQL connection supporting Heroku `DATABASE_URL` with SSL mode enabled.
