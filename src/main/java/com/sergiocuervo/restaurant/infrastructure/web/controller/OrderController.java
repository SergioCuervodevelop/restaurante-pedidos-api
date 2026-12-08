package com.sergiocuervo.restaurant.infrastructure.web.controller;

import com.sergiocuervo.restaurant.application.port.in.OrderUseCase;
import com.sergiocuervo.restaurant.domain.model.Bill;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;
import com.sergiocuervo.restaurant.infrastructure.web.dto.OrderDtos.AddItemRequest;
import com.sergiocuervo.restaurant.infrastructure.web.dto.OrderDtos.BillResponse;
import com.sergiocuervo.restaurant.infrastructure.web.dto.OrderDtos.OpenOrderRequest;
import com.sergiocuervo.restaurant.infrastructure.web.dto.OrderDtos.OrderResponse;
import com.sergiocuervo.restaurant.infrastructure.web.dto.OrderDtos.PayRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
@Validated
public class OrderController {

    private final OrderUseCase orderUseCase;

    public OrderController(OrderUseCase orderUseCase) {
        this.orderUseCase = orderUseCase;
    }

    /**
     * Lista pedidos por estado. Con status=IN_KITCHEN sirve como pantalla de cocina.
     */
    @GetMapping
    public List<OrderResponse> listByStatus(@RequestParam OrderStatus status) {
        return orderUseCase.listByStatus(status).stream().map(OrderResponse::from).toList();
    }

    @GetMapping("/{id}")
    public OrderResponse get(@PathVariable Long id) {
        return OrderResponse.from(orderUseCase.getById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponse open(@Valid @RequestBody OpenOrderRequest request) {
        return OrderResponse.from(orderUseCase.open(request.tableNumber()));
    }

    @PostMapping("/{id}/items")
    public OrderResponse addItem(@PathVariable Long id, @Valid @RequestBody AddItemRequest request) {
        return OrderResponse.from(
                orderUseCase.addItem(id, request.menuItemId(), request.quantity(), request.notes()));
    }

    @PatchMapping("/{id}/send-to-kitchen")
    public OrderResponse sendToKitchen(@PathVariable Long id) {
        return OrderResponse.from(orderUseCase.sendToKitchen(id));
    }

    @PatchMapping("/{id}/serve")
    public OrderResponse serve(@PathVariable Long id) {
        return OrderResponse.from(orderUseCase.markAsServed(id));
    }

    @PatchMapping("/{id}/cancel")
    public OrderResponse cancel(@PathVariable Long id) {
        return OrderResponse.from(orderUseCase.cancel(id));
    }

    /**
     * Muestra cómo quedaría la cuenta antes de pagar, opcionalmente dividida entre varias personas.
     */
    @GetMapping("/{id}/bill")
    public BillResponse previewBill(@PathVariable Long id,
                                    @RequestParam(defaultValue = "10") @Min(0) @Max(30) int tipPercentage,
                                    @RequestParam(defaultValue = "1") @Min(1) @Max(50) int splitBetween) {
        Bill bill = orderUseCase.previewBill(id, tipPercentage);
        return BillResponse.from(bill, splitBetween);
    }

    @PostMapping("/{id}/pay")
    public BillResponse pay(@PathVariable Long id, @Valid @RequestBody PayRequest request) {
        return BillResponse.from(orderUseCase.pay(id, request.tipPercentage()), 1);
    }
}
