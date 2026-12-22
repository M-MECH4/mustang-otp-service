import { jsonResponse } from "../lib/supabaseRpc.js";

export async function GET() {
  return jsonResponse({
    service: "mustang-otp-service",
    status: "UP",
    platform: "Vercel Functions + Supabase",
    endpoints: [
      "GET /api/otp/health",
      "POST /api/otp/create",
      "POST /api/otp/verify"
    ]
  });
}
