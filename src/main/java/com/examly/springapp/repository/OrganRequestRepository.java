package com.examly.springapp.repository;

import com.examly.springapp.model.OrganRequest;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrganRequestRepository extends JpaRepository<OrganRequest, Long> {
}
