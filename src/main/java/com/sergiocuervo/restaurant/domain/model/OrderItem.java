package com.sergiocuervo.restaurant.domain.model;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Línea de un pedido. Guarda el nombre y el precio del producto en el momento
 * de pedirlo, para que un cambio posterior en la carta no altere la cuenta.
 */
public class OrderItem {

    private Long id;
    private final Long menuItemId;
    private final String name;
    private final BigDecimal unitPrice;
    private int quantity;
    private final String notes;

    public OrderItem(Long id, Long menuItemId, String name, BigDecimal unitPrice, int quantity, String notes) {
        this.id = id;
        this.menuItemId = menuItemId;
        this.name = name;
        this.unitPrice = unitPrice;
        this.quantity = quantity;
        this.notes = notes;
    }

    boolean isSameProduct(Long menuItemId, String notes) {
        return this.menuItemId.equals(menuItemId) && Objects.equals(this.notes, notes);
    }

    void increaseQuantity(int amount) {
        this.quantity += amount;
    }

    public BigDecimal subtotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }

    public Long getId() {
        return id;
    }

    public Long getMenuItemId() {
        return menuItemId;
    }

    public String getName() {
        return name;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public int getQuantity() {
        return quantity;
    }

    public String getNotes() {
        return notes;
    }
}
