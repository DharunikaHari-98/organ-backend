package com.examly.springapp.repository;

import com.examly.springapp.model.DonorProfile;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface DonorProfileRepository extends JpaRepository<DonorProfile, Long> {

    @Query("""
      select d from DonorProfile d
       where (:q is null or lower(d.name) like lower(concat('%', :q, '%'))
                       or lower(d.email) like lower(concat('%', :q, '%')))
         and (:bg is null or lower(trim(d.bloodGroup)) = lower(trim(:bg)))
         and (:city is null or lower(trim(d.city)) = lower(trim(:city)))
         and (:state is null or lower(trim(d.state)) = lower(trim(:state)))
    """)
    Page<DonorProfile> search(
            @Param("q") String q,
            @Param("bg") String bloodGroup,
            @Param("city") String city,
            @Param("state") String state,
            Pageable pageable
    );

    long count();
    long countByWillingBloodTrue();
    long countByWillingPosthumousTrue();

    List<DonorProfile> findByBloodGroupIgnoreCase(String bloodGroup);
}
