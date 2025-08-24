package com.examly.springapp.dto;

import com.examly.springapp.model.TransportModeV3;
import jakarta.validation.constraints.*;

public class AllocationCreateDTO {
    @NotNull
    private Long matchId;
    @NotBlank
    private String hospitalLocation;
    @NotNull
    private TransportModeV3 transportMode; // AMBULANCE or SELF
    private String scheduledAt; // optional ISO-8601, e.g., 2025-08-20T10:00:00+05:30

    public Long getMatchId() { return matchId; }
    public void setMatchId(Long matchId) { this.matchId = matchId; }
    public String getHospitalLocation() { return hospitalLocation; }
    public void setHospitalLocation(String hospitalLocation) { this.hospitalLocation = hospitalLocation; }
    public TransportModeV3 getTransportMode() { return transportMode; }
    public void setTransportMode(TransportModeV3 transportMode) { this.transportMode = transportMode; }
    public String getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(String scheduledAt) { this.scheduledAt = scheduledAt; }
}
