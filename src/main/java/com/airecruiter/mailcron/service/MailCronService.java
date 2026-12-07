package com.airecruiter.mailcron.service;

import com.airecruiter.mailcron.entity.PendingEmail;
import com.airecruiter.mailcron.repository.PendingEmailRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
public class MailCronService {

    private static final Logger log = LoggerFactory.getLogger(MailCronService.class);

    private final PendingEmailRepository pendingEmailRepository;

    @Autowired(required = false)
    private JavaMailSender mailSender;

    @Value("${app.mail.enabled:true}")
    private boolean enableMail;

    @Value("${app.mail.test-email:}")
    private String testEmail;

    @Value("${spring.mail.username:noreply@airecruiter.com}")
    private String fromEmail;

    public MailCronService(PendingEmailRepository pendingEmailRepository) {
        this.pendingEmailRepository = pendingEmailRepository;
    }

    /**
     * Cron job running every 30 seconds to process pending_email records where is_process = true.
     * Sends the interview link email and marks is_process = false after sending.
     */
    @Scheduled(cron = "0/10 * * * * *")
    @Transactional
    public void processPendingEmails() {
        if (!enableMail) {
            return;
        }

        List<PendingEmail> pendingList = pendingEmailRepository.findByIsProcessTrueAndActiveTrue();
        if (pendingList.isEmpty()) {
            return;
        }

        if (mailSender == null) {
            log.warn("JavaMailSender is not configured. Skipping {} pending emails.", pendingList.size());
            return;
        }

        log.info("MailCronService: Processing {} pending email(s).", pendingList.size());

        for (PendingEmail pending : pendingList) {
            try {
                SimpleMailMessage message = new SimpleMailMessage();
                if (fromEmail != null && !fromEmail.isBlank()) {
                    message.setFrom(fromEmail);
                }
                String recipientEmail = (testEmail != null && !testEmail.isBlank())
                        ? testEmail.trim()
                        : pending.getEmail();
                message.setTo(recipientEmail);
                String roleTitle = (pending.getRole() != null && !pending.getRole().isBlank())
                        ? pending.getRole()
                        : "Software Engineer";
                message.setSubject("AI Voice Interview Invitation - " + roleTitle);
                message.setText(
                        "Hello " + pending.getCandidateName() + ",\n\n"
                        + "Your AI voice interview has been scheduled for the " + roleTitle + " position at INvent Soft Labs.\n\n"
                        + "Interview Code: " + pending.getInterviewCode() + "\n"
                        + "Interview Link: " + pending.getInterviewLink() + "\n\n"
                        + "Please click the link above to start your interview.\n\n"
                        + "Best regards,\n"
                        + "INvent Soft Labs Recruitment Team"
                );

                mailSender.send(message);

                pending.setIsProcess(false);
                pending.setSentAt(Instant.now());
                pending.setErrorMessage(null);
                pendingEmailRepository.save(pending);
                log.info("Successfully sent interview link email to {} (interviewCode={})",
                        pending.getEmail(), pending.getInterviewCode());
            } catch (Exception ex) {
                log.error("Failed to send interview email to {}: {}", pending.getEmail(), ex.getMessage(), ex);
                String errMsg = ex.getMessage();
                if (errMsg != null && errMsg.length() > 490) {
                    errMsg = errMsg.substring(0, 490);
                }
                pending.setErrorMessage(errMsg);
                pendingEmailRepository.save(pending);
            }
        }
    }
}
