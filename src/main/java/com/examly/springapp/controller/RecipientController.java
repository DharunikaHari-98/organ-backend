package com.examly.springapp.controller;

import com.examly.springapp.model.Recipient;
import com.examly.springapp.repository.RecipientRepository;
import com.examly.springapp.service.MatchingServiceV3;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/recipients")
public class RecipientController {

    @Autowired
    private RecipientRepository recipientRepository;

    @Autowired
    private MatchingServiceV3 matchingService;

    @PostMapping
    public Recipient registerRecipient(@RequestBody Recipient recipient) {
        Recipient saved = recipientRepository.save(recipient);
        matchingService.checkAndNotifyRecipient(saved); // notify donors
        return saved;
    }

    @GetMapping
    public List<Recipient> getAllRecipients() {
        return recipientRepository.findAll();
    }
}
