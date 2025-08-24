package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "organ_request_v3")
public class HospitalOrganRequest {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable=false) private String hospitalName;
    private String hospitalContact;

    @Column(nullable=false) private String organType;   // e.g., KIDNEY, LIVER
    @Column(nullable=false) private String bloodGroup;  // O+, A-, ...

    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private UrgencyLevelV3 urgency = UrgencyLevelV3.LOW;
    @Column(name = "hospital_id")
    private Long hospitalId;

    // existing fields...
    // private String hospitalCity;
    // private String hospitalState;
    // private RequestStatusV3 status;
    // etc.

    // ⬇️ ADD GETTER/SETTER (or use Lombok @Getter @Setter on class)
    public Long getHospitalId() { return hospitalId; }
    public void setHospitalId(Long hospitalId) { this.hospitalId = hospitalId; }
    @Enumerated(EnumType.STRING) @Column(nullable=false)
    private RequestStatusV3 status = RequestStatusV3.OPEN;

    private String notes;
    @Column(nullable=false) private String hospitalCity;
    @Column(nullable=false) private String hospitalState;

    @Column(nullable=false) private Instant createdAt = Instant.now();
    private Instant updatedAt;

    // getters/setters
    public Long getId(){return id;} public void setId(Long id){this.id=id;}
    public String getHospitalName(){return hospitalName;} public void setHospitalName(String v){this.hospitalName=v;}
    public String getHospitalContact(){return hospitalContact;} public void setHospitalContact(String v){this.hospitalContact=v;}
    public String getOrganType(){return organType;} public void setOrganType(String v){this.organType=v;}
    public String getBloodGroup(){return bloodGroup;} public void setBloodGroup(String v){this.bloodGroup=v;}
    public UrgencyLevelV3 getUrgency(){return urgency;} public void setUrgency(UrgencyLevelV3 v){this.urgency=v;}
    public RequestStatusV3 getStatus(){return status;} public void setStatus(RequestStatusV3 v){this.status=v;}
    public String getNotes(){return notes;} public void setNotes(String notes){this.notes=notes;}
    public String getHospitalCity(){return hospitalCity;} public void setHospitalCity(String v){this.hospitalCity=v;}
    public String getHospitalState(){return hospitalState;} public void setHospitalState(String v){this.hospitalState=v;}
    public Instant getCreatedAt(){return createdAt;} public void setCreatedAt(Instant v){this.createdAt=v;}
    public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){this.updatedAt=v;}
}
