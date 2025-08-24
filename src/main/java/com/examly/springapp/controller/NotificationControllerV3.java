// src/main/java/com/examly/springapp/controller/NotificationControllerV3.java
package com.examly.springapp.controller;

import com.examly.springapp.dto.NotificationCreateDTO;
import com.examly.springapp.model.NotificationTypeV3;
import com.examly.springapp.model.NotificationV3;
import com.examly.springapp.service.NotificationServiceV3;
import com.examly.springapp.service.EmailDeliveryServiceV3;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notifications")
public class NotificationControllerV3 {

    private final NotificationServiceV3 service;
    private final EmailDeliveryServiceV3 emailService;

    public NotificationControllerV3(NotificationServiceV3 service,
                                    EmailDeliveryServiceV3 emailService) {
        this.service = service;
        this.emailService = emailService;
    }

    // POST /api/notifications (manual enqueue)
    @PostMapping
    public NotificationV3 enqueue(@RequestBody NotificationCreateDTO dto) {
        return service.enqueue(dto.getType(), dto.getMessage(), dto.getEntityType(), dto.getEntityId());
    }

    // ✅ Test endpoint to send email
    // Return the Notification we enqueued, and just trigger email delivery as a side effect
    @PostMapping("/test-email")
    public NotificationV3 testEmail(@RequestParam String toEmail) {
        // 1. Create a notification of type CUSTOM
        NotificationV3 n = service.enqueue(
                NotificationTypeV3.CUSTOM,
                "This is a test email",
                "SYSTEM",
                null
        );

        // 2. Queue an email delivery (no return value expected)
        emailService.addEmailRecipient(n.getId(), toEmail, null);

        // 3. Respond with the notification record
        return n;
    }
}
