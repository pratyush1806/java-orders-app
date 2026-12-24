package com.pratyush.orders.models;

public record Item(
        String productId,
        String name,
        int quantity,
        float price) {
}
