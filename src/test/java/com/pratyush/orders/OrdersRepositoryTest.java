package com.pratyush.orders;

import com.pratyush.orders.repository.OrdersRepository;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.AssertionsForInterfaceTypes.assertThat;

public class OrdersRepositoryTest {
    private final OrdersRepository repository = new OrdersRepository();

    @Test
    void findAll() {
        assertThat(repository.findAll()).hasSize(2);
    }

    @Test
    void findById() {
        assertThat(repository.findById("ORD-1001"))
                .hasValueSatisfying(order -> assertThat(order.id()).isEqualTo("ORD-1001"));
    }
}
