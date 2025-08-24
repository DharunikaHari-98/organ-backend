package com.examly.springapp.repository;

import com.examly.springapp.model.AllocationEventV3;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AllocationEventV3Repository extends JpaRepository<AllocationEventV3, Long> {
    List<AllocationEventV3> findByAllocationIdOrderByCreatedAtAsc(Long allocationId);
}
