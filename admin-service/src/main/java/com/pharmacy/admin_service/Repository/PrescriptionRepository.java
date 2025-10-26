package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.Prescription;
import com.pharmacy.admin_service.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {
    
    List<Prescription> findByUserOrderByUploadDateDesc(User user);
    
    List<Prescription> findAllByOrderByUploadDateDesc();
    
    List<Prescription> findByStatusOrderByUploadDateDesc(String status);
}