package com.examly.springapp.controller;

import com.examly.springapp.model.Donor;
import com.examly.springapp.repository.DonorRepository;
import com.examly.springapp.service.MatchingServiceV3;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/donors")
public class DonorController {

    @Autowired
    private DonorRepository donorRepository;

    @Autowired
    private MatchingServiceV3 matchingService;  // make sure file & class name match

    // Register a new donor and trigger match check
    @PostMapping
    public Donor registerDonor(@RequestBody Donor donor) {
        Donor saved = donorRepository.save(donor);
        matchingService.checkAndNotifyDonor(saved);  // send notification if a match exists
        return saved;
    }
}
