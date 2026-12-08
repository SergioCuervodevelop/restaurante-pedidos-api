package com.sergiocuervo.restaurant.infrastructure.web.dto;

import com.sergiocuervo.restaurant.domain.model.Bill;
import com.sergiocuervo.restaurant.domain.model.Order;
import com.sergiocuervo.restaurant.domain.model.OrderItem;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public final class OrderDtos {

    private OrderDtos() {
    }

    public record OpenOrderRequest(
            @NotNull(message = "El número de mesa es obligatorio")
            @Min(value = 1, message = "El número de mesa debe ser mayor que cero")
            Integer tableNumber
    ) {
    }

    public record AddItemRequest(
            @NotNull(message = "El producto es obligatorio")
            Long menuItemId,

            @NotNull(message = "La cantidad es obligatoria")
            @Min(value = 1, message = "La cantidad debe ser al menos 1")
            @Max(value = 50, message = "La cantidad no puede superar 50")
            Integer quantity,

            @Size(max = 255, message = "Las notas no pueden superar 255 caracteres")
            String notes
    ) {
    }

    public record PayRequest(
            @NotNull(message = "El porcentaje de propina es obligatorio (puede ser 0)")
            @Min(value = 0, message = "La propina no puede ser negativa")
            @Max(value = Bill.MAX_TIP_PERCENTAGE, message = "La propina no puede superar el 30%")
            Integer tipPercentage
    ) {
    }

    public record OrderItemResponse(
            Long menuItemId,
            String name,
            BigDecimal unitPrice,
            int quantity,
            String notes,
            BigDecimal subtotal
    ) {
        static OrderItemResponse from(OrderItem item) {
            return new OrderItemResponse(item.getMenuItemId(), item.getName(), item.getUnitPrice(),
                    item.getQuantity(), item.getNotes(), item.subtotal());
        }
    }

    public record OrderResponse(
            Long id,
            int tableNumber,
            OrderStatus status,
            List<OrderItemResponse> items,
            BigDecimal subtotal,
            Integer tipPercentage,
            LocalDateTime createdAt,
            LocalDateTime updatedAt,
            LocalDateTime paidAt
    ) {
        public static OrderResponse from(Order order) {
            return new OrderResponse(
                    order.getId(),
                    order.getTableNumber(),
                    order.getStatus(),
                    order.getItems().stream().map(OrderItemResponse::from).toList(),
                    order.subtotal(),
                    order.getTipPercentage(),
                    order.getCreatedAt(),
                    order.getUpdatedAt(),
                    order.getPaidAt()
            );
        }
    }

    public record BillResponse(
            BigDecimal subtotal,
            int tipPercentage,
            BigDecimal tip,
            BigDecimal total,
            int splitBetween,
            List<BigDecimal> amountPerPerson
    ) {
        public static BillResponse from(Bill bill, int splitBetween) {
            return new BillResponse(bill.subtotal(), bill.tipPercentage(), bill.tip(), bill.total(),
                    splitBetween, bill.splitBetween(splitBetween));
        }
    }
}
