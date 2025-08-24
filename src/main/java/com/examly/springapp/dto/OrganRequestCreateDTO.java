package com.examly.springapp.dto;

import com.examly.springapp.model.UrgencyLevelV3;
import jakarta.validation.constraints.*;

public class OrganRequestCreateDTO {
    @NotBlank private String hospitalName;
    private String hospitalContact;
    @NotBlank private String organType;
    @NotBlank private String bloodGroup;
    @NotNull  private UrgencyLevelV3 urgency;
    private String notes;
    @NotBlank private String hospitalCity;
    @NotBlank private String hospitalState;

    // getters/setters
    public String getHospitalName(){return hospitalName;} public void setHospitalName(String v){this.hospitalName=v;}
    public String getHospitalContact(){return hospitalContact;} public void setHospitalContact(String v){this.hospitalContact=v;}
    public String getOrganType(){return organType;} public void setOrganType(String v){this.organType=v;}
    public String getBloodGroup(){return bloodGroup;} public void setBloodGroup(String v){this.bloodGroup=v;}
    public UrgencyLevelV3 getUrgency(){return urgency;} public void setUrgency(UrgencyLevelV3 v){this.urgency=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
    public String getHospitalCity(){return hospitalCity;} public void setHospitalCity(String v){this.hospitalCity=v;}
    public String getHospitalState(){return hospitalState;} public void setHospitalState(String v){this.hospitalState=v;}
}
