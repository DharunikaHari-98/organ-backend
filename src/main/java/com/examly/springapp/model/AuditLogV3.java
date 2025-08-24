package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "audit_log_v3")
public class AuditLogV3 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=40)
    private String entityType;   // e.g., ORGAN_REQUEST_V3, MATCH_V3, ALLOCATION_V3

    @Column(nullable=false)
    private Long entityId;

    @Column(nullable=false, length=20)
    private String action;       // CREATE/UPDATE/DELETE/MATCH/ACCEPT/ALLOCATE

    @Column(length=400)
    private String details;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getEntityType(){return entityType;} public void setEntityType(String v){this.entityType=v;}
    public Long getEntityId(){return entityId;} public void setEntityId(Long v){this.entityId=v;}
    public String getAction(){return action;} public void setAction(String v){this.action=v;}
    public String getDetails(){return details;} public void setDetails(String v){this.details=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
}
