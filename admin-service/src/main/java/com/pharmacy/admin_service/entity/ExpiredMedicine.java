package com.pharmacy.admin_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "expired_medicines")
public class ExpiredMedicine {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "expire_id")
    private Integer expireID;

    @Column(name = "medicine_id", nullable = false)
    private String medicineID;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private String brand;

    private LocalDate expiry;

    @Column(length = 500)
    private String reason;
}
