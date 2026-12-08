package com.sergiocuervo.restaurant.domain.port;

import com.sergiocuervo.restaurant.domain.model.Order;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;

import java.util.List;
import java.util.Optional;

public interface OrderRepository {

    Order save(Order order);

    Optional<Order> findById(Long id);

    List<Order> findByStatus(OrderStatus status);

    /**
     * Pedido abierto, en cocina o servido (es decir, sin pagar ni cancelar) de una mesa.
     */
    Optional<Order> findActiveByTableId(Long tableId);
}
