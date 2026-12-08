package com.sergiocuervo.restaurant.application.port.in;

import com.sergiocuervo.restaurant.domain.model.Bill;
import com.sergiocuervo.restaurant.domain.model.Order;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;

import java.util.List;

public interface OrderUseCase {

    Order open(int tableNumber);

    Order addItem(Long orderId, Long menuItemId, int quantity, String notes);

    Order sendToKitchen(Long orderId);

    Order markAsServed(Long orderId);

    Order cancel(Long orderId);

    Bill pay(Long orderId, int tipPercentage);

    Bill previewBill(Long orderId, int tipPercentage);

    Order getById(Long orderId);

    Order getActiveByTable(int tableNumber);

    List<Order> listByStatus(OrderStatus status);
}
