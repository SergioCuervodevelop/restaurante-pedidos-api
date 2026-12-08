package com.sergiocuervo.restaurant.application;

import com.sergiocuervo.restaurant.application.service.OrderService;
import com.sergiocuervo.restaurant.domain.exception.NotFoundException;
import com.sergiocuervo.restaurant.domain.model.*;
import com.sergiocuervo.restaurant.domain.port.MenuItemRepository;
import com.sergiocuervo.restaurant.domain.port.OrderRepository;
import com.sergiocuervo.restaurant.domain.port.TableRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class OrderServiceTest {

    private OrderRepository orderRepository;
    private TableRepository tableRepository;
    private MenuItemRepository menuItemRepository;
    private OrderService service;

    @BeforeEach
    void setUp() {
        orderRepository = mock(OrderRepository.class);
        tableRepository = mock(TableRepository.class);
        menuItemRepository = mock(MenuItemRepository.class);
        service = new OrderService(orderRepository, tableRepository, menuItemRepository);

        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));
        when(tableRepository.save(any(RestaurantTable.class))).thenAnswer(invocation -> invocation.getArgument(0));
    }

    private Order servedOrder() {
        OrderItem item = new OrderItem(1L, 10L, "Ajiaco", new BigDecimal("28000"), 2, null);
        LocalDateTime now = LocalDateTime.now();
        return new Order(5L, 1L, 2, OrderStatus.SERVED, List.of(item), null, now, now, null);
    }

    @Test
    void openingAnOrderOccupiesAndSavesTheTable() {
        RestaurantTable table = new RestaurantTable(1L, 2, 4, TableStatus.FREE);
        when(tableRepository.findByNumber(2)).thenReturn(Optional.of(table));

        Order order = service.open(2);

        assertEquals(OrderStatus.OPEN, order.getStatus());
        ArgumentCaptor<RestaurantTable> captor = ArgumentCaptor.forClass(RestaurantTable.class);
        verify(tableRepository).save(captor.capture());
        assertEquals(TableStatus.OCCUPIED, captor.getValue().getStatus());
    }

    @Test
    void openingAnOrderOnUnknownTableFails() {
        when(tableRepository.findByNumber(99)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.open(99));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void addingUnknownProductFails() {
        RestaurantTable table = new RestaurantTable(1L, 2, 4, TableStatus.FREE);
        Order order = Order.openFor(table);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(menuItemRepository.findById(77L)).thenReturn(Optional.empty());

        assertThrows(NotFoundException.class, () -> service.addItem(5L, 77L, 1, null));
    }

    @Test
    void payingReleasesTheTable() {
        RestaurantTable table = new RestaurantTable(1L, 2, 4, TableStatus.OCCUPIED);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(servedOrder()));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        Bill bill = service.pay(5L, 10);

        assertEquals(new BigDecimal("61600.00"), bill.total());
        assertEquals(TableStatus.FREE, table.getStatus());
        verify(tableRepository).save(table);
        verify(orderRepository).save(argThat(order -> order.getStatus() == OrderStatus.PAID));
    }

    @Test
    void cancellingReleasesTheTable() {
        RestaurantTable table = new RestaurantTable(1L, 2, 4, TableStatus.FREE);
        Order order = Order.openFor(table);
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));
        when(tableRepository.findById(1L)).thenReturn(Optional.of(table));

        service.cancel(5L);

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
        assertEquals(TableStatus.FREE, table.getStatus());
    }

    @Test
    void previewBillDoesNotChangeTheOrder() {
        Order order = servedOrder();
        when(orderRepository.findById(5L)).thenReturn(Optional.of(order));

        Bill bill = service.previewBill(5L, 0);

        assertEquals(new BigDecimal("56000.00"), bill.total());
        assertEquals(OrderStatus.SERVED, order.getStatus());
        verify(orderRepository, never()).save(any());
    }
}
