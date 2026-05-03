package com.hotel.management.service.impl;

import com.hotel.management.dto.CheckInRequest;
import com.hotel.management.entity.Room;
import com.hotel.management.repository.RoomRepository;
import com.hotel.management.service.OrderService;
import com.hotel.management.service.RoomService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RoomServiceImpl implements RoomService {

    private final RoomRepository roomRepository;
    private final OrderService orderService;

    @Override
    public List<Room> getAllRooms() {
        return roomRepository.findAll();
    }

    @Override
    public Room getRoomById(Long id) {
        return roomRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("房间不存在"));
    }

    @Override
    @Transactional
    public Room createRoom(Room room) {
        if (roomRepository.existsByRoomNumber(room.getRoomNumber())) {
            throw new RuntimeException("房间号已存在");
        }
        room.setStatus(Room.RoomStatus.EMPTY);
        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public Room updateRoomPrice(Long id, Double basePrice) {
        Room room = getRoomById(id);
        room.setBasePrice(basePrice);
        return roomRepository.save(room);
    }

    @Override
    @Transactional
    public void deleteRoom(Long id) {
        Room room = getRoomById(id);
        if (room.getStatus() == Room.RoomStatus.OCCUPIED) {
            throw new RuntimeException("房间已入住，无法删除");
        }
        roomRepository.delete(room);
    }

    @Override
    @Transactional
    public Room checkIn(Long roomId, CheckInRequest request) {
        Room room = getRoomById(roomId);
        if (room.getStatus() == Room.RoomStatus.OCCUPIED) {
            throw new RuntimeException("房间已被占用");
        }

        LocalDate checkinDate = LocalDate.now();
        LocalDate checkoutDate = checkinDate.plusDays(request.getNights());

        room.setStatus(Room.RoomStatus.OCCUPIED);
        room.setGuestName(request.getGuestName());
        room.setPhone(request.getPhone());
        room.setCheckinDate(checkinDate);
        room.setCheckoutDate(checkoutDate);
        room.setNights(request.getNights());

        Room savedRoom = roomRepository.save(room);
        orderService.createOrder(savedRoom);
        return savedRoom;
    }

    @Override
    @Transactional
    public Room checkOut(Long roomId) {
        Room room = getRoomById(roomId);
        if (room.getStatus() == Room.RoomStatus.EMPTY) {
            throw new RuntimeException("房间为空房，无需退房");
        }

        String roomNumber = room.getRoomNumber();
        
        room.setStatus(Room.RoomStatus.EMPTY);
        room.setGuestName(null);
        room.setPhone(null);
        room.setCheckinDate(null);
        room.setCheckoutDate(null);
        room.setNights(null);

        Room savedRoom = roomRepository.save(room);
        orderService.completeOrderByRoomNumber(roomNumber);
        return savedRoom;
    }
}
