import { callSupabaseRpc, jsonResponse, optionsResponse, verifyApiKey } from "../../lib/supabaseRpc.js";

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
    const otpCode = typeof body.otpCode === "string" ? body.otpCode.trim() : "";

    if (!userid || !userrole || !otpCode) {
      return jsonResponse(
        { success: false, message: "userid, userrole, and otpCode are required" },
        400
      );
    }

    const dbResult = await callSupabaseRpc("verify_otp_record", {
      p_user_id: userid,
      p_user_role: userrole,
      p_otp_code: otpCode
    });

    if (dbResult && dbResult.success === true) {
      return jsonResponse({
        success: true,
        message: dbResult.message || "OTP verified successfully"
      });
    }

    return jsonResponse(
      {
        success: false,
        message: dbResult?.message || "Invalid or expired OTP"
      },
      400
    );
  } catch (err) {
    console.error("Error verifying OTP:", err);
    return jsonResponse(
      { success: false, message: `Internal server error: ${err.message}` },
      500
    );
  }
}
