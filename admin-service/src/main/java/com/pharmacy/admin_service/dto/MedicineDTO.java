package com.pharmacy.admin_service.dto;

import java.time.LocalDate;

public class MedicineDTO {
    private String medicineID;
    private String name;
    private String brand;
    private double price;
    private int quantity;
    private LocalDate expiry;
    
    // Constructors
    public MedicineDTO() {}
    
    public MedicineDTO(String medicineID, String name, String brand, double price, int quantity, LocalDate expiry) {
        this.medicineID = medicineID;
        this.name = name;
        this.brand = brand;
        this.price = price;
        this.quantity = quantity;
        this.expiry = expiry;
    }
    
    // Getters and Setters
    public String getMedicineID() {
        return medicineID;
    }
    
    public void setMedicineID(String medicineID) {
        this.medicineID = medicineID;
    }
    
    public String getName() {
        return name;
    }
    
    public void setName(String name) {
        this.name = name;
    }
    
    public String getBrand() {
        return brand;
    }
    
    public void setBrand(String brand) {
        this.brand = brand;
    }
    
    public double getPrice() {
        return price;
    }
    
    public void setPrice(double price) {
        this.price = price;
    }
    
    public int getQuantity() {
        return quantity;
    }
    
    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }
    
    public LocalDate getExpiry() {
        return expiry;
    }
    
    public void setExpiry(LocalDate expiry) {
        this.expiry = expiry;
    }
}