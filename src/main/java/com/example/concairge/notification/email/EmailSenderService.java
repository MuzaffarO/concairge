package com.example.concairge.notification.email;

import com.example.concairge.notification.dto.EmailPayload;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
@Slf4j
public class EmailSenderService {

    private final JavaMailSender mailSender;
    private final EmailTemplateService emailTemplateService;

    @Value("${spring.mail.username:noreply@concairge.com}")
    private String fromEmail;

    public void sendEmail(EmailPayload payload) {
        try {
            log.info("Sending email to: {} with template: {}", payload.getTo(), payload.getTemplateName());

            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

            helper.setFrom(fromEmail);
            helper.setTo(payload.getTo());
            helper.setSubject(payload.getSubject());

            String htmlContent;
            if (payload.getTemplateName() != null && !payload.getTemplateName().isEmpty()) {
                htmlContent = emailTemplateService.generateHtml(
                        payload.getTemplateName(),
                        payload.getTemplateVariables()
                );
            } else {
                htmlContent = payload.getBody();
            }

            helper.setText(htmlContent, true);

            mailSender.send(message);
            log.info("Email sent successfully to: {}", payload.getTo());

        } catch (MessagingException e) {
            log.error("Failed to send email to: {}", payload.getTo(), e);
            throw new RuntimeException("Failed to send email: " + e.getMessage(), e);
        }
    }

    public void sendSimpleEmail(String to, String subject, String body) {
        EmailPayload payload = EmailPayload.builder()
                .to(to)
                .subject(subject)
                .body(body)
                .build();
        sendEmail(payload);
    }
}
