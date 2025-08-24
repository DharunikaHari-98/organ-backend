package com.examly.springapp.dto;

import com.examly.springapp.model.AllocationStatusV3;
import com.examly.springapp.model.TransportModeV3;

public class AllocationUpdateDTO {
    private AllocationStatusV3 status;     // SCHEDULED/IN_TRANSIT/COMPLETED/CANCELLED
    private String hospitalLocation;       // optional
    private TransportModeV3 transportMode; // optional
    private String scheduledAt;            // optional ISO string

    public AllocationStatusV3 getStatus() { return status; }
    public void setStatus(AllocationStatusV3 status) { this.status = status; }
    public String getHospitalLocation() { return hospitalLocation; }
    public void setHospitalLocation(String hospitalLocation) { this.hospitalLocation = hospitalLocation; }
    public TransportModeV3 getTransportMode() { return transportMode; }
    public void setTransportMode(TransportModeV3 transportMode) { this.transportMode = transportMode; }
    public String getScheduledAt() { return scheduledAt; }
    public void setScheduledAt(String scheduledAt) { this.scheduledAt = scheduledAt; }
}
