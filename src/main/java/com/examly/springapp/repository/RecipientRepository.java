// RecipientRepository.java
package com.examly.springapp.repository;

import com.examly.springapp.model.Recipient;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface RecipientRepository extends JpaRepository<Recipient, Long> {
    List<Recipient> findByBloodGroup(String bloodGroup);
}
