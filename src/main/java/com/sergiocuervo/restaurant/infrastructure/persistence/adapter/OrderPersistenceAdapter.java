package com.sergiocuervo.restaurant.infrastructure.persistence.adapter;

import com.sergiocuervo.restaurant.domain.model.Order;
import com.sergiocuervo.restaurant.domain.model.OrderItem;
import com.sergiocuervo.restaurant.domain.model.OrderStatus;
import com.sergiocuervo.restaurant.domain.port.OrderRepository;
import com.sergiocuervo.restaurant.infrastructure.persistence.entity.OrderEntity;
import com.sergiocuervo.restaurant.infrastructure.persistence.entity.OrderItemEntity;
import com.sergiocuervo.restaurant.infrastructure.persistence.repository.OrderJpaRepository;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.List;
import java.util.Optional;

@Component
public class OrderPersistenceAdapter implements OrderRepository {

    private final OrderJpaRepository jpaRepository;

    public OrderPersistenceAdapter(OrderJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public Order save(Order order) {
        OrderEntity entity = order.getId() == null
                ? new OrderEntity()
                : jpaRepository.findWithItemsById(order.getId()).orElseGet(OrderEntity::new);

        entity.setTableId(order.getTableId());
        entity.setTableNumber(order.getTableNumber());
        entity.setStatus(order.getStatus());
        entity.setTipPercentage(order.getTipPercentage());
        entity.setCreatedAt(order.getCreatedAt());
        entity.setUpdatedAt(order.getUpdatedAt());
        entity.setPaidAt(order.getPaidAt());
        syncItems(entity, order.getItems());

        return toDomain(jpaRepository.save(entity));
    }

    /**
     * Actualiza las líneas existentes (por id) y agrega las nuevas,
     * sin borrar y volver a insertar todo el detalle del pedido.
     */
    private void syncItems(OrderEntity entity, List<OrderItem> items) {
        for (OrderItem item : items) {
            OrderItemEntity itemEntity = entity.getItems().stream()
                    .filter(existing -> item.getId() != null && item.getId().equals(existing.getId()))
                    .findFirst()
                    .orElseGet(() -> {
                        OrderItemEntity created = new OrderItemEntity();
                        created.setOrder(entity);
                        entity.getItems().add(created);
                        return created;
                    });
            itemEntity.setMenuItemId(item.getMenuItemId());
            itemEntity.setName(item.getName());
            itemEntity.setUnitPrice(item.getUnitPrice());
            itemEntity.setQuantity(item.getQuantity());
            itemEntity.setNotes(item.getNotes());
        }
    }

    @Override
    public Optional<Order> findById(Long id) {
        return jpaRepository.findWithItemsById(id).map(this::toDomain);
    }

    @Override
    public List<Order> findByStatus(OrderStatus status) {
        return jpaRepository.findByStatusOrderByCreatedAtAsc(status).stream().map(this::toDomain).toList();
    }

    @Override
    public Optional<Order> findActiveByTableId(Long tableId) {
        List<OrderStatus> activeStatuses = Arrays.stream(OrderStatus.values())
                .filter(OrderStatus::isActive)
                .toList();
        return jpaRepository
                .findFirstByTableIdAndStatusInOrderByCreatedAtDesc(tableId, activeStatuses)
                .map(this::toDomain);
    }

    private Order toDomain(OrderEntity entity) {
        List<OrderItem> items = entity.getItems().stream()
                .map(item -> new OrderItem(item.getId(), item.getMenuItemId(), item.getName(),
                        item.getUnitPrice(), item.getQuantity(), item.getNotes()))
                .toList();
        return new Order(entity.getId(), entity.getTableId(), entity.getTableNumber(),
                entity.getStatus(), items, entity.getTipPercentage(), entity.getCreatedAt(),
                entity.getUpdatedAt(), entity.getPaidAt());
    }
}
