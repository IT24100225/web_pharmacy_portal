package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.CartItem;
import com.pharmacy.admin_service.entity.Medicine;
import com.pharmacy.admin_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface CartItemRepository extends JpaRepository<CartItem, Long> {
    
    List<CartItem> findByUserOrderByCreatedAtDesc(User user);
    
    List<CartItem> findByUserId(Long userId);
    
    Optional<CartItem> findByUserAndMedicine(User user, Medicine medicine);
    
    int countByUser(User user);
    
    int countByUserId(Long userId);
    
    void deleteByUser(User user);
    
    void deleteByUserId(Long userId);
}