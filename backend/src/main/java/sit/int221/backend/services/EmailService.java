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

    public void sendVerificationEmail(String toEmail, String verificationToken, String fullName) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(toEmail);
            helper.setSubject("Email Verification - ITB M-Shop");
            
            String verificationLink = "http://intproj24.sit.kmutt.ac.th/or3/verify-email?token=" + verificationToken;
            // String verificationLink = "http://localhost/or3/verify-email?token=" + verificationToken;
            String htmlContent = generateVerificationEmailHTML(fullName, verificationLink);

            helper.setText(htmlContent, true);
            mailSender.send(message);

        } catch (MessagingException e) {
            // Fallback to plain text if HTML fails
            sendPlainTextVerificationEmail(toEmail, verificationToken, fullName);
        }
    }

    private void sendPlainTextVerificationEmail(String toEmail, String verificationToken, String fullName) {
        SimpleMailMessage message = new SimpleMailMessage();
        message.setFrom(fromEmail);
        message.setTo(toEmail);
        message.setSubject("Email Verification - ITB M-Shop");

        String verificationLink = "http://intproj24.sit.kmutt.ac.th/or3/verify-email?token=" + verificationToken;
        // String verificationLink = "http://localhost/or3/verify-email?token=" + verificationToken;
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
                    <style>
                        * { margin: 0; padding: 0; box-sizing: border-box; }
                        body {
                            font-family: 'Segoe UI', Tahoma, Geneva, Verdana, sans-serif;
                            line-height: 1.6;
                            color: #333;
                            background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                            min-height: 100vh;
                            display: flex;
                            align-items: center;
                            justify-content: center;
                            padding: 20px;
                        }
                        .email-container {
                            max-width: 600px;
                            width: 100%%;
                            background: white;
                            border-radius: 20px;
                            box-shadow: 0 20px 40px rgba(0, 0, 0, 0.1);
                            overflow: hidden;
                        }
                        .header {
                            background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                            padding: 40px 30px;
                            text-align: center;
                            color: white;
                        }
                        .header h1 { font-size: 28px; font-weight: 700; margin-bottom: 10px; }
                        .header p { font-size: 16px; opacity: 0.9; }
                        .content { padding: 40px 30px; text-align: center; }
                        .greeting {
                            font-size: 20px;
                            color: #333;
                            margin-bottom: 20px;
                            font-weight: 600;
                        }
                        .message {
                            font-size: 16px;
                            color: #666;
                            margin-bottom: 30px;
                            line-height: 1.8;
                        }
                        .verification-section {
                            background: #f8f9fa;
                            border-radius: 15px;
                            padding: 30px;
                            margin: 30px 0;
                            border: 2px dashed #667eea;
                        }
                        .verification-text {
                            font-size: 16px;
                            color: #333;
                            margin-bottom: 25px;
                            font-weight: 500;
                        }
                        .button-container { margin: 30px 0; }
                        .verify-button {
                            display: inline-block;
                            background: linear-gradient(135deg, #667eea 0%%, #764ba2 100%%);
                            color: white;
                            text-decoration: none;
                            padding: 15px 40px;
                            border-radius: 50px;
                            font-size: 18px;
                            font-weight: 600;
                            margin: 10px;
                            transition: all 0.3s ease;
                            box-shadow: 0 10px 20px rgba(102, 126, 234, 0.3);
                        }
                        .verify-button:hover {
                            transform: translateY(-2px);
                            box-shadow: 0 15px 30px rgba(102, 126, 234, 0.4);
                        }
                        .link-container { margin: 20px 0; }
                        .verification-link {
                            color: #667eea;
                            text-decoration: none;
                            font-size: 14px;
                            word-break: break-all;
                            padding: 10px;
                            background: #f0f2ff;
                            border-radius: 8px;
                            display: inline-block;
                            margin: 10px 0;
                        }
                        .warning {
                            background: #fff3cd;
                            border: 1px solid #ffeaa7;
                            border-radius: 10px;
                            padding: 20px;
                            margin: 30px 0;
                            color: #856404;
                        }
                        .warning h3 { color: #856404; margin-bottom: 10px; font-size: 16px; }
                        .footer {
                            background: #f8f9fa;
                            padding: 30px;
                            text-align: center;
                            border-top: 1px solid #e9ecef;
                        }
                        .footer p { color: #666; font-size: 14px; margin-bottom: 10px; }
                        .social-links { margin-top: 20px; }
                        .social-links a {
                            display: inline-block;
                            margin: 0 10px;
                            color: #667eea;
                            text-decoration: none;
                            font-weight: 600;
                        }
                        .expiry-notice {
                            background: #e3f2fd;
                            border: 1px solid #bbdefb;
                            border-radius: 10px;
                            padding: 15px;
                            margin: 20px 0;
                            color: #1976d2;
                            font-size: 14px;
                        }
                        @media (max-width: 600px) {
                            .email-container { margin: 10px; border-radius: 15px; }
                            .header, .content, .footer { padding: 20px; }
                            .header h1 { font-size: 24px; }
                            .verify-button { padding: 12px 30px; font-size: 16px; }
                        }
                    </style>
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
                                <div class="verification-text">📧 Click the button below to verify your email address:</div>
                                <div class="button-container">
                                    <a href="%s" class="verify-button">✅ Verify Email Address</a>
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
                                <p>
                                    If you didn't create an account with ITB M-Shop, please ignore this email.
                                    Your email address may have been entered by mistake.
                                </p>
                            </div>
                        </div>
                        <div class="footer">
                            <p><strong>ITB M-Shop Team</strong></p>
                            <p>Your trusted marketplace for quality products</p>
                            <div class="social-links">
                                <a href="#">📧 Support</a> | <a href="#">🌐 Website</a> | <a href="#">📱 Mobile App</a>
                            </div>
                        </div>
                    </div>
                </body>
                </html>
                """, fullName, verificationLink, verificationLink, verificationLink);
    }
}
