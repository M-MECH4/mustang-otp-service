import { timingSafeEqual } from "node:crypto";

const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type, X-API-Key"
};

export function jsonResponse(body, status = 200) {
  return new Response(JSON.stringify(body), {
    status,
    headers: {
      "Content-Type": "application/json",
      ...CORS_HEADERS
    }
  });
}

export function optionsResponse() {
  return new Response(null, {
    status: 204,
    headers: CORS_HEADERS
  });
}

export function verifyApiKey(request) {
  const expected = process.env.OTP_API_KEY;
  if (!expected) {
    throw new Error("OTP_API_KEY environment variable is not configured");
  }

  const provided = request.headers.get("x-api-key") || "";
  const a = Buffer.from(provided, "utf8");
  const b = Buffer.from(expected, "utf8");

  if (a.length !== b.length) {
    return false;
  }
  return timingSafeEqual(a, b);
}

export async function callSupabaseRpc(functionName, params) {
  const supabaseUrl = process.env.SUPABASE_URL;
  const supabaseKey = process.env.SUPABASE_PUBLISHABLE_KEY;
  const rpcSecret = process.env.OTP_RPC_SECRET;

  if (!supabaseUrl || !supabaseKey || !rpcSecret) {
    throw new Error("Supabase RPC environment variables are not configured");
  }

  const res = await fetch(`${supabaseUrl.replace(/\/$/, "")}/rest/v1/rpc/${functionName}`, {
    method: "POST",
    headers: {
      "Content-Type": "application/json",
      apikey: supabaseKey,
      Authorization: `Bearer ${supabaseKey}`
    },
    body: JSON.stringify({
      p_secret: rpcSecret,
      ...params
    })
  });

  if (!res.ok) {
    const errText = await res.text();
    throw new Error(`Supabase RPC ${functionName} failed (${res.status}): ${errText}`);
  }

  return res.json();
}
