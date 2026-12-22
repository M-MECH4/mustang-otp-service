# MUSTANG OTP Microservice (Vercel + Supabase)

Serverless Node.js OTP microservice powering Forgot Password verification for the **MUSTANG (X-Pert Detailing) Car AutoSpa Booking Management System**.

## Architecture

- **Runtime:** Vercel Functions (Node.js Web API handlers, Singapore `sin1`)
- **Database:** Supabase PostgreSQL (`ap-southeast-1`) with Row Level Security enabled and `SECURITY DEFINER` RPC functions (`create_otp_record`, `verify_otp_record`) protected by a SHA-256 hashed shared secret
- **Email Delivery:** Gmail SMTP via Nodemailer (`smtp.gmail.com:587`)

## API Endpoints

- `GET /` — Service status & endpoint list
- `GET /api/otp/health` — Health check
- `POST /api/otp/create` — Body: `{"userid":"C100","userrole":"customer","email":"user@example.com"}`
- `POST /api/otp/verify` — Body: `{"userid":"C100","userrole":"customer","otpCode":"123456"}`

## Environment Variables

Copy `.env.example` for local reference and set all values in **Vercel Project Settings -> Environment Variables** (never commit secrets):

- `SUPABASE_URL`
- `SUPABASE_PUBLISHABLE_KEY`
- `OTP_RPC_SECRET`
- `MAIL_HOST` (default `smtp.gmail.com`)
- `MAIL_PORT` (default `587`)
- `MAIL_USERNAME`
- `MAIL_PASSWORD`
- `OTP_EXPIRATION_MINUTES` (default `5`)
