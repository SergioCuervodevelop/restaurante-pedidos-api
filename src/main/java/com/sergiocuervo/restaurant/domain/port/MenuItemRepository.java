package com.sergiocuervo.restaurant.domain.port;

import com.sergiocuervo.restaurant.domain.model.MenuItem;

import java.util.List;
import java.util.Optional;

public interface MenuItemRepository {

    MenuItem save(MenuItem menuItem);

    Optional<MenuItem> findById(Long id);

    List<MenuItem> findAll(boolean onlyAvailable);

    boolean existsByName(String name);
}
