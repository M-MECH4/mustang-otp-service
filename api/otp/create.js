import { randomInt } from "node:crypto";
import { callSupabaseRpc, jsonResponse, optionsResponse, verifyApiKey } from "../../lib/supabaseRpc.js";
import { sendOtpEmail } from "../../lib/mail.js";

export async function OPTIONS() {
  return optionsResponse();
}

export async function POST(request) {
  try {
    if (!verifyApiKey(request)) {
      return jsonResponse({ success: false, message: "Unauthorized" }, 401);
    }

    const body = await request.json().catch(() => null);
    if (!body) {
      return jsonResponse({ success: false, message: "Invalid JSON payload" }, 400);
    }

    const userid = typeof body.userid === "string" ? body.userid.trim() : "";
    const userrole = typeof body.userrole === "string" ? body.userrole.trim() : "";
    const email = typeof body.email === "string" ? body.email.trim() : "";

    if (!userid || !userrole || !email) {
      return jsonResponse(
        { success: false, message: "userid, userrole, and email are required" },
        400
      );
    }

    const expirationMinutes = Number(process.env.OTP_EXPIRATION_MINUTES || 5);
    const otpCode = String(randomInt(0, 1_000_000)).padStart(6, "0");

    const dbResult = await callSupabaseRpc("create_otp_record", {
      p_user_id: userid,
      p_user_role: userrole,
      p_email: email,
      p_otp_code: otpCode,
      p_expiration_minutes: expirationMinutes
    });

    if (!dbResult || dbResult.success !== true) {
      console.error("Failed to save OTP record:", dbResult);
      return jsonResponse(
        { success: false, message: dbResult?.message || "Failed to store OTP" },
        500
      );
    }

    await sendOtpEmail(email, otpCode, expirationMinutes);

    return jsonResponse({
      success: true,
      message: `OTP sent successfully to ${email}`
    });
  } catch (err) {
    console.error("Error creating OTP:", err);
    return jsonResponse(
      { success: false, message: `Internal server error: ${err.message}` },
      500
    );
  }
}
