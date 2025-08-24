package com.examly.springapp.repository;

import com.examly.springapp.model.AuditLogV3;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AuditLogV3Repository extends JpaRepository<AuditLogV3, Long> {
    List<AuditLogV3> findByEntityTypeAndEntityIdOrderByCreatedAtAsc(String entityType, Long entityId);
}
