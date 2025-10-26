package com.pharmacy.admin_service.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.Builder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "medicine_history")
public class MedicineHistory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "history_id")
    private Long historyId;

    @Column(name = "medicine_id", nullable = false)
    private String medicineID;

    @Column(name = "brand", nullable = false)
    private String brand;

    @Column(name = "change_type", nullable = false)
    private String changeType; // ADD, UPDATE, REMOVE

    @Column(name = "previous_quantity", nullable = false)
    private Integer previousQuantity;

    @Column(name = "change_quantity", nullable = false)
    private Integer changeQuantity;

    @Column(name = "new_quantity", nullable = false)
    private Integer newQuantity;

    @Column(name = "action_date")
    private LocalDateTime actionDate;

    @PrePersist
    @PreUpdate
    protected void updateActionDate() {
        this.actionDate = LocalDateTime.now();
    }
}
