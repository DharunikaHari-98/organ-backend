package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "allocation_v3")
public class AllocationV3 {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false, length=10)  // "ORGAN" | "BLOOD"
    private String requestType;

    @Column(nullable=false)
    private Long requestId;

    @Column(nullable=false)
    private Long donorProfileId;

    @Column(nullable=false)
    private Long matchId;

    private Instant scheduledAt;

    @Column(nullable=false)
    private String hospitalLocation;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private TransportModeV3 transportMode = TransportModeV3.AMBULANCE;

    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private AllocationStatusV3 status = AllocationStatusV3.SCHEDULED;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    private Instant updatedAt;

    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getRequestType() { return requestType; }
    public void setRequestType(String requestType) { this.requestType = requestType; }

    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }

    public Long getDonorProfileId() { return donorProfileId; }
    public void setDonorProfileId(Long donorProfileId) { this.donorProfileId = donorProfileId; }

    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }

    public Instant getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(Instant scheduledAt) { this.scheduledAt = scheduledAt; }

    public String getHospitalLocation() { return hospitalLocation; }
    public void setHospitalLocation(String hospitalLocation) { this.hospitalLocation = hospitalLocation; }

    public TransportModeV3 getTransportMode() { return transportMode; }
    public void setTransportMode(TransportModeV3 transportMode) { this.transportMode = transportMode; }

    public AllocationStatusV3 getStatus() { return status; }
    public void setStatus(AllocationStatusV3 status) { this.status = status; }

    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }

    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
