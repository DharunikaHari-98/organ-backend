package com.examly.springapp.controller;

import com.examly.springapp.model.OrganAvailability;
import com.examly.springapp.service.OrganAvailabilityService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/Organ-availability") // Exact match to test case
@CrossOrigin(origins = "*")
public class OrganAvailabilityController {

    private final OrganAvailabilityService service;

    public OrganAvailabilityController(OrganAvailabilityService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<OrganAvailability> add(@Valid @RequestBody OrganAvailability availability) {
        return ResponseEntity.status(201).body(service.addAvailability(availability));
    }

    @GetMapping
    public ResponseEntity<Map<String, Object>> getAvailabilitySummary() {
        return ResponseEntity.ok(service.getAvailabilitySummary());
    }

    @PutMapping("/{id}")
    public ResponseEntity<OrganAvailability> update(@PathVariable Long id,
                                                    @Valid @RequestBody OrganAvailability availability) {
        return ResponseEntity.ok(service.updateAvailability(id, availability));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        service.deleteAvailability(id);
        return ResponseEntity.noContent().build();
    }
}
