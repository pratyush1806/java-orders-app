package com.pratyush.orders;

import com.pratyush.orders.models.Order;
import com.pratyush.orders.repository.OrdersRepository;
import com.pratyush.orders.service.OrdersService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.AssertionsForClassTypes.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrdersServiceTest {
    @Mock
    private OrdersRepository ordersRepository;

    @InjectMocks
    private OrdersService ordersService;

    @Test
    void getAllOrders() {
        when(ordersRepository.findAll()).thenReturn(List.of(mock(Order.class)));
        assertThat(ordersService.getAllOrders().count()).isEqualTo(1);
    }

    @Test
    void getOrdersById() {
        Order order = mock(Order.class);
        when(ordersRepository.findById("ORD-1001")).thenReturn(Optional.of(order));
        assertThat(ordersService.getOrdersById("ORD-1001").data()).isEqualTo(List.of(order));
    }
}
