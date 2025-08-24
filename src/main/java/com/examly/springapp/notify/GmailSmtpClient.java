package com.examly.springapp.notify;

import jakarta.mail.internet.MimeMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Component;

/** Simple Gmail SMTP-backed EmailClient implementation. */
@Component
public class GmailSmtpClient implements EmailClient {

    private final JavaMailSender mailSender;

    @Value("${app.notify.from:noreply@odms.local}")
    private String from;

    public GmailSmtpClient(JavaMailSender mailSender) {
        this.mailSender = mailSender;
    }

    @Override
    public void send(String toEmail, String subject, String htmlBody) throws Exception {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, false, "UTF-8");
        helper.setFrom(from);
        helper.setTo(toEmail);
        helper.setSubject(subject);
        helper.setText(htmlBody, true); // true -> HTML
        mailSender.send(message);
    }
}
