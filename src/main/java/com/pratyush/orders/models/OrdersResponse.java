package com.pratyush.orders.models;

import java.util.List;

public record OrdersResponse(
        int count,
        List<Order> data) {
}
