package com.pharmacy.admin_service.service;

import com.pharmacy.admin_service.entity.Prescription;
import com.pharmacy.admin_service.entity.User;
import com.pharmacy.admin_service.Repository.PrescriptionRepository;
import com.pharmacy.admin_service.Repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class PrescriptionService {

    @Autowired
    private PrescriptionRepository prescriptionRepository;

    @Autowired
    private UserRepository userRepository;

    public Prescription savePrescription(Prescription prescription) {
        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> getPrescriptionsByUserId(Long userId) {
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            throw new RuntimeException("User not found");
        }
        return prescriptionRepository.findByUserOrderByUploadDateDesc(user.get());
    }

    public Optional<Prescription> getPrescriptionById(Long id) {
        return prescriptionRepository.findById(id);
    }

    public Prescription updatePrescriptionStatus(Long id, String status) {
        Optional<Prescription> prescriptionOpt = prescriptionRepository.findById(id);
        if (!prescriptionOpt.isPresent()) {
            throw new RuntimeException("Prescription not found");
        }

        Prescription prescription = prescriptionOpt.get();
        prescription.setStatus(status);
        prescription.setProcessedDate(LocalDateTime.now());
        return prescriptionRepository.save(prescription);
    }

    public List<Prescription> getAllPrescriptions() {
        return prescriptionRepository.findAllByOrderByUploadDateDesc();
    }

    public List<Prescription> getPrescriptionsByStatus(String status) {
        return prescriptionRepository.findByStatusOrderByUploadDateDesc(status);
    }

    public boolean deletePrescription(Long id) {
        if (prescriptionRepository.existsById(id)) {
            prescriptionRepository.deleteById(id);
            return true;
        }
        return false;
    }

    public Prescription uploadPrescription(Long userId, MultipartFile file, String doctorName, String clinicName, String notes) {
        Optional<User> user = userRepository.findById(userId);
        if (!user.isPresent()) {
            throw new RuntimeException("User not found");
        }

        if (file.isEmpty()) {
            throw new RuntimeException("File is empty");
        }

        try {
            Prescription prescription = Prescription.builder()
                    .user(user.get())
                    .fileName(file.getOriginalFilename())
                    .fileType(file.getContentType())
                    .fileSize(file.getSize())
                    .fileData(file.getBytes())
                    .doctorName(doctorName)
                    .clinicName(clinicName)
                    .notes(notes)
                    .status("PENDING")
                    .build();

            return prescriptionRepository.save(prescription);
        } catch (Exception e) {
            throw new RuntimeException("Error uploading prescription: " + e.getMessage());
        }
    }

    public List<Prescription> getUserPrescriptions(Long userId) {
        return getPrescriptionsByUserId(userId);
    }
}