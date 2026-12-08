package com.sergiocuervo.restaurant.domain.model;

import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;

/**
 * Mesa del restaurante. Pasa a ocupada cuando se abre un pedido
 * y vuelve a quedar libre cuando el pedido se paga o se cancela.
 */
public class RestaurantTable {

    private Long id;
    private int number;
    private int capacity;
    private TableStatus status;

    public RestaurantTable(Long id, int number, int capacity, TableStatus status) {
        if (number <= 0) {
            throw new BusinessRuleException("El número de mesa debe ser mayor que cero");
        }
        if (capacity <= 0) {
            throw new BusinessRuleException("La capacidad de la mesa debe ser mayor que cero");
        }
        this.id = id;
        this.number = number;
        this.capacity = capacity;
        this.status = status;
    }

    public static RestaurantTable create(int number, int capacity) {
        return new RestaurantTable(null, number, capacity, TableStatus.FREE);
    }

    public void occupy() {
        if (status == TableStatus.OCCUPIED) {
            throw new BusinessRuleException("La mesa " + number + " ya está ocupada");
        }
        status = TableStatus.OCCUPIED;
    }

    public void release() {
        status = TableStatus.FREE;
    }

    public Long getId() {
        return id;
    }

    public int getNumber() {
        return number;
    }

    public int getCapacity() {
        return capacity;
    }

    public TableStatus getStatus() {
        return status;
    }
}
