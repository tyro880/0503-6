package com.hotel.management.config;

import com.hotel.management.entity.Room;
import com.hotel.management.entity.User;
import com.hotel.management.repository.RoomRepository;
import com.hotel.management.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserRepository userRepository;
    private final RoomRepository roomRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public void run(String... args) {
        initUsers();
        initRooms();
    }

    private void initUsers() {
        if (!userRepository.existsByUsername("admin")) {
            User admin = new User();
            admin.setUsername("admin");
            admin.setPassword(passwordEncoder.encode("admin123"));
            admin.setRole(User.Role.ADMIN);
            userRepository.save(admin);
        }

        if (!userRepository.existsByUsername("reception")) {
            User reception = new User();
            reception.setUsername("reception");
            reception.setPassword(passwordEncoder.encode("123456"));
            reception.setRole(User.Role.RECEPTION);
            userRepository.save(reception);
        }
    }

    private void initRooms() {
        if (roomRepository.count() == 0) {
            String[] roomNumbers = {"101", "102", "103", "104", "105", "201", "202", "203", "204", "205"};
            double basePrice = 188.0;

            for (String roomNumber : roomNumbers) {
                Room room = new Room();
                room.setRoomNumber(roomNumber);
                room.setBasePrice(basePrice);
                room.setStatus(Room.RoomStatus.EMPTY);
                roomRepository.save(room);
            }
        }
    }
}
