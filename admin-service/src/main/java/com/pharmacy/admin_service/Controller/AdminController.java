package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.model.Admin;
import com.pharmacy.admin_service.model.Role;
import com.pharmacy.admin_service.Repository.AdminRepository;
import com.pharmacy.admin_service.Repository.RoleRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admins")
public class AdminController {

    @Autowired
    private AdminRepository adminRepository;

    @Autowired
    private RoleRepository roleRepository;

    @GetMapping
    public List<Admin> getAllAdmins() {
        return adminRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createAdmin(@RequestBody Admin admin) {
        if (admin.getName() == null || admin.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Name is required");
        }
        if (admin.getEmail() == null || !admin.getEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            return ResponseEntity.badRequest().body("Valid email is required");
        }
        if (admin.getPassword() == null || admin.getPassword().length() < 6) {
            return ResponseEntity.badRequest().body("Password must be at least 6 characters");
        }
        if (adminRepository.existsByEmail(admin.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        if (admin.getRole() == null || admin.getRole().getId() == null) {
            return ResponseEntity.badRequest().body("Valid role is required");
        }
        Optional<Role> role = roleRepository.findById(admin.getRole().getId());
        if (!role.isPresent()) {
            return ResponseEntity.badRequest().body("Invalid role ID");
        }
        admin.setRole(role.get());
        Admin savedAdmin = adminRepository.save(admin);
        return ResponseEntity.status(HttpStatus.CREATED).body(savedAdmin);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateAdmin(@PathVariable Long id, @RequestBody Admin admin) {
        Optional<Admin> existingAdmin = adminRepository.findById(id);
        if (!existingAdmin.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
        }
        if (admin.getName() == null || admin.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Name is required");
        }
        if (admin.getEmail() == null || !admin.getEmail().matches("^[\\w-\\.]+@([\\w-]+\\.)+[\\w-]{2,4}$")) {
            return ResponseEntity.badRequest().body("Valid email is required");
        }
        if (adminRepository.existsByEmail(admin.getEmail()) && !existingAdmin.get().getEmail().equals(admin.getEmail())) {
            return ResponseEntity.badRequest().body("Email already exists");
        }
        if (admin.getRole() == null || admin.getRole().getId() == null) {
            return ResponseEntity.badRequest().body("Valid role is required");
        }
        Optional<Role> role = roleRepository.findById(admin.getRole().getId());
        if (!role.isPresent()) {
            return ResponseEntity.badRequest().body("Invalid role ID");
        }
        Admin updatedAdmin = existingAdmin.get();
        updatedAdmin.setName(admin.getName());
        updatedAdmin.setEmail(admin.getEmail());
        updatedAdmin.setPassword(admin.getPassword() != null && !admin.getPassword().isEmpty() ? admin.getPassword() : updatedAdmin.getPassword());
        updatedAdmin.setRole(role.get());
        adminRepository.save(updatedAdmin);
        return ResponseEntity.ok(updatedAdmin);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteAdmin(@PathVariable Long id) {
        if (!adminRepository.existsById(id)) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Admin not found");
        }
        adminRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}