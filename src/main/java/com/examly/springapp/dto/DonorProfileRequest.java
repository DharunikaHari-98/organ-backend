package com.examly.springapp.dto;

import jakarta.validation.constraints.*;
import java.time.LocalDate;

public class DonorProfileRequest {
    @NotBlank @Size(min=2, max=150)
    private String name;
    private String phone;
    @Email
    private String email;
    private LocalDate dob;
    private String gender;
    @NotBlank @Size(min=1, max=5)
    private String bloodGroup;
    private String address;
    private String city;
    private String state;
    private String medicalNotes;
    private boolean willingPosthumous;
    private boolean willingBlood = true;

    // getters/setters
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public LocalDate getDob() { return dob; }
    public void setDob(LocalDate dob) { this.dob = dob; }
    public String getGender() { return gender; }
    public void setGender(String gender) { this.gender = gender; }
    public String getBloodGroup() { return bloodGroup; }
    public void setBloodGroup(String bloodGroup) { this.bloodGroup = bloodGroup; }
    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }
    public String getCity() { return city; }
    public void setCity(String city) { this.city = city; }
    public String getState() { return state; }
    public void setState(String state) { this.state = state; }
    public String getMedicalNotes() { return medicalNotes; }
    public void setMedicalNotes(String medicalNotes) { this.medicalNotes = medicalNotes; }
    public boolean isWillingPosthumous() { return willingPosthumous; }
    public void setWillingPosthumous(boolean willingPosthumous) { this.willingPosthumous = willingPosthumous; }
    public boolean isWillingBlood() { return willingBlood; }
    public void setWillingBlood(boolean willingBlood) { this.willingBlood = willingBlood; }
}
