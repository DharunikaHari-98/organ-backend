package com.examly.springapp.service;

import com.examly.springapp.model.Donor;
import com.examly.springapp.repository.DonorRepository;
import com.examly.springapp.exception.ResourceNotFoundException;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;

@Service
public class DonorService {

    private final DonorRepository donorRepository;

    private static final List<String> VALID_ORGAN_TYPES = Arrays.asList(
        "A+", "A-", "B+", "B-", "AB+", "AB-", "O+", "O-"
    );

    public DonorService(DonorRepository donorRepository) {
        this.donorRepository = donorRepository;
    }

    // ✅ Alias method for compatibility with test/controller code
    public Donor createDonor(Donor donor) {
        return registerDonor(donor);
    }

    public Donor registerDonor(Donor donor) {
        if (!VALID_ORGAN_TYPES.contains(donor.getOrganType())) {
            throw new IllegalArgumentException("Invalid organ type.");
        }
        return donorRepository.save(donor);
    }

    public List<Donor> getAllDonors() {
        return donorRepository.findAll();
    }

    public Donor getDonorById(Long id) {
        return donorRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Donor not found with ID: " + id));
    }
}
