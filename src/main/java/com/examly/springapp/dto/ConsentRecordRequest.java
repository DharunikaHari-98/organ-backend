package com.examly.springapp.dto;

import jakarta.validation.constraints.*;

public class ConsentRecordRequest {
    @NotNull
    private Long donorProfileId;
    @NotBlank
    private String consentType; // POSTHUMOUS/LIVING/BLOOD
    @NotBlank
    private String status;      // PENDING/ACCEPTED/REVOKED
    private String documentUrl;

    public Long getDonorProfileId() { return donorProfileId; }
    public void setDonorProfileId(Long donorProfileId) { this.donorProfileId = donorProfileId; }
    public String getConsentType() { return consentType; }
    public void setConsentType(String consentType) { this.consentType = consentType; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getDocumentUrl() { return documentUrl; }
    public void setDocumentUrl(String documentUrl) { this.documentUrl = documentUrl; }
}
