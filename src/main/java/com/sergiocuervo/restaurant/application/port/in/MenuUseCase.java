package com.sergiocuervo.restaurant.application.port.in;

import com.sergiocuervo.restaurant.domain.model.MenuCategory;
import com.sergiocuervo.restaurant.domain.model.MenuItem;

import java.math.BigDecimal;
import java.util.List;

public interface MenuUseCase {

    MenuItem create(String name, MenuCategory category, BigDecimal price);

    MenuItem update(Long id, String name, MenuCategory category, BigDecimal price);

    MenuItem changeAvailability(Long id, boolean available);

    MenuItem getById(Long id);

    List<MenuItem> list(boolean onlyAvailable);
}
