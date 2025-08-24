package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "notification_delivery_v3")
public class NotificationDeliveryV3 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private Long notificationId;  // FK -> NotificationV3

    @Column(nullable=false, length=16)
    private String channel = "EMAIL"; // EMAIL

    @Column(length=160)
    private String toEmail;       // recipient email

    private Long donorProfileId;  // optional link

    @Column(nullable=false, length=16)
    private String status = "QUEUED"; // QUEUED/SENT/FAILED

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    private Instant sentAt;

    @Column(length=200)
    private String errorMessage;

    // ---- getters/setters (manual) ----
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public Long getNotificationId(){return notificationId;} public void setNotificationId(Long notificationId){this.notificationId=notificationId;}
    public String getChannel(){return channel;} public void setChannel(String channel){this.channel=channel;}
    public String getToEmail(){return toEmail;} public void setToEmail(String toEmail){this.toEmail=toEmail;}
    public Long getDonorProfileId(){return donorProfileId;} public void setDonorProfileId(Long donorProfileId){this.donorProfileId=donorProfileId;}
    public String getStatus(){return status;} public void setStatus(String status){this.status=status;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant createdAt){this.createdAt=createdAt;}
    public Instant getSentAt(){return sentAt;} public void setSentAt(Instant sentAt){this.sentAt=sentAt;}
    public String getErrorMessage(){return errorMessage;} public void setErrorMessage(String errorMessage){this.errorMessage=errorMessage;}
}
