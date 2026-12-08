package com.sergiocuervo.restaurant.infrastructure.config;

import com.sergiocuervo.restaurant.application.port.in.OrderUseCase;
import com.sergiocuervo.restaurant.domain.model.Bill;
import com.sergiocuervo.restaurant.domain.model.Order;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Decorador que envuelve OrderService en transacciones de base de datos.
 * Así la capa de aplicación no depende de Spring y, aun así, operaciones como
 * "pagar" (que actualizan el pedido y liberan la mesa) son atómicas.
 */
public class TransactionalOrderUseCase implements OrderUseCase {

    private final OrderUseCase delegate;

    public TransactionalOrderUseCase(OrderUseCase delegate) {
        this.delegate = delegate;
    }

    @Override
    @Transactional
    public Order open(int tableNumber) {
        return delegate.open(tableNumber);
    }

    @Override
    @Transactional
    public Order addItem(Long orderId, Long menuItemId, int quantity, String notes) {
        return delegate.addItem(orderId, menuItemId, quantity, notes);
    }

    @Override
    @Transactional
    public Order sendToKitchen(Long orderId) {
        return delegate.sendToKitchen(orderId);
    }

    @Override
    @Transactional
    public Order markAsServed(Long orderId) {
        return delegate.markAsServed(orderId);
    }

    @Override
    @Transactional
    public Order cancel(Long orderId) {
        return delegate.cancel(orderId);
    }

    @Override
    @Transactional
    public Bill pay(Long orderId, int tipPercentage) {
        return delegate.pay(orderId, tipPercentage);
    }

    @Override
    @Transactional(readOnly = true)
    public Bill previewBill(Long orderId, int tipPercentage) {
        return delegate.previewBill(orderId, tipPercentage);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getById(Long orderId) {
        return delegate.getById(orderId);
    }

    @Override
    @Transactional(readOnly = true)
    public Order getActiveByTable(int tableNumber) {
        return delegate.getActiveByTable(tableNumber);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Order> listByStatus(OrderStatus status) {
        return delegate.listByStatus(status);
    }
}
