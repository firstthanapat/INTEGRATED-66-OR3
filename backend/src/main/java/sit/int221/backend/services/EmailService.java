package sit.int221.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    @Value("${spring.mail.username}")
    private String fromEmail;

    // อ่านค่าจาก env หรือ application.properties
    // ถ้าไม่เจอ จะใช้ default เป็น http://localhost:8080/or3
    @Value("${app.verification.base-url:http://localhost:8080/or3}")
    private String verificationBaseUrl;

    public void sendVerificationEmail(String toEmail, String verificationToken, String fullName) {
        String verificationLink = verificationBaseUrl + "/verify-email?token=" + verificationToken;
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Email Verification - ITB M-Shop");

            String htmlContent = generateVerificationEmailHTML(fullName, verificationLink);
            helper.setText(htmlContent, true);

            mailSender.send(message);
        } catch (MessagingException e) {
            // fallback plain text
            sendPlainTextVerificationEmail(toEmail, verificationLink, fullName);
        }
    }

    private void sendPlainTextVerificationEmail(String toEmail, String verificationLink, String fullName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Email Verification - ITB M-Shop");

        String emailContent = String.format(
            "Dear %s,\n\n" +
            "Thank you for registering with ITB M-Shop!\n\n" +
            "Please click the following link to verify your email address:\n" +
            "%s\n\n" +
            "This link will expire in 24 hours.\n\n" +
            "If you did not create an account, please ignore this email.\n\n" +
            "Best regards,\n" +
            "ITB M-Shop Team",
            fullName, verificationLink
        );

        message.setText(emailContent);
        mailSender.send(message);
    }

    private String generateVerificationEmailHTML(String fullName, String verificationLink) {
        return String.format("""
            <!DOCTYPE html>
            <html lang="en">
            <head>
                <meta charset="UTF-8">
                <meta name="viewport" content="width=device-width, initial-scale=1.0">
                <title>Email Verification - ITB M-Shop</title>
                ...
            </head>
            <body>
                <div class="email-container">
                    <div class="header">
                        <h1>🎉 Welcome to ITB M-Shop!</h1>
                        <p>Complete your registration by verifying your email</p>
                    </div>
                    <div class="content">
                        <div class="greeting">Hello %s,</div>
                        <div class="message">
                            Thank you for joining ITB M-Shop! We're excited to have you as part of our community.
                            To complete your registration and start shopping, please verify your email address.
                        </div>
                        <div class="verification-section">
                            <div class="verification-text">
                                📧 Click the button below to verify your email address:
                            </div>
                            <div class="button-container">
                                <a href="%s" class="verify-button">
                                    ✅ Verify Email Address
                                </a>
                            </div>
                            <div class="link-container">
                                <p style="font-size: 14px; color: #666; margin-bottom: 10px;">
                                    If the button doesn't work, copy and paste this link into your browser:
                                </p>
                                <a href="%s" class="verification-link">%s</a>
                            </div>
                        </div>
                        <div class="expiry-notice">
                            ⏰ <strong>Important:</strong> This verification link will expire in 24 hours for security reasons.
                        </div>
                        <div class="warning">
                            <h3>🔒 Security Notice</h3>
                            <p>If you didn't create an account with ITB M-Shop, please ignore this email.</p>
                        </div>
                    </div>
                    <div class="footer">
                        <p><strong>ITB M-Shop Team</strong></p>
                        <p>Your trusted marketplace for quality products</p>
                    </div>
                </div>
            </body>
            </html>
            """, fullName, verificationLink, verificationLink, verificationLink);
    }
}
