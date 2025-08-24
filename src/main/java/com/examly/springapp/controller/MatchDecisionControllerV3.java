package com.examly.springapp.controller;

import com.examly.springapp.model.HospitalBloodRequest;
import com.examly.springapp.model.HospitalOrganRequest;
import com.examly.springapp.model.MatchCandidateV3;
import com.examly.springapp.model.MatchStatusV3;
import com.examly.springapp.model.NotificationTypeV3;
import com.examly.springapp.model.RequestStatusV3;
import com.examly.springapp.repository.HospitalBloodRequestRepository;
import com.examly.springapp.repository.HospitalOrganRequestRepository;
import com.examly.springapp.repository.MatchCandidateV3Repository;
import com.examly.springapp.service.AuditServiceV3;
import com.examly.springapp.service.NotificationServiceV3;
import org.springframework.http.HttpStatus;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/matches")
public class MatchDecisionControllerV3 {

    private final MatchCandidateV3Repository matchRepo;
    private final HospitalOrganRequestRepository organReqRepo;
    private final HospitalBloodRequestRepository bloodReqRepo;
    private final AuditServiceV3 audit;
    private final NotificationServiceV3 notifySvc;

    public MatchDecisionControllerV3(MatchCandidateV3Repository matchRepo,
                                     HospitalOrganRequestRepository organReqRepo,
                                     HospitalBloodRequestRepository bloodReqRepo,
                                     AuditServiceV3 audit,
                                     NotificationServiceV3 notifySvc) {
        this.matchRepo = matchRepo;
        this.organReqRepo = organReqRepo;
        this.bloodReqRepo = bloodReqRepo;
        this.audit = audit;
        this.notifySvc = notifySvc;
    }

    /** Accept a match (used BEFORE creating an allocation). */
    @PostMapping("/{matchId}/accept")
    @ResponseStatus(HttpStatus.OK)
    @Transactional
    public MatchCandidateV3 accept(@PathVariable Long matchId) {
        MatchCandidateV3 m = matchRepo.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));

        if (m.getStatus() == MatchStatusV3.ACCEPTED) {
            return m; // idempotent
        }
        if (m.getStatus() != MatchStatusV3.PENDING_DONOR_CONFIRM) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Match is not in PENDING_DONOR_CONFIRM");
        }

        m.setStatus(MatchStatusV3.ACCEPTED);
        matchRepo.save(m);

        // Decline other candidates for same request
        matchRepo.bulkDeclineOthers(m.getRequestType(), m.getRequestId(), m.getId());

        // Update request status → MATCHED
        if ("ORGAN".equalsIgnoreCase(m.getRequestType())) {
            HospitalOrganRequest req = organReqRepo.findById(m.getRequestId()).orElse(null);
            if (req != null) {
                req.setStatus(RequestStatusV3.MATCHED);
                organReqRepo.save(req);
            }
        } else if ("BLOOD".equalsIgnoreCase(m.getRequestType())) {
            HospitalBloodRequest req = bloodReqRepo.findById(m.getRequestId()).orElse(null);
            if (req != null) {
                req.setStatus(RequestStatusV3.MATCHED);
                bloodReqRepo.save(req);
            }
        }

        // Audit + notify (use existing enum values)
        audit.record("MATCH_V3", m.getId(), "ACCEPT", "Donor accepted");
        notifySvc.enqueue(NotificationTypeV3.DONOR_ACCEPTED,
                "A match was accepted (match #" + m.getId() + ")",
                "MATCH_V3", m.getId());

        return m;
    }

    /** Decline a match. */
    @PostMapping("/{matchId}/decline")
    @ResponseStatus(HttpStatus.OK)
    @Transactional
    public MatchCandidateV3 decline(@PathVariable Long matchId) {
        MatchCandidateV3 m = matchRepo.findById(matchId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Match not found"));

        if (m.getStatus() == MatchStatusV3.DECLINED) {
            return m; // idempotent
        }
        if (m.getStatus() == MatchStatusV3.ACCEPTED) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Cannot decline an already ACCEPTED match");
        }

        m.setStatus(MatchStatusV3.DECLINED);
        matchRepo.save(m);

        audit.record("MATCH_V3", m.getId(), "DECLINE", "Donor declined");
        notifySvc.enqueue(NotificationTypeV3.CUSTOM,
                "A match was declined (match #" + m.getId() + ")",
                "MATCH_V3", m.getId());

        return m;
    }
}
