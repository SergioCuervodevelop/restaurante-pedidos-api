package com.sergiocuervo.restaurant.application.service;

import com.sergiocuervo.restaurant.application.port.in.MenuUseCase;
import com.sergiocuervo.restaurant.domain.exception.BusinessRuleException;
import com.sergiocuervo.restaurant.domain.exception.NotFoundException;
import com.sergiocuervo.restaurant.domain.model.MenuCategory;
import com.sergiocuervo.restaurant.domain.model.MenuItem;
import com.sergiocuervo.restaurant.domain.port.MenuItemRepository;

import java.math.BigDecimal;
import java.util.List;

public class MenuService implements MenuUseCase {

    private final MenuItemRepository menuItemRepository;

    public MenuService(MenuItemRepository menuItemRepository) {
        this.menuItemRepository = menuItemRepository;
    }

    @Override
    public MenuItem create(String name, MenuCategory category, BigDecimal price) {
        if (name != null && menuItemRepository.existsByName(name.trim())) {
            throw new BusinessRuleException("Ya existe un producto con el nombre '" + name.trim() + "'");
        }
        return menuItemRepository.save(MenuItem.create(name, category, price));
    }

    @Override
    public MenuItem update(Long id, String name, MenuCategory category, BigDecimal price) {
        MenuItem menuItem = getById(id);
        menuItem.update(name, category, price);
        return menuItemRepository.save(menuItem);
    }

    @Override
    public MenuItem changeAvailability(Long id, boolean available) {
        MenuItem menuItem = getById(id);
        menuItem.changeAvailability(available);
        return menuItemRepository.save(menuItem);
    }

    @Override
    public MenuItem getById(Long id) {
        return menuItemRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("No existe el producto " + id));
    }

    @Override
    public List<MenuItem> list(boolean onlyAvailable) {
        return menuItemRepository.findAll(onlyAvailable);
    }
}
