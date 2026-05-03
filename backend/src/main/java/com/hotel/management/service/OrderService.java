package com.hotel.management.service;

import com.hotel.management.entity.Order;
import com.hotel.management.entity.Room;

import java.util.List;

public interface OrderService {
    List<Order> getAllOrders();
    Order createOrder(Room room);
    Order completeOrder(Long orderId);
    Order completeOrderByRoomNumber(String roomNumber);
    List<Order> searchOrders(String keyword);
}
