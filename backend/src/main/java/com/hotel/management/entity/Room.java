package com.hotel.management.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Data
@Entity
@Table(name = "rooms")
public class Room {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String roomNumber;

    @Column(nullable = false)
    private Double basePrice;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status;

    private String guestName;
    private String phone;
    private LocalDate checkinDate;
    private LocalDate checkoutDate;
    private Integer nights;

    public enum RoomStatus {
        EMPTY,
        OCCUPIED
    }

    @PrePersist
    public void prePersist() {
        if (status == null) {
            status = RoomStatus.EMPTY;
        }
    }
}
