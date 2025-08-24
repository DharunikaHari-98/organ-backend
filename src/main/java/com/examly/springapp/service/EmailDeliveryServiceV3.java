// src/main/java/com/examly/springapp/service/EmailDeliveryServiceV3.java
package com.examly.springapp.service;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.stereotype.Service;

@Service
public class EmailDeliveryServiceV3 {
    private static final Logger log = LoggerFactory.getLogger(EmailDeliveryServiceV3.class);

    private final JavaMailSender mailSender;

    @Value("${app.mail.enabled:true}")
    private boolean mailEnabled;

    @Value("${spring.mail.username:}")
    private String from;

    public EmailDeliveryServiceV3(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    /**
     * Minimal SMTP send. Safe to call even if disabled via app.mail.enabled.
     */
    public void sendMail(String to, String subject, String body) {
        String safeBody = body == null ? "" : body.replace('\n',' ');
        log.info("[MAIL] to={} subject={} body={}", to, subject, safeBody);
        if (!mailEnabled) return;

        SimpleMailMessage msg = new SimpleMailMessage();
        if (from != null && !from.isBlank()) msg.setFrom(from);
        msg.setTo(to);
        msg.setSubject(subject == null ? "" : subject);
        msg.setText(body == null ? "" : body);
        mailSender.send(msg);
    }

    /**
     * Register an email recipient for a given match.
     * Controller may pass null for tagOrRole (that's OK).
     * Currently logs; wire persistence if needed later.
     */
    public void addEmailRecipient(Long matchId, String email, String tagOrRole) {
        if (matchId == null || email == null || email.isBlank()) {
            log.warn("[RECIPIENT] Ignored add: matchId={}, email='{}', tag={}", matchId, email, tagOrRole);
            return;
        }
        log.info("[RECIPIENT] matchId={} email={} tag={}", matchId, email, tagOrRole);
        // TODO: persist or enqueue recipient if your design requires it.
    }

    /** Convenience overload (not required by controller, but handy). */
    public void addEmailRecipient(Long matchId, String email) {
        addEmailRecipient(matchId, email, null);
    }
}
