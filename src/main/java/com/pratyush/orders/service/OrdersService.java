package com.pratyush.orders.service;

import com.pratyush.orders.models.Item;
import com.pratyush.orders.models.Order;
import com.pratyush.orders.models.OrdersResponse;
import org.springframework.stereotype.Service;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;

@Service
public class OrdersService {
    public OrdersResponse getAllOrders() {
        Instant now = Instant.now();

        List<Order> orders = List.of(
            new Order(
                "ORD-1001",
                "Sarah Jenkins",
                "shipped",
                "AUD",
                149.50f,
                Timestamp.from(now),
                List.of(
                    new Item("PROD-01", "Wireless Mechanical Keyboard", 1, 149.50f)
                )
            ),
            new Order(
                "ORD-1002",
                "Liam O'Connor",
                "processing",
                "AUD",
                65.00f,
                Timestamp.from(now),
                List.of(
                    new Item("PROD-04", "HSB-C Hub", 1, 45.00f),
                    new Item("PROD-09", "Braided Cable", 1, 20.00f)
                )
            )
        );
        return new OrdersResponse(orders.size(), orders);
    }
}
