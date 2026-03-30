package com.example.concairge.notification.email;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
@Slf4j
public class EmailTemplateService {

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    public String generateHtml(String templateName, Map<String, Object> variables) {
        log.debug("Generating HTML for template: {} with variables: {}", templateName, variables);

        return switch (templateName) {
            case "email-confirmation" -> generateEmailConfirmationTemplate(variables);
            case "registration-success" -> generateRegistrationSuccessTemplate(variables);
            case "rent-approved" -> generateRentApprovedTemplate(variables);
            case "payment-reminder" -> generatePaymentReminderTemplate(variables);
            case "admin-error" -> generateAdminErrorTemplate(variables);
            default -> generateDefaultTemplate(variables);
        };
    }

    private String generateEmailConfirmationTemplate(Map<String, Object> variables) {
        String userName = (String) variables.getOrDefault("userName", "User");
        String verificationLink = (String) variables.getOrDefault("verificationLink", "");

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                        .content { background-color: #f9f9f9; padding: 20px; }
                        .button { display: inline-block; padding: 12px 24px; margin: 20px 0; background-color: #4CAF50; color: white; text-decoration: none; border-radius: 4px; }
                        .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>ConciAIrge - Email Verification</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s!</h2>
                            <p>Thank you for registering with ConciAIrge. Please verify your email address by clicking the button below:</p>
                            <a href="%s" class="button">Verify Email Address</a>
                            <p>If the button doesn't work, you can copy and paste this link into your browser:</p>
                            <p>%s</p>
                            <p>This link will expire in 24 hours.</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 ConciAIrge. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, verificationLink, verificationLink);
    }

    private String generateRegistrationSuccessTemplate(Map<String, Object> variables) {
        String userName = (String) variables.getOrDefault("userName", "User");
        String loginLink = frontendUrl + "/login";

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                        .content { background-color: #f9f9f9; padding: 20px; }
                        .button { display: inline-block; padding: 12px 24px; margin: 20px 0; background-color: #4CAF50; color: white; text-decoration: none; border-radius: 4px; }
                        .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>Welcome to ConciAIrge!</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s!</h2>
                            <p>Your email has been successfully verified and your account is now active.</p>
                            <p>You can now log in and start exploring available apartments or list your own properties.</p>
                            <a href="%s" class="button">Go to Login</a>
                            <p>If you have any questions, feel free to contact our support team.</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 ConciAIrge. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, loginLink);
    }

    private String generateRentApprovedTemplate(Map<String, Object> variables) {
        String userName = (String) variables.getOrDefault("userName", "User");
        String apartmentTitle = (String) variables.getOrDefault("apartmentTitle", "Your apartment");
        String startDate = variables.getOrDefault("startDate", "").toString();
        String endDate = variables.getOrDefault("endDate", "").toString();
        String totalAmount = variables.getOrDefault("totalAmount", "").toString();
        String paymentLink = (String) variables.getOrDefault("paymentLink", frontendUrl + "/payments");

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #4CAF50; color: white; padding: 20px; text-align: center; }
                        .content { background-color: #f9f9f9; padding: 20px; }
                        .booking-details { background-color: white; padding: 15px; margin: 15px 0; border-left: 4px solid #4CAF50; }
                        .button { display: inline-block; padding: 12px 24px; margin: 20px 0; background-color: #4CAF50; color: white; text-decoration: none; border-radius: 4px; }
                        .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>Booking Approved!</h1>
                        </div>
                        <div class="content">
                            <h2>Congratulations %s!</h2>
                            <p>Your booking request has been approved by the property owner.</p>
                            <div class="booking-details">
                                <h3>Booking Details:</h3>
                                <p><strong>Apartment:</strong> %s</p>
                                <p><strong>Start Date:</strong> %s</p>
                                <p><strong>End Date:</strong> %s</p>
                                <p><strong>Total Amount:</strong> $%s</p>
                            </div>
                            <p><strong>Important:</strong> Please complete your payment within 48 hours to confirm your booking.</p>
                            <a href="%s" class="button">Complete Payment</a>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 ConciAIrge. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, apartmentTitle, startDate, endDate, totalAmount, paymentLink);
    }

    private String generatePaymentReminderTemplate(Map<String, Object> variables) {
        String userName = (String) variables.getOrDefault("userName", "User");
        String apartmentTitle = (String) variables.getOrDefault("apartmentTitle", "Your apartment");
        String hoursRemaining = variables.getOrDefault("hoursRemaining", "24").toString();
        String paymentLink = (String) variables.getOrDefault("paymentLink", frontendUrl + "/payments");

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #FF9800; color: white; padding: 20px; text-align: center; }
                        .content { background-color: #f9f9f9; padding: 20px; }
                        .warning { background-color: #fff3cd; border-left: 4px solid #FF9800; padding: 15px; margin: 15px 0; }
                        .button { display: inline-block; padding: 12px 24px; margin: 20px 0; background-color: #FF9800; color: white; text-decoration: none; border-radius: 4px; }
                        .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>Payment Reminder</h1>
                        </div>
                        <div class="content">
                            <h2>Hello %s,</h2>
                            <div class="warning">
                                <p><strong>Your booking payment is due soon!</strong></p>
                                <p>Apartment: %s</p>
                                <p>Time remaining: %s hours</p>
                            </div>
                            <p>Please complete your payment to secure your booking. If payment is not received within the deadline, your booking will be automatically cancelled.</p>
                            <a href="%s" class="button">Pay Now</a>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 ConciAIrge. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(userName, apartmentTitle, hoursRemaining, paymentLink);
    }

    private String generateAdminErrorTemplate(Map<String, Object> variables) {
        String errorType = (String) variables.getOrDefault("errorType", "System Error");
        String errorMessage = (String) variables.getOrDefault("errorMessage", "An error occurred");
        String entityId = variables.getOrDefault("entityId", "N/A").toString();
        String timestamp = variables.getOrDefault("timestamp", "").toString();

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #f44336; color: white; padding: 20px; text-align: center; }
                        .content { background-color: #f9f9f9; padding: 20px; }
                        .error-box { background-color: #ffebee; border-left: 4px solid #f44336; padding: 15px; margin: 15px 0; font-family: monospace; }
                        .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>System Error Alert</h1>
                        </div>
                        <div class="content">
                            <h2>Admin Notification</h2>
                            <p>An error has been detected in the ConciAIrge system:</p>
                            <div class="error-box">
                                <p><strong>Error Type:</strong> %s</p>
                                <p><strong>Message:</strong> %s</p>
                                <p><strong>Entity ID:</strong> %s</p>
                                <p><strong>Timestamp:</strong> %s</p>
                            </div>
                            <p>Please investigate and take appropriate action.</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 ConciAIrge Admin Panel</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(errorType, errorMessage, entityId, timestamp);
    }

    private String generateDefaultTemplate(Map<String, Object> variables) {
        String subject = (String) variables.getOrDefault("subject", "Notification");
        String message = (String) variables.getOrDefault("message", "You have a new notification.");

        return """
                <!DOCTYPE html>
                <html>
                <head>
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background-color: #2196F3; color: white; padding: 20px; text-align: center; }
                        .content { background-color: #f9f9f9; padding: 20px; }
                        .footer { text-align: center; padding: 20px; color: #666; font-size: 12px; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>%s</h1>
                        </div>
                        <div class="content">
                            <p>%s</p>
                        </div>
                        <div class="footer">
                            <p>&copy; 2026 ConciAIrge. All rights reserved.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(subject, message);
    }
}
