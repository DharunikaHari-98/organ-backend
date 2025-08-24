package com.examly.springapp.dto;

import com.examly.springapp.model.UrgencyLevelV3;
import jakarta.validation.constraints.*;

public class BloodRequestCreateDTO {
    @NotBlank private String hospitalName;
    private String hospitalContact;
    @NotBlank private String bloodGroup;
    @NotNull  private Integer quantityUnits;
    @NotNull  private UrgencyLevelV3 urgency;
    private String notes;
    private String neededBy; // ISO-8601 string; optional
    @NotBlank private String hospitalCity;
    @NotBlank private String hospitalState;

    // getters/setters
    public String getHospitalName(){return hospitalName;} public void setHospitalName(String v){this.hospitalName=v;}
    public String getHospitalContact(){return hospitalContact;} public void setHospitalContact(String v){this.hospitalContact=v;}
    public String getBloodGroup(){return bloodGroup;} public void setBloodGroup(String v){this.bloodGroup=v;}
    public Integer getQuantityUnits(){return quantityUnits;} public void setQuantityUnits(Integer v){this.quantityUnits=v;}
    public UrgencyLevelV3 getUrgency(){return urgency;} public void setUrgency(UrgencyLevelV3 v){this.urgency=v;}
    public String getNotes(){return notes;} public void setNotes(String v){this.notes=v;}
    public String getNeededBy(){return neededBy;} public void setNeededBy(String v){this.neededBy=v;}
    public String getHospitalCity(){return hospitalCity;} public void setHospitalCity(String v){this.hospitalCity=v;}
    public String getHospitalState(){return hospitalState;} public void setHospitalState(String v){this.hospitalState=v;}
}
