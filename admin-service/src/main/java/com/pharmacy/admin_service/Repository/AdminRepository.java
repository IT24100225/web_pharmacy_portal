package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.model.Admin;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface AdminRepository extends JpaRepository<Admin, Long> {
    boolean existsByEmail(String email);
    Optional<Admin> findByEmail(String email);
    //boolean existsByRole(role role);
}

