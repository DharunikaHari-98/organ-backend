// src/main/java/com/examly/springapp/controller/DonorProfileController.java
package com.examly.springapp.controller;

import com.examly.springapp.dto.DonorProfileListItem;
import com.examly.springapp.dto.DonorProfileRequest;
import com.examly.springapp.model.DonorProfile;
import com.examly.springapp.repository.DonorProfileRepository;
import com.examly.springapp.service.EmailDeliveryServiceV3;
import jakarta.validation.Valid;
import org.springframework.data.domain.*;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

@RestController
@RequestMapping("/api/donor-profiles")
public class DonorProfileController {

    private final DonorProfileRepository repo;
    private final EmailDeliveryServiceV3 email;

    public DonorProfileController(DonorProfileRepository repo,
                                  EmailDeliveryServiceV3 email) {
        this.repo = repo;
        this.email = email;
    }

    @PostMapping
    public DonorProfile create(@RequestBody @Valid DonorProfileRequest dto) {
        DonorProfile d = new DonorProfile();
        copy(dto, d);
        DonorProfile saved = repo.save(d);

        // send welcome email (non-blocking)
        if (saved.getEmail() != null && !saved.getEmail().isBlank()) {
            String subject = "Welcome to Vitalink — Donor profile created";
            String body = """
                    Dear %s,

                    Thank you for registering as a donor on Vitalink.
                    You will be contacted when a compatible match is found.

                    — Vitalink Team
                    """.formatted(saved.getName() == null ? "Donor" : saved.getName());
            try {
                email.sendMail(saved.getEmail(), subject, body);
            } catch (Exception ex) {
                // don't fail the API if mail send has an issue
                System.out.println("[MAIL WARN] Donor welcome email failed: " + ex.getMessage());
            }
        }

        return saved;
    }

    @GetMapping("/{id}")
    public DonorProfile get(@PathVariable Long id) {
        return repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Donor profile not found"));
    }

    @PutMapping("/{id}")
    public DonorProfile update(@PathVariable Long id, @RequestBody @Valid DonorProfileRequest dto) {
        DonorProfile d = repo.findById(id).orElseThrow(() -> new IllegalArgumentException("Donor profile not found"));
        copy(dto, d);
        d.setUpdatedAt(Instant.now());
        return repo.save(d);
    }

    // q/bloodGroup/city/state + pagination; returns masked list items
    @GetMapping
    public Page<DonorProfileListItem> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String bloodGroup,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        Page<DonorProfile> p = repo.search(
                isBlankToNull(q), isBlankToNull(bloodGroup), isBlankToNull(city), isBlankToNull(state), pageable
        );
        return p.map(DonorProfileListItem::from);
    }

    private static String isBlankToNull(String s) {
        return (s == null || s.trim().isEmpty()) ? null : s.trim();
    }
    private static void copy(DonorProfileRequest dto, DonorProfile d) {
        d.setName(dto.getName());
        d.setPhone(dto.getPhone());
        d.setEmail(dto.getEmail());
        d.setDob(dto.getDob());
        d.setGender(dto.getGender());
        d.setBloodGroup(dto.getBloodGroup());
        d.setAddress(dto.getAddress());
        d.setCity(dto.getCity());
        d.setState(dto.getState());
        d.setMedicalNotes(dto.getMedicalNotes());
        d.setWillingPosthumous(dto.isWillingPosthumous());
        d.setWillingBlood(dto.isWillingBlood());
    }
}
