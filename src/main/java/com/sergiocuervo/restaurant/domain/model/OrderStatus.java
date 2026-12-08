package com.sergiocuervo.restaurant.domain.model;

/**
 * Ciclo de vida de un pedido:
 * OPEN -> IN_KITCHEN -> SERVED -> PAID.
 * Un pedido OPEN también se puede cancelar (CANCELLED).
 */
public enum OrderStatus {
    OPEN,
    IN_KITCHEN,
    SERVED,
    PAID,
    CANCELLED;

    public boolean isActive() {
        return this == OPEN || this == IN_KITCHEN || this == SERVED;
    }
}
