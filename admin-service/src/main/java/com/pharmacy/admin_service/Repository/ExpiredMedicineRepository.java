package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.ExpiredMedicine;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpiredMedicineRepository extends JpaRepository<ExpiredMedicine, Integer> {
}