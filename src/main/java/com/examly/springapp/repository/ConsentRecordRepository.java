package com.examly.springapp.repository;

import com.examly.springapp.model.ConsentRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ConsentRecordRepository extends JpaRepository<ConsentRecord, Long> {
    List<ConsentRecord> findByDonorProfileId(Long donorProfileId);
}
