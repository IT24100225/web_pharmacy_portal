package com.pharmacy.admin_service;


import com.pharmacy.admin_service.model.Admin;
import com.pharmacy.admin_service.model.Role;
import com.pharmacy.admin_service.entity.Medicine;
import com.pharmacy.admin_service.Repository.AdminRepository;
import com.pharmacy.admin_service.Repository.RoleRepository;
import com.pharmacy.admin_service.Repository.MedicineRepository;
import com.pharmacy.admin_service.util.PasswordUtil;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

@Configuration
public class DataInitializer {
    @Bean
    CommandLineRunner init(RoleRepository roleRepository, AdminRepository adminRepository, MedicineRepository medicineRepository) {
        return args -> {
            // Initialize roles
            if (roleRepository.count() == 0) {
                roleRepository.save(new Role(null, "Admin"));
                roleRepository.save(new Role(null, "Pharmacist"));
                roleRepository.save(new Role(null, "Manager"));
            }
            
            // Initialize admin user
            if (adminRepository.count() == 0) {
                Role adminRole = roleRepository.findByName("Admin").orElse(null);
                if (adminRole != null) {
                    Admin admin = new Admin("System Admin", "admin@gmail.com", "12345678", adminRole);
                    // Encrypt password before saving
                    String encryptedPassword = PasswordUtil.encrypt(admin.getPassword());
                    admin.setPassword(encryptedPassword);
                    adminRepository.save(admin);
                }
            }
            
            // Initialize sample medicines
            if (medicineRepository.count() == 0) {
                // Pfizer medicines
                medicineRepository.save(Medicine.builder()
                    .medicineID("PFZ001")
                    .name("Aspirin")
                    .brand("Pfizer")
                    .price(12.99)
                    .quantity(100)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("PFZ002")
                    .name("Ibuprofen")
                    .brand("Pfizer")
                    .price(8.99)
                    .quantity(150)
                    .expiry(LocalDate.now().plusYears(3))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("PFZ003")
                    .name("Paracetamol")
                    .brand("Pfizer")
                    .price(6.99)
                    .quantity(200)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                // Johnson & Johnson medicines
                medicineRepository.save(Medicine.builder()
                    .medicineID("JNJ001")
                    .name("Tylenol")
                    .brand("Johnson & Johnson")
                    .price(15.99)
                    .quantity(80)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("JNJ002")
                    .name("Benadryl")
                    .brand("Johnson & Johnson")
                    .price(18.99)
                    .quantity(60)
                    .expiry(LocalDate.now().plusYears(1))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("JNJ003")
                    .name("Motrin")
                    .brand("Johnson & Johnson")
                    .price(22.99)
                    .quantity(90)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                // Novartis medicines
                medicineRepository.save(Medicine.builder()
                    .medicineID("NOV001")
                    .name("Diovan")
                    .brand("Novartis")
                    .price(45.99)
                    .quantity(50)
                    .expiry(LocalDate.now().plusYears(3))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("NOV002")
                    .name("Gleevec")
                    .brand("Novartis")
                    .price(120.99)
                    .quantity(25)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("NOV003")
                    .name("Exforge")
                    .brand("Novartis")
                    .price(38.99)
                    .quantity(40)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                // GlaxoSmithKline medicines
                medicineRepository.save(Medicine.builder()
                    .medicineID("GSK001")
                    .name("Advair")
                    .brand("GlaxoSmithKline")
                    .price(89.99)
                    .quantity(30)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("GSK002")
                    .name("Ventolin")
                    .brand("GlaxoSmithKline")
                    .price(25.99)
                    .quantity(75)
                    .expiry(LocalDate.now().plusYears(1))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("GSK003")
                    .name("Augmentin")
                    .brand("GlaxoSmithKline")
                    .price(32.99)
                    .quantity(65)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                // Merck medicines
                medicineRepository.save(Medicine.builder()
                    .medicineID("MRK001")
                    .name("Januvia")
                    .brand("Merck")
                    .price(95.99)
                    .quantity(35)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("MRK002")
                    .name("Singulair")
                    .brand("Merck")
                    .price(42.99)
                    .quantity(55)
                    .expiry(LocalDate.now().plusYears(1))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("MRK003")
                    .name("Propecia")
                    .brand("Merck")
                    .price(78.99)
                    .quantity(45)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                // Roche medicines
                medicineRepository.save(Medicine.builder()
                    .medicineID("ROC001")
                    .name("Tamiflu")
                    .brand("Roche")
                    .price(65.99)
                    .quantity(40)
                    .expiry(LocalDate.now().plusYears(1))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("ROC002")
                    .name("Xeloda")
                    .brand("Roche")
                    .price(150.99)
                    .quantity(20)
                    .expiry(LocalDate.now().plusYears(2))
                    .status("In Stock")
                    .build());
                
                medicineRepository.save(Medicine.builder()
                    .medicineID("ROC003")
                    .name("Avastin")
                    .brand("Roche")
                    .price(200.99)
                    .quantity(15)
                    .expiry(LocalDate.now().plusYears(3))
                    .status("In Stock")
                    .build());
            }
        };
    }
}