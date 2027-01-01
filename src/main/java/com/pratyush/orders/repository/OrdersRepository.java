package com.pratyush.orders.repository;

import com.pratyush.orders.models.Item;
import com.pratyush.orders.models.Order;
import org.springframework.stereotype.Repository;

import java.sql.Timestamp;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public class OrdersRepository {
    public List<Order> findAll() {
        Instant now = Instant.now();

        return List.of(
            new Order(
                "ORD-1001",
                "Sarah Jenkins",
                "shipped",
                "AUD",
                149.50f,
                Timestamp.from(now),
                List.of(
                    new Item("PROD-01",
                            "Wireless Mechanical Keyboard", 1, 149.50f)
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
    }

    public Optional<Order> findById(String id) {
        return findAll().stream()
            .filter(order -> order.id().equalsIgnoreCase(id))
            .findFirst();
    }
}
