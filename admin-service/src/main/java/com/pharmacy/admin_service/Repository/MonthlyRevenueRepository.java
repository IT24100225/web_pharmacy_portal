package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.MonthlyRevenue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Repository
public interface MonthlyRevenueRepository extends JpaRepository<MonthlyRevenue, Long> {
    
    Optional<MonthlyRevenue> findByYearMonth(YearMonth yearMonth);
    
    boolean existsByYearMonth(YearMonth yearMonth);
    
    @Query("SELECT mr FROM MonthlyRevenue mr ORDER BY mr.yearMonth DESC")
    List<MonthlyRevenue> findAllOrderByYearMonthDesc();
    
    @Query("SELECT mr FROM MonthlyRevenue mr WHERE mr.yearMonth >= :startMonth ORDER BY mr.yearMonth DESC")
    List<MonthlyRevenue> findByYearMonthGreaterThanEqualOrderByYearMonthDesc(@Param("startMonth") YearMonth startMonth);
}
