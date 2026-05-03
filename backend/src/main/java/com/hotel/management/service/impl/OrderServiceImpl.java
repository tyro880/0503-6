package com.hotel.management.service.impl;

import com.hotel.management.entity.Order;
import com.hotel.management.entity.Room;
import com.hotel.management.repository.OrderRepository;
import com.hotel.management.service.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderRepository orderRepository;

    @Override
    public List<Order> getAllOrders() {
        return orderRepository.findAllByOrderByCreatedAtDesc();
    }

    @Override
    @Transactional
    public Order createOrder(Room room) {
        Order order = new Order();
        order.setRoomNumber(room.getRoomNumber());
        order.setGuestName(room.getGuestName());
        order.setPhone(room.getPhone());
        order.setBasePrice(room.getBasePrice());
        order.setNights(room.getNights());
        order.setTotalPrice(room.getBasePrice() * room.getNights());
        order.setCheckinDate(room.getCheckinDate());
        order.setCheckoutDate(room.getCheckoutDate());
        order.setStatus(Order.OrderStatus.CHECKED_IN);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order completeOrder(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("订单不存在"));
        order.setStatus(Order.OrderStatus.CHECKED_OUT);
        return orderRepository.save(order);
    }

    @Override
    @Transactional
    public Order completeOrderByRoomNumber(String roomNumber) {
        List<Order> orders = orderRepository.findByStatusOrderByCreatedAtDesc(Order.OrderStatus.CHECKED_IN);
        for (Order order : orders) {
            if (order.getRoomNumber().equals(roomNumber)) {
                order.setStatus(Order.OrderStatus.CHECKED_OUT);
                return orderRepository.save(order);
            }
        }
        throw new RuntimeException("未找到该房间的当前订单");
    }

    @Override
    public List<Order> searchOrders(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllOrders();
        }
        return orderRepository.searchByKeyword(keyword.trim());
    }
}
