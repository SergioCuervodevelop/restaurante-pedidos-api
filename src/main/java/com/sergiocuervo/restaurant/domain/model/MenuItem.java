package com.sergiocuervo.restaurant.domain.model;

import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Plato o bebida de la carta.
 */
public class MenuItem {

    private Long id;
    private String name;
    private MenuCategory category;
    private BigDecimal price;
    private boolean available;

    public MenuItem(Long id, String name, MenuCategory category, BigDecimal price, boolean available) {
        this.id = id;
        update(name, category, price);
        this.available = available;
    }

    public static MenuItem create(String name, MenuCategory category, BigDecimal price) {
        return new MenuItem(null, name, category, price, true);
    }

    public void update(String name, MenuCategory category, BigDecimal price) {
        if (name == null || name.isBlank()) {
            throw new BusinessRuleException("El nombre del producto es obligatorio");
        }
        if (category == null) {
            throw new BusinessRuleException("La categoría del producto es obligatoria");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new BusinessRuleException("El precio debe ser mayor que cero");
        }
        this.name = name.trim();
        this.category = category;
        this.price = price.setScale(2, RoundingMode.HALF_UP);
    }

    public void changeAvailability(boolean available) {
        this.available = available;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public MenuCategory getCategory() {
        return category;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public boolean isAvailable() {
        return available;
    }
}
