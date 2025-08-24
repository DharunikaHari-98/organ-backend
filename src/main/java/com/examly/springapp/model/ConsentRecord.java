package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "consent_record")
public class ConsentRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false)
    private Long donorProfileId;

    @Column(nullable=false, length=20)
    private String consentType; // POSTHUMOUS | LIVING | BLOOD

    @Column(nullable=false, length=20)
    private String status; // PENDING | ACCEPTED | REVOKED

    @Column(length=255)
    private String documentUrl;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getDonorProfileId() { return donorProfileId; }
    public void setDonorProfileId(Long donorProfileId) { this.donorProfileId = donorProfileId; }
    public String getConsentType() { return consentType; }
    public void setConsentType(String consentType) { this.consentType = consentType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDocumentUrl() { return documentUrl; }
    public void setDocumentUrl(String documentUrl) { this.documentUrl = documentUrl; }
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
}
