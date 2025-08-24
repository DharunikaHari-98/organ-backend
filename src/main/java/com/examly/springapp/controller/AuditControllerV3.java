package com.examly.springapp.controller;

import com.examly.springapp.model.AuditLogV3;
import com.examly.springapp.repository.AuditLogV3Repository;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/audit")
public class AuditControllerV3 {
    private final AuditLogV3Repository repo;
    public AuditControllerV3(AuditLogV3Repository repo){this.repo=repo;}

    // GET /api/audit?entityType=&entityId=
    @GetMapping
    public List<AuditLogV3> list(@RequestParam String entityType, @RequestParam Long entityId) {
        return repo.findByEntityTypeAndEntityIdOrderByCreatedAtAsc(entityType, entityId);
    }
}
