package com.examly.springapp.dto;

import com.examly.springapp.model.AllocationEventTypeV3;
import jakarta.validation.constraints.NotNull;

public class AllocationEventCreateDTO {
    @NotNull
    private AllocationEventTypeV3 eventType;
    private String notes;

    public AllocationEventTypeV3 getEventType() { return eventType; }
    public void setEventType(AllocationEventTypeV3 eventType) { this.eventType = eventType; }
    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }
}
