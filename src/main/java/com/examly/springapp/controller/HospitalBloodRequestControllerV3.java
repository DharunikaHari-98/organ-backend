// src/main/java/com/examly/springapp/controller/HospitalBloodRequestControllerV3.java
package com.examly.springapp.controller;

import com.examly.springapp.model.HospitalBloodRequest;
import com.examly.springapp.model.MatchCandidateV3;
import com.examly.springapp.model.RequestStatusV3;
import com.examly.springapp.repository.HospitalBloodRequestRepository;
import com.examly.springapp.repository.MatchCandidateV3Repository;
import com.examly.springapp.security.JwtAuthUtil;
import com.examly.springapp.service.MatchingServiceV3;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Objects;

@RestController
@RequestMapping("/api/blood-requests")
public class HospitalBloodRequestControllerV3 {

    private final HospitalBloodRequestRepository repo;
    private final MatchCandidateV3Repository matchRepo;
    private final MatchingServiceV3 matching;
    private final JwtAuthUtil auth;

    public HospitalBloodRequestControllerV3(HospitalBloodRequestRepository repo,
                                            MatchCandidateV3Repository matchRepo,
                                            MatchingServiceV3 matching,
                                            JwtAuthUtil auth) {
        this.repo = repo;
        this.matchRepo = matchRepo;
        this.matching = matching;
        this.auth = auth;
    }

    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public HospitalBloodRequest create(@RequestBody HospitalBloodRequest req, HttpServletRequest http) {
        if (req == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body required");
        if (auth.isHospital(http)) {
            Long hid = auth.getHospitalId(http);
            if (hid == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Hospital missing");
            req.setHospitalId(hid); // enforce creator's hospital
        }
        if (req.getStatus() == null) req.setStatus(RequestStatusV3.OPEN);
        return repo.save(req);
    }

    // Optional filters preserved; add scoping
    @GetMapping
    public Page<HospitalBloodRequest> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) RequestStatusV3 status,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            HttpServletRequest http) {

        Pageable pageable = PageRequest.of(page, size);
        if (auth.isHospital(http)) {
            Long hid = auth.getHospitalId(http);
            if (hid == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Hospital missing");
            return repo.filterByHospitalId(hid, status, city, state, pageable);
        }
        return repo.filter(status, city, state, pageable);
    }

    @GetMapping("/{id}")
    public HospitalBloodRequest get(@PathVariable Long id, HttpServletRequest http) {
        HospitalBloodRequest r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blood request not found"));
        enforceOwnershipForHospital(http, r.getHospitalId());
        return r;
    }

    @PostMapping("/{id}/match")
    @Transactional
    public List<MatchCandidateV3> match(@PathVariable Long id, HttpServletRequest http) {
        HospitalBloodRequest r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blood request not found"));
        enforceOwnershipForHospital(http, r.getHospitalId());

        var created = matching.matchForBlood(r);
        if (!created.isEmpty() && r.getStatus() == RequestStatusV3.OPEN) {
            r.setStatus(RequestStatusV3.MATCHED);
            repo.save(r);
        }
        return matchRepo.findByRequestTypeAndRequestIdOrderByMatchScoreDesc("BLOOD", id);
    }

    @GetMapping("/{id}/candidates")
    public List<MatchCandidateV3> candidates(@PathVariable Long id, HttpServletRequest http) {
        HospitalBloodRequest r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Blood request not found"));
        enforceOwnershipForHospital(http, r.getHospitalId());
        return matchRepo.findByRequestTypeAndRequestIdOrderByMatchScoreDesc("BLOOD", id);
    }

    private void enforceOwnershipForHospital(HttpServletRequest http, Long resourceHospitalId) {
        if (auth.isHospital(http)) {
            Long hid = auth.getHospitalId(http);
            if (!Objects.equals(hid, resourceHospitalId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your hospital’s request");
            }
        }
    }
    // in HospitalBloodRequestControllerV3
    @GetMapping("/my")
    public Page<HospitalBloodRequest> listMine(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) RequestStatusV3 status,
            @RequestParam(required = false) String city,
            @RequestParam(required = false) String state,
            jakarta.servlet.http.HttpServletRequest http
    ) {
        var pageable = org.springframework.data.domain.PageRequest.of(page, size);
        if (!auth.isHospital(http))
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, "Hospital user required");

        Long hid = auth.getHospitalId(http);
        if (hid == null)
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.FORBIDDEN, "Missing hospitalId in token");

        return repo.filterByHospitalId(hid, status, city, state, pageable);
    }

}
