// src/main/java/com/examly/springapp/service/MatchingServiceV3.java
package com.examly.springapp.service;

import com.examly.springapp.model.DonorProfile;
import com.examly.springapp.model.HospitalBloodRequest;
import com.examly.springapp.model.HospitalOrganRequest;
import com.examly.springapp.model.MatchCandidateV3;
import com.examly.springapp.model.MatchStatusV3;
import com.examly.springapp.model.Donor;
import com.examly.springapp.model.Recipient;
import com.examly.springapp.repository.DonorProfileRepository;
import com.examly.springapp.repository.MatchCandidateV3Repository;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class MatchingServiceV3 {

    private final DonorProfileRepository donorRepo;
    private final MatchCandidateV3Repository matchRepo;
    private final EmailDeliveryServiceV3 email;

    public MatchingServiceV3(DonorProfileRepository donorRepo,
                             MatchCandidateV3Repository matchRepo,
                             EmailDeliveryServiceV3 email) {
        this.donorRepo = donorRepo;
        this.matchRepo = matchRepo;
        this.email = email;
    }

    // ---------------- BLOOD ----------------
    @Transactional
    public List<MatchCandidateV3> matchForBlood(HospitalBloodRequest req) {
        // 1) Start with exact blood-group donors from DB
        var donors = donorRepo
                .search(
                        null,                         // q
                        req.getBloodGroup(),          // exact blood group in DB
                        null,                         // city (let score handle locality)
                        null,                         // state
                        PageRequest.of(0, 500)
                )
                .getContent();

        // 2) Avoid creating duplicates if candidates already exist for THIS blood request
        List<MatchCandidateV3> existing = matchRepo
                .findByRequestTypeAndRequestIdOrderByMatchScoreDesc("BLOOD", req.getId());
        java.util.Set<Long> existingDonorIds = existing.stream()
                .map(MatchCandidateV3::getDonorProfileId)
                .collect(java.util.stream.Collectors.toSet());

        List<MatchCandidateV3> out = new java.util.ArrayList<>();

        for (DonorProfile d : donors) {
            // must be willing to donate blood
            if (!d.isWillingBlood()) continue;

            // Skip if we already have this donor as a candidate for this blood request
            if (existingDonorIds.contains(d.getId())) continue;

            int score = 100;
            StringBuilder reason = new StringBuilder("Exact blood group");

            if (eqTrimCI(d.getCity(), req.getHospitalCity())) {
                score += 10; reason.append("; same city");
            }
            if (eqTrimCI(d.getState(), req.getHospitalState())) {
                score += 5; reason.append("; same state");
            }

            MatchCandidateV3 m = new MatchCandidateV3();
            m.setRequestType("BLOOD");
            m.setRequestId(req.getId());
            m.setDonorProfileId(d.getId());
            m.setMatchScore(score);
            m.setReason(reason.toString());
            m.setStatus(MatchStatusV3.PENDING_DONOR_CONFIRM);

            out.add(matchRepo.save(m));
        }

        // Optional: notify hospital that matches were created
        if (!out.isEmpty()) {
            try {
                email.sendMail(
                        req.getHospitalContact(),
                        "Blood Match Found!",
                        "New blood donor matches created for request #" + req.getId()
                );
            } catch (Exception ignored) { }
        }

        return out; // <-- RETURN the list we just built
    }

    // ---------------- ORGAN (IMPLEMENTED) ----------------
    @Transactional
    public List<MatchCandidateV3> matchForOrgan(HospitalOrganRequest req) {
        // 1) Start with blood-group compatible donors from DB
        var donors = donorRepo
                .search(
                        null,
                        req.getBloodGroup(),
                        null,
                        null,
                        PageRequest.of(0, 500)
                )
                .getContent();

        // 2) Avoid creating duplicates if candidates already exist for this request
        List<MatchCandidateV3> existing = matchRepo
                .findByRequestTypeAndRequestIdOrderByMatchScoreDesc("ORGAN", req.getId());
        Set<Long> existingDonorIds = existing.stream()
                .map(MatchCandidateV3::getDonorProfileId)
                .collect(Collectors.toSet());

        List<MatchCandidateV3> created = new ArrayList<>();

        for (DonorProfile d : donors) {
            // Must be opted-in for posthumous organ donation
            if (!d.isWillingPosthumous()) continue;

            // Skip if we already have a candidate for this donor+request
            if (existingDonorIds.contains(d.getId())) continue;

            int score = 100;
            StringBuilder reason = new StringBuilder("Exact blood group");

            // Basic locality boosts (optional)
            if (eqTrimCI(d.getCity(), req.getHospitalCity())) {
                score += 10; reason.append("; same city");
            }
            if (eqTrimCI(d.getState(), req.getHospitalState())) {
                score += 5; reason.append("; same state");
            }

            // (Optional) slight boost if organ type present (you can refine later with HLA, age, etc.)
            if (req.getOrganType() != null && !req.getOrganType().isBlank()) {
                score += 5; reason.append("; organ type considered: ").append(req.getOrganType());
            }

            MatchCandidateV3 m = new MatchCandidateV3();
            m.setRequestType("ORGAN");
            m.setRequestId(req.getId());
            m.setDonorProfileId(d.getId());
            m.setMatchScore(score);
            m.setReason(reason.toString());
            m.setStatus(MatchStatusV3.PENDING_DONOR_CONFIRM);

            created.add(matchRepo.save(m));

            // Optional notification to hospital contact
            try {
                email.sendMail(
                        req.getHospitalContact(),
                        "Organ Match Candidate Found",
                        "Potential donor: " + safe(d.getName()) + " (" + safe(d.getEmail()) + ")"
                );
            } catch (Exception ignored) { }
        }

        return created;
    }

    // ---------------- stubs used by controllers ----------------
    public void checkAndNotifyDonor(Donor donor) {
        // Hook for future use (e.g., welcome email), intentionally left no-op.
    }

    public void checkAndNotifyRecipient(Recipient recipient) {
        // Hook for future use (e.g., status email), intentionally left no-op.
    }

    // ---------------- helpers ----------------
    private static boolean eqTrimCI(String a, String b) {
        if (a == null || b == null) return false;
        return a.trim().equalsIgnoreCase(b.trim());
    }

    private static String safe(String s) {
        return s == null ? "" : s;
    }
}
