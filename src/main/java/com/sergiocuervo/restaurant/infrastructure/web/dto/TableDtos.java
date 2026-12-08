package com.sergiocuervo.restaurant.infrastructure.web.dto;

import com.sergiocuervo.restaurant.domain.model.RestaurantTable;
import com.sergiocuervo.restaurant.domain.model.TableStatus;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public final class TableDtos {

    private TableDtos() {
    }

    public record TableRequest(
            @NotNull(message = "El número de mesa es obligatorio")
            @Min(value = 1, message = "El número de mesa debe ser mayor que cero")
            Integer number,

            @NotNull(message = "La capacidad es obligatoria")
            @Min(value = 1, message = "La capacidad debe ser mayor que cero")
            Integer capacity
    ) {
    }

    public record TableResponse(Long id, int number, int capacity, TableStatus status) {

        public static TableResponse from(RestaurantTable table) {
            return new TableResponse(table.getId(), table.getNumber(), table.getCapacity(), table.getStatus());
        }
    }
}
