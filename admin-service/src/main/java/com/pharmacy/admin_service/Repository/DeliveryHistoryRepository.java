package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.model.DeliveryHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface DeliveryHistoryRepository extends JpaRepository<DeliveryHistory, Long> {
    
    List<DeliveryHistory> findByDeliveryOrderByUpdateDateDesc(com.pharmacy.admin_service.model.Delivery delivery);
}