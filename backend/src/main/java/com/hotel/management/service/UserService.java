package com.hotel.management.service;

import com.hotel.management.dto.LoginRequest;
import com.hotel.management.dto.LoginResponse;

public interface UserService {
    LoginResponse login(LoginRequest request);
    void initDefaultUsers();
}
