package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.model.Admin;
import com.pharmacy.admin_service.Repository.AdminRepository;
import com.pharmacy.admin_service.util.PasswordUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class AdminService {

    @Autowired
    private AdminRepository adminRepository;

    public Optional<Admin> loginAdmin(String email, String password) {
        Optional<Admin> admin = adminRepository.findByEmail(email);
        if (admin.isPresent()) {
            Admin foundAdmin = admin.get();
            // Use PasswordUtil to validate password
            if (PasswordUtil.checkPassword(password, foundAdmin.getPassword())) {
                return Optional.of(foundAdmin);
            }
        }
        return Optional.empty();
    }

    public boolean emailExists(String email) {
        return adminRepository.findByEmail(email).isPresent();
    }

    public Optional<Admin> getAdminById(Long id) {
        return adminRepository.findById(id);
    }

    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    public Admin saveAdmin(Admin admin) {
        // Encrypt password before saving
        String encryptedPassword = PasswordUtil.encrypt(admin.getPassword());
        admin.setPassword(encryptedPassword);
        return adminRepository.save(admin);
    }

    public Optional<Admin> findByEmail(String email) {
        return adminRepository.findByEmail(email);
    }
}

