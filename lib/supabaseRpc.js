const CORS_HEADERS = {
  "Access-Control-Allow-Origin": "*",
  "Access-Control-Allow-Methods": "GET, POST, OPTIONS",
  "Access-Control-Allow-Headers": "Content-Type"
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
