package com.sergiocuervo.restaurant.infrastructure.web.dto;

import com.sergiocuervo.restaurant.domain.model.MenuCategory;
import com.sergiocuervo.restaurant.domain.model.MenuItem;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public final class MenuDtos {

    private MenuDtos() {
    }

    public record MenuItemRequest(
            @NotBlank(message = "El nombre es obligatorio")
            @Size(max = 100, message = "El nombre no puede superar 100 caracteres")
            String name,

            @NotNull(message = "La categoría es obligatoria")
            MenuCategory category,

            @NotNull(message = "El precio es obligatorio")
            @DecimalMin(value = "0.01", message = "El precio debe ser mayor que cero")
            BigDecimal price
    ) {
    }

    public record AvailabilityRequest(
            @NotNull(message = "Indica si el producto está disponible")
            Boolean available
    ) {
    }

    public record MenuItemResponse(
            Long id,
            String name,
            MenuCategory category,
            BigDecimal price,
            boolean available
    ) {
        public static MenuItemResponse from(MenuItem item) {
            return new MenuItemResponse(item.getId(), item.getName(), item.getCategory(),
                    item.getPrice(), item.isAvailable());
        }
    }
}
