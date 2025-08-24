package com.examly.springapp.service;

import com.examly.springapp.model.NotificationTypeV3;
import com.examly.springapp.model.NotificationV3;
import com.examly.springapp.repository.NotificationV3Repository;
import org.springframework.stereotype.Service;

@Service
public class NotificationServiceV3 {
    private final NotificationV3Repository repo;
    public NotificationServiceV3(NotificationV3Repository repo){this.repo=repo;}

    public NotificationV3 enqueue(NotificationTypeV3 type, String message, String entityType, Long entityId) {
        NotificationV3 n = new NotificationV3();
        n.setType(type);
        n.setMessage(message);
        n.setEntityType(entityType);
        n.setEntityId(entityId);
        return repo.save(n); // stays QUEUED
    }
}
