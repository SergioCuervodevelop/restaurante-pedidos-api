package com.sergiocuervo.restaurant.domain.model;

import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Pedido de una mesa. Concentra las reglas del ciclo de vida del pedido.
 */
public class Order {

    private Long id;
    private final Long tableId;
    private final int tableNumber;
    private OrderStatus status;
    private final List<OrderItem> items;
    private Integer tipPercentage;
    private final LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private LocalDateTime paidAt;

    public Order(Long id, Long tableId, int tableNumber, OrderStatus status, List<OrderItem> items,
                 Integer tipPercentage, LocalDateTime createdAt, LocalDateTime updatedAt,
                 LocalDateTime paidAt) {
        this.id = id;
        this.tableId = tableId;
        this.tableNumber = tableNumber;
        this.status = status;
        this.items = new ArrayList<>(items);
        this.tipPercentage = tipPercentage;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.paidAt = paidAt;
    }

    /**
     * Abre un pedido nuevo y ocupa la mesa.
     */
    public static Order openFor(RestaurantTable table) {
        table.occupy();
        LocalDateTime now = LocalDateTime.now();
        return new Order(null, table.getId(), table.getNumber(), OrderStatus.OPEN,
                List.of(), null, now, now, null);
    }

    public void addItem(MenuItem menuItem, int quantity, String notes) {
        requireStatus(OrderStatus.OPEN, "Solo se pueden agregar productos a un pedido abierto");
        if (!menuItem.isAvailable()) {
            throw new BusinessRuleException("El producto '" + menuItem.getName() + "' no está disponible");
        }
        if (quantity <= 0) {
            throw new BusinessRuleException("La cantidad debe ser mayor que cero");
        }
        String cleanNotes = (notes == null || notes.isBlank()) ? null : notes.trim();

        items.stream()
                .filter(item -> item.isSameProduct(menuItem.getId(), cleanNotes))
                .findFirst()
                .ifPresentOrElse(
                        item -> item.increaseQuantity(quantity),
                        () -> items.add(new OrderItem(null, menuItem.getId(), menuItem.getName(),
                                menuItem.getPrice(), quantity, cleanNotes))
                );
        touch();
    }

    public void sendToKitchen() {
        requireStatus(OrderStatus.OPEN, "Solo se puede enviar a cocina un pedido abierto");
        if (items.isEmpty()) {
            throw new BusinessRuleException("No se puede enviar a cocina un pedido sin productos");
        }
        status = OrderStatus.IN_KITCHEN;
        touch();
    }

    public void markAsServed() {
        requireStatus(OrderStatus.IN_KITCHEN, "Solo se puede servir un pedido que está en cocina");
        status = OrderStatus.SERVED;
        touch();
    }

    public void cancel() {
        requireStatus(OrderStatus.OPEN, "Solo se puede cancelar un pedido que no se ha enviado a cocina");
        status = OrderStatus.CANCELLED;
        touch();
    }

    public Bill calculateBill(int tipPercentage) {
        return Bill.of(subtotal(), tipPercentage);
    }

    public Bill pay(int tipPercentage) {
        requireStatus(OrderStatus.SERVED, "Solo se puede pagar un pedido que ya fue servido");
        Bill bill = calculateBill(tipPercentage);
        this.tipPercentage = tipPercentage;
        this.status = OrderStatus.PAID;
        this.paidAt = LocalDateTime.now();
        touch();
        return bill;
    }

    public BigDecimal subtotal() {
        return items.stream()
                .map(OrderItem::subtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    private void requireStatus(OrderStatus expected, String message) {
        if (status != expected) {
            throw new BusinessRuleException(message + " (estado actual: " + status + ")");
        }
    }

    private void touch() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Long getTableId() {
        return tableId;
    }

    public int getTableNumber() {
        return tableNumber;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Integer getTipPercentage() {
        return tipPercentage;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }
}
