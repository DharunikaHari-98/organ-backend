package com.examly.springapp.service;

import com.examly.springapp.model.*;
import com.examly.springapp.repository.*;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class AllocationServiceV3 {

    private final MatchCandidateV3Repository matchRepo;
    private final AllocationV3Repository allocationRepo;
    private final AllocationEventV3Repository eventRepo;
    private final HospitalOrganRequestRepository organRepo;
    private final HospitalBloodRequestRepository bloodRepo;

    // existing deps for auditing + notifications
    private final AuditServiceV3 audit;
    private final NotificationServiceV3 notifySvc;

    // for donor + email sending
    private final DonorProfileRepository donorProfileRepo;
    private final EmailDeliveryServiceV3 email;

    // CSV of admin emails (optional)
    @Value("${app.notify.admin.fallback:}")
    private String adminFallbackCsv;

    public AllocationServiceV3(MatchCandidateV3Repository matchRepo,
                               AllocationV3Repository allocationRepo,
                               AllocationEventV3Repository eventRepo,
                               HospitalOrganRequestRepository organRepo,
                               HospitalBloodRequestRepository bloodRepo,
                               AuditServiceV3 audit,
                               NotificationServiceV3 notifySvc,
                               DonorProfileRepository donorProfileRepo,
                               EmailDeliveryServiceV3 email) {
        this.matchRepo = matchRepo;
        this.allocationRepo = allocationRepo;
        this.eventRepo = eventRepo;
        this.organRepo = organRepo;
        this.bloodRepo = bloodRepo;
        this.audit = audit;
        this.notifySvc = notifySvc;
        this.donorProfileRepo = donorProfileRepo;
        this.email = email;
    }

    public AllocationV3 createFromAcceptedMatch(Long matchId, String hospitalLocation,
                                                TransportModeV3 transportMode, String scheduledAtIso) {
        MatchCandidateV3 m = matchRepo.findById(matchId)
                .orElseThrow(() -> new IllegalArgumentException("Match not found"));

        if (m.getStatus() != MatchStatusV3.ACCEPTED) {
            throw new IllegalStateException("Match must be ACCEPTED to create allocation");
        }

        AllocationV3 a = new AllocationV3();
        a.setMatchId(m.getId());
        a.setRequestType(m.getRequestType());
        a.setRequestId(m.getRequestId());
        a.setDonorProfileId(m.getDonorProfileId());
        a.setHospitalLocation(hospitalLocation);
        a.setTransportMode(transportMode);
        if (scheduledAtIso != null && !scheduledAtIso.isBlank()) {
            a.setScheduledAt(OffsetDateTime.parse(scheduledAtIso).toInstant());
        }
        a = allocationRepo.save(a);

        // initial event (SCHEDULED)
        AllocationEventV3 e = new AllocationEventV3();
        e.setAllocationId(a.getId());
        e.setEventType(AllocationEventTypeV3.SCHEDULED);
        e.setNotes("Allocation created");
        eventRepo.save(e);

        // flip parent request to ALLOCATED
        if ("ORGAN".equalsIgnoreCase(m.getRequestType())) {
            organRepo.findById(m.getRequestId()).ifPresent(r -> {
                r.setStatus(RequestStatusV3.ALLOCATED);
                r.setUpdatedAt(Instant.now());
                organRepo.save(r);
            });
        } else {
            bloodRepo.findById(m.getRequestId()).ifPresent(r -> {
                r.setStatus(RequestStatusV3.ALLOCATED);
                r.setUpdatedAt(Instant.now());
                bloodRepo.save(r);
            });
        }

        // record + enqueue (your existing queue)
        audit.record("ALLOCATION_V3", a.getId(), "CREATE", "From match #" + m.getId());
        notifySvc.enqueue(NotificationTypeV3.ALLOCATION_SCHEDULED,
                "Allocation scheduled from match #" + m.getId(),
                "ALLOCATION_V3", a.getId());

        // real-time emails for "donation recorded"
        sendDonationEmails(a, m);

        return a;
    }

    public AllocationV3 updateAllocation(Long id, AllocationStatusV3 status,
                                         String hospitalLocation, TransportModeV3 mode, String scheduledAtIso) {
        AllocationV3 a = allocationRepo.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found"));

        // validate transitions and create event automatically
        if (status != null && status != a.getStatus()) {
            ensureValidTransition(a.getStatus(), status);
            a.setStatus(status);

            AllocationEventV3 e = new AllocationEventV3();
            e.setAllocationId(a.getId());
            e.setNotes("Status update to " + status);
            switch (status) {
                case IN_TRANSIT -> e.setEventType(AllocationEventTypeV3.PICKED_UP);  // treat as dispatched
                case COMPLETED  -> e.setEventType(AllocationEventTypeV3.COMPLETED);
                case CANCELLED  -> e.setEventType(AllocationEventTypeV3.CANCELLED);
                case SCHEDULED  -> e.setEventType(AllocationEventTypeV3.SCHEDULED);
            }
            eventRepo.save(e);

            // delivery update emails on status-change events
            sendDeliveryEmails(e, a);
        }

        if (hospitalLocation != null && !hospitalLocation.isBlank()) a.setHospitalLocation(hospitalLocation);
        if (mode != null) a.setTransportMode(mode);
        if (scheduledAtIso != null && !scheduledAtIso.isBlank()) {
            a.setScheduledAt(OffsetDateTime.parse(scheduledAtIso).toInstant());
        }
        a.setUpdatedAt(Instant.now());
        return allocationRepo.save(a);
    }

    public AllocationEventV3 addEvent(Long allocationId, AllocationEventTypeV3 type, String notes) {
        AllocationV3 a = allocationRepo.findById(allocationId)
                .orElseThrow(() -> new IllegalArgumentException("Allocation not found"));
        AllocationEventV3 e = new AllocationEventV3();
        e.setAllocationId(a.getId());
        e.setEventType(type);
        e.setNotes(notes);
        AllocationEventV3 saved = eventRepo.save(e);

        // delivery update emails for explicit events
        sendDeliveryEmails(saved, a);

        return saved;
    }

    private static void ensureValidTransition(AllocationStatusV3 from, AllocationStatusV3 to) {
        // Allowed: SCHEDULED -> IN_TRANSIT/CANCELLED
        //          IN_TRANSIT -> COMPLETED/CANCELLED
        //          COMPLETED -> (none)
        //          CANCELLED -> (none)
        if (from == AllocationStatusV3.SCHEDULED && (to == AllocationStatusV3.IN_TRANSIT || to == AllocationStatusV3.CANCELLED)) return;
        if (from == AllocationStatusV3.IN_TRANSIT && (to == AllocationStatusV3.COMPLETED || to == AllocationStatusV3.CANCELLED)) return;
        throw new IllegalStateException("Invalid status transition: " + from + " -> " + to);
    }

    // ================== EMAIL HELPERS ==================

    /** Donation emails: donor + admins + hospital (based on request type). */
    private void sendDonationEmails(AllocationV3 a, MatchCandidateV3 m) {
        // Fetch donor info (blood group/email/name) from DonorProfile
        DonorProfile donor = donorProfileRepo.findById(a.getDonorProfileId()).orElse(null);
        String donorEmail = donor != null ? donor.getEmail() : null;
        String donorName  = donor != null && donor.getName() != null ? donor.getName() : "Donor";
        String bloodGroup = donor != null && donor.getBloodGroup() != null ? donor.getBloodGroup() : "-";

        // Determine organ type to display
        String organTypeDisplay = "BLOOD".equalsIgnoreCase(m.getRequestType()) ? "Blood" : "Organ";
        if ("ORGAN".equalsIgnoreCase(m.getRequestType())) {
            organTypeDisplay = organRepo.findById(m.getRequestId())
                    .map(HospitalOrganRequest::getOrganType)
                    .orElse("Organ");
        }

        // donor email (non-fatal)
        if (donorEmail != null && !donorEmail.isBlank()) {
            String subject = "Thank you for your life-saving donation";
            String body = """
                    Dear %s,

                    Your donation has been recorded and allocated successfully.
                    Organ Type: %s
                    Blood Group: %s

                    — Organ Donation Management System
                    """.formatted(donorName, organTypeDisplay, bloodGroup);
            safeSend(donorEmail, subject, body);
        }

        // admins (non-fatal)
        for (String adm : parseAdmins(adminFallbackCsv)) {
            String subject = "New donation allocation created";
            String body = """
                    Match: #%s
                    Request Type: %s
                    Request Id: %s
                    Donor Profile Id: %s
                    Status: %s
                    """.formatted(
                    m.getId(),
                    m.getRequestType(),
                    m.getRequestId(),
                    a.getDonorProfileId(),
                    a.getStatus()
            );
            safeSend(adm, subject, body);
        }

        // hospital (non-fatal)
        if ("ORGAN".equalsIgnoreCase(m.getRequestType())) {
            organRepo.findById(m.getRequestId()).ifPresent(req -> {
                String to = req.getHospitalContact(); // adjust if your field differs
                if (to != null && !to.isBlank()) {
                    String subject = "New organ donation allocated to your request";
                    String body = """
                            Request Id: %s
                            Organ Type: %s
                            Blood Group: %s
                            Allocation Id: %s
                            Status: %s
                            """.formatted(
                            req.getId(),
                            req.getOrganType(),
                            bloodGroup,
                            a.getId(),
                            a.getStatus()
                    );
                    safeSend(to, subject, body);
                }
            });
        } else { // BLOOD
            bloodRepo.findById(m.getRequestId()).ifPresent(req -> {
                String to = req.getHospitalContact(); // adjust if your field differs
                if (to != null && !to.isBlank()) {
                    String subject = "New blood donation allocated to your request";
                    String body = """
                            Request Id: %s
                            Blood Group: %s
                            Units: %s
                            Allocation Id: %s
                            Status: %s
                            """.formatted(
                            req.getId(),
                            bloodGroup,
                            String.valueOf(req.getQuantityUnits()),
                            a.getId(),
                            a.getStatus()
                    );
                    safeSend(to, subject, body);
                }
            });
        }
    }

    /** Delivery emails: notify hospital + admins for meaningful events. */
    private void sendDeliveryEmails(AllocationEventV3 e, AllocationV3 a) {
        // Only notify on meaningful delivery changes
        if (e.getEventType() == AllocationEventTypeV3.SCHEDULED) return;

        // hospital email
        String hospitalEmail = null;
        String requestType = a.getRequestType();
        if ("ORGAN".equalsIgnoreCase(requestType)) {
            hospitalEmail = organRepo.findById(a.getRequestId())
                    .map(HospitalOrganRequest::getHospitalContact)
                    .orElse(null);
        } else {
            hospitalEmail = bloodRepo.findById(a.getRequestId())
                    .map(HospitalBloodRequest::getHospitalContact)
                    .orElse(null);
        }

        String subject = "Delivery update: " + e.getEventType();
        String body = """
                Allocation Id: %s
                Event: %s
                Notes: %s
                Hospital Location: %s
                Transport: %s
                """.formatted(
                a.getId(),
                e.getEventType(),
                e.getNotes() == null ? "-" : e.getNotes(),
                a.getHospitalLocation() == null ? "-" : a.getHospitalLocation(),
                a.getTransportMode() == null ? "-" : a.getTransportMode()
        );

        // hospital (non-fatal)
        if (hospitalEmail != null && !hospitalEmail.isBlank()) {
            safeSend(hospitalEmail, subject, body);
        }
        // admins (non-fatal)
        for (String adm : parseAdmins(adminFallbackCsv)) {
            safeSend(adm, subject, body);
        }
    }

    private List<String> parseAdmins(String csv) {
        if (csv == null || csv.isBlank()) return List.of();
        String[] parts = csv.split(",");
        List<String> out = new ArrayList<>();
        for (String p : parts) {
            String s = p.trim();
            if (!s.isBlank()) out.add(s);
        }
        return out;
    }

    /** Never let a mail failure break the API response. */
    private void safeSend(String to, String subject, String body) {
        try {
            email.sendMail(to, subject, body);
        } catch (RuntimeException ex) {
            // Optional: replace with a proper logger
            System.err.println("[MAIL WARN] Failed to send to " + to + ": " + ex.getMessage());
        }
    }
}
