package com.hotel.management.dto;

import lombok.Data;

@Data
public class CheckInRequest {
    private String guestName;
    private String phone;
    private Integer nights;
}
