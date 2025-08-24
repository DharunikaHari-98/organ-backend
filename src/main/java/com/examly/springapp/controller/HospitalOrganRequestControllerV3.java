// src/main/java/com/examly/springapp/controller/HospitalOrganRequestControllerV3.java
package com.examly.springapp.controller;

import com.examly.springapp.model.HospitalOrganRequest;
import com.examly.springapp.model.MatchCandidateV3;
import com.examly.springapp.model.RequestStatusV3;
import com.examly.springapp.repository.HospitalOrganRequestRepository;
import com.examly.springapp.repository.MatchCandidateV3Repository;
import com.examly.springapp.security.JwtAuthUtil;
import com.examly.springapp.service.AuditServiceV3;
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
@RequestMapping("/api/organ-requests")
public class HospitalOrganRequestControllerV3 {

    private final HospitalOrganRequestRepository repo;
    private final MatchCandidateV3Repository matchRepo;
    private final MatchingServiceV3 matching;
    private final AuditServiceV3 audit;
    private final JwtAuthUtil auth;

    public HospitalOrganRequestControllerV3(HospitalOrganRequestRepository repo,
                                            MatchCandidateV3Repository matchRepo,
                                            MatchingServiceV3 matching,
                                            AuditServiceV3 audit,
                                            JwtAuthUtil auth) {
        this.repo = repo;
        this.matchRepo = matchRepo;
        this.matching = matching;
        this.audit = audit;
        this.auth = auth;
    }
    // in HospitalOrganRequestControllerV3
    @GetMapping("/my")
    public Page<HospitalOrganRequest> listMine(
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

    @PostMapping(consumes = "application/json", produces = "application/json")
    @ResponseStatus(HttpStatus.CREATED)
    @Transactional
    public HospitalOrganRequest create(@RequestBody HospitalOrganRequest req, HttpServletRequest http) {
        if (req == null) throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Body required");
        if (auth.isHospital(http)) {
            Long hid = auth.getHospitalId(http);
            if (hid == null) throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Hospital missing");
            req.setHospitalId(hid);
        }
        if (req.getStatus() == null) req.setStatus(RequestStatusV3.OPEN);
        HospitalOrganRequest saved = repo.save(req);
        if (audit != null) audit.record("ORGAN_REQUEST", saved.getId(), "CREATE", "Hospital created organ request");
        return saved;
    }

    @GetMapping
    public Page<HospitalOrganRequest> list(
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
    public HospitalOrganRequest get(@PathVariable Long id, HttpServletRequest http) {
        HospitalOrganRequest r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organ request not found"));
        enforceOwnershipForHospital(http, r.getHospitalId());
        return r;
    }

    @PostMapping("/{id}/match")
    @Transactional
    public List<MatchCandidateV3> match(@PathVariable Long id, HttpServletRequest http) {
        HospitalOrganRequest r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organ request not found"));
        enforceOwnershipForHospital(http, r.getHospitalId());

        List<MatchCandidateV3> created = matching.matchForOrgan(r);
        if (!created.isEmpty() && r.getStatus() == RequestStatusV3.OPEN) {
            r.setStatus(RequestStatusV3.MATCHED);
            repo.save(r);
        }
        if (audit != null) audit.record("ORGAN_REQUEST", id, "MATCH", "Matching triggered; candidates=" + created.size());
        return matchRepo.findByRequestTypeAndRequestIdOrderByMatchScoreDesc("ORGAN", id);
    }

    @GetMapping("/{id}/candidates")
    public List<MatchCandidateV3> candidates(@PathVariable Long id, HttpServletRequest http) {
        HospitalOrganRequest r = repo.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Organ request not found"));
        enforceOwnershipForHospital(http, r.getHospitalId());
        return matchRepo.findByRequestTypeAndRequestIdOrderByMatchScoreDesc("ORGAN", id);
    }

    private void enforceOwnershipForHospital(HttpServletRequest http, Long resourceHospitalId) {
        if (auth.isHospital(http)) {
            Long hid = auth.getHospitalId(http);
            if (!Objects.equals(hid, resourceHospitalId)) {
                throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Not your hospital’s request");
            }
        }
    }
}
