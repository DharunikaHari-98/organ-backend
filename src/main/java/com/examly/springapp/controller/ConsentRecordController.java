package com.examly.springapp.controller;

import com.examly.springapp.dto.ConsentRecordRequest;
import com.examly.springapp.model.ConsentRecord;
import com.examly.springapp.repository.ConsentRecordRepository;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/consent-records")
public class ConsentRecordController {

    private final ConsentRecordRepository repo;

    public ConsentRecordController(ConsentRecordRepository repo) {
        this.repo = repo;
    }

    @PostMapping
    public ConsentRecord create(@RequestBody @Valid ConsentRecordRequest dto) {
        ConsentRecord c = new ConsentRecord();
        c.setDonorProfileId(dto.getDonorProfileId());
        c.setConsentType(dto.getConsentType());
        c.setStatus(dto.getStatus());
        c.setDocumentUrl(dto.getDocumentUrl());
        return repo.save(c);
    }

    @GetMapping
    public List<ConsentRecord> list(@RequestParam Long donorProfileId) {
        return repo.findByDonorProfileId(donorProfileId);
    }
}
