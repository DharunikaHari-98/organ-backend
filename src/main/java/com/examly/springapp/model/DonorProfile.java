package com.examly.springapp.model;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.LocalDate;

@Entity
@Table(name = "donor_profile")
public class DonorProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // optional reference to user_account.id if you want to link
    private Long userId;

    @Column(nullable=false, length=150)
    private String name;

    @Column(length=20)
    private String phone;

    @Column(length=150)
    private String email;

    private LocalDate dob;

    @Column(length=20)
    private String gender;

    @Column(name="blood_group", nullable=false, length=5)
    private String bloodGroup;

    @Column(length=255)
    private String address;

    @Column(length=120)
    private String city;

    @Column(length=120)
    private String state;

    @Column(columnDefinition="text")
    private String medicalNotes;

    @Column(nullable=false)
    private boolean willingPosthumous = false;

    @Column(nullable=false)
    private boolean willingBlood = true;

    @Column(nullable=false)
    private Instant createdAt = Instant.now();

    private Instant updatedAt;



    // getters/setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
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
    public Instant getCreatedAt() { return createdAt; }
    public void setCreatedAt(Instant createdAt) { this.createdAt = createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(Instant updatedAt) { this.updatedAt = updatedAt; }
}
