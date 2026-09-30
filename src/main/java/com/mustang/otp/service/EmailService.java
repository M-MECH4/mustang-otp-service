package com.mustang.otp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${spring.mail.username:}")
    private String fromEmail;

    public void sendOtpEmail(String toEmail, String otpCode, int expirationMinutes) {
        logger.info("=================================================");
        logger.info(">>> [MUSTANG OTP SERVICE] OTP Code for {}: [{}] <<<", toEmail, otpCode);
        logger.info(">>> Valid for {} minutes <<<", expirationMinutes);
        logger.info("=================================================");

        if (mailSender == null || fromEmail == null || fromEmail.isBlank()) {
            logger.warn("Mail sender / username is not configured. OTP was printed to console/logs above.");
            return;
        }

        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setFrom(fromEmail);
            message.setTo(toEmail);
            message.setSubject("MUSTANG - Your Password Reset OTP");
            message.setText("Dear User,\n\n"
                    + "Your One-Time Password (OTP) for resetting your MUSTANG account password is:\n\n"
                    + "   " + otpCode + "\n\n"
                    + "This code is valid for " + expirationMinutes + " minutes. If you did not request this password reset, please ignore this email.\n\n"
                    + "Regards,\nMUSTANG Support Team");

            mailSender.send(message);
            logger.info("OTP email successfully sent to: {}", toEmail);
        } catch (Exception e) {
            logger.error("Failed to send OTP email to {}: {}. Note that the OTP is recorded in the database.", toEmail, e.getMessage());
        }
    }
}
