import nodemailer from "nodemailer";

let cachedTransporter = null;

function getTransporter() {
  if (cachedTransporter) return cachedTransporter;

  const host = process.env.MAIL_HOST || "smtp.gmail.com";
  const port = Number(process.env.MAIL_PORT || 587);
  const user = process.env.MAIL_USERNAME;
  const pass = process.env.MAIL_PASSWORD;

  if (!user || !pass) {
    throw new Error("MAIL_USERNAME and MAIL_PASSWORD environment variables must be configured");
  }

  cachedTransporter = nodemailer.createTransport({
    host,
    port,
    secure: port === 465,
    auth: { user, pass }
  });

  return cachedTransporter;
}

export async function sendOtpEmail(toEmail, otpCode, expirationMinutes = 5) {
  const transporter = getTransporter();
  const fromEmail = process.env.MAIL_USERNAME;

  await transporter.sendMail({
    from: `X-PERT DETAILING (MUSTANG) <${fromEmail}>`,
    to: toEmail,
    subject: "MUSTANG - Your Password Reset OTP",
    text:
      "Dear User,\n\n" +
      "Your One-Time Password (OTP) for resetting your MUSTANG account password is:\n\n" +
      `   ${otpCode}\n\n` +
      `This code is valid for ${expirationMinutes} minutes. If you did not request this password reset, please ignore this email.\n\n` +
      "Regards,\nMUSTANG Support Team"
  });
}
