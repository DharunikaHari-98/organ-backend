package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "blood_request_v3")
public class HospitalBloodRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false) private String hospitalName;
    private String hospitalContact;

    @Column(nullable=false) private String bloodGroup;
    @Column(nullable=false) private Integer quantityUnits = 1;

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private UrgencyLevelV3 urgency = UrgencyLevelV3.LOW;

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private RequestStatusV3 status = RequestStatusV3.OPEN;

    private String notes;
    private Instant neededBy;

    @Column(nullable=false) private String hospitalCity;
    @Column(nullable=false) private String hospitalState;
    @Column(name = "hospital_id")
    private Long hospitalId;

    // existing fields...
    // private String hospitalCity;
    // private String hospitalState;
    // private RequestStatusV3 status;

    public Long getHospitalId() { return hospitalId; }
    public void setHospitalId(Long hospitalId) { this.hospitalId = hospitalId; }
    @Column(nullable=false) private Instant createdAt = Instant.now();
    private Instant updatedAt;

    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getHospitalName(){return hospitalName;} public void setHospitalName(String v){this.hospitalName=v;}
    public String getHospitalContact(){return hospitalContact;} public void setHospitalContact(String v){this.hospitalContact=v;}
    public String getBloodGroup(){return bloodGroup;} public void setBloodGroup(String v){this.bloodGroup=v;}
    public Integer getQuantityUnits(){return quantityUnits;} public void setQuantityUnits(Integer v){this.quantityUnits=v;}
    public UrgencyLevelV3 getUrgency(){return urgency;} public void setUrgency(UrgencyLevelV3 v){this.urgency=v;}
    public RequestStatusV3 getStatus(){return status;} public void setStatus(RequestStatusV3 v){this.status=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
    public Instant getNeededBy(){return neededBy;} public void setNeededBy(Instant v){this.neededBy=v;}
    public String getHospitalCity(){return hospitalCity;} public void setHospitalCity(String v){this.hospitalCity=v;}
    public String getHospitalState(){return hospitalState;} public void setHospitalState(String v){this.hospitalState=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){this.updatedAt=v;}
}
