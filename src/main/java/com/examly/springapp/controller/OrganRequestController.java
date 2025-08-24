package com.examly.springapp.controller;

import com.examly.springapp.dto.OrganStatusUpdateDTO;
import com.examly.springapp.model.OrganRequest;
import com.examly.springapp.service.OrganRequestService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/requests")
@CrossOrigin(origins = "*")
public class OrganRequestController {

    private final OrganRequestService service;

    public OrganRequestController(OrganRequestService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<?> createRequest(@Valid @RequestBody OrganRequest request) {
        try {
            OrganRequest saved = service.createRequest(request);
            return ResponseEntity.status(HttpStatus.CREATED).body(saved);
        } catch (IllegalArgumentException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", e.getMessage()); 
            return ResponseEntity.badRequest().body(error);
        }
    }

    @GetMapping
    public ResponseEntity<List<OrganRequest>> getAllRequests() {
        return ResponseEntity.ok(service.getAllRequests());
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRequestStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrganStatusUpdateDTO dto
    ) {
        try {
            OrganRequest updated = service.updateRequestStatus(id, dto.getStatus());
            return ResponseEntity.ok(updated);
        } catch (RuntimeException e) {
            Map<String, String> error = new HashMap<>();
            error.put("message", "Request not found");
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(error);
        }
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> error = new HashMap<>();
        ex.getBindingResult().getFieldErrors().forEach(fieldError -> {
            error.put("message", fieldError.getDefaultMessage());
        });
        return ResponseEntity.badRequest().body(error);
    }
}
