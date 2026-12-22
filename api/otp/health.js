import { jsonResponse, optionsResponse } from "../../lib/supabaseRpc.js";

export async function OPTIONS() {
  return optionsResponse();
}

export async function GET() {
  return jsonResponse({
    success: true,
    message: "MUSTANG OTP Microservice is healthy and running"
  });
}
