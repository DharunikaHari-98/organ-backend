package com.examly.springapp.service;

import com.examly.springapp.model.OrganRequest;
import com.examly.springapp.model.RequestStatus;
import com.examly.springapp.repository.OrganRequestRepository;
import com.examly.springapp.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;

@Service
public class OrganRequestService {

    private final OrganRequestRepository requestRepository;

    private static final List<String> VALID_ORGAN_TYPES = Arrays.asList(
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    public OrganRequestService(OrganRequestRepository requestRepository) {
        this.requestRepository = requestRepository;
    }

    public OrganRequest createRequest(OrganRequest request) {
        // Validate organ type
        if (!VALID_ORGAN_TYPES.contains(request.getOrganType())) {
            throw new IllegalArgumentException("Invalid Organ type");
        }

        // Validate units required
        if (request.getUnitsRequired() <= 0) {
            throw new IllegalArgumentException("Units required must be a positive number");
        }

        // Validate request date
        if (request.getRequestDate() == null || request.getRequestDate().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Request date must not be in the future");
        }

        return requestRepository.save(request);
    }

    public List<OrganRequest> getAllRequests() {
        return requestRepository.findAll();
    }

    public OrganRequest updateRequestStatus(Long id, RequestStatus status) {
        OrganRequest request = requestRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Request not found"));

        request.setStatus(status);
        return requestRepository.save(request);
    }
}
