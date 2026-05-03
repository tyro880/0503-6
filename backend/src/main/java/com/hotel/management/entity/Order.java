package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@Entity
@Table(name = "orders")
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String roomNumber;

    @Column(nullable = false)
    private String guestName;

    private String phone;

    @Column(nullable = false)
    private Double basePrice;

    @Column(nullable = false)
    private Integer nights;

    @Column(nullable = false)
    private Double totalPrice;

    @Column(nullable = false)
    private LocalDate checkinDate;

    private LocalDate checkoutDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private OrderStatus status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDateTime completedAt;

    public enum OrderStatus {
        CHECKED_IN,
        CHECKED_OUT
    }

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (status == null) {
            status = OrderStatus.CHECKED_IN;
        }
        if (totalPrice == null && basePrice != null && nights != null) {
            totalPrice = basePrice * nights;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        if (status == OrderStatus.CHECKED_OUT && completedAt == null) {
            completedAt = LocalDateTime.now();
        }
    }
}
