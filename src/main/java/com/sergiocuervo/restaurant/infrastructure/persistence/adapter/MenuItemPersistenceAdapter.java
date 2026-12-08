package com.sergiocuervo.restaurant.infrastructure.persistence.adapter;

import com.sergiocuervo.restaurant.domain.model.MenuItem;
import com.sergiocuervo.restaurant.domain.port.MenuItemRepository;
import com.sergiocuervo.restaurant.infrastructure.persistence.entity.MenuItemEntity;
import com.sergiocuervo.restaurant.infrastructure.persistence.repository.MenuItemJpaRepository;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Optional;

@Component
public class MenuItemPersistenceAdapter implements MenuItemRepository {

    private final MenuItemJpaRepository jpaRepository;

    public MenuItemPersistenceAdapter(MenuItemJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }

    @Override
    public MenuItem save(MenuItem menuItem) {
        MenuItemEntity entity = new MenuItemEntity();
        entity.setId(menuItem.getId());
        entity.setName(menuItem.getName());
        entity.setCategory(menuItem.getCategory());
        entity.setPrice(menuItem.getPrice());
        entity.setAvailable(menuItem.isAvailable());
        return toDomain(jpaRepository.save(entity));
    }

    @Override
    public Optional<MenuItem> findById(Long id) {
        return jpaRepository.findById(id).map(this::toDomain);
    }

    @Override
    public List<MenuItem> findAll(boolean onlyAvailable) {
        List<MenuItemEntity> entities = onlyAvailable
                ? jpaRepository.findByAvailableTrueOrderByCategoryAscNameAsc()
                : jpaRepository.findAllByOrderByCategoryAscNameAsc();
        return entities.stream().map(this::toDomain).toList();
    }

    @Override
    public boolean existsByName(String name) {
        return jpaRepository.existsByNameIgnoreCase(name);
    }

    private MenuItem toDomain(MenuItemEntity entity) {
        return new MenuItem(entity.getId(), entity.getName(), entity.getCategory(),
                entity.getPrice(), entity.isAvailable());
    }
}
