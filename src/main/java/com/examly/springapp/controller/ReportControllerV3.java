package com.examly.springapp.controller;

import com.examly.springapp.model.*;
import com.examly.springapp.repository.*;
import org.springframework.web.bind.annotation.*;

import java.time.*;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/reports")
public class ReportControllerV3 {

    private final DonorProfileRepository donorRepo;
    private final HospitalOrganRequestRepository organRepo;
    private final HospitalBloodRequestRepository bloodRepo;
    private final AllocationV3Repository allocationRepo;

    public ReportControllerV3(DonorProfileRepository donorRepo,
                              HospitalOrganRequestRepository organRepo,
                              HospitalBloodRequestRepository bloodRepo,
                              AllocationV3Repository allocationRepo) {
        this.donorRepo = donorRepo; this.organRepo = organRepo;
        this.bloodRepo = bloodRepo; this.allocationRepo = allocationRepo;
    }

    // GET /api/reports/summary
    @GetMapping("/summary")
    public Map<String, Object> summary() {
        Map<String, Object> map = new LinkedHashMap<>();
        Map<String, Object> donors = new LinkedHashMap<>();
        donors.put("total", donorRepo.count());
        donors.put("willingBlood", donorRepo.countByWillingBloodTrue());
        donors.put("willingPosthumous", donorRepo.countByWillingPosthumousTrue());
        map.put("donors", donors);

        Map<String, Object> organ = new LinkedHashMap<>();
        for (RequestStatusV3 s : RequestStatusV3.values()) organ.put(s.name(), organRepo.countByStatus(s));
        map.put("organRequests", organ);

        Map<String, Object> blood = new LinkedHashMap<>();
        for (RequestStatusV3 s : RequestStatusV3.values()) blood.put(s.name(), bloodRepo.countByStatus(s));
        map.put("bloodRequests", blood);

        Map<String, Object> allocations = new LinkedHashMap<>();
        for (AllocationStatusV3 s : AllocationStatusV3.values()) allocations.put(s.name(), allocationRepo.countByStatus(s));
        map.put("allocations", allocations);

        return map;
    }

    // GET /api/reports/turnaround?from=2025-08-01&to=2025-08-31
    @GetMapping("/turnaround")
    public Map<String, Object> turnaround(@RequestParam String from, @RequestParam String to) {
        // Parse dates (naive local date)
        LocalDate start = LocalDate.parse(from);
        LocalDate end   = LocalDate.parse(to);
        Instant startI = start.atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endI   = end.plusDays(1).atStartOfDay(ZoneId.systemDefault()).toInstant();

        // Collect durations (minutes) from request.createdAt to allocation.createdAt
        List<Long> mins = new ArrayList<>();

        allocationRepo.findAll().forEach(a -> {
            if (a.getCreatedAt()==null) return;
            if (a.getCreatedAt().isBefore(startI) || a.getCreatedAt().isAfter(endI)) return;
            Instant reqCreated = null;
            if ("ORGAN".equalsIgnoreCase(a.getRequestType())) {
                organRepo.findById(a.getRequestId()).ifPresent(r -> { if (r.getCreatedAt()!=null) { 
                    // capture value outside lambda
                }});
            } else {
                bloodRepo.findById(a.getRequestId()).ifPresent(r -> { if (r.getCreatedAt()!=null) { 
                    // capture value outside lambda
                }});
            }
        });

        // Re-fetch with local vars to keep it simple
        allocationRepo.findAll().forEach(a -> {
            if (a.getCreatedAt()==null) return;
            if (a.getCreatedAt().isBefore(startI) || a.getCreatedAt().isAfter(endI)) return;
            Instant reqCreated;
            if ("ORGAN".equalsIgnoreCase(a.getRequestType())) {
                var r = organRepo.findById(a.getRequestId()).orElse(null);
                reqCreated = (r!=null)? r.getCreatedAt() : null;
            } else {
                var r = bloodRepo.findById(a.getRequestId()).orElse(null);
                reqCreated = (r!=null)? r.getCreatedAt() : null;
            }
            if (reqCreated != null) {
                long diff = Duration.between(reqCreated, a.getCreatedAt()).toMinutes();
                if (diff >= 0) mins.add(diff);
            }
        });

        Map<String, Object> res = new LinkedHashMap<>();
        if (mins.isEmpty()) {
            res.put("count", 0);
            res.put("avgMinutes", 0);
            res.put("medianMinutes", 0);
            return res;
        }
        long sum = mins.stream().mapToLong(Long::longValue).sum();
        double avg = sum * 1.0 / mins.size();
        List<Long> sorted = mins.stream().sorted().collect(Collectors.toList());
        double median = (sorted.size()%2==1)
                ? sorted.get(sorted.size()/2)
                : (sorted.get(sorted.size()/2 -1) + sorted.get(sorted.size()/2)) / 2.0;

        res.put("count", mins.size());
        res.put("avgMinutes", Math.round(avg));
        res.put("medianMinutes", Math.round(median));
        return res;
    }
}
