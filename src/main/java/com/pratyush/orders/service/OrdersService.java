package com.pratyush.orders.service;

import com.pratyush.orders.models.Item;
import com.pratyush.orders.models.Order;
import com.pratyush.orders.models.OrdersResponse;
import com.pratyush.orders.repository.OrdersRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Service
public class OrdersService {
    @Autowired
    OrdersRepository ordersRepository;

    public OrdersResponse getAllOrders() {
        List<Order> orders = ordersRepository.findAll();
        return new OrdersResponse(orders.size(), orders);
    }

    public OrdersResponse getOrdersById(String id) {
        Order order = ordersRepository.findById(id)
            .orElseThrow(() ->
                new ResponseStatusException(
                    HttpStatus.NOT_FOUND,
                    "Order not found: " + id
                )
            );

        return new OrdersResponse(1, List.of(order));
    }
}
