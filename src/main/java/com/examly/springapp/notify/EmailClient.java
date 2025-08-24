package com.examly.springapp.notify;

public interface EmailClient {
    void send(String toEmail, String subject, String htmlBody) throws Exception;
}
