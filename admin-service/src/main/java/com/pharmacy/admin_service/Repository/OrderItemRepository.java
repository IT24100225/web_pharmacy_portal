package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.OrderItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderItemRepository extends JpaRepository<OrderItem, Long> {

    // Find order items by order ID
    List<OrderItem> findByOrderId(Long orderId);

    // Find order items by medicine ID
    List<OrderItem> findByMedicineId(String medicineId);
}
