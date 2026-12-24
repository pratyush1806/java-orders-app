package com.pratyush.orders.models;

import java.sql.Timestamp;
import java.util.List;

public record Order(
        String id,
        String customerName,
        String status,
        String currency,
        float totalAmount,
        Timestamp createdAt,
        List<Item> items) {
}
