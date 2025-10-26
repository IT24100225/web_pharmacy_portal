package com.pharmacy.admin_service.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CartItemDTO {
    private Long id;
    private String medicineId;
    private String medicineName;
    private String medicineBrand;
    private Integer quantity;
    private Double unitPrice;
    private Double totalPrice; // calculated (quantity * unitPrice)
}
