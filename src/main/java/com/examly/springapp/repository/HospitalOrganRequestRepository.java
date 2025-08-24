// src/main/java/com/examly/springapp/repository/HospitalOrganRequestRepository.java
package com.examly.springapp.repository;

import com.examly.springapp.model.HospitalOrganRequest;
import com.examly.springapp.model.RequestStatusV3;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface HospitalOrganRequestRepository extends JpaRepository<HospitalOrganRequest, Long> {

    @Query("""
      select r from HospitalOrganRequest r
       where (:status is null or r.status = :status)
         and (:city   is null or lower(r.hospitalCity)  = lower(:city))
         and (:state  is null or lower(r.hospitalState) = lower(:state))
    """)
    Page<HospitalOrganRequest> filter(
            @Param("status") RequestStatusV3 status,
            @Param("city") String city,
            @Param("state") String state,
            Pageable pageable
    );

    // ➜ scoped version for hospitals
    @Query("""
      select r from HospitalOrganRequest r
       where r.hospitalId = :hospitalId
         and (:status is null or r.status = :status)
         and (:city   is null or lower(r.hospitalCity)  = lower(:city))
         and (:state  is null or lower(r.hospitalState) = lower(:state))
    """)
    Page<HospitalOrganRequest> filterByHospitalId(
            @Param("hospitalId") Long hospitalId,
            @Param("status") RequestStatusV3 status,
            @Param("city") String city,
            @Param("state") String state,
            Pageable pageable
    );

    long countByStatus(RequestStatusV3 status);
}
