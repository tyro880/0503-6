package com.hotel.management.service;

import com.hotel.management.dto.CheckInRequest;
import com.hotel.management.entity.Room;

import java.util.List;

public interface RoomService {
    List<Room> getAllRooms();
    Room getRoomById(Long id);
    Room createRoom(Room room);
    Room updateRoomPrice(Long id, Double basePrice);
    void deleteRoom(Long id);
    Room checkIn(Long roomId, CheckInRequest request);
    Room checkOut(Long roomId);
}
