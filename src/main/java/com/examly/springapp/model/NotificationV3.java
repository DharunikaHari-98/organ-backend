package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notification_v3")
public class NotificationV3 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private NotificationTypeV3 type;

    @Column(nullable=false, length=400)
    private String message;

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private NotificationStatusV3 status = NotificationStatusV3.QUEUED;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    // Optional link to an entity for traceability
    private String entityType;
    private Long entityId;

    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public NotificationTypeV3 getType(){return type;} public void setType(NotificationTypeV3 type){this.type=type;}
    public String getMessage(){return message;} public void setMessage(String message){this.message=message;}
    public NotificationStatusV3 getStatus(){return status;} public void setStatus(NotificationStatusV3 status){this.status=status;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
    public String getEntityType(){return entityType;} public void setEntityType(String entityType){this.entityType=entityType;}
    public Long getEntityId(){return entityId;} public void setEntityId(Long entityId){this.entityId=entityId;}
}
