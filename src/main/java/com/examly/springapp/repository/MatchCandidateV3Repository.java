// src/main/java/com/examly/springapp/repository/MatchCandidateV3Repository.java
package com.examly.springapp.repository;

import com.examly.springapp.model.MatchCandidateV3;
import com.examly.springapp.model.MatchStatusV3;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface MatchCandidateV3Repository extends JpaRepository<MatchCandidateV3, Long> {

    List<MatchCandidateV3> findByRequestTypeAndRequestIdOrderByMatchScoreDesc(String requestType, Long requestId);

    Optional<MatchCandidateV3> findByRequestTypeAndRequestIdAndDonorProfileId(String requestType, Long requestId, Long donorProfileId);

    List<MatchCandidateV3> findByRequestTypeAndRequestIdAndStatus(String requestType, Long requestId, MatchStatusV3 status);

    @Modifying(clearAutomatically = true, flushAutomatically = true)
    @Query("""
      update MatchCandidateV3 m 
         set m.status = com.examly.springapp.model.MatchStatusV3.DECLINED
       where m.requestType = :type 
         and m.requestId = :reqId 
         and m.id <> :keepId 
         and m.status <> com.examly.springapp.model.MatchStatusV3.DECLINED
      """)
    int bulkDeclineOthers(@Param("type") String type, @Param("reqId") Long requestId, @Param("keepId") Long keepId);
}
