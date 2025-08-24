package com.examly.springapp.repository;

import com.examly.springapp.model.NotificationDeliveryV3;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface NotificationDeliveryV3Repository extends JpaRepository<NotificationDeliveryV3, Long> {
    List<NotificationDeliveryV3> findTop50ByStatusOrderByCreatedAtAsc(String status);
}
