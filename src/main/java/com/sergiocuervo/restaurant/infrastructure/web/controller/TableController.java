package com.sergiocuervo.restaurant.infrastructure.web.controller;

import com.sergiocuervo.restaurant.application.port.in.OrderUseCase;
import com.sergiocuervo.restaurant.application.port.in.TableUseCase;
import com.sergiocuervo.restaurant.infrastructure.web.dto.OrderDtos.OrderResponse;
import com.sergiocuervo.restaurant.infrastructure.web.dto.TableDtos.TableRequest;
import com.sergiocuervo.restaurant.infrastructure.web.dto.TableDtos.TableResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tables")
public class TableController {

    private final TableUseCase tableUseCase;
    private final OrderUseCase orderUseCase;

    public TableController(TableUseCase tableUseCase, OrderUseCase orderUseCase) {
        this.tableUseCase = tableUseCase;
        this.orderUseCase = orderUseCase;
    }

    /**
     * Pedido activo (sin pagar ni cancelar) de una mesa. Responde 404 si la mesa está libre.
     */
    @GetMapping("/{number}/active-order")
    public OrderResponse activeOrder(@PathVariable int number) {
        return OrderResponse.from(orderUseCase.getActiveByTable(number));
    }

    @GetMapping
    public List<TableResponse> list() {
        return tableUseCase.list().stream().map(TableResponse::from).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TableResponse create(@Valid @RequestBody TableRequest request) {
        return TableResponse.from(tableUseCase.create(request.number(), request.capacity()));
    }
}
