package com.sergiocuervo.restaurant.domain;

import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;
import com.sergiocuervo.restaurant.domain.model.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

class OrderTest {

    private RestaurantTable table;
    private MenuItem bandeja;
    private MenuItem limonada;

    @BeforeEach
    void setUp() {
        table = new RestaurantTable(1L, 3, 4, TableStatus.FREE);
        bandeja = new MenuItem(10L, "Bandeja paisa", MenuCategory.MAIN_COURSE, new BigDecimal("32000"), true);
        limonada = new MenuItem(20L, "Limonada", MenuCategory.DRINK, new BigDecimal("9000"), true);
    }

    @Test
    void openingAnOrderOccupiesTheTable() {
        Order order = Order.openFor(table);

        assertEquals(OrderStatus.OPEN, order.getStatus());
        assertEquals(3, order.getTableNumber());
        assertEquals(TableStatus.OCCUPIED, table.getStatus());
    }

    @Test
    void cannotOpenTwoOrdersOnTheSameTable() {
        Order.openFor(table);

        assertThrows(BusinessRuleException.class, () -> Order.openFor(table));
    }

    @Test
    void addingTheSameProductWithSameNotesIncreasesQuantity() {
        Order order = Order.openFor(table);

        order.addItem(bandeja, 1, null);
        order.addItem(bandeja, 2, "  ");
        order.addItem(bandeja, 1, "sin chicharrón");

        assertEquals(2, order.getItems().size());
        assertEquals(3, order.getItems().get(0).getQuantity());
        assertEquals("sin chicharrón", order.getItems().get(1).getNotes());
        assertEquals(new BigDecimal("128000.00"), order.subtotal());
    }

    @Test
    void cannotAddUnavailableProduct() {
        Order order = Order.openFor(table);
        limonada.changeAvailability(false);

        assertThrows(BusinessRuleException.class, () -> order.addItem(limonada, 1, null));
    }

    @Test
    void cannotAddZeroQuantity() {
        Order order = Order.openFor(table);

        assertThrows(BusinessRuleException.class, () -> order.addItem(limonada, 0, null));
    }

    @Test
    void orderKeepsThePriceAtTheMomentOfOrdering() {
        Order order = Order.openFor(table);
        order.addItem(limonada, 1, null);

        limonada.update("Limonada", MenuCategory.DRINK, new BigDecimal("12000"));

        assertEquals(new BigDecimal("9000.00"), order.subtotal());
    }

    @Test
    void cannotSendEmptyOrderToKitchen() {
        Order order = Order.openFor(table);

        assertThrows(BusinessRuleException.class, order::sendToKitchen);
    }

    @Test
    void fullLifecycleEndsInPaid() {
        Order order = Order.openFor(table);
        order.addItem(bandeja, 2, null);
        order.addItem(limonada, 2, null);

        order.sendToKitchen();
        assertEquals(OrderStatus.IN_KITCHEN, order.getStatus());
        assertThrows(BusinessRuleException.class, () -> order.addItem(limonada, 1, null));

        order.markAsServed();
        Bill bill = order.pay(10);

        assertEquals(OrderStatus.PAID, order.getStatus());
        assertEquals(new BigDecimal("82000.00"), bill.subtotal());
        assertEquals(new BigDecimal("8200.00"), bill.tip());
        assertEquals(new BigDecimal("90200.00"), bill.total());
        assertEquals(10, order.getTipPercentage());
        assertNotNull(order.getPaidAt());
    }

    @Test
    void cannotPayBeforeBeingServed() {
        Order order = Order.openFor(table);
        order.addItem(bandeja, 1, null);
        order.sendToKitchen();

        assertThrows(BusinessRuleException.class, () -> order.pay(10));
    }

    @Test
    void cannotCancelAfterSendingToKitchen() {
        Order order = Order.openFor(table);
        order.addItem(bandeja, 1, null);
        order.sendToKitchen();

        assertThrows(BusinessRuleException.class, order::cancel);
    }

    @Test
    void canCancelAnOpenOrder() {
        Order order = Order.openFor(table);

        order.cancel();

        assertEquals(OrderStatus.CANCELLED, order.getStatus());
    }
}
