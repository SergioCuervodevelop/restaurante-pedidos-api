package com.sergiocuervo.restaurant.infrastructure.persistence.repository;

import com.sergiocuervo.restaurant.infrastructure.persistence.entity.MenuItemEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MenuItemJpaRepository extends JpaRepository<MenuItemEntity, Long> {

    List<MenuItemEntity> findByAvailableTrueOrderByCategoryAscNameAsc();

    List<MenuItemEntity> findAllByOrderByCategoryAscNameAsc();

    boolean existsByNameIgnoreCase(String name);
}
