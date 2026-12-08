package com.sergiocuervo.restaurant.infrastructure.persistence.repository;

import com.sergiocuervo.restaurant.domain.model.OrderStatus;
import com.sergiocuervo.restaurant.infrastructure.persistence.entity.OrderEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface OrderJpaRepository extends JpaRepository<OrderEntity, Long> {

    @EntityGraph(attributePaths = "items")
    Optional<OrderEntity> findWithItemsById(Long id);

    @EntityGraph(attributePaths = "items")
    List<OrderEntity> findByStatusOrderByCreatedAtAsc(OrderStatus status);

    @EntityGraph(attributePaths = "items")
    Optional<OrderEntity> findFirstByTableIdAndStatusInOrderByCreatedAtDesc(
            Long tableId, Collection<OrderStatus> statuses);
}
