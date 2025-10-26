package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.MedicineHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface MedicineHistoryRepository extends JpaRepository<MedicineHistory, Long> {
    
    List<MedicineHistory> findByMedicineIDOrderByActionDateDesc(String medicineID);
    
    @Query("SELECT mh FROM MedicineHistory mh WHERE mh.actionDate >= :startDate ORDER BY mh.actionDate DESC")
    List<MedicineHistory> findMostSellingSince(@Param("startDate") LocalDateTime startDate);
}