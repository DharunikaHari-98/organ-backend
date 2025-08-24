package com.examly.springapp.controller;

import com.examly.springapp.dto.AllocationCreateDTO;
import com.examly.springapp.dto.AllocationEventCreateDTO;
import com.examly.springapp.dto.AllocationUpdateDTO;
import com.examly.springapp.model.AllocationEventV3;
import com.examly.springapp.model.AllocationStatusV3;
import com.examly.springapp.model.AllocationV3;
import com.examly.springapp.repository.AllocationEventV3Repository;
import com.examly.springapp.repository.AllocationV3Repository;
import com.examly.springapp.service.AllocationServiceV3;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/allocations")
public class AllocationControllerV3 {

    private final AllocationServiceV3 service;
    private final AllocationV3Repository allocationRepo;
    private final AllocationEventV3Repository eventRepo;

    public AllocationControllerV3(AllocationServiceV3 service,
                                  AllocationV3Repository allocationRepo,
                                  AllocationEventV3Repository eventRepo) {
        this.service = service;
        this.allocationRepo = allocationRepo;
        this.eventRepo = eventRepo;
    }

    /** Create an allocation from an ACCEPTED match. */
    @PostMapping(consumes = "application/json", produces = "application/json")
    public AllocationV3 create(@RequestBody @Valid AllocationCreateDTO dto) {
        return service.createFromAcceptedMatch(
                dto.getMatchId(),
                dto.getHospitalLocation(),
                dto.getTransportMode(),
                dto.getScheduledAt()
        );
    }

    /** Update allocation fields/status. */
    @PutMapping(value = "/{id}", consumes = "application/json", produces = "application/json")
    public AllocationV3 update(@PathVariable Long id, @RequestBody @Valid AllocationUpdateDTO dto) {
        AllocationStatusV3 next = dto.getStatus();
        return service.updateAllocation(id, next, dto.getHospitalLocation(), dto.getTransportMode(), dto.getScheduledAt());
    }

    /** Paginated list, optional status filter. */
    @GetMapping
    public Page<AllocationV3> list(@RequestParam(required = false) AllocationStatusV3 status,
                                   @RequestParam(defaultValue = "0") int page,
                                   @RequestParam(defaultValue = "10") int size) {
        // Use repository’s filter(status, pageable)
        return allocationRepo.filter(status, PageRequest.of(page, size));
    }

    /** Get one allocation by id. */
    @GetMapping("/{id}")
    public AllocationV3 get(@PathVariable Long id) {
        return allocationRepo.findById(id).orElse(null);
    }

    /** Add an event to an allocation (e.g., SCHEDULED, PICKED_UP, COMPLETED). */
    @PostMapping("/{id}/events")
    public AllocationEventV3 addEvent(@PathVariable Long id, @RequestBody @Valid AllocationEventCreateDTO dto) {
        return service.addEvent(id, dto.getEventType(), dto.getNotes());
    }

    /** List events for an allocation. */
    @GetMapping("/{id}/events")
    public List<AllocationEventV3> events(@PathVariable Long id) {
        return eventRepo.findByAllocationIdOrderByCreatedAtAsc(id);
    }
}
