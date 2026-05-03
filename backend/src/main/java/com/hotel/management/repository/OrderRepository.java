package com.hotel.management.repository;

import com.hotel.management.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    List<Order> findAllByOrderByCreatedAtDesc();
    
    List<Order> findByStatusOrderByCreatedAtDesc(Order.OrderStatus status);
    
    @Query("SELECT o FROM Order o WHERE o.guestName LIKE %?1% OR o.roomNumber LIKE %?1% ORDER BY o.createdAt DESC")
    List<Order> searchByKeyword(String keyword);
}
