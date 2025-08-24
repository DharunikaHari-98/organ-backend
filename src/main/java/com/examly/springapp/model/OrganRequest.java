package com.examly.springapp.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import java.time.LocalDate;

@Entity
public class OrganRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String hospitalName;

    @NotBlank
    private String organType;

    @Min(value = 1, message = "Units required must be a positive number")
    private int unitsRequired;

    @Enumerated(EnumType.STRING)
    @NotNull
    private UrgencyLevel urgency;

    @NotBlank
    private String patientName;

    @NotBlank
    private String contactPerson;

    @NotBlank
    @Pattern(regexp = "\\d{10}")
    private String contactNumber;

    @NotNull
    private LocalDate requestDate;

    @Enumerated(EnumType.STRING)
    private RequestStatus status = RequestStatus.PENDING;

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getHospitalName() {
        return hospitalName;
    }

    public void setHospitalName(String hospitalName) {
        this.hospitalName = hospitalName;
    }

    public String getOrganType() {
        return organType;
    }

    public void setOrganType(String organType) {
        this.organType = organType;
    }

    public int getUnitsRequired() {
        return unitsRequired;
    }

    public void setUnitsRequired(int unitsRequired) {
        this.unitsRequired = unitsRequired;
    }

    public UrgencyLevel getUrgency() {
        return urgency;
    }

    public void setUrgency(UrgencyLevel urgency) {
        this.urgency = urgency;
    }

    public String getPatientName() {
        return patientName;
    }

    public void setPatientName(String patientName) {
        this.patientName = patientName;
    }

    public String getContactPerson() {
        return contactPerson;
    }

    public void setContactPerson(String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public String getContactNumber() {
        return contactNumber;
    }

    public void setContactNumber(String contactNumber) {
        this.contactNumber = contactNumber;
    }

    public LocalDate getRequestDate() {
        return requestDate;
    }

    public void setRequestDate(LocalDate requestDate) {
        this.requestDate = requestDate;
    }

    public RequestStatus getStatus() {
        return status;
    }

    public void setStatus(RequestStatus status) {
        this.status = status;
    }

    public static Builder builder() {
        return new Builder();
    }

    public static class Builder {
        private final OrganRequest request = new OrganRequest();

        public Builder hospitalName(String hospitalName) {
            request.setHospitalName(hospitalName);
            return this;
        }

        public Builder organType(String organType) {
            request.setOrganType(organType);
            return this;
        }

        public Builder unitsRequired(int units) {
            request.setUnitsRequired(units);
            return this;
        }

        public Builder urgency(UrgencyLevel urgency) {
            request.setUrgency(urgency);
            return this;
        }

        public Builder patientName(String name) {
            request.setPatientName(name);
            return this;
        }

        public Builder contactPerson(String contactPerson) {
            request.setContactPerson(contactPerson);
            return this;
        }

        public Builder contactNumber(String contactNumber) {
            request.setContactNumber(contactNumber);
            return this;
        }

        public Builder requestDate(LocalDate date) {
            request.setRequestDate(date);
            return this;
        }

        public Builder status(RequestStatus status) {
            request.setStatus(status);
            return this;
        }

        public OrganRequest build() {
            return request;
        }
    }
}
