package com.hongchu.service;

import com.hongchu.dto.OrderPlaceDTO;
import com.hongchu.dto.OrderQueryDTO;
import com.hongchu.entity.Order;
import com.hongchu.result.PageResult;

import java.util.List;

public interface OrderService {
    void placeOrder(OrderPlaceDTO orderPlaceDTO);

    void cancelOrder(Long orderId);

    void completeOrder(Long orderId);

    PageResult<Order> queryOrders(OrderQueryDTO queryDTO);

    Order getOrderById(Long id);

    void addOrder(Order order);

    void updateOrder(Order order);

    void deleteOrder(Long id);

    List<Order> getOrdersByUserId(Long userId);
}
