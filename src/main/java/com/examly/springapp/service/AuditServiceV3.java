package com.examly.springapp.service;

import com.examly.springapp.model.AuditLogV3;
import com.examly.springapp.repository.AuditLogV3Repository;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;

@Service
public class AuditServiceV3 {

    private final AuditLogV3Repository repo;

    public AuditServiceV3(AuditLogV3Repository repo) {
        this.repo = repo;
    }

    /**
     * Record an audit log entry.
     * @param entityType e.g. "MATCH_V3", "ALLOCATION_V3", "ORGAN_REQUEST_V3"
     * @param entityId   the id of the entity
     * @param action     e.g. "CREATE", "ACCEPT", "DECLINE", "UPDATE"
     * @param details    free text details (optional)
     */
    public void record(String entityType, Long entityId, String action, String details) {
        AuditLogV3 log = new AuditLogV3();
        log.setEntityType(entityType);
        log.setEntityId(entityId);
        log.setAction(action);
        log.setDetails(details);
        log.setCreatedAt(Instant.now());
        repo.save(log);
    }

    /**
     * Fetch logs for an entity ordered by time (ASC).
     */
    public List<AuditLogV3> list(String entityType, Long entityId) {
        return repo.findByEntityTypeAndEntityIdOrderByCreatedAtAsc(entityType, entityId);
    }
}
