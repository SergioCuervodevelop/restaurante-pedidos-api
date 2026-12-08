package com.sergiocuervo.restaurant.application.service;

import com.sergiocuervo.restaurant.application.port.in.OrderUseCase;
import com.sergiocuervo.restaurant.domain.exception.NotFoundException;
import com.sergiocuervo.restaurant.domain.model.Bill;
import com.sergiocuervo.restaurant.domain.model.MenuItem;
import com.sergiocuervo.restaurant.domain.model.Order;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;
import com.sergiocuervo.restaurant.domain.model.RestaurantTable;
import com.sergiocuervo.restaurant.domain.port.MenuItemRepository;
import com.sergiocuervo.restaurant.domain.port.OrderRepository;
import com.sergiocuervo.restaurant.domain.port.TableRepository;

import java.util.List;

/**
 * Casos de uso de pedidos. No depende de Spring: las transacciones las agrega
 * la infraestructura (ver TransactionalOrderUseCase).
 */
public class OrderService implements OrderUseCase {

    private final OrderRepository orderRepository;
    private final TableRepository tableRepository;
    private final MenuItemRepository menuItemRepository;

    public OrderService(OrderRepository orderRepository,
                        TableRepository tableRepository,
                        MenuItemRepository menuItemRepository) {
        this.orderRepository = orderRepository;
        this.tableRepository = tableRepository;
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public Order open(int tableNumber) {
        RestaurantTable table = tableRepository.findByNumber(tableNumber)
                .orElseThrow(() -> new NotFoundException("No existe la mesa " + tableNumber));

        Order order = Order.openFor(table);
        tableRepository.save(table);
        return orderRepository.save(order);
    }

    @Override
    public Order addItem(Long orderId, Long menuItemId, int quantity, String notes) {
        Order order = getById(orderId);
        MenuItem menuItem = menuItemRepository.findById(menuItemId)
                .orElseThrow(() -> new NotFoundException("No existe el producto " + menuItemId));

        order.addItem(menuItem, quantity, notes);
        return orderRepository.save(order);
    }

    @Override
    public Order sendToKitchen(Long orderId) {
        Order order = getById(orderId);
        order.sendToKitchen();
        return orderRepository.save(order);
    }

    @Override
    public Order markAsServed(Long orderId) {
        Order order = getById(orderId);
        order.markAsServed();
        return orderRepository.save(order);
    }

    @Override
    public Order cancel(Long orderId) {
        Order order = getById(orderId);
        order.cancel();
        releaseTable(order);
        return orderRepository.save(order);
    }

    @Override
    public Bill pay(Long orderId, int tipPercentage) {
        Order order = getById(orderId);
        Bill bill = order.pay(tipPercentage);
        releaseTable(order);
        orderRepository.save(order);
        return bill;
    }

    @Override
    public Bill previewBill(Long orderId, int tipPercentage) {
        return getById(orderId).calculateBill(tipPercentage);
    }

    @Override
    public Order getById(Long orderId) {
        return orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("No existe el pedido " + orderId));
    }

    @Override
    public Order getActiveByTable(int tableNumber) {
        RestaurantTable table = tableRepository.findByNumber(tableNumber)
                .orElseThrow(() -> new NotFoundException("No existe la mesa " + tableNumber));
        return orderRepository.findActiveByTableId(table.getId())
                .orElseThrow(() -> new NotFoundException("La mesa " + tableNumber + " no tiene un pedido activo"));
    }

    @Override
    public List<Order> listByStatus(OrderStatus status) {
        return orderRepository.findByStatus(status);
    }

    private void releaseTable(Order order) {
        tableRepository.findById(order.getTableId()).ifPresent(table -> {
            table.release();
            tableRepository.save(table);
        });
    }
}
