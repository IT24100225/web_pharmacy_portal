package com.pharmacy.admin_service.Repository;

import com.pharmacy.admin_service.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    // Find orders by user ID
    List<Order> findByUserIdOrderByOrderDateDesc(Long userId);

    // Find order by order ID
    Optional<Order> findByOrderId(String orderId);

    // Find order by tracking number
    Optional<Order> findByTrackingNumber(String trackingNumber);

    // Find orders by status
    List<Order> findByStatusOrderByOrderDateDesc(String status);

    // Find orders by user ID and status
    List<Order> findByUserIdAndStatusOrderByOrderDateDesc(Long userId, String status);

    // Find maximum order number for a given date pattern
    @Query("SELECT MAX(CAST(SUBSTRING(o.orderId, LENGTH(:pattern) - 3) AS long)) FROM Order o WHERE o.orderId LIKE :pattern")
    Long findMaxOrderNumberForDate(@Param("pattern") String pattern);

    // Find orders by year and month
    @Query("SELECT o FROM Order o WHERE YEAR(o.orderDate) = :year AND MONTH(o.orderDate) = :month ORDER BY o.orderDate DESC")
    List<Order> findByYearAndMonth(@Param("year") int year, @Param("month") int month);

    // Find orders by year
    @Query("SELECT o FROM Order o WHERE YEAR(o.orderDate) = :year ORDER BY o.orderDate DESC")
    List<Order> findByYear(@Param("year") int year);

    // Get monthly sales summary
    @Query("SELECT YEAR(o.orderDate) as year, MONTH(o.orderDate) as month, " +
           "COUNT(o) as totalOrders, SUM(o.totalAmount) as totalAmount, " +
           "SUM(COALESCE(oi.quantity, 0)) as totalUnits " +
           "FROM Order o LEFT JOIN o.orderItems oi " +
           "WHERE YEAR(o.orderDate) = :year " +
           "GROUP BY YEAR(o.orderDate), MONTH(o.orderDate) " +
           "ORDER BY YEAR(o.orderDate), MONTH(o.orderDate)")
    List<Object[]> getMonthlySalesSummary(@Param("year") int year);
}
