package com.examly.springapp.repository;

import com.examly.springapp.model.OrganAvailability;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganAvailabilityRepository extends JpaRepository<OrganAvailability, Long> {
}
