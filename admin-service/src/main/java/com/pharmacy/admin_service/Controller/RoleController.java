package com.pharmacy.admin_service.Controller;

import com.pharmacy.admin_service.model.Role;
import com.pharmacy.admin_service.Repository.RoleRepository;
import com.pharmacy.admin_service.Repository.AdminRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/roles")
public class RoleController {

    @Autowired
    private RoleRepository roleRepository;

    @Autowired
    private AdminRepository adminRepository;

    @GetMapping
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    @PostMapping
    public ResponseEntity<?> createRole(@RequestBody Role role) {
        if (role.getName() == null || role.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Role name is required");
        }
        if (roleRepository.existsByName(role.getName())) {
            return ResponseEntity.badRequest().body("Role name already exists");
        }
        Role savedRole = roleRepository.save(new Role(null, role.getName()));
        return ResponseEntity.status(HttpStatus.CREATED).body(savedRole);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateRole(@PathVariable Long id, @RequestBody Role role) {
        Optional<Role> existingRole = roleRepository.findById(id);
        if (!existingRole.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Role not found");
        }
        if (role.getName() == null || role.getName().trim().isEmpty()) {
            return ResponseEntity.badRequest().body("Role name is required");
        }
        if (roleRepository.existsByName(role.getName()) && !existingRole.get().getName().equals(role.getName())) {
            return ResponseEntity.badRequest().body("Role name already exists");
        }
        Role updatedRole = existingRole.get();
        updatedRole.setName(role.getName());
        roleRepository.save(updatedRole);
        return ResponseEntity.ok(updatedRole);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteRole(@PathVariable Long id) {
        Optional<Role> role = roleRepository.findById(id);
        if (!role.isPresent()) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body("Role not found");
        }
       // if (adminRepository.existsByRole(role.get())) {
          //  return ResponseEntity.status(HttpStatus.CONFLICT).body("Cannot delete role assigned to staff");
       // }
        roleRepository.deleteById(id);
        return ResponseEntity.noContent().build();
    }
}
