package com.examly.springapp.dto;

import com.examly.springapp.model.RequestStatus;
import jakarta.validation.constraints.NotNull;

public class OrganStatusUpdateDTO {
    @NotNull
    private RequestStatus status;

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }
}
