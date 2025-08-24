package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "match_candidate_v3")
public class MatchCandidateV3 {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=10)
    private String requestType; // "ORGAN" or "BLOOD"

    @Column(nullable=false)
    private Long requestId;

    @Column(nullable=false)
    private Long donorProfileId;

    @Column(nullable=false)
    private Integer matchScore;

    @Column(nullable=false)
    private String reason;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private MatchStatusV3 status = MatchStatusV3.PENDING_DONOR_CONFIRM;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String v) { this.requestType = v; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long v) { this.requestId = v; }

    public Long getDonorProfileId() { return donorProfileId; }
    public void setDonorProfileId(Long v) { this.donorProfileId = v; }

    public Integer getMatchScore() { return matchScore; }
    public void setMatchScore(Integer v) { this.matchScore = v; }

    public String getReason() { return reason; }
    public void setReason(String v) { this.reason = v; }

    public MatchStatusV3 getStatus() { return status; }
    public void setStatus(MatchStatusV3 v) { this.status = v; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant v) { this.createdAt = v; }
}
