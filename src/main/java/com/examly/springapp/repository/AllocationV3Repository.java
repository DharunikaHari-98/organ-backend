package com.examly.springapp.repository;

import com.examly.springapp.model.AllocationStatusV3;
import com.examly.springapp.model.AllocationV3;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface AllocationV3Repository extends JpaRepository<AllocationV3, Long> {

    @Query("""
      select a from AllocationV3 a
       where (:status is null or a.status = :status)
    """)
    Page<AllocationV3> filter(@Param("status") AllocationStatusV3 status, Pageable pageable);

    long countByStatus(AllocationStatusV3 status);
}
