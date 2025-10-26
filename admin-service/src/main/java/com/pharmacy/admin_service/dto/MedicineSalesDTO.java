package com.pharmacy.admin_service.dto;

public class MedicineSalesDTO {
    private String medicineID;
    private String name;
    private String brand;
    private long totalSold;
    private double totalRevenue;
    
    // Constructors
    public MedicineSalesDTO() {}
    
    public MedicineSalesDTO(String medicineID, String name, String brand, long totalSold, double totalRevenue) {
        this.medicineID = medicineID;
        this.name = name;
        this.brand = brand;
        this.totalSold = totalSold;
        this.totalRevenue = totalRevenue;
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
    
    public long getTotalSold() {
        return totalSold;
    }
    
    public void setTotalSold(long totalSold) {
        this.totalSold = totalSold;
    }
    
    public double getTotalRevenue() {
        return totalRevenue;
    }
    
    public void setTotalRevenue(double totalRevenue) {
        this.totalRevenue = totalRevenue;
    }
}